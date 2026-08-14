package com.example.engine.placeholder

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class PlaceholderInfo(
    val tag: String,
    val description: String,
    val previewExample: String
)

object PlaceholderEngine {

    val AVAILABLE_PLACEHOLDERS: List<PlaceholderInfo> = listOf(
        PlaceholderInfo("@recipient_name", "Full recipient name", "Alice Johnson"),
        PlaceholderInfo("@recipient_firstname", "Recipient's first name", "Alice"),
        PlaceholderInfo("@recipient_lastname", "Recipient's last name", "Johnson"),
        PlaceholderInfo("@current_date", "Today's date (e.g. Oct 24, 2026)", "Aug 14, 2026"),
        PlaceholderInfo("@current_time", "Current time (e.g. 02:30 PM)", "07:21 AM"),
        PlaceholderInfo("@current_dayofweek", "Current day name (e.g. Friday)", "Friday"),
        PlaceholderInfo("@tomorrow_date", "Tomorrow's date", "Aug 15, 2026"),
        PlaceholderInfo("@after_tomorrow_date", "Day after tomorrow's date", "Aug 16, 2026"),
        PlaceholderInfo("@current_date_time", "Combined date and time", "Aug 14, 2026 07:21 AM"),
        PlaceholderInfo("@current_dayofmonth", "Current day number (e.g. 14)", "14"),
        PlaceholderInfo("@current_month", "Current month name", "August"),
        PlaceholderInfo("@next_month", "Next month name", "September"),
        PlaceholderInfo("@previous_month", "Previous month name", "July"),
        PlaceholderInfo("@current_year", "Current year (e.g. 2026)", "2026"),
        PlaceholderInfo("@next_year", "Next year (e.g. 2027)", "2027"),
        PlaceholderInfo("@previous_year", "Previous year (e.g. 2025)", "2025"),
        PlaceholderInfo("@random_number", "4-digit random security/order code", "8492"),
        PlaceholderInfo("@battery_level", "Current device battery %", "85%"),
        PlaceholderInfo("@location_lat_lon", "Coordinates string", "37.7749, -122.4194"),
        PlaceholderInfo("@location_on_map", "Google Maps URL", "https://maps.google.com/?q=37.7749,-122.4194")
    )

    fun resolve(
        template: String,
        recipientName: String = "",
        context: Context? = null,
        referenceTimeMillis: Long = System.currentTimeMillis()
    ): String {
        if (!template.contains("@")) return template

        val cal = Calendar.getInstance().apply { timeInMillis = referenceTimeMillis }
        val now = cal.time

        val parts = recipientName.trim().split("\\s+".toRegex())
        val firstName = parts.firstOrNull() ?: recipientName
        val lastName = if (parts.size > 1) parts.subList(1, parts.size).joinToString(" ") else ""

        val dateFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val dayOfWeekFormat = SimpleDateFormat("EEEE", Locale.getDefault())
        val monthFormat = SimpleDateFormat("MMMM", Locale.getDefault())
        val yearFormat = SimpleDateFormat("yyyy", Locale.getDefault())
        val dayOfMonthFormat = SimpleDateFormat("d", Locale.getDefault())

        val currentDateStr = dateFormat.format(now)
        val currentTimeStr = timeFormat.format(now)
        val currentDayOfWeek = dayOfWeekFormat.format(now)
        val currentMonth = monthFormat.format(now)
        val currentYear = yearFormat.format(now)
        val currentDayOfMonth = dayOfMonthFormat.format(now)

        // Tomorrow
        val tomorrowCal = Calendar.getInstance().apply {
            timeInMillis = referenceTimeMillis
            add(Calendar.DAY_OF_YEAR, 1)
        }
        val tomorrowDateStr = dateFormat.format(tomorrowCal.time)

        // Day after tomorrow
        val afterTomorrowCal = Calendar.getInstance().apply {
            timeInMillis = referenceTimeMillis
            add(Calendar.DAY_OF_YEAR, 2)
        }
        val afterTomorrowDateStr = dateFormat.format(afterTomorrowCal.time)

        // Next month
        val nextMonthCal = Calendar.getInstance().apply {
            timeInMillis = referenceTimeMillis
            add(Calendar.MONTH, 1)
        }
        val nextMonth = monthFormat.format(nextMonthCal.time)

        // Previous month
        val prevMonthCal = Calendar.getInstance().apply {
            timeInMillis = referenceTimeMillis
            add(Calendar.MONTH, -1)
        }
        val prevMonth = monthFormat.format(prevMonthCal.time)

        // Next year
        val nextYearCal = Calendar.getInstance().apply {
            timeInMillis = referenceTimeMillis
            add(Calendar.YEAR, 1)
        }
        val nextYear = yearFormat.format(nextYearCal.time)

        // Previous year
        val prevYearCal = Calendar.getInstance().apply {
            timeInMillis = referenceTimeMillis
            add(Calendar.YEAR, -1)
        }
        val prevYear = yearFormat.format(prevYearCal.time)

        val randomNumber = (1000..9999).random().toString()

        var batteryLevel = "85%"
        if (context != null) {
            try {
                val batteryStatus: Intent? = context.registerReceiver(
                    null,
                    IntentFilter(Intent.ACTION_BATTERY_CHANGED)
                )
                val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
                if (level >= 0 && scale > 0) {
                    val pct = (level * 100) / scale
                    batteryLevel = "$pct%"
                }
            } catch (e: Exception) {
                // Ignore fallback
            }
        }

        var result = template
        result = result.replace("@recipient_name", recipientName.ifEmpty { "there" })
        result = result.replace("@recipient_firstname", firstName.ifEmpty { "there" })
        result = result.replace("@recipient_lastname", lastName)
        result = result.replace("@current_date_time", "$currentDateStr $currentTimeStr")
        result = result.replace("@current_date", currentDateStr)
        result = result.replace("@current_time", currentTimeStr)
        result = result.replace("@current_dayofweek", currentDayOfWeek)
        result = result.replace("@tomorrow_date", tomorrowDateStr)
        result = result.replace("@after_tomorrow_date", afterTomorrowDateStr)
        result = result.replace("@current_dayofmonth", currentDayOfMonth)
        result = result.replace("@current_month", currentMonth)
        result = result.replace("@next_month", nextMonth)
        result = result.replace("@previous_month", prevMonth)
        result = result.replace("@current_year", currentYear)
        result = result.replace("@next_year", nextYear)
        result = result.replace("@previous_year", prevYear)
        result = result.replace("@random_number", randomNumber)
        result = result.replace("@battery_level", batteryLevel)
        result = result.replace("@location_lat_lon", "37.7749, -122.4194")
        result = result.replace("@location_on_map", "https://maps.google.com/?q=37.7749,-122.4194")

        return result
    }
}
