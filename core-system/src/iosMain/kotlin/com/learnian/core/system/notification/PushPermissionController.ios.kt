package com.learnian.core.system.notification

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIApplication
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

actual class PushPermissionController(
    private val onResult: (Boolean) -> Unit,
) {
    actual fun hasPermission(): Boolean = false

    actual fun requestPermission() {
        val options = UNAuthorizationOptionAlert or
            UNAuthorizationOptionSound or
            UNAuthorizationOptionBadge
        UNUserNotificationCenter.currentNotificationCenter()
            .requestAuthorizationWithOptions(options) { granted, _ ->
                dispatch_async(dispatch_get_main_queue()) {
                    if (granted) {
                        UIApplication.sharedApplication.registerForRemoteNotifications()
                    }
                    onResult(granted)
                }
            }
    }
}

@Composable
actual fun rememberPushPermissionController(
    onPermissionResult: (Boolean) -> Unit,
): PushPermissionController = remember(onPermissionResult) {
    PushPermissionController(onResult = onPermissionResult)
}
