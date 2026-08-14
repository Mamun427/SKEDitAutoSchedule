package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Schedules : Screen("schedules", "Schedules", Icons.Default.List)
    object Calendar : Screen("calendar", "Calendar", Icons.Default.DateRange)
    object Templates : Screen("templates", "Templates", Icons.Default.Description)
    object Campaigns : Screen("campaigns", "Campaigns", Icons.Default.Campaign)
    object RecipientLists : Screen("recipients", "Recipients", Icons.Default.Group)
    object AutoReply : Screen("auto_reply", "Auto Reply", Icons.Default.QuestionAnswer)
    object Analytics : Screen("analytics", "Analytics", Icons.Default.Analytics)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    object SetupWizard : Screen("setup_wizard", "Setup & Permissions")
    object CreateSchedule : Screen("create_schedule?scheduleId={scheduleId}&channel={channel}", "Schedule Action") {
        fun createRoute(scheduleId: Long = 0L, channel: String = ""): String =
            "create_schedule?scheduleId=$scheduleId&channel=$channel"
    }
    object ScheduleDetail : Screen("schedule_detail/{scheduleId}", "Schedule Details") {
        fun createRoute(scheduleId: Long): String = "schedule_detail/$scheduleId"
    }
}

val BOTTOM_BAR_SCREENS = listOf(
    Screen.Home,
    Screen.Schedules,
    Screen.Calendar,
    Screen.Templates,
    Screen.Analytics
)

val DRAWER_SCREENS = listOf(
    Screen.Home,
    Screen.Schedules,
    Screen.Calendar,
    Screen.Templates,
    Screen.Campaigns,
    Screen.RecipientLists,
    Screen.AutoReply,
    Screen.Analytics,
    Screen.Settings,
    Screen.SetupWizard
)
