package com.example.ui.screens.create

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AutoScheduleApp
import com.example.data.model.AttachmentType
import com.example.data.model.ChannelType
import com.example.data.model.LabelEntity
import com.example.data.model.MessageTemplateEntity
import com.example.data.model.RecipientEntity
import com.example.data.model.ScheduleEntity
import com.example.data.model.ScheduleStatus
import com.example.data.model.ScheduleType
import com.example.data.model.TargetMode
import com.example.data.repository.LabelRepository
import com.example.data.repository.RecipientRepository
import com.example.data.repository.ScheduleRepository
import com.example.data.repository.TemplateRepository
import com.example.engine.scheduler.AlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class CreateScheduleUiState(
    val id: Long = 0L,
    val title: String = "",
    val channel: ChannelType = ChannelType.WHATSAPP,
    val targetMode: TargetMode = TargetMode.DIRECT_CONTACT,
    val recipientsDisplay: String = "",
    val message: String = "",
    val emailSubject: String = "",
    val emailCc: String = "",
    val emailBcc: String = "",
    val pollQuestion: String = "",
    val pollOptions: List<String> = listOf("Option 1", "Option 2"),
    val pollAllowMultipleAnswers: Boolean = false,
    val scheduleType: ScheduleType = ScheduleType.ONE_TIME,
    val triggerYear: Int = 2026,
    val triggerMonth: Int = 7, // 0-based, August = 7
    val triggerDay: Int = 14,
    val triggerHour: Int = 9,
    val triggerMinute: Int = 0,
    val selectedDaysOfWeek: Set<Int> = emptySet(), // 1=Mon..7=Sun
    val repeatInterval: Int = 1,
    val repetitionLimit: Int = 0,
    val hasEndDate: Boolean = false,
    val endYear: Int = 2026,
    val endMonth: Int = 11,
    val endDay: Int = 31,
    val askBeforeSending: Boolean = false,
    val notifyBeforeExecution: Boolean = true,
    val selectedLabel: String = "General",
    val labelColorHex: String = "#3F51B5",
    val availableTemplates: List<MessageTemplateEntity> = emptyList(),
    val availableRecipients: List<RecipientEntity> = emptyList(),
    val availableLabels: List<LabelEntity> = emptyList(),
    val conflictCount: Int = 0,
    val isSaved: Boolean = false
)

class CreateScheduleViewModel(application: Application) : AndroidViewModel(application) {
    private val db = (application as AutoScheduleApp).database
    private val scheduleRepo = ScheduleRepository(db.scheduleDao())
    private val templateRepo = TemplateRepository(db.templateDao())
    private val recipientRepo = RecipientRepository(db.recipientDao())
    private val labelRepo = LabelRepository(db.labelDao())

    private val _uiState = MutableStateFlow(CreateScheduleUiState())
    val uiState: StateFlow<CreateScheduleUiState> = _uiState.asStateFlow()

