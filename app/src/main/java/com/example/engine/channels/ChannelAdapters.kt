package com.example.engine.channels

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import com.example.data.model.ChannelType
import com.example.data.model.ScheduleEntity
import com.example.data.model.TargetMode

data class ExecutionResult(
    val isSuccess: Boolean,
    val errorMessage: String? = null,
    val details: String = ""
)

data class ChannelCapabilities(
    val supportsMultipleRecipients: Boolean = true,
    val supportsGroups: Boolean = true,
    val supportsMedia: Boolean = true,
    val supportsPolls: Boolean = false,
    val supportsStatus: Boolean = false,
    val supportsBroadcast: Boolean = false,
    val requiresAccessibilityForAutomation: Boolean = true
)

interface ChannelAdapter {
    val channelType: ChannelType
    fun getCapabilities(): ChannelCapabilities

    fun isInstalled(context: Context): Boolean {
        val pkg = channelType.packageName ?: return true
        return try {
            context.packageManager.getPackageInfo(pkg, PackageManager.GET_ACTIVITIES)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    suspend fun execute(
        schedule: ScheduleEntity,
        resolvedMessage: String,
        context: Context
    ): ExecutionResult
}

class WhatsAppAdapter : ChannelAdapter {
    override val channelType: ChannelType = ChannelType.WHATSAPP

    override fun getCapabilities(): ChannelCapabilities = ChannelCapabilities(
        supportsMultipleRecipients = true,
        supportsGroups = true,
        supportsMedia = true,
        supportsPolls = true,
        supportsStatus = true,
        supportsBroadcast = true,
        requiresAccessibilityForAutomation = true
    )

    override suspend fun execute(
        schedule: ScheduleEntity,
        resolvedMessage: String,
        context: Context
    ): ExecutionResult {
        if (!isInstalled(context)) {
            return ExecutionResult(false, "WhatsApp is not installed on this device.")
        }

        // WhatsApp direct intent dispatch fallback or automation trigger
        try {
            val phone = schedule.recipientsDisplay.replace("[^0-9+]".toRegex(), "")
            val encodedMsg = Uri.encode(resolvedMessage)
            val intent = if (phone.isNotBlank() && schedule.targetMode == TargetMode.DIRECT_CONTACT) {
                Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse("https://api.whatsapp.com/send?phone=$phone&text=$encodedMsg")
                    setPackage("com.whatsapp")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            } else {
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, resolvedMessage)
                    setPackage("com.whatsapp")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(intent)
            return ExecutionResult(true, null, "WhatsApp dispatch initiated successfully for ${schedule.recipientsDisplay}")
        } catch (e: Exception) {
            return ExecutionResult(false, "WhatsApp launch failed: ${e.localizedMessage}")
        }
    }
}

class WhatsAppBusinessAdapter : ChannelAdapter {
    override val channelType: ChannelType = ChannelType.WHATSAPP_BUSINESS

    override fun getCapabilities(): ChannelCapabilities = ChannelCapabilities(
        supportsMultipleRecipients = true,
        supportsGroups = true,
        supportsMedia = true,
        supportsPolls = true,
        supportsStatus = true,
        supportsBroadcast = true,
        requiresAccessibilityForAutomation = true
    )

    override suspend fun execute(
        schedule: ScheduleEntity,
        resolvedMessage: String,
        context: Context
    ): ExecutionResult {
        if (!isInstalled(context)) {
            return ExecutionResult(false, "WhatsApp Business is not installed on this device.")
        }
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, resolvedMessage)
                setPackage("com.whatsapp.w4b")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            return ExecutionResult(true, null, "WhatsApp Business action prepared for ${schedule.recipientsDisplay}")
        } catch (e: Exception) {
            return ExecutionResult(false, "WhatsApp Business launch failed: ${e.localizedMessage}")
        }
    }
}

class TelegramAdapter : ChannelAdapter {
    override val channelType: ChannelType = ChannelType.TELEGRAM

    override fun getCapabilities(): ChannelCapabilities = ChannelCapabilities(
        supportsMultipleRecipients = true,
        supportsGroups = true,
        supportsMedia = true,
        supportsPolls = false,
        supportsStatus = false,
        requiresAccessibilityForAutomation = true
    )

    override suspend fun execute(
        schedule: ScheduleEntity,
        resolvedMessage: String,
        context: Context
    ): ExecutionResult {
        if (!isInstalled(context)) {
            return ExecutionResult(false, "Telegram is not installed on this device.")
        }
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, resolvedMessage)
                setPackage("org.telegram.messenger")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            return ExecutionResult(true, null, "Telegram dispatch initiated for ${schedule.recipientsDisplay}")
        } catch (e: Exception) {
            return ExecutionResult(false, "Telegram action failed: ${e.localizedMessage}")
        }
    }
}

class InstagramAdapter : ChannelAdapter {
    override val channelType: ChannelType = ChannelType.INSTAGRAM

    override fun getCapabilities(): ChannelCapabilities = ChannelCapabilities(
        supportsMultipleRecipients = false,
        supportsGroups = false,
        supportsMedia = true,
        requiresAccessibilityForAutomation = true
    )

    override suspend fun execute(
        schedule: ScheduleEntity,
        resolvedMessage: String,
        context: Context
    ): ExecutionResult {
        if (!isInstalled(context)) {
            return ExecutionResult(false, "Instagram is not installed.")
        }
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, resolvedMessage)
                setPackage("com.instagram.android")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            return ExecutionResult(true, null, "Instagram direct message intent launched.")
        } catch (e: Exception) {
            return ExecutionResult(false, "Instagram dispatch failed: ${e.localizedMessage}")
        }
    }
}

