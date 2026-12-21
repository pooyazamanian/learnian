package com.learnian.core.system.notification

import androidx.compose.runtime.Composable

expect class PushPermissionController {
    fun hasPermission(): Boolean
    fun requestPermission()
}

@Composable
expect fun rememberPushPermissionController(
    onPermissionResult: (Boolean) -> Unit,
): PushPermissionController
