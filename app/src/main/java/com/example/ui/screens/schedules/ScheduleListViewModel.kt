package com.example.ui.screens.schedules

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AutoScheduleApp
import com.example.data.model.ChannelType
import com.example.data.model.ScheduleEntity
import com.example.data.model.ScheduleStatus
import com.example.data.repository.ScheduleRepository
import com.example.engine.execution.ExecutionManager
import com.example.engine.scheduler.AlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ScheduleListUiState(
    val schedules: List<ScheduleEntity> = emptyList(),
    val filteredSchedules: List<ScheduleEntity> = emptyList(),
    val selectedStatusFilter: ScheduleStatus? = null,
    val selectedChannelFilter: ChannelType? = null,
    val searchQuery: String = ""
)

class ScheduleListViewModel(application: Application) : AndroidViewModel(application) {
    private val db = (application as AutoScheduleApp).database
    private val scheduleRepo = ScheduleRepository(db.scheduleDao())

    private val _selectedStatus = MutableStateFlow<ScheduleStatus?>(null)
    private val _selectedChannel = MutableStateFlow<ChannelType?>(null)
    private val _searchQuery = MutableStateFlow("")

    val uiState: StateFlow<ScheduleListUiState> = combine(
        scheduleRepo.allSchedules,
        _selectedStatus,
        _selectedChannel,
        _searchQuery
    ) { schedules, status, channel, query ->
        val filtered = schedules.filter { item ->
            val matchesStatus = status == null || item.status == status
            val matchesChannel = channel == null || item.channel == channel
            val matchesQuery = query.isBlank() ||
                    item.title.contains(query, ignoreCase = true) ||
                    item.recipientsDisplay.contains(query, ignoreCase = true) ||
                    item.message.contains(query, ignoreCase = true)
            matchesStatus && matchesChannel && matchesQuery
        }

        ScheduleListUiState(
            schedules = schedules,
            filteredSchedules = filtered,
            selectedStatusFilter = status,
            selectedChannelFilter = channel,
            searchQuery = query
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ScheduleListUiState()
    )

    fun setStatusFilter(status: ScheduleStatus?) {
        _selectedStatus.value = status
    }

    fun setChannelFilter(channel: ChannelType?) {
        _selectedChannel.value = channel
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun runNow(scheduleId: Long) {
        viewModelScope.launch {
            ExecutionManager.executeScheduleById(getApplication(), scheduleId, isConfirmedByUser = true)
        }
    }

    fun togglePause(schedule: ScheduleEntity) {
        viewModelScope.launch {
            val newStatus = if (schedule.status == ScheduleStatus.PAUSED) {
                ScheduleStatus.SCHEDULED
            } else {
                ScheduleStatus.PAUSED
            }
            val updated = schedule.copy(status = newStatus)
            scheduleRepo.updateSchedule(updated)
            if (newStatus == ScheduleStatus.SCHEDULED) {
                AlarmScheduler.scheduleAlarm(getApplication(), updated)
            } else {
                AlarmScheduler.cancelAlarm(getApplication(), schedule.id)
            }
        }
    }

    fun duplicateSchedule(schedule: ScheduleEntity) {
        viewModelScope.launch {
            val duplicate = schedule.copy(
                id = 0,
                title = "${schedule.title} (Copy)",
                status = ScheduleStatus.SCHEDULED,
                triggerTimeMillis = System.currentTimeMillis() + (60 * 60 * 1000), // 1 hr later
                createdAtMillis = System.currentTimeMillis(),
                updatedAtMillis = System.currentTimeMillis()
            )
            val newId = scheduleRepo.insertSchedule(duplicate)
            AlarmScheduler.scheduleAlarm(getApplication(), duplicate.copy(id = newId))
        }
    }

    fun deleteSchedule(schedule: ScheduleEntity) {
        viewModelScope.launch {
            AlarmScheduler.cancelAlarm(getApplication(), schedule.id)
            scheduleRepo.deleteSchedule(schedule)
        }
    }
}
