package com.example.ui.screens.create

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ChannelType
import com.example.data.model.ScheduleType
import com.example.data.model.TargetMode
import com.example.ui.components.AiAssistBottomSheet
import com.example.ui.components.ChannelBadge
import com.example.ui.components.PlaceholderPickerBottomSheet
import com.example.ui.components.getChannelColor
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateScheduleScreen(
    scheduleId: Long = 0L,
    initialChannel: String = "",
    onNavigateBack: () -> Unit,
    viewModel: CreateScheduleViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showPlaceholderSheet by remember { mutableStateOf(false) }
    var showAiSheet by remember { mutableStateOf(false) }

    LaunchedEffect(scheduleId, initialChannel) {
        viewModel.initForEdit(scheduleId, initialChannel)
    }

    if (showPlaceholderSheet) {
        PlaceholderPickerBottomSheet(
            onDismiss = { showPlaceholderSheet = false },
            onPlaceholderSelected = { tag -> viewModel.appendPlaceholder(tag) }
        )
    }

    if (showAiSheet) {
        AiAssistBottomSheet(
            currentMessage = uiState.message,
            onDismiss = { showAiSheet = false },
            onApplyMessage = { aiMsg -> viewModel.updateMessage(aiMsg) }
        )
    }

    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, uiState.triggerYear)
        set(Calendar.MONTH, uiState.triggerMonth)
        set(Calendar.DAY_OF_MONTH, uiState.triggerDay)
        set(Calendar.HOUR_OF_DAY, uiState.triggerHour)
        set(Calendar.MINUTE, uiState.triggerMinute)
    }
    val dateFormat = SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
    val formattedDate = dateFormat.format(cal.time)
    val formattedTime = timeFormat.format(cal.time)

    val datePickerDialog = DatePickerDialog(
        context,
        { _, y, m, d -> viewModel.updateDateTime(y, m, d, uiState.triggerHour, uiState.triggerMinute) },
        uiState.triggerYear, uiState.triggerMonth, uiState.triggerDay
    )

    val timePickerDialog = TimePickerDialog(
        context,
        { _, h, m -> viewModel.updateDateTime(uiState.triggerYear, uiState.triggerMonth, uiState.triggerDay, h, m) },
        uiState.triggerHour, uiState.triggerMinute, false
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (scheduleId > 0) "Edit Schedule" else "Create Schedule Action", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Channel Selector
            Column {
                Text(
                    text = "1. Select Scheduling Channel",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ChannelType.values()) { channel ->
                        val isSelected = uiState.channel == channel
                        val brandColor = getChannelColor(channel)
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.updateChannel(channel) },
                            label = { Text(channel.displayName) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(brandColor)
                                )
                            }
                        )
                    }
                }
            }

            // Target Mode Selector (Direct, Group, Status, Poll)
            if (uiState.channel == ChannelType.WHATSAPP || uiState.channel == ChannelType.WHATSAPP_BUSINESS || uiState.channel == ChannelType.TELEGRAM) {
                Column {
                    Text(
                        text = "Target Mode",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(TargetMode.values()) { mode ->
                            FilterChip(
                                selected = uiState.targetMode == mode,
                                onClick = { viewModel.updateTargetMode(mode) },
                                label = { Text(mode.displayName) }
                            )
                        }
                    }
                }
            }

            // Recipients
            Column {
                Text(
                    text = "2. Recipients / Target",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = uiState.recipientsDisplay,
                    onValueChange = { viewModel.updateRecipients(it) },
                    placeholder = {
                        Text(
                            when (uiState.channel) {
                                ChannelType.EMAIL -> "e.g. client@company.com, team@company.com"
                                ChannelType.CALL -> "e.g. +1 555 123 4567"
                                else -> "e.g. +1 555 234 5678, Alice Johnson, Project VIP Group"
                            }
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }
                )

                // Quick Recipient Suggestions
                if (uiState.availableRecipients.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(uiState.availableRecipients.take(4)) { contact ->
                            FilterChip(
                                selected = uiState.recipientsDisplay.contains(contact.name),
                                onClick = {
                                    val current = uiState.recipientsDisplay
                                    val newText = if (current.isBlank()) contact.name else "$current, ${contact.name}"
                                    viewModel.updateRecipients(newText)
                                },
                                label = { Text(contact.name) }
                            )
                        }
                    }
                }
            }

            // Schedule Title
            OutlinedTextField(
                value = uiState.title,
                onValueChange = { viewModel.updateTitle(it) },
                label = { Text("Schedule Title / Identifier") },
                placeholder = { Text("e.g. Monthly Client Report, Morning Meeting Alert") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Email Specific Fields
            if (uiState.channel == ChannelType.EMAIL) {
                OutlinedTextField(
                    value = uiState.emailSubject,
                    onValueChange = { viewModel.updateEmailSubject(it) },
                    label = { Text("Email Subject") },
                    placeholder = { Text("e.g. Important Update Regarding @current_month") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Message & Assistant Tools
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "3. Message Content",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { showAiSheet = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(30.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("AI Assist", fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = { showPlaceholderSheet = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(30.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Variables", fontSize = 11.sp)
                        }
                    }
                }

                // Template picker chips
                if (uiState.availableTemplates.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(uiState.availableTemplates) { template ->
                            FilterChip(
                                selected = false,
                                onClick = { viewModel.applyTemplate(template) },
                                label = { Text(template.name) },
                                leadingIcon = { Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(14.dp)) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = uiState.message,
                    onValueChange = { viewModel.updateMessage(it) },
                    placeholder = { Text("Write your message here or use dynamic variables like @recipient_firstname, @current_date, @current_time...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // WhatsApp Poll Options (if poll mode)
            if (uiState.targetMode == TargetMode.POLL) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("WhatsApp Poll Configuration", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = uiState.pollQuestion,
                            onValueChange = { viewModel.updatePollQuestion(it) },
                            label = { Text("Poll Question") },
                            placeholder = { Text("e.g. Which date works best for our team sync?") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Allow Multiple Answers", style = MaterialTheme.typography.bodySmall)
                            Switch(
                                checked = uiState.pollAllowMultipleAnswers,
                                onCheckedChange = { viewModel.updatePollAllowMultiple(it) }
                            )
                        }
                    }
                }
            }

            // Schedule Timing & Frequency
            Column {
                Text(
                    text = "4. Timing & Recurrence",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))

                // Schedule Type Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ScheduleType.values()) { type ->
                        FilterChip(
                            selected = uiState.scheduleType == type,
                            onClick = { viewModel.updateScheduleType(type) },
                            label = { Text(type.displayName) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Date and Time Pickers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { datePickerDialog.show() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(formattedDate, fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = { timePickerDialog.show() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(formattedTime, fontSize = 13.sp)
                    }
                }

                // Custom Days of Week Selector
                if (uiState.scheduleType == ScheduleType.CUSTOM_DAYS) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Select Active Days",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val daysList = listOf(
                        1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat", 7 to "Sun"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(daysList) { (dayInt, dayLabel) ->
                            val isSelected = uiState.selectedDaysOfWeek.contains(dayInt)
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.toggleDayOfWeek(dayInt) },
                                label = { Text(dayLabel) }
                            )
                        }
                    }
                }
            }

            // Labels Selector
            Column {
                Text(
                    text = "5. Organization Label",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                val defaultLabels = listOf(
                    "Personal" to "#4CAF50",
                    "Work" to "#2196F3",
                    "Customer" to "#FF9800",
                    "VIP" to "#9C27B0",
                    "Important" to "#E91E63"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(defaultLabels) { (name, color) ->
                        val isSelected = uiState.selectedLabel == name
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.updateLabel(name, color) },
                            label = { Text(name) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(android.graphics.Color.parseColor(color)))
                                )
                            }
                        )
                    }
                }
            }

            // Security & Confirmations
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ask me before sending",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Shows a notification with 'Send Now' and 'Cancel' options at trigger time.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = uiState.askBeforeSending,
                            onCheckedChange = { viewModel.updateAskBeforeSending(it) }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Notify after execution",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Send a confirmation notification upon successful dispatch.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = uiState.notifyBeforeExecution,
                            onCheckedChange = { viewModel.updateNotifyBeforeExecution(it) }
                        )
                    }
                }
            }

            // Schedule Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Schedule Summary",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "• Channel: ${uiState.channel.displayName}\n• To: ${uiState.recipientsDisplay.ifBlank { "Direct Contact" }}\n• Timing: $formattedDate at $formattedTime (${uiState.scheduleType.displayName})\n• Mode: ${if (uiState.askBeforeSending) "Ask confirmation before send" else "Direct automation"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Save Button
            Button(
                onClick = {
                    viewModel.saveSchedule(onSuccess = onNavigateBack)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_schedule_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (scheduleId > 0) "UPDATE SCHEDULE" else "SAVE & ACTIVATE SCHEDULE",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
