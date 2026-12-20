package com.learnian.widget.platform

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.glance.appwidget.updateAll
import com.learnian.widget.android.LearnianMascotGlanceWidget
import com.learnian.widget.android.LearnianMascotWidgetReceiver
import com.learnian.widget.android.LearnianWeeklyGlanceWidget
import com.learnian.widget.android.LearnianWeeklyWidgetReceiver
import com.learnian.widget.domain.model.WidgetStyle
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

actual class WidgetPlatformBridge(
    private val context: Context,
) {
    actual val isPinSupported: Boolean
        get() = AppWidgetManager.getInstance(context).isRequestPinAppWidgetSupported

    actual fun currentHourOfDay(): Int =
        Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

    actual fun currentDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    actual fun recentSevenDayCodes(): List<String> {
        val cal = Calendar.getInstance()
        return (6 downTo 0).map { daysAgo ->
            val dayCal = (cal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, -daysAgo)
            }
            when (dayCal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.SATURDAY -> "SAT"
                Calendar.SUNDAY -> "SUN"
                Calendar.MONDAY -> "MON"
                Calendar.TUESDAY -> "TUE"
                Calendar.WEDNESDAY -> "WED"
                Calendar.THURSDAY -> "THU"
                else -> "FRI"
            }
        }
    }

    actual fun requestPinWidget(style: WidgetStyle): Boolean {
        val manager = AppWidgetManager.getInstance(context)
        if (!manager.isRequestPinAppWidgetSupported) return false
        val providerClass = when (style) {
            WidgetStyle.COMPACT -> LearnianMascotWidgetReceiver::class.java
            WidgetStyle.WEEKLY -> LearnianWeeklyWidgetReceiver::class.java
        }
        return runCatching {
            manager.requestPinAppWidget(ComponentName(context, providerClass), null, null)
        }.getOrDefault(false)
    }

    actual suspend fun notifyWidgetsUpdated() {
        runCatching { LearnianMascotGlanceWidget().updateAll(context) }
        runCatching { LearnianWeeklyGlanceWidget().updateAll(context) }
    }
}
