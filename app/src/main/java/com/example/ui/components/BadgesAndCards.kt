package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChannelType
import com.example.data.model.ScheduleStatus
import com.example.ui.theme.CallColor
import com.example.ui.theme.EmailColor
import com.example.ui.theme.InstagramColor
import com.example.ui.theme.LocationColor
import com.example.ui.theme.MessengerColor
import com.example.ui.theme.ReminderColor
import com.example.ui.theme.TelegramColor
import com.example.ui.theme.WhatsAppBusinessColor
import com.example.ui.theme.WhatsAppColor

fun getChannelColor(channel: ChannelType): Color {
    return when (channel) {
        ChannelType.WHATSAPP -> WhatsAppColor
        ChannelType.WHATSAPP_BUSINESS -> WhatsAppBusinessColor
        ChannelType.TELEGRAM -> TelegramColor
        ChannelType.INSTAGRAM -> InstagramColor
        ChannelType.MESSENGER -> MessengerColor
        ChannelType.EMAIL -> EmailColor
        ChannelType.CALL -> CallColor
        ChannelType.REMINDER -> ReminderColor
        ChannelType.LOCATION -> LocationColor
    }
}

fun getChannelIcon(channel: ChannelType): ImageVector {
    return when (channel) {
        ChannelType.WHATSAPP -> Icons.Filled.Send
        ChannelType.WHATSAPP_BUSINESS -> Icons.Outlined.Chat
        ChannelType.TELEGRAM -> Icons.Filled.Send
        ChannelType.INSTAGRAM -> Icons.Outlined.PhotoCamera
        ChannelType.MESSENGER -> Icons.Outlined.Forum
        ChannelType.EMAIL -> Icons.Filled.Email
        ChannelType.CALL -> Icons.Filled.Call
        ChannelType.REMINDER -> Icons.Filled.Notifications
        ChannelType.LOCATION -> Icons.Filled.LocationOn
    }
}

@Composable
fun ChannelBadge(
    channel: ChannelType,
    modifier: Modifier = Modifier,
    showLabel: Boolean = true
) {
    val color = getChannelColor(channel)
    val icon = getChannelIcon(channel)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = channel.displayName,
            tint = color,
            modifier = Modifier.size(14.dp)
        )
        if (showLabel) {
            Text(
                text = channel.displayName,
                color = color,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

@Composable
fun StatusBadge(
    status: ScheduleStatus,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (status) {
        ScheduleStatus.SCHEDULED -> Pair(Color(0xFFE8EBFF), Color(0xFF293BB5))
        ScheduleStatus.WAITING -> Pair(Color(0xFFFFF3CD), Color(0xFF856404))
        ScheduleStatus.RUNNING -> Pair(Color(0xFFD1ECF1), Color(0xFF0C5460))
        ScheduleStatus.SUCCESS -> Pair(Color(0xFFD4EDDA), Color(0xFF155724))
        ScheduleStatus.FAILED -> Pair(Color(0xFFF8D7DA), Color(0xFF721C24))
        ScheduleStatus.CANCELLED -> Pair(Color(0xFFE2E3E5), Color(0xFF383D41))
        ScheduleStatus.PAUSED -> Pair(Color(0xFFFFF0F5), Color(0xFFB03060))
        ScheduleStatus.DRAFT -> Pair(Color(0xFFF0F0F0), Color(0xFF606060))
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = status.displayName,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
