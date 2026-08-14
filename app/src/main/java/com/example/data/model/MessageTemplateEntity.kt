package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "message_templates")
data class MessageTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val channel: ChannelType = ChannelType.WHATSAPP,
    val category: String = "General", // Marketing, Greeting, Follow-up, Meeting, Billing, Support
    val emailSubject: String = "",
    val messageContent: String,
    val attachmentUri: String? = null,
    val attachmentType: AttachmentType = AttachmentType.NONE,
    val usageCount: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis()
)
