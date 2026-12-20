package com.learnian.core.system.reminder

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.CalendarContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.util.Calendar
import java.util.TimeZone

actual class StudyReminderController(
    private val context: Context,
    private val launchPermissionRequest: () -> Unit,
) {
    private val prefs by lazy {
        context.getSharedPreferences(REMINDER_PREFS_NAME, Context.MODE_PRIVATE)
    }

    actual fun currentStatus(): StudyReminderStatus {
        val calendarConnected = hasCalendarPermissions()
        val notificationGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        val scheduledDays = if (calendarConnected) {
            prefs.getInt(KEY_SCHEDULED_DAYS, 0)
        } else {
            0
        }
        return StudyReminderStatus(
            isCalendarConnected = calendarConnected,
            scheduledDaysCount = scheduledDays,
            isNotificationGranted = notificationGranted,
        )
    }

    actual fun requestCalendarConnection() {
        launchPermissionRequest()
    }

    actual fun syncWeeklyCalendarReminders(
        hour: Int,
        minute: Int,
        title: String,
        description: String,
    ): CalendarSyncOutcome {
        if (!hasCalendarPermissions()) {
            return CalendarSyncOutcome.NO_PERMISSION
        }
        return try {
            val calendarId = findPrimaryWritableCalendarId()
                ?: return CalendarSyncOutcome.NO_CALENDAR_FOUND

            clearExistingLearnianEvents(calendarId)

            val tzId = TimeZone.getDefault().id
            val nowMillis = System.currentTimeMillis()
            val firstDay = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
                set(Calendar.MINUTE, minute.coerceIn(0, 59))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                // If today's selected slot already passed, start the 7-day rolling window tomorrow.
                if (timeInMillis <= nowMillis) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            var insertedCount = 0
            val taggedDescription = "$description\n$EVENT_MARKER"
            for (dayOffset in 0 until ROLLING_DAYS) {
                val startCal = (firstDay.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, dayOffset)
                }
                val startMillis = startCal.timeInMillis
                val endMillis = startMillis + EVENT_DURATION_MILLIS

                val eventValues = ContentValues().apply {
                    put(CalendarContract.Events.DTSTART, startMillis)
                    put(CalendarContract.Events.DTEND, endMillis)
                    put(CalendarContract.Events.TITLE, title)
                    put(CalendarContract.Events.DESCRIPTION, taggedDescription)
                    put(CalendarContract.Events.CALENDAR_ID, calendarId)
                    put(CalendarContract.Events.EVENT_TIMEZONE, tzId)
                    put(CalendarContract.Events.HAS_ALARM, 1)
                }

                val eventUri = context.contentResolver.insert(
                    CalendarContract.Events.CONTENT_URI,
                    eventValues,
                )
                val eventId = eventUri?.lastPathSegment?.toLongOrNull()
                if (eventId != null) {
                    val reminderValues = ContentValues().apply {
                        put(CalendarContract.Reminders.EVENT_ID, eventId)
                        put(CalendarContract.Reminders.MINUTES, 0)
                        put(
                            CalendarContract.Reminders.METHOD,
                            CalendarContract.Reminders.METHOD_ALERT,
                        )
                    }
                    runCatching {
                        context.contentResolver.insert(
                            CalendarContract.Reminders.CONTENT_URI,
                            reminderValues,
                        )
                    }
                    insertedCount += 1
                }
            }

            prefs.edit()
                .putInt(KEY_SCHEDULED_DAYS, insertedCount)
                .putInt(KEY_REMINDER_HOUR, hour)
                .putInt(KEY_REMINDER_MINUTE, minute)
                .apply()

            if (insertedCount > 0) CalendarSyncOutcome.SYNCED else CalendarSyncOutcome.ERROR
        } catch (_: SecurityException) {
            CalendarSyncOutcome.NO_PERMISSION
        } catch (_: Exception) {
            CalendarSyncOutcome.ERROR
        }
    }

    actual fun scheduleDailyNotification(
        hour: Int,
        minute: Int,
        title: String,
        body: String,
    ) {
        prefs.edit()
            .putString(KEY_NOTIF_TITLE, title)
            .putString(KEY_NOTIF_BODY, body)
            .putInt(KEY_REMINDER_HOUR, hour)
            .putInt(KEY_REMINDER_MINUTE, minute)
            .apply()

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val pendingIntent = buildReminderPendingIntent(title, body)
        alarmManager.cancel(pendingIntent)
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerCal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent,
        )
    }

    actual fun cancelReminders() {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        alarmManager?.cancel(buildReminderPendingIntent("", ""))
        if (hasCalendarPermissions()) {
            runCatching {
                findPrimaryWritableCalendarId()?.let { clearExistingLearnianEvents(it) }
            }
        }
        prefs.edit().putInt(KEY_SCHEDULED_DAYS, 0).apply()
    }

    private fun hasCalendarPermissions(): Boolean {
        val read = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALENDAR,
        ) == PackageManager.PERMISSION_GRANTED
        val write = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_CALENDAR,
        ) == PackageManager.PERMISSION_GRANTED
        return read && write
    }

    private fun findPrimaryWritableCalendarId(): Long? {
        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.IS_PRIMARY,
            CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL,
            CalendarContract.Calendars.VISIBLE,
        )
        val selection = "${CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL} >= ?"
        val selectionArgs = arrayOf(CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR.toString())

        var fallbackId: Long? = null
        context.contentResolver.query(
            CalendarContract.Calendars.CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            null,
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndex(CalendarContract.Calendars._ID)
            val primaryIdx = cursor.getColumnIndex(CalendarContract.Calendars.IS_PRIMARY)
            val visibleIdx = cursor.getColumnIndex(CalendarContract.Calendars.VISIBLE)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idIdx)
                val isPrimary = primaryIdx >= 0 && cursor.getInt(primaryIdx) == 1
                val isVisible = visibleIdx < 0 || cursor.getInt(visibleIdx) == 1
                if (isPrimary) return id
                if (fallbackId == null && isVisible) {
                    fallbackId = id
                } else if (fallbackId == null) {
                    fallbackId = id
                }
            }
        }
        return fallbackId
    }

    private fun clearExistingLearnianEvents(calendarId: Long) {
        val startOfToday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val selection =
            "${CalendarContract.Events.CALENDAR_ID} = ? AND " +
                "${CalendarContract.Events.DTSTART} >= ? AND " +
                "${CalendarContract.Events.DESCRIPTION} LIKE ?"
        val selectionArgs = arrayOf(
            calendarId.toString(),
            startOfToday.toString(),
            "%$EVENT_MARKER%",
        )
        context.contentResolver.delete(
            CalendarContract.Events.CONTENT_URI,
            selection,
            selectionArgs,
        )
    }

    private fun buildReminderPendingIntent(title: String, body: String): PendingIntent {
        val intent = Intent(context, StudyReminderReceiver::class.java).apply {
            putExtra(StudyReminderReceiver.EXTRA_TITLE, title)
            putExtra(StudyReminderReceiver.EXTRA_BODY, body)
        }
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    internal companion object {
        const val REMINDER_PREFS_NAME = "learnian_reminder_prefs"
        const val KEY_SCHEDULED_DAYS = "calendar_scheduled_days"
        const val KEY_REMINDER_HOUR = "reminder_hour"
        const val KEY_REMINDER_MINUTE = "reminder_minute"
        const val KEY_NOTIF_TITLE = "notif_title"
        const val KEY_NOTIF_BODY = "notif_body"
        private const val EVENT_MARKER = "[Learnian-Reminder]"
        private const val ROLLING_DAYS = 7
        private const val EVENT_DURATION_MILLIS = 15 * 60 * 1000L
        private const val ALARM_REQUEST_CODE = 4201
    }
}

@Composable
actual fun rememberStudyReminderController(
    onCalendarPermissionResult: (Boolean) -> Unit,
): StudyReminderController {
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        val calendarGranted = permissions[Manifest.permission.READ_CALENDAR] == true &&
            permissions[Manifest.permission.WRITE_CALENDAR] == true
        onCalendarPermissionResult(calendarGranted)
    }

    return remember(context, permissionLauncher) {
        StudyReminderController(
            context = context,
            launchPermissionRequest = {
                val permissionsToRequest = buildList {
                    add(Manifest.permission.READ_CALENDAR)
                    add(Manifest.permission.WRITE_CALENDAR)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        add(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }.toTypedArray()
                permissionLauncher.launch(permissionsToRequest)
            },
        )
    }
}