class MessengerAdapter : ChannelAdapter {
    override val channelType: ChannelType = ChannelType.MESSENGER

    override fun getCapabilities(): ChannelCapabilities = ChannelCapabilities(
        supportsMultipleRecipients = true,
        supportsGroups = true,
        supportsMedia = true,
        requiresAccessibilityForAutomation = true
    )

    override suspend fun execute(
        schedule: ScheduleEntity,
        resolvedMessage: String,
        context: Context
    ): ExecutionResult {
        if (!isInstalled(context)) {
            return ExecutionResult(false, "Messenger is not installed.")
        }
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, resolvedMessage)
                setPackage("com.facebook.orca")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            return ExecutionResult(true, null, "Messenger dispatch initiated.")
        } catch (e: Exception) {
            return ExecutionResult(false, "Messenger launch failed: ${e.localizedMessage}")
        }
    }
}

class EmailAdapter : ChannelAdapter {
    override val channelType: ChannelType = ChannelType.EMAIL

    override fun getCapabilities(): ChannelCapabilities = ChannelCapabilities(
        supportsMultipleRecipients = true,
        supportsGroups = false,
        supportsMedia = true,
        requiresAccessibilityForAutomation = false
    )

    override suspend fun execute(
        schedule: ScheduleEntity,
        resolvedMessage: String,
        context: Context
    ): ExecutionResult {
        try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                val recipients = schedule.recipientsDisplay.split(",").map { it.trim() }.toTypedArray()
                putExtra(Intent.EXTRA_EMAIL, recipients)
                if (schedule.emailSubject.isNotBlank()) {
                    putExtra(Intent.EXTRA_SUBJECT, schedule.emailSubject)
                }
                putExtra(Intent.EXTRA_TEXT, resolvedMessage)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            return ExecutionResult(true, null, "Email intent created for ${schedule.recipientsDisplay}")
        } catch (e: Exception) {
            return ExecutionResult(false, "Email client could not be launched: ${e.localizedMessage}")
        }
    }
}

class CallAdapter : ChannelAdapter {
    override val channelType: ChannelType = ChannelType.CALL

    override fun getCapabilities(): ChannelCapabilities = ChannelCapabilities(
        supportsMultipleRecipients = false,
        supportsGroups = false,
        supportsMedia = false,
        requiresAccessibilityForAutomation = false
    )

    override suspend fun execute(
        schedule: ScheduleEntity,
        resolvedMessage: String,
        context: Context
    ): ExecutionResult {
        val phone = schedule.recipientsDisplay.replace("[^0-9+]".toRegex(), "")
        if (phone.isBlank()) {
            return ExecutionResult(false, "No valid phone number found for call.")
        }
        try {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$phone")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            return ExecutionResult(true, null, "Call dialer initiated for $phone")
        } catch (e: Exception) {
            return ExecutionResult(false, "Dialer action failed: ${e.localizedMessage}")
        }
    }
}

class ReminderAdapter : ChannelAdapter {
    override val channelType: ChannelType = ChannelType.REMINDER

    override fun getCapabilities(): ChannelCapabilities = ChannelCapabilities(
        supportsMultipleRecipients = false,
        supportsGroups = false,
        supportsMedia = false,
        requiresAccessibilityForAutomation = false
    )

    override suspend fun execute(
        schedule: ScheduleEntity,
        resolvedMessage: String,
        context: Context
    ): ExecutionResult {
        // Handled natively by NotificationHelper reminder
        return ExecutionResult(true, null, "Internal reminder triggered: ${schedule.title}")
    }
}

class LocationAdapter : ChannelAdapter {
    override val channelType: ChannelType = ChannelType.LOCATION

    override fun getCapabilities(): ChannelCapabilities = ChannelCapabilities(
        supportsMultipleRecipients = false,
        supportsGroups = false,
        supportsMedia = false,
        requiresAccessibilityForAutomation = false
    )

    override suspend fun execute(
        schedule: ScheduleEntity,
        resolvedMessage: String,
        context: Context
    ): ExecutionResult {
        return ExecutionResult(true, null, "Location trigger action activated: ${schedule.title}")
    }
}

class MockChannelAdapter(override val channelType: ChannelType = ChannelType.WHATSAPP) : ChannelAdapter {
    override fun getCapabilities(): ChannelCapabilities = ChannelCapabilities()

    override suspend fun execute(
        schedule: ScheduleEntity,
        resolvedMessage: String,
        context: Context
    ): ExecutionResult {
        return ExecutionResult(true, null, "Mock execution succeeded for ${schedule.title}")
    }
}

object ChannelRegistry {
    private val adapters: Map<ChannelType, ChannelAdapter> = mapOf(
        ChannelType.WHATSAPP to WhatsAppAdapter(),
        ChannelType.WHATSAPP_BUSINESS to WhatsAppBusinessAdapter(),
        ChannelType.TELEGRAM to TelegramAdapter(),
        ChannelType.INSTAGRAM to InstagramAdapter(),
        ChannelType.MESSENGER to MessengerAdapter(),
        ChannelType.EMAIL to EmailAdapter(),
        ChannelType.CALL to CallAdapter(),
        ChannelType.REMINDER to ReminderAdapter(),
        ChannelType.LOCATION to LocationAdapter()
    )

    fun getAdapter(channelType: ChannelType): ChannelAdapter {
        return adapters[channelType] ?: WhatsAppAdapter()
    }

    fun getAllAdapters(): Collection<ChannelAdapter> = adapters.values
}
