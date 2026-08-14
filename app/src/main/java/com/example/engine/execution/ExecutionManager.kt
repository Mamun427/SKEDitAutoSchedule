package com.example.engine.execution

import android.content.Context
import android.util.Log
import com.example.data.database.AppDatabase
import com.example.data.model.ExecutionLogEntity
import com.example.data.model.ScheduleEntity
import com.example.data.model.ScheduleStatus
import com.example.data.model.ScheduleType
import com.example.engine.channels.ChannelRegistry
import com.example.engine.notifications.NotificationHelper
import com.example.engine.placeholder.PlaceholderEngine
import com.example.engine.recurrence.RecurrenceEngine
import com.example.engine.scheduler.AlarmScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object ExecutionManager {

    private const val TAG = "ExecutionManager"

    fun executeScheduleById(context: Context, scheduleId: Long, isConfirmedByUser: Boolean = false) {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getInstance(context)
            val schedule = db.scheduleDao().getScheduleById(scheduleId)
            if (schedule == null) {
                Log.e(TAG, "Schedule #$scheduleId not found for execution")
                return@launch
            }

            executeSchedule(context, schedule, db, isConfirmedByUser)
        }
    }

    suspend fun executeSchedule(
        context: Context,
        schedule: ScheduleEntity,
        db: AppDatabase,
        isConfirmedByUser: Boolean = false
    ) = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()

        // If paused or cancelled, skip
        if (schedule.status == ScheduleStatus.PAUSED || schedule.status == ScheduleStatus.CANCELLED) {
            Log.w(TAG, "Schedule #${schedule.id} is in status ${schedule.status}, skipping")
            return@withContext
        }

        // Resolve placeholders
        val resolvedMessage = PlaceholderEngine.resolve(
            template = schedule.message,
            recipientName = schedule.recipientsDisplay,
            context = context
        )

        // Check if user confirmation is required
        if (schedule.askBeforeSending && !isConfirmedByUser) {
            db.scheduleDao().updateStatus(schedule.id, ScheduleStatus.WAITING)
            NotificationHelper.showConfirmationNotification(context, schedule, resolvedMessage)
            Log.i(TAG, "Schedule #${schedule.id} waiting for user confirmation in notification")
            return@withContext
        }

        // Set status to RUNNING
        db.scheduleDao().updateStatus(schedule.id, ScheduleStatus.RUNNING)

        // Get Channel Adapter
        val adapter = ChannelRegistry.getAdapter(schedule.channel)
        val result = try {
            adapter.execute(schedule, resolvedMessage, context)
        } catch (e: Exception) {
            com.example.engine.channels.ExecutionResult(
                isSuccess = false,
                errorMessage = "Execution crashed: ${e.localizedMessage}"
            )
        }

        val duration = System.currentTimeMillis() - startTime

        // Log execution
        val log = ExecutionLogEntity(
            scheduleId = schedule.id,
            scheduleTitle = schedule.title,
            channel = schedule.channel,
            recipientSummary = schedule.recipientsDisplay,
            status = if (result.isSuccess) ScheduleStatus.SUCCESS else ScheduleStatus.FAILED,
            errorMessage = result.errorMessage,
            durationMs = duration,
            details = result.details
        )
        db.executionLogDao().insertLog(log)

        if (result.isSuccess) {
            val nextTrigger = RecurrenceEngine.calculateNextTriggerTime(schedule)
            if (nextTrigger != null && schedule.scheduleType != ScheduleType.ONE_TIME) {
                // Update for next recurrence
                val updatedSchedule = schedule.copy(
                    triggerTimeMillis = nextTrigger,
                    repetitionExecutedCount = schedule.repetitionExecutedCount + 1,
                    status = ScheduleStatus.SCHEDULED,
                    failureReason = null
                )
                db.scheduleDao().updateSchedule(updatedSchedule)
                AlarmScheduler.scheduleAlarm(context, updatedSchedule)
            } else {
                db.scheduleDao().updateStatus(schedule.id, ScheduleStatus.SUCCESS)
            }

            if (schedule.notifyBeforeExecution) {
                NotificationHelper.showExecutionResultNotification(
                    context,
                    schedule.title,
                    true,
                    "Dispatched successfully to ${schedule.recipientsDisplay}",
                    schedule.id.toInt()
                )
            }
        } else {
            db.scheduleDao().updateStatus(
                schedule.id,
                ScheduleStatus.FAILED,
                result.errorMessage ?: "Unknown error"
            )
            NotificationHelper.showExecutionResultNotification(
                context,
                schedule.title,
                false,
                result.errorMessage ?: "Failed to execute schedule",
                schedule.id.toInt()
            )
        }
    }
}
