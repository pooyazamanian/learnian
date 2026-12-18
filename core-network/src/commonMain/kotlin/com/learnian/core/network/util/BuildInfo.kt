package com.learnian.core.network.util

import org.koin.core.module.Module

/**
 * Immutable build metadata read directly from the host platform binary
 * (`PackageInfo` on Android, `NSBundle` on iOS).
 */
data class BuildInfo(
    val versionName: String,
    val versionCode: Long,
)

expect val platformNetworkModule: Module
