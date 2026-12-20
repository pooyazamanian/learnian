package com.learnian.core.network.util

import android.os.Build
import java.util.Locale

actual fun currentEpochMillis(): Long = System.currentTimeMillis()
actual fun currentPlatformName(): String = "android"
actual fun currentDeviceModel(): String = "${Build.MANUFACTURER} ${Build.MODEL}".trim()
actual fun currentDeviceLanguage(): String =
    Locale.getDefault().language.lowercase().ifBlank { "fa" }
