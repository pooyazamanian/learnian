package com.learnian.core.ui.navigation

import androidx.compose.runtime.Composable

/**
 * iOS has no system back button: navigation stays explicit through in-app headers,
 * and interactive edge-swipe dismissal belongs to the native container, so this
 * actual is a no-op that keeps the shared `expect` contract compilable.
 */
@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // No platform back event to intercept on iOS.
}