package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "campaigns")
data class CampaignEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val channel: ChannelType = ChannelType.WHATSAPP,
    val targetRecipientGroup: String = "All",
    val isActive: Boolean = true,
    val totalSteps: Int = 4,
    val currentStepIndex: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "campaign_steps")
data class CampaignStepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val campaignId: Long,
    val stepOrder: Int, // 1, 2, 3...
    val delayDaysFromPrevious: Int, // 0 = immediately, 1 = +1 day, 3 = +3 days
    val title: String,
    val messageContent: String,
    val channel: ChannelType = ChannelType.WHATSAPP,
    val isEnabled: Boolean = true
)

@Entity(tableName = "execution_logs")
data class ExecutionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scheduleId: Long,
    val scheduleTitle: String,
    val channel: ChannelType,
    val recipientSummary: String,
    val status: ScheduleStatus, // SUCCESS or FAILED
    val executionTimeMillis: Long = System.currentTimeMillis(),
    val errorMessage: String? = null,
    val durationMs: Long = 0,
    val details: String = ""
)

@Entity(tableName = "auto_reply_rules")
data class AutoReplyRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ruleName: String,
    val isEnabled: Boolean = true,
    val channel: ChannelType = ChannelType.WHATSAPP,
    val matchKeywords: String, // comma-separated keywords e.g. "price,cost,quote"
    val replyMessage: String,
    val activeStartTimeMinutes: Int = 0, // e.g. 0 = 00:00
    val activeEndTimeMinutes: Int = 1439, // e.g. 1439 = 23:59
    val activeDaysOfWeek: String = "1,2,3,4,5,6,7",
    val priority: Int = 1,
    val matchCount: Int = 0,
    val lastMatchedMillis: Long? = null
)

@Entity(tableName = "labels")
data class LabelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorHex: String,
    val isDefault: Boolean = false
)
