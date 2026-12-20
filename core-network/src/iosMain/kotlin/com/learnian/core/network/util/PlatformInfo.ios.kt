package com.learnian.core.network.util

import platform.Foundation.NSDate
import platform.Foundation.NSLocale
import platform.Foundation.preferredLanguages
import platform.Foundation.timeIntervalSince1970
import platform.UIKit.UIDevice

actual fun currentEpochMillis(): Long = (NSDate().timeIntervalSince1970 * 1000.0).toLong()
actual fun currentPlatformName(): String = "ios"
actual fun currentDeviceModel(): String = UIDevice.currentDevice.model
actual fun currentDeviceLanguage(): String =
    (NSLocale.preferredLanguages.firstOrNull() as? String)
        ?.substringBefore("-")
        ?.substringBefore("_")
        ?.lowercase()
        ?.ifBlank { "fa" }
        ?: "fa"
