package com.learnian.core.system.reminder

import androidx.compose.runtime.Composable

/** Result of writing the rolling 7-day study events to the device calendar. */
enum class CalendarSyncOutcome {
    SYNCED,
    NO_PERMISSION,
    NO_CALENDAR_FOUND,
    UNAVAILABLE,
    ERROR,
}

/** Snapshot of device-side reminder connection state. */
data class StudyReminderStatus(
    val isCalendarConnected: Boolean = false,
    val scheduledDaysCount: Int = 0,
    val isNotificationGranted: Boolean = true,
)

/**
 * Platform bridge for daily study reminders:
 * - Connects to the device calendar (with runtime permission) and schedules a rolling 7-day
 *   window of daily study events without duplicates.
 * - Schedules a local daily reminder notification at the selected time.
 */
expect class StudyReminderController {
    fun currentStatus(): StudyReminderStatus
    fun requestCalendarConnection()
    fun syncWeeklyCalendarReminders(
        hour: Int,
        minute: Int,
        title: String,
        description: String,
    ): CalendarSyncOutcome

    fun scheduleDailyNotification(
        hour: Int,
        minute: Int,
        title: String,
        body: String,
    )

    fun cancelReminders()
}

@Composable
expect fun rememberStudyReminderController(
    onCalendarPermissionResult: (Boolean) -> Unit,
): StudyReminderController
