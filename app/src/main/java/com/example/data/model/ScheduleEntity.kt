package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "schedules")
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val channel: ChannelType,
    val targetMode: TargetMode = TargetMode.DIRECT_CONTACT,
    val recipientsJson: String, // JSON array of contact phone numbers / IDs / Names
    val recipientsDisplay: String = "", // comma-separated names for quick display
    val message: String,
    val emailSubject: String = "",
    val emailCc: String = "",
    val emailBcc: String = "",
    val pollQuestion: String = "",
    val pollOptionsJson: String = "", // JSON list of poll option strings
    val pollAllowMultipleAnswers: Boolean = false,
    val attachmentUri: String? = null,
    val attachmentType: AttachmentType = AttachmentType.NONE,
    val scheduleType: ScheduleType = ScheduleType.ONE_TIME,
    val triggerTimeMillis: Long, // timestamp in ms for next trigger
    val originalTimeMillis: Long = triggerTimeMillis,
    val selectedDaysOfWeek: String = "", // e.g. "1,2,3,4,5" (Monday=1, Sunday=7)
    val repeatInterval: Int = 1, // repeat every N days/weeks/months
    val repetitionCountLimit: Int = 0, // 0 = unlimited
    val repetitionExecutedCount: Int = 0,
    val endDateMillis: Long? = null,
    val timeZoneId: String = "UTC",
    val askBeforeSending: Boolean = false,
    val notifyBeforeExecution: Boolean = true,
    val labelColorHex: String = "#3F51B5",
    val labelName: String = "General",
    val status: ScheduleStatus = ScheduleStatus.SCHEDULED,
    val failureReason: String? = null,
    val retryCount: Int = 0,
    val maxRetries: Int = 3,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)
