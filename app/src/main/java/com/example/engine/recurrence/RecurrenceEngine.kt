package com.example.engine.recurrence

import com.example.data.model.ScheduleEntity
import com.example.data.model.ScheduleType
import java.util.Calendar

object RecurrenceEngine {

    /**
     * Calculates the next execution timestamp in milliseconds.
     * Returns null if schedule is one-time or if repetition limit / end date has been reached.
     */
    fun calculateNextTriggerTime(schedule: ScheduleEntity, fromTimeMillis: Long = System.currentTimeMillis()): Long? {
        // Check repetition count limit
        if (schedule.repetitionCountLimit > 0 && (schedule.repetitionExecutedCount + 1) >= schedule.repetitionCountLimit) {
            return null
        }

        val baseTime = if (schedule.triggerTimeMillis > fromTimeMillis) {
            schedule.triggerTimeMillis
        } else {
            fromTimeMillis
        }

        val cal = Calendar.getInstance().apply {
            timeInMillis = baseTime
        }

        val interval = if (schedule.repeatInterval > 0) schedule.repeatInterval else 1

        val nextTime: Long = when (schedule.scheduleType) {
            ScheduleType.ONE_TIME -> return null

            ScheduleType.DAILY -> {
                cal.add(Calendar.DAY_OF_YEAR, interval)
                cal.timeInMillis
            }

            ScheduleType.WEEKLY -> {
                cal.add(Calendar.WEEK_OF_YEAR, interval)
                cal.timeInMillis
            }

            ScheduleType.MONTHLY -> {
                cal.add(Calendar.MONTH, interval)
                cal.timeInMillis
            }

            ScheduleType.YEARLY -> {
                cal.add(Calendar.YEAR, interval)
                cal.timeInMillis
            }

            ScheduleType.CUSTOM_DAYS -> {
                findNextCustomDay(cal, schedule.selectedDaysOfWeek)
            }
        }

        // Check end date condition
        if (schedule.endDateMillis != null && nextTime > schedule.endDateMillis) {
            return null
        }

        return nextTime
    }

    private fun findNextCustomDay(cal: Calendar, selectedDaysStr: String): Long {
        if (selectedDaysStr.isBlank()) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
            return cal.timeInMillis
        }

        // Parse target days (1 = Monday ... 7 = Sunday)
        val targetDays = selectedDaysStr.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .toSet()

        if (targetDays.isEmpty()) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
            return cal.timeInMillis
        }

        // Search up to 14 days ahead
        for (i in 1..14) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
            val currentDay = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 1
                Calendar.TUESDAY -> 2
                Calendar.WEDNESDAY -> 3
                Calendar.THURSDAY -> 4
                Calendar.FRIDAY -> 5
                Calendar.SATURDAY -> 6
                Calendar.SUNDAY -> 7
                else -> 1
            }
            if (targetDays.contains(currentDay)) {
                return cal.timeInMillis
            }
        }

        return cal.timeInMillis
    }
}
