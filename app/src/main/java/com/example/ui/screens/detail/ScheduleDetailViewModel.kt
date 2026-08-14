package com.example.ui.screens.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AutoScheduleApp
import com.example.data.model.ExecutionLogEntity
import com.example.data.model.ScheduleEntity
import com.example.data.model.ScheduleStatus
import com.example.data.repository.ExecutionLogRepository
import com.example.data.repository.ScheduleRepository
import com.example.engine.execution.ExecutionManager
import com.example.engine.placeholder.PlaceholderEngine
import com.example.engine.scheduler.AlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ScheduleDetailUiState(
    val schedule: ScheduleEntity? = null,
    val logs: List<ExecutionLogEntity> = emptyList(),
    val resolvedMessagePreview: String = "",
    val isLoading: Boolean = true
)

class ScheduleDetailViewModel(application: Application) : AndroidViewModel(application) {
    private val db = (application as AutoScheduleApp).database
    private val scheduleRepo = ScheduleRepository(db.scheduleDao())
    private val logRepo = ExecutionLogRepository(db.executionLogDao())

    private val _uiState = MutableStateFlow(ScheduleDetailUiState())
    val uiState: StateFlow<ScheduleDetailUiState> = _uiState.asStateFlow()

    fun loadSchedule(scheduleId: Long) {
        viewModelScope.launch {
            val schedule = scheduleRepo.getScheduleById(scheduleId)
            if (schedule != null) {
                val resolved = PlaceholderEngine.resolve(
                    template = schedule.message,
                    recipientName = schedule.recipientsDisplay,
                    context = getApplication()
                )

                logRepo.getLogsForSchedule(scheduleId).collect { logs ->
                    _uiState.value = ScheduleDetailUiState(
                        schedule = schedule,
                        logs = logs,
                        resolvedMessagePreview = resolved,
                        isLoading = false
                    )
                }
            } else {
                _uiState.value = ScheduleDetailUiState(isLoading = false)
            }
        }
    }

    fun runNow() {
        val schedule = _uiState.value.schedule ?: return
        viewModelScope.launch {
            ExecutionManager.executeScheduleById(getApplication(), schedule.id, isConfirmedByUser = true)
        }
    }

    fun togglePause() {
        val schedule = _uiState.value.schedule ?: return
        viewModelScope.launch {
            val newStatus = if (schedule.status == ScheduleStatus.PAUSED) ScheduleStatus.SCHEDULED else ScheduleStatus.PAUSED
            val updated = schedule.copy(status = newStatus)
            scheduleRepo.updateSchedule(updated)
            if (newStatus == ScheduleStatus.SCHEDULED) {
                AlarmScheduler.scheduleAlarm(getApplication(), updated)
            } else {
                AlarmScheduler.cancelAlarm(getApplication(), schedule.id)
            }
            _uiState.value = _uiState.value.copy(schedule = updated)
        }
    }

    fun duplicateSchedule(onSuccess: (Long) -> Unit) {
        val schedule = _uiState.value.schedule ?: return
        viewModelScope.launch {
            val duplicate = schedule.copy(
                id = 0,
                title = "${schedule.title} (Copy)",
                status = ScheduleStatus.SCHEDULED,
                triggerTimeMillis = System.currentTimeMillis() + (60 * 60 * 1000)
            )
            val newId = scheduleRepo.insertSchedule(duplicate)
            AlarmScheduler.scheduleAlarm(getApplication(), duplicate.copy(id = newId))
            onSuccess(newId)
        }
    }

    fun deleteSchedule(onDeleted: () -> Unit) {
        val schedule = _uiState.value.schedule ?: return
        viewModelScope.launch {
            AlarmScheduler.cancelAlarm(getApplication(), schedule.id)
            scheduleRepo.deleteSchedule(schedule)
            onDeleted()
        }
    }
}
