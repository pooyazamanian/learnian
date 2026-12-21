package com.learnian.app

import android.app.Application
import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import com.google.firebase.analytics.logEvent
import com.google.firebase.messaging.messaging
import com.learnian.app.analytics.ScreenTracker
import com.learnian.app.di.initKoin
import com.learnian.app.notification.PushTokenBridge
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        LurnianFirebaseMessagingService.ensurePushChannel(this)
        ScreenTracker.register { screenName, screenClass ->
            Firebase.analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
                param(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
                param(FirebaseAnalytics.Param.SCREEN_CLASS, screenClass)
            }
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