    init {
        val cal = Calendar.getInstance().apply {
            add(Calendar.HOUR_OF_DAY, 1) // default 1 hour in future
        }
        _uiState.value = _uiState.value.copy(
            triggerYear = cal.get(Calendar.YEAR),
            triggerMonth = cal.get(Calendar.MONTH),
            triggerDay = cal.get(Calendar.DAY_OF_MONTH),
            triggerHour = cal.get(Calendar.HOUR_OF_DAY),
            triggerMinute = cal.get(Calendar.MINUTE)
        )

        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            templateRepo.allTemplates.collect { templates ->
                _uiState.value = _uiState.value.copy(availableTemplates = templates)
            }
        }
        viewModelScope.launch {
            recipientRepo.allRecipients.collect { recipients ->
                _uiState.value = _uiState.value.copy(availableRecipients = recipients)
            }
        }
        viewModelScope.launch {
            labelRepo.allLabels.collect { labels ->
                _uiState.value = _uiState.value.copy(availableLabels = labels)
            }
        }
    }

    fun initForEdit(scheduleId: Long, initialChannelStr: String = "") {
        if (scheduleId > 0) {
            viewModelScope.launch {
                val schedule = scheduleRepo.getScheduleById(scheduleId) ?: return@launch
                val cal = Calendar.getInstance().apply { timeInMillis = schedule.triggerTimeMillis }
                val days = if (schedule.selectedDaysOfWeek.isNotBlank()) {
                    schedule.selectedDaysOfWeek.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
                } else emptySet()

                _uiState.value = _uiState.value.copy(
                    id = schedule.id,
                    title = schedule.title,
                    channel = schedule.channel,
                    targetMode = schedule.targetMode,
                    recipientsDisplay = schedule.recipientsDisplay,
                    message = schedule.message,
                    emailSubject = schedule.emailSubject,
                    emailCc = schedule.emailCc,
                    emailBcc = schedule.emailBcc,
                    pollQuestion = schedule.pollQuestion,
                    pollAllowMultipleAnswers = schedule.pollAllowMultipleAnswers,
                    scheduleType = schedule.scheduleType,
                    triggerYear = cal.get(Calendar.YEAR),
                    triggerMonth = cal.get(Calendar.MONTH),
                    triggerDay = cal.get(Calendar.DAY_OF_MONTH),
                    triggerHour = cal.get(Calendar.HOUR_OF_DAY),
                    triggerMinute = cal.get(Calendar.MINUTE),
                    selectedDaysOfWeek = days,
                    repeatInterval = schedule.repeatInterval,
                    repetitionLimit = schedule.repetitionCountLimit,
                    askBeforeSending = schedule.askBeforeSending,
                    notifyBeforeExecution = schedule.notifyBeforeExecution,
                    selectedLabel = schedule.labelName,
                    labelColorHex = schedule.labelColorHex
                )
            }
        } else if (initialChannelStr.isNotBlank()) {
            try {
                val channel = ChannelType.valueOf(initialChannelStr)
                _uiState.value = _uiState.value.copy(channel = channel)
            } catch (e: Exception) {}
        }
    }

    fun updateTitle(title: String) { _uiState.value = _uiState.value.copy(title = title) }
    fun updateChannel(channel: ChannelType) { _uiState.value = _uiState.value.copy(channel = channel) }
    fun updateTargetMode(mode: TargetMode) { _uiState.value = _uiState.value.copy(targetMode = mode) }
    fun updateRecipients(recipients: String) { _uiState.value = _uiState.value.copy(recipientsDisplay = recipients) }
    fun updateMessage(message: String) { _uiState.value = _uiState.value.copy(message = message) }
    fun updateEmailSubject(subject: String) { _uiState.value = _uiState.value.copy(emailSubject = subject) }
    fun updateEmailCc(cc: String) { _uiState.value = _uiState.value.copy(emailCc = cc) }
    fun updateEmailBcc(bcc: String) { _uiState.value = _uiState.value.copy(emailBcc = bcc) }
    fun updatePollQuestion(q: String) { _uiState.value = _uiState.value.copy(pollQuestion = q) }
    fun updatePollAllowMultiple(allow: Boolean) { _uiState.value = _uiState.value.copy(pollAllowMultipleAnswers = allow) }
    fun updateScheduleType(type: ScheduleType) { _uiState.value = _uiState.value.copy(scheduleType = type) }

    fun updateDateTime(year: Int, month: Int, day: Int, hour: Int, minute: Int) {
        _uiState.value = _uiState.value.copy(
            triggerYear = year,
            triggerMonth = month,
            triggerDay = day,
            triggerHour = hour,
            triggerMinute = minute
        )
    }

    fun toggleDayOfWeek(day: Int) {
        val current = _uiState.value.selectedDaysOfWeek.toMutableSet()
        if (current.contains(day)) current.remove(day) else current.add(day)
        _uiState.value = _uiState.value.copy(selectedDaysOfWeek = current)
    }

    fun updateRepeatInterval(interval: Int) { _uiState.value = _uiState.value.copy(repeatInterval = interval) }
    fun updateRepetitionLimit(limit: Int) { _uiState.value = _uiState.value.copy(repetitionLimit = limit) }
    fun updateAskBeforeSending(ask: Boolean) { _uiState.value = _uiState.value.copy(askBeforeSending = ask) }
    fun updateNotifyBeforeExecution(notify: Boolean) { _uiState.value = _uiState.value.copy(notifyBeforeExecution = notify) }
    fun updateLabel(name: String, color: String) { _uiState.value = _uiState.value.copy(selectedLabel = name, labelColorHex = color) }

    fun applyTemplate(template: MessageTemplateEntity) {
        _uiState.value = _uiState.value.copy(
            message = template.messageContent,
            emailSubject = template.emailSubject.ifBlank { _uiState.value.emailSubject },
            title = _uiState.value.title.ifBlank { template.name }
        )
        viewModelScope.launch {
            templateRepo.incrementUsage(template.id)
        }
    }

    fun appendPlaceholder(tag: String) {
        val currentMsg = _uiState.value.message
        _uiState.value = _uiState.value.copy(message = if (currentMsg.isEmpty()) tag else "$currentMsg $tag")
    }

    fun saveSchedule(onSuccess: () -> Unit) {
        val state = _uiState.value
        val title = state.title.ifBlank { "${state.channel.displayName} Action" }
        val message = state.message.ifBlank { "Scheduled message" }

        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, state.triggerYear)
            set(Calendar.MONTH, state.triggerMonth)
            set(Calendar.DAY_OF_MONTH, state.triggerDay)
            set(Calendar.HOUR_OF_DAY, state.triggerHour)
            set(Calendar.MINUTE, state.triggerMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val triggerTime = cal.timeInMillis
        val selectedDaysStr = state.selectedDaysOfWeek.sorted().joinToString(",")

        val schedule = ScheduleEntity(
            id = state.id,
            title = title,
            channel = state.channel,
            targetMode = state.targetMode,
            recipientsJson = "[]",
            recipientsDisplay = state.recipientsDisplay.ifBlank { "Contact" },
            message = message,
            emailSubject = state.emailSubject,
            emailCc = state.emailCc,
            emailBcc = state.emailBcc,
            pollQuestion = state.pollQuestion,
            pollAllowMultipleAnswers = state.pollAllowMultipleAnswers,
            scheduleType = state.scheduleType,
            triggerTimeMillis = triggerTime,
            originalTimeMillis = triggerTime,
            selectedDaysOfWeek = selectedDaysStr,
            repeatInterval = state.repeatInterval,
            repetitionCountLimit = state.repetitionLimit,
            askBeforeSending = state.askBeforeSending,
            notifyBeforeExecution = state.notifyBeforeExecution,
            labelName = state.selectedLabel,
            labelColorHex = state.labelColorHex,
            status = ScheduleStatus.SCHEDULED,
            updatedAtMillis = System.currentTimeMillis()
        )

        viewModelScope.launch {
            val savedId = if (schedule.id > 0) {
                scheduleRepo.updateSchedule(schedule)
                schedule.id
            } else {
                scheduleRepo.insertSchedule(schedule)
            }
            AlarmScheduler.scheduleAlarm(getApplication(), schedule.copy(id = savedId))
            onSuccess()
        }
    }
}
