package com.learnian.app.notification

import com.learnian.core.network.notification.PushNotificationManager
import com.learnian.core.network.notification.PushTokenStore
import kotlinx.coroutines.flow.StateFlow
import org.koin.mp.KoinPlatform

/**
 * Thin facade exported by the `Shared` framework so Android and iOS entry
 * points can feed FCM tokens and topic/refresh hooks into [PushTokenStore].
 */
object PushTokenBridge {
    const val BROADCAST_TOPIC = PushTokenStore.BROADCAST_TOPIC

    val token: StateFlow<String?> = PushTokenStore.token

    /** Eagerly binds [PushNotificationManager] so background token rotations sync immediately. */
    fun initSync() {
        runCatching { KoinPlatform.getKoin().get<PushNotificationManager>() }
    }

    fun registerPlatformHandlers(
        onTopicSubscription: (topic: String, subscribe: Boolean) -> Unit,
        onRefreshToken: () -> Unit,
    ) {
        PushTokenStore.registerPlatformHandlers(
            onTopicSubscription = onTopicSubscription,
            onRefreshToken = onRefreshToken,
        )
    }

    fun onNewToken(token: String) {
        PushTokenStore.onNewToken(token)
    }
}
