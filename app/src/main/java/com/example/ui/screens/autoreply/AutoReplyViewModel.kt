package com.example.ui.screens.autoreply

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AutoScheduleApp
import com.example.data.model.AutoReplyRuleEntity
import com.example.data.model.ChannelType
import com.example.data.repository.AutoReplyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AutoReplyUiState(
    val rules: List<AutoReplyRuleEntity> = emptyList(),
    val isCreatingRule: Boolean = false,
    val editingRule: AutoReplyRuleEntity? = null
)

class AutoReplyViewModel(application: Application) : AndroidViewModel(application) {
    private val db = (application as AutoScheduleApp).database
    private val repo = AutoReplyRepository(db.autoReplyDao())

    private val _isCreatingRule = MutableStateFlow(false)
    private val _editingRule = MutableStateFlow<AutoReplyRuleEntity?>(null)

    val uiState: StateFlow<AutoReplyUiState> = combine(
        repo.allRules,
        _isCreatingRule,
        _editingRule
    ) { rules, isCreating, editing ->
        AutoReplyUiState(
            rules = rules,
            isCreatingRule = isCreating,
            editingRule = editing
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AutoReplyUiState()
    )

    fun startCreate() {
        _editingRule.value = null
        _isCreatingRule.value = true
    }

    fun startEdit(rule: AutoReplyRuleEntity) {
        _editingRule.value = rule
        _isCreatingRule.value = true
    }

    fun cancelEdit() {
        _isCreatingRule.value = false
        _editingRule.value = null
    }

    fun saveRule(
        name: String,
        channel: ChannelType,
        keywords: String,
        replyMessage: String
    ) {
        viewModelScope.launch {
            val current = _editingRule.value
            if (current != null) {
                repo.updateRule(
                    current.copy(
                        ruleName = name,
                        channel = channel,
                        matchKeywords = keywords,
                        replyMessage = replyMessage
                    )
                )
            } else {
                repo.insertRule(
                    AutoReplyRuleEntity(
                        ruleName = name,
                        isEnabled = true,
                        channel = channel,
                        matchKeywords = keywords,
                        replyMessage = replyMessage
                    )
                )
            }
            _isCreatingRule.value = false
            _editingRule.value = null
        }
    }

    fun toggleRule(rule: AutoReplyRuleEntity, isEnabled: Boolean) {
        viewModelScope.launch {
            repo.updateRule(rule.copy(isEnabled = isEnabled))
        }
    }

    fun deleteRule(rule: AutoReplyRuleEntity) {
        viewModelScope.launch {
            repo.deleteRule(rule)
        }
    }
}
