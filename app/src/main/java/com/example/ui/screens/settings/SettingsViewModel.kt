package com.example.ui.screens.settings

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.PowerManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AutoScheduleApp
import com.example.engine.scheduler.AlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class SettingsUiState(
    val hasExactAlarmPermission: Boolean = true,
    val isBatteryOptimizationIgnored: Boolean = false,
    val askConfirmationBeforeSend: Boolean = false,
    val autoRetryCount: Int = 3,
    val notifyOnSuccess: Boolean = true,
    val notifyOnFailure: Boolean = true,
    val defaultDelayBetweenCampaignMsgs: Int = 5,
    val isAccessibilityEnabled: Boolean = false
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val context = application.applicationContext
    private val prefs = context.getSharedPreferences("auto_schedule_settings", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(loadSettings())
    val uiState: StateFlow<SettingsUiState> = _uiState

    init {
        refreshSystemPermissions()
    }

    fun refreshSystemPermissions() {
        val hasAlarm = AlarmScheduler.canScheduleExactAlarms(context)
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isBatteryIgnored = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && powerManager != null) {
            powerManager.isIgnoringBatteryOptimizations(context.packageName)
        } else true

        _uiState.value = _uiState.value.copy(
            hasExactAlarmPermission = hasAlarm,
            isBatteryOptimizationIgnored = isBatteryIgnored
        )
    }

    private fun loadSettings(): SettingsUiState {
        return SettingsUiState(
            askConfirmationBeforeSend = prefs.getBoolean("ask_confirm", false),
            autoRetryCount = prefs.getInt("auto_retry_count", 3),
            notifyOnSuccess = prefs.getBoolean("notify_success", true),
            notifyOnFailure = prefs.getBoolean("notify_failure", true),
            defaultDelayBetweenCampaignMsgs = prefs.getInt("campaign_delay", 5)
        )
    }

    fun setAskConfirmation(value: Boolean) {
        prefs.edit().putBoolean("ask_confirm", value).apply()
        _uiState.value = _uiState.value.copy(askConfirmationBeforeSend = value)
    }

    fun setAutoRetryCount(count: Int) {
        prefs.edit().putInt("auto_retry_count", count).apply()
        _uiState.value = _uiState.value.copy(autoRetryCount = count)
    }

    fun setNotifyOnSuccess(value: Boolean) {
        prefs.edit().putBoolean("notify_success", value).apply()
        _uiState.value = _uiState.value.copy(notifyOnSuccess = value)
    }

    fun setNotifyOnFailure(value: Boolean) {
        prefs.edit().putBoolean("notify_failure", value).apply()
        _uiState.value = _uiState.value.copy(notifyOnFailure = value)
    }

    fun setDefaultCampaignDelay(delay: Int) {
        prefs.edit().putInt("campaign_delay", delay).apply()
        _uiState.value = _uiState.value.copy(defaultDelayBetweenCampaignMsgs = delay)
    }

    fun resetAppSampleData() {
        viewModelScope.launch {
            val app = getApplication<AutoScheduleApp>()
            app.database.clearAllTables()
            com.example.data.database.AppDatabase.populateInitialData(app.database)
        }
    }
}
