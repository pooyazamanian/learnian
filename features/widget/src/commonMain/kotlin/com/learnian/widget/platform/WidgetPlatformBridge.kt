package com.learnian.widget.platform

import com.learnian.widget.domain.model.WidgetStyle

/**
 * Platform bridge for home-screen widget clock helpers, pinning, and redraw broadcasts.
 */
expect class WidgetPlatformBridge {
    val isPinSupported: Boolean
    fun currentHourOfDay(): Int
    fun currentDateKey(): String
    fun recentSevenDayCodes(): List<String>
    fun requestPinWidget(style: WidgetStyle): Boolean
    suspend fun notifyWidgetsUpdated()
}
