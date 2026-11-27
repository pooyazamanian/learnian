package com.learnian.core.ui.navigation

import androidx.compose.runtime.Composable

/**
 * Bridges the platform back gesture to the navigation stack.
 *
 * Android dispatches the system back press (button, predictive gesture) through the
 * activity's `OnBackPressedDispatcher`; iOS has no global back affordance,
 * so its actual is a no-op. Screens and the composition root call only this
 * composable and stay platform-free.
 *
 * @param enabled whether this handler consumes back while it is composed.
 * @param onBack invoked when the platform reports a back event.
 */
@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)