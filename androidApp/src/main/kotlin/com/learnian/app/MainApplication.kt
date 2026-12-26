package com.learnian.app

import android.app.Application
import android.os.Build
import com.google.firebase.Firebase
import com.google.firebase.messaging.messaging
import com.learnian.app.analytics.FirebaseAnalyticsProvider
import com.learnian.app.di.initKoin
import com.learnian.app.notification.PushTokenBridge
import com.learnian.core.system.analytics.Analytics
import com.learnian.core.system.analytics.AnalyticsEvent
import com.learnian.core.system.analytics.AnalyticsUserProperty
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
        val storeChannel = BuildConfig.STORE_CHANNEL
        val primaryAbi = Build.SUPPORTED_ABIS.firstOrNull().orEmpty().ifBlank { "unknown" }
        Analytics.setUserProperty(AnalyticsUserProperty.STORE_CHANNEL, storeChannel)
        Analytics.setUserProperty(AnalyticsUserProperty.INSTALL_ABI, primaryAbi)
        val prefs = getSharedPreferences("lurnian_analytics_meta", MODE_PRIVATE)
        if (!prefs.getBoolean("first_install_logged", false)) {
            prefs.edit().putBoolean("first_install_logged", true).apply()
            Analytics.track(
                AnalyticsEvent.FirstInstall(
                    storeChannel = storeChannel,
                    installAbi = primaryAbi,
                ),
            )
        }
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
