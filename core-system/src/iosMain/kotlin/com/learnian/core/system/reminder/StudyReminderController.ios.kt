package com.learnian.core.system.reminder

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

actual class StudyReminderController {
    actual fun currentStatus(): StudyReminderStatus = StudyReminderStatus(
        isCalendarConnected = false,
        scheduledDaysCount = 0,
        isNotificationGranted = false,
    )

    actual fun requestCalendarConnection() {
        // iOS EventKit bridge can be plugged in here when targeting iOS release.
    }

    actual fun syncWeeklyCalendarReminders(
        hour: Int,
        minute: Int,
        title: String,
        description: String,
    ): CalendarSyncOutcome = CalendarSyncOutcome.UNAVAILABLE

    actual fun scheduleDailyNotification(
        hour: Int,
        minute: Int,
        title: String,
        body: String,
    ) = Unit

    actual fun cancelReminders() = Unit
}

@Composable
actual fun rememberStudyReminderController(
    onCalendarPermissionResult: (Boolean) -> Unit,
): StudyReminderController = remember { StudyReminderController() }
