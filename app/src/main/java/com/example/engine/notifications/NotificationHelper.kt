package com.example.engine.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.ScheduleEntity
import com.example.engine.scheduler.ActionConfirmationReceiver

object NotificationHelper {

    const val CHANNEL_SCHEDULER = "channel_scheduler_actions"
    const val CHANNEL_ALERTS = "channel_scheduler_alerts"

    const val ACTION_CONFIRM_SEND = "com.example.autoschedule.ACTION_CONFIRM_SEND"
    const val ACTION_CANCEL_SEND = "com.example.autoschedule.ACTION_CANCEL_SEND"
    const val ACTION_SNOOZE = "com.example.autoschedule.ACTION_SNOOZE"
    const val EXTRA_SCHEDULE_ID = "extra_schedule_id"

    fun initChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val schedulerChannel = NotificationChannel(
                CHANNEL_SCHEDULER,
                context.getString(R.string.notification_channel_scheduler_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_scheduler_desc)
            }

            val alertsChannel = NotificationChannel(
                CHANNEL_ALERTS,
                context.getString(R.string.notification_channel_alerts_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_alerts_desc)
                enableVibration(true)
            }

            notificationManager.createNotificationChannel(schedulerChannel)
            notificationManager.createNotificationChannel(alertsChannel)
        }
    }

    fun showConfirmationNotification(context: Context, schedule: ScheduleEntity, resolvedMessage: String) {
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            schedule.id.toInt(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // "Send Now" Action
        val sendIntent = Intent(context, ActionConfirmationReceiver::class.java).apply {
            action = ACTION_CONFIRM_SEND
            putExtra(EXTRA_SCHEDULE_ID, schedule.id)
        }
        val sendPendingIntent = PendingIntent.getBroadcast(
            context,
            (schedule.id * 10 + 1).toInt(),
            sendIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // "Cancel" Action
        val cancelIntent = Intent(context, ActionConfirmationReceiver::class.java).apply {
            action = ACTION_CANCEL_SEND
            putExtra(EXTRA_SCHEDULE_ID, schedule.id)
        }
        val cancelPendingIntent = PendingIntent.getBroadcast(
            context,
            (schedule.id * 10 + 2).toInt(),
            cancelIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // "Snooze 10m" Action
        val snoozeIntent = Intent(context, ActionConfirmationReceiver::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(EXTRA_SCHEDULE_ID, schedule.id)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            (schedule.id * 10 + 3).toInt(),
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Ask Before Sending: ${schedule.title}")
            .setContentText("Send to ${schedule.recipientsDisplay} via ${schedule.channel.displayName}?")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Schedule: ${schedule.title}\nChannel: ${schedule.channel.displayName}\nTo: ${schedule.recipientsDisplay}\n\n\"$resolvedMessage\"")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openPendingIntent)
            .addAction(android.R.drawable.ic_media_play, "Send Now", sendPendingIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Cancel", cancelPendingIntent)
            .addAction(android.R.drawable.ic_lock_idle_alarm, "Snooze 10m", snoozePendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(schedule.id.toInt(), notification)
        } catch (e: SecurityException) {
            // Notification permission might not be granted yet
        }
    }

    fun showExecutionResultNotification(
        context: Context,
        scheduleTitle: String,
        isSuccess: Boolean,
        message: String,
        notificationId: Int
    ) {
        val title = if (isSuccess) "✅ Action Sent: $scheduleTitle" else "⚠️ Execution Failed: $scheduleTitle"
        val notification = NotificationCompat.Builder(context, CHANNEL_SCHEDULER)
            .setSmallIcon(if (isSuccess) android.R.drawable.ic_dialog_info else android.R.drawable.stat_notify_error)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (e: SecurityException) {
            // ignore
        }
    }
}
