package com.example.ui.screens.analytics

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AutoScheduleApp
import com.example.data.model.ChannelType
import com.example.data.model.ExecutionLogEntity
import com.example.data.model.ScheduleStatus
import com.example.data.repository.ExecutionLogRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AnalyticsUiState(
    val recentLogs: List<ExecutionLogEntity> = emptyList(),
    val totalExecutions: Int = 0,
    val successCount: Int = 0,
    val failedCount: Int = 0,
    val successRate: Float = 0f,
    val selectedChannelFilter: ChannelType? = null
)

class AnalyticsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = (application as AutoScheduleApp).database
    private val repo = ExecutionLogRepository(db.executionLogDao())

    private val _selectedChannel = MutableStateFlow<ChannelType?>(null)

    val uiState: StateFlow<AnalyticsUiState> = combine(
        repo.recentLogs,
        _selectedChannel
    ) { logs, channelFilter ->
        val filteredLogs = if (channelFilter == null) logs else logs.filter { it.channel == channelFilter }
        val successes = logs.count { it.status == ScheduleStatus.SUCCESS }
        val failures = logs.count { it.status == ScheduleStatus.FAILED }
        val total = logs.size
        val rate = if (total > 0) (successes.toFloat() / total.toFloat()) * 100f else 100f

        AnalyticsUiState(
            recentLogs = filteredLogs,
            totalExecutions = total,
            successCount = successes,
            failedCount = failures,
            successRate = rate,
            selectedChannelFilter = channelFilter
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AnalyticsUiState()
    )

    fun setChannelFilter(channel: ChannelType?) {
        _selectedChannel.value = channel
    }

    fun clearAllLogs() {
        viewModelScope.launch {
            repo.clearAllLogs()
        }
    }
}
