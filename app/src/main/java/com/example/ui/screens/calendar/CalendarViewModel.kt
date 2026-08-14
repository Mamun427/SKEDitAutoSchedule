package com.example.ui.screens.calendar

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AutoScheduleApp
import com.example.data.model.ScheduleEntity
import com.example.data.repository.ScheduleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class CalendarUiState(
    val selectedYear: Int = 2026,
    val selectedMonth: Int = 7, // 0-indexed
    val selectedDay: Int = 14,
    val allSchedules: List<ScheduleEntity> = emptyList(),
    val daySchedules: List<ScheduleEntity> = emptyList(),
    val scheduledDatesInMonth: Set<Int> = emptySet()
)

class CalendarViewModel(application: Application) : AndroidViewModel(application) {
    private val db = (application as AutoScheduleApp).database
    private val scheduleRepo = ScheduleRepository(db.scheduleDao())

    private val cal = Calendar.getInstance()
    private val _selectedYear = MutableStateFlow(cal.get(Calendar.YEAR))
    private val _selectedMonth = MutableStateFlow(cal.get(Calendar.MONTH))
    private val _selectedDay = MutableStateFlow(cal.get(Calendar.DAY_OF_MONTH))

    val uiState: StateFlow<CalendarUiState> = combine(
        scheduleRepo.allSchedules,
        _selectedYear,
        _selectedMonth,
        _selectedDay
    ) { schedules, year, month, day ->
        val startOfSelectedDay = Calendar.getInstance().apply {
            set(year, month, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val endOfSelectedDay = Calendar.getInstance().apply {
            set(year, month, day, 23, 59, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis

        val dayItems = schedules.filter {
            it.triggerTimeMillis in startOfSelectedDay..endOfSelectedDay
        }

        // Find which days in this month have schedules
        val datesWithSchedules = mutableSetOf<Int>()
        val monthCal = Calendar.getInstance()
        for (s in schedules) {
            monthCal.timeInMillis = s.triggerTimeMillis
            if (monthCal.get(Calendar.YEAR) == year && monthCal.get(Calendar.MONTH) == month) {
                datesWithSchedules.add(monthCal.get(Calendar.DAY_OF_MONTH))
            }
        }

        CalendarUiState(
            selectedYear = year,
            selectedMonth = month,
            selectedDay = day,
            allSchedules = schedules,
            daySchedules = dayItems,
            scheduledDatesInMonth = datesWithSchedules
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalendarUiState()
    )

    fun selectDate(year: Int, month: Int, day: Int) {
        _selectedYear.value = year
        _selectedMonth.value = month
        _selectedDay.value = day
    }

    fun nextMonth() {
        val c = Calendar.getInstance().apply {
            set(Calendar.YEAR, _selectedYear.value)
            set(Calendar.MONTH, _selectedMonth.value)
            add(Calendar.MONTH, 1)
        }
        _selectedYear.value = c.get(Calendar.YEAR)
        _selectedMonth.value = c.get(Calendar.MONTH)
    }

    fun prevMonth() {
        val c = Calendar.getInstance().apply {
            set(Calendar.YEAR, _selectedYear.value)
            set(Calendar.MONTH, _selectedMonth.value)
            add(Calendar.MONTH, -1)
        }
        _selectedYear.value = c.get(Calendar.YEAR)
        _selectedMonth.value = c.get(Calendar.MONTH)
    }
}
