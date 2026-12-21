package com.learnian.core.network.notification

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Process-wide holder for the current FCM registration token and platform
 * topic/token callbacks so platform entry points (`androidApp`, `iosApp`) can
 * talk to [PushNotificationManager] without pulling Firebase into KMP modules.
 */
object PushTokenStore {
    const val BROADCAST_TOPIC = "all_users"

    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = _token.asStateFlow()

    private var topicHandler: ((topic: String, subscribe: Boolean) -> Unit)? = null
    private var refreshTokenHandler: (() -> Unit)? = null
    private var tokenListener: ((String) -> Unit)? = null

    fun registerPlatformHandlers(
        onTopicSubscription: (topic: String, subscribe: Boolean) -> Unit,
        onRefreshToken: () -> Unit,
    ) {
        topicHandler = onTopicSubscription
        refreshTokenHandler = onRefreshToken
    }

    fun setTokenListener(listener: (String) -> Unit) {
        tokenListener = listener
    }

    fun onNewToken(token: String) {
        val clean = token.trim()
        if (clean.length >= 10) {
            _token.value = clean
            tokenListener?.invoke(clean)
        }
    }

    fun setBroadcastSubscribed(subscribed: Boolean) {
        topicHandler?.invoke(BROADCAST_TOPIC, subscribed)
    }

    fun requestTokenRefresh() {
        refreshTokenHandler?.invoke()
    }
}
