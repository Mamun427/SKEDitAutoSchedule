package com.example.data.model

enum class ChannelType(val displayName: String, val packageName: String?) {
    WHATSAPP("WhatsApp", "com.whatsapp"),
    WHATSAPP_BUSINESS("WhatsApp Business", "com.whatsapp.w4b"),
    TELEGRAM("Telegram", "org.telegram.messenger"),
    INSTAGRAM("Instagram", "com.instagram.android"),
    MESSENGER("Messenger", "com.facebook.orca"),
    EMAIL("Email", "com.google.android.gm"),
    CALL("Phone Call", null),
    REMINDER("Internal Reminder", null),
    LOCATION("Location Trigger", null)
}

enum class ScheduleType(val displayName: String) {
    ONE_TIME("One-Time"),
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    YEARLY("Yearly"),
    CUSTOM_DAYS("Specific Days")
}

enum class ScheduleStatus(val displayName: String) {
    DRAFT("Draft"),
    SCHEDULED("Scheduled"),
    WAITING("Waiting Confirmation"),
    RUNNING("Running"),
    SUCCESS("Completed"),
    FAILED("Failed"),
    CANCELLED("Cancelled"),
    PAUSED("Paused")
}

enum class AttachmentType {
    NONE,
    IMAGE,
    VIDEO,
    AUDIO,
    DOCUMENT,
    POLL
}

enum class TargetMode(val displayName: String) {
    DIRECT_CONTACT("Direct Contact"),
    GROUP("Group"),
    STATUS("Status / Story"),
    BROADCAST("Broadcast List"),
    COMMUNITY("Community"),
    POLL("Poll")
}
