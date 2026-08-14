package com.example.ui.screens.home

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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class HomeUiState(
    val todaySchedules: List<ScheduleEntity> = emptyList(),
    val upcomingSchedules: List<ScheduleEntity> = emptyList(),
    val recentLogs: List<ExecutionLogEntity> = emptyList(),
    val totalCount: Int = 0,
    val scheduledCount: Int = 0,
    val successCount: Int = 0,
    val failedCount: Int = 0,
    val waitingCount: Int = 0
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val db = (application as AutoScheduleApp).database
    private val scheduleRepo = ScheduleRepository(db.scheduleDao())
    private val logRepo = ExecutionLogRepository(db.executionLogDao())

    val uiState: StateFlow<HomeUiState> = combine(
        scheduleRepo.allSchedules,
        logRepo.recentLogs
    ) { schedules, logs ->
        val now = System.currentTimeMillis()
        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val endOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis

        val today = schedules.filter { it.triggerTimeMillis in startOfDay..endOfDay }
        val upcoming = schedules.filter { it.triggerTimeMillis > endOfDay && it.status == ScheduleStatus.SCHEDULED }

        HomeUiState(
            todaySchedules = today,
            upcomingSchedules = upcoming,
            recentLogs = logs.take(5),
            totalCount = schedules.size,
            scheduledCount = schedules.count { it.status == ScheduleStatus.SCHEDULED },
            successCount = schedules.count { it.status == ScheduleStatus.SUCCESS },
            failedCount = schedules.count { it.status == ScheduleStatus.FAILED },
            waitingCount = schedules.count { it.status == ScheduleStatus.WAITING }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun runScheduleNow(scheduleId: Long) {
        viewModelScope.launch {
            ExecutionManager.executeScheduleById(getApplication(), scheduleId, isConfirmedByUser = true)
        }
    }

    fun pauseSchedule(scheduleId: Long) {
        viewModelScope.launch {
            scheduleRepo.updateStatus(scheduleId, ScheduleStatus.PAUSED)
        }
    }

    fun resumeSchedule(scheduleId: Long) {
        viewModelScope.launch {
            scheduleRepo.updateStatus(scheduleId, ScheduleStatus.SCHEDULED)
        }
    }
}
