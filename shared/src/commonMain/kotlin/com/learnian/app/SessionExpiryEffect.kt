package com.learnian.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import com.learnian.core.network.auth.AuthEvent
import com.learnian.core.network.auth.AuthEventBus

/**
 * Bridges terminal authentication events from `:core-network` to the composition root.
 *
 * The network layer never navigates: when a request comes back `401` and the refresh flow
 * cannot recover the session, `HttpClientFactory` clears the stored token and emits
 * [AuthEvent.SessionExpired] (or [AuthEvent.Unauthorized] when there was no token at all).
 * Without a listener the app would keep rendering the signed-in UI with no credentials,
 * so every request would fail silently. This effect hands each event to [onExpired], where
 * `App()` hard-resets navigation to the auth funnel.
 *
 * Events are delivered once per emission (the bus is a `SharedFlow` without replay), and
 * [onExpired] always sees the latest callback thanks to [rememberUpdatedState].
 */
@Composable
fun SessionExpiryEffect(onExpired: () -> Unit) {
    val currentOnExpired = rememberUpdatedState(onExpired)

    LaunchedEffect(Unit) {
        AuthEventBus.events.collect { event ->
            when (event) {
                AuthEvent.Unauthorized, AuthEvent.SessionExpired -> currentOnExpired.value()
            }
        }
    }
}