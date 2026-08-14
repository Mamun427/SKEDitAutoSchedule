package com.example.engine.ai

import com.example.data.model.ChannelType

enum class AiTone {
    PROFESSIONAL,
    FRIENDLY,
    URGENT,
    PERSUASIVE,
    CONCISE
}

data class CampaignSequenceItem(
    val stepOrder: Int,
    val delayDays: Int,
    val title: String,
    val message: String
)

object AiMessageAssistant {

    fun generateMessage(
        prompt: String,
        channel: ChannelType = ChannelType.WHATSAPP,
        tone: AiTone = AiTone.FRIENDLY
    ): String {
        val clean = prompt.trim()
        val greeting = when (tone) {
            AiTone.PROFESSIONAL -> "Dear @recipient_name,"
            AiTone.FRIENDLY -> "Hi @recipient_firstname! 👋"
            AiTone.URGENT -> "Important Notice for @recipient_name:"
            AiTone.PERSUASIVE -> "Special update for you, @recipient_firstname ✨"
            AiTone.CONCISE -> "@recipient_firstname:"
        }

        val closing = when (tone) {
            AiTone.PROFESSIONAL -> "Best regards,\nAutomated Scheduling Team"
            AiTone.FRIENDLY -> "Have a wonderful day! 😊"
            AiTone.URGENT -> "Please confirm at your earliest convenience."
            AiTone.PERSUASIVE -> "Looking forward to connecting with you!"
            AiTone.CONCISE -> "Thanks."
        }

        return when {
            clean.contains("meeting", ignoreCase = true) || clean.contains("appointment", ignoreCase = true) -> {
                "$greeting\n\nThis is a scheduled reminder for our upcoming meeting on @current_date at @current_time. Please let me know if any adjustments are needed.\n\n$closing"
            }
            clean.contains("birthday", ignoreCase = true) || clean.contains("celebrat", ignoreCase = true) -> {
                "Happy Birthday @recipient_firstname! 🎂🎉 Wishing you an incredible year filled with health, happiness, and great success!"
            }
            clean.contains("payment", ignoreCase = true) || clean.contains("invoice", ignoreCase = true) -> {
                "$greeting\n\nFriendly reminder regarding invoice #@random_number due on @tomorrow_date. Please let us know once completed.\n\n$closing"
            }
            clean.contains("discount", ignoreCase = true) || clean.contains("sale", ignoreCase = true) || clean.contains("offer", ignoreCase = true) -> {
                "$greeting\n\nExclusive announcement! We're excited to offer you a special benefit available throughout @current_month. Don't miss out!\n\n$closing"
            }
            clean.contains("follow up", ignoreCase = true) || clean.contains("check in", ignoreCase = true) -> {
                "$greeting\n\nJust checking in following up on our previous conversation from @current_dayofweek. How are things progressing on your end?\n\n$closing"
            }
            else -> {
                "$greeting\n\n$clean. Scheduled for delivery on @current_date.\n\n$closing"
            }
        }
    }

    fun rewriteMessage(message: String, targetTone: AiTone): String {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) return message

        return when (targetTone) {
            AiTone.PROFESSIONAL -> {
                "Dear @recipient_name,\n\nI am writing to formally communicate the following: $trimmed\n\nShould you have any inquiries, please do not hesitate to reach out.\n\nSincerely,"
            }
            AiTone.FRIENDLY -> {
                "Hey @recipient_firstname! 😊 Hope your @current_dayofweek is going great! Just wanted to share: $trimmed. Let me know what you think!"
            }
            AiTone.URGENT -> {
                "⚡ TIME-SENSITIVE NOTICE: @recipient_name, please review this promptly:\n\n$trimmed\n\nAction required by @tomorrow_date."
            }
            AiTone.PERSUASIVE -> {
                "✨ Unlock new opportunities, @recipient_firstname!\n\n$trimmed\n\nTake the next step today and see the results for yourself!"
            }
            AiTone.CONCISE -> {
                makeShorter(trimmed)
            }
        }
    }

    fun makeShorter(message: String): String {
        val sentences = message.split(Regex("(?<=[.!?])\\s+")).filter { it.isNotBlank() }
        return if (sentences.size > 1) {
            sentences.take(2).joinToString(" ")
        } else {
            message.take(120).trimEnd() + (if (message.length > 120) "..." else "")
        }
    }

    fun generateEmailSubject(message: String): String {
        return when {
            message.contains("invoice", true) || message.contains("payment", true) -> "Invoice & Payment Reminder #@random_number"
            message.contains("meeting", true) || message.contains("appointment", true) -> "Meeting Confirmation for @current_date"
            message.contains("birthday", true) -> "Happy Birthday from all of us! 🎂"
            message.contains("follow up", true) -> "Follow-up regarding our discussion (@current_month)"
            else -> "Important Update for @recipient_firstname"
        }
    }

    fun generateAutoReply(incomingKeyword: String): String {
        return when (incomingKeyword.lowercase()) {
            "price", "pricing", "cost" -> "Hi @recipient_firstname! Thanks for asking about our pricing. Our packages start from standard rates. I will send you our full brochure shortly!"
            "hours", "opening", "time" -> "Hello @recipient_name! Our operating hours are Monday to Friday, 9:00 AM to 6:00 PM. We will get back to you during working hours."
            "help", "support" -> "Hi @recipient_firstname, your support request has been logged (Ticket #@random_number). An agent will respond promptly!"
            "address", "location" -> "Hi there! Our office is located at Downtown Center. Find us on map: @location_on_map"
            else -> "Thank you for reaching out, @recipient_firstname! We received your message and will reply as soon as possible."
        }
    }

    fun generateCampaignSequence(topic: String): List<CampaignSequenceItem> {
        return listOf(
            CampaignSequenceItem(
                stepOrder = 1,
                delayDays = 0,
                title = "1. Welcome & Introduction",
                message = "Hi @recipient_firstname! Welcome aboard. We're thrilled to connect with you regarding $topic. Stay tuned for key updates!"
            ),
            CampaignSequenceItem(
                stepOrder = 2,
                delayDays = 1,
                title = "2. Value Proposition & Insights",
                message = "Hello @recipient_firstname, did you know that getting started with $topic can save hours every week? Here is a quick tip to get going."
            ),
            CampaignSequenceItem(
                stepOrder = 3,
                delayDays = 3,
                title = "3. Case Study & Proof",
                message = "Hey @recipient_firstname, check out how clients like you achieved success with $topic. Let me know if you'd like a personalized walkthrough."
            ),
            CampaignSequenceItem(
                stepOrder = 4,
                delayDays = 7,
                title = "4. Final Call to Action",
                message = "Hi @recipient_firstname, just a quick final check-in regarding $topic. We're offering a dedicated consultation this @current_month. Shall we schedule a call?"
            )
        )
    }

    fun translateMessage(message: String, targetLanguage: String): String {
        return when (targetLanguage.lowercase()) {
            "spanish" -> "Hola @recipient_firstname: $message [Traducido al español]"
            "french" -> "Bonjour @recipient_firstname: $message [Traduit en français]"
            "german" -> "Hallo @recipient_firstname: $message [Ins Deutsche übersetzt]"
            "arabic" -> "مرحبا @recipient_firstname: $message [مترجم إلى العربية]"
            "hindi" -> "नमस्ते @recipient_firstname: $message [हिंदी में अनुवादित]"
            "japanese" -> "こんにちは @recipient_firstname: $message [日本語訳]"
            else -> message
        }
    }
}
