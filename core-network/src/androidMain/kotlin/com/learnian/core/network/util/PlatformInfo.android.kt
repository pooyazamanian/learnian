package com.learnian.core.network.util

import android.os.Build

actual fun currentEpochMillis(): Long = System.currentTimeMillis()
actual fun currentPlatformName(): String = "android"
actual fun currentDeviceModel(): String = "${Build.MANUFACTURER} ${Build.MODEL}".trim()
