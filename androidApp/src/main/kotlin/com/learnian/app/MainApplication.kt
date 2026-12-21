package com.learnian.app

import android.app.Application
import com.google.firebase.Firebase
import com.google.firebase.messaging.messaging
import com.learnian.app.analytics.FirebaseAnalyticsProvider
import com.learnian.app.di.initKoin
import com.learnian.app.notification.PushTokenBridge
import com.learnian.core.system.analytics.Analytics
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        LurnianFirebaseMessagingService.ensurePushChannel(this)
        Analytics.setProviders(
            listOf(
                FirebaseAnalyticsProvider(),
                // Plug in or swap to AdTrace / Metrix here with zero feature-code changes:
                // AdTraceAnalyticsProvider(),
                // MetrixAnalyticsProvider(),
            ),
        )
        PushTokenBridge.registerPlatformHandlers(
            onTopicSubscription = { topic, subscribe ->
                if (subscribe) {
                    Firebase.messaging.subscribeToTopic(topic)
                } else {
                    Firebase.messaging.unsubscribeFromTopic(topic)
                }
            },
            onRefreshToken = {
                Firebase.messaging.token.addOnSuccessListener { token ->
                    PushTokenBridge.onNewToken(token)
                }
            },
        )
        initKoin {
            androidLogger()
            androidContext(this@MainApplication)
        }
        // Eagerly attach the push token rotation listener so even background onNewToken syncs.
        PushTokenBridge.initSync()
        Firebase.messaging.token.addOnSuccessListener { token ->
            PushTokenBridge.onNewToken(token)
        }
    }
}
