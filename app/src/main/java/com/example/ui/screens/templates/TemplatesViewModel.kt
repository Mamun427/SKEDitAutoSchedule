package com.example.ui.screens.templates

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AutoScheduleApp
import com.example.data.model.ChannelType
import com.example.data.model.MessageTemplateEntity
import com.example.data.repository.TemplateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TemplatesUiState(
    val templates: List<MessageTemplateEntity> = emptyList(),
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val isCreatingNew: Boolean = false,
    val editingTemplate: MessageTemplateEntity? = null
)

class TemplatesViewModel(application: Application) : AndroidViewModel(application) {
    private val db = (application as AutoScheduleApp).database
    private val repo = TemplateRepository(db.templateDao())

    private val _selectedCategory = MutableStateFlow("All")
    private val _searchQuery = MutableStateFlow("")
    private val _isCreatingNew = MutableStateFlow(false)
    private val _editingTemplate = MutableStateFlow<MessageTemplateEntity?>(null)

    val uiState: StateFlow<TemplatesUiState> = combine(
        repo.allTemplates,
        _selectedCategory,
        _searchQuery,
        _isCreatingNew,
        _editingTemplate
    ) { templates, category, search, isCreating, editing ->
        val filtered = templates.filter {
            (category == "All" || it.category.equals(category, ignoreCase = true)) &&
            (search.isBlank() || it.name.contains(search, ignoreCase = true) || it.messageContent.contains(search, ignoreCase = true))
        }

        TemplatesUiState(
            templates = filtered,
            selectedCategory = category,
            searchQuery = search,
            isCreatingNew = isCreating,
            editingTemplate = editing
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TemplatesUiState()
    )

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun startCreate() {
        _editingTemplate.value = null
        _isCreatingNew.value = true
    }

    fun startEdit(template: MessageTemplateEntity) {
        _editingTemplate.value = template
        _isCreatingNew.value = true
    }

    fun cancelEdit() {
        _isCreatingNew.value = false
        _editingTemplate.value = null
    }

    fun saveTemplate(name: String, category: String, channel: ChannelType, content: String, emailSubject: String = "") {
        viewModelScope.launch {
            val current = _editingTemplate.value
            if (current != null) {
                repo.updateTemplate(
                    current.copy(
                        name = name,
                        category = category,
                        channel = channel,
                        messageContent = content,
                        emailSubject = emailSubject
                    )
                )
            } else {
                repo.insertTemplate(
                    MessageTemplateEntity(
                        name = name,
                        category = category,
                        channel = channel,
                        messageContent = content,
                        emailSubject = emailSubject
                    )
                )
            }
            _isCreatingNew.value = false
            _editingTemplate.value = null
        }
    }

    fun deleteTemplate(template: MessageTemplateEntity) {
        viewModelScope.launch {
            repo.deleteTemplate(template)
        }
    }
}
