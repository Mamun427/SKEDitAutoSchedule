package com.example.engine.scheduler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.data.database.AppDatabase
import com.example.data.model.ScheduleStatus
import com.example.engine.execution.ExecutionManager
import com.example.engine.notifications.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    companion object {
        private const val TAG = "AlarmReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val scheduleId = intent.getLongExtra(AlarmScheduler.EXTRA_SCHEDULE_ID, -1L)
        Log.i(TAG, "Alarm fired for schedule ID: $scheduleId")
        if (scheduleId > 0) {
            ExecutionManager.executeScheduleById(context, scheduleId, isConfirmedByUser = false)
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    companion object {
        private const val TAG = "BootReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.i(TAG, "Boot or package update event received: ${intent.action}")
        // Reschedule all active future alarms
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getInstance(context)
            val now = System.currentTimeMillis()
            val pending = db.scheduleDao().getPendingActiveSchedules(now)
            Log.i(TAG, "Rescheduling ${pending.size} active schedules after boot")
            for (schedule in pending) {
                AlarmScheduler.scheduleAlarm(context, schedule)
            }
        }
    }
}

class ActionConfirmationReceiver : BroadcastReceiver() {
    companion object {
        private const val TAG = "ActionConfirmation"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val scheduleId = intent.getLongExtra(NotificationHelper.EXTRA_SCHEDULE_ID, -1L)
        if (scheduleId <= 0) return

        when (intent.action) {
            NotificationHelper.ACTION_CONFIRM_SEND -> {
                Log.i(TAG, "User clicked Send Now for schedule #$scheduleId")
                ExecutionManager.executeScheduleById(context, scheduleId, isConfirmedByUser = true)
            }
            NotificationHelper.ACTION_CANCEL_SEND -> {
                Log.i(TAG, "User clicked Cancel for schedule #$scheduleId")
                CoroutineScope(Dispatchers.IO).launch {
                    val db = AppDatabase.getInstance(context)
                    db.scheduleDao().updateStatus(scheduleId, ScheduleStatus.CANCELLED, "Cancelled by user via notification")
                }
            }
            NotificationHelper.ACTION_SNOOZE -> {
                Log.i(TAG, "User clicked Snooze 10m for schedule #$scheduleId")
                CoroutineScope(Dispatchers.IO).launch {
                    val db = AppDatabase.getInstance(context)
                    val schedule = db.scheduleDao().getScheduleById(scheduleId)
                    if (schedule != null) {
                        val snoozedTime = System.currentTimeMillis() + (10 * 60 * 1000)
                        val updated = schedule.copy(
                            triggerTimeMillis = snoozedTime,
                            status = ScheduleStatus.SCHEDULED
                        )
                        db.scheduleDao().updateSchedule(updated)
                        AlarmScheduler.scheduleAlarm(context, updated)
                    }
                }
            }
        }
    }
}
