package com.learnian.widget.platform

import com.learnian.widget.domain.model.WidgetStyle
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitWeekday
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale

actual class WidgetPlatformBridge {

    actual val isPinSupported: Boolean = false

    actual fun currentHourOfDay(): Int {
        val calendar = NSCalendar.currentCalendar
        return calendar.component(NSCalendarUnitHour, fromDate = NSDate()).toInt()
    }

    actual fun currentDateKey(): String {
        val formatter = NSDateFormatter().apply {
            dateFormat = "yyyy-MM-dd"
            locale = NSLocale("en_US_POSIX")
        }
        return formatter.stringFromDate(NSDate())
    }

    actual fun recentSevenDayCodes(): List<String> {
        val calendar = NSCalendar.currentCalendar
        val today = NSDate()
        return (6 downTo 0).map { daysAgo ->
            val targetDate = calendar.dateByAddingUnit(
                unit = NSCalendarUnitDay,
                value = -daysAgo.toLong(),
                toDate = today,
                options = 0u,
            ) ?: today
            when (calendar.component(NSCalendarUnitWeekday, fromDate = targetDate).toInt()) {
                7 -> "SAT"
                1 -> "SUN"
                2 -> "MON"
                3 -> "TUE"
                4 -> "WED"
                5 -> "THU"
                else -> "FRI"
            }
        }
    }

    actual fun requestPinWidget(style: WidgetStyle): Boolean = false

    actual suspend fun notifyWidgetsUpdated() {
        // iOS WidgetKit WidgetCenter.shared.reloadAllTimelines() hooks in here when iOS target is built.
    }
}
