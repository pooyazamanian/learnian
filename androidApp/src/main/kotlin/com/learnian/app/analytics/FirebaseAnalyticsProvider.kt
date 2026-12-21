package com.learnian.app.analytics

import android.os.Bundle
import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import com.google.firebase.analytics.logEvent
import com.google.firebase.crashlytics.crashlytics
import com.learnian.core.system.analytics.AnalyticsProvider

/**
 * Firebase Analytics + Crashlytics implementation of [AnalyticsProvider].
 *
 * To switch to or run alongside AdTrace / Metrix / any other vendor, create a
 * sibling [AnalyticsProvider] implementation and pass it to
 * `Analytics.setProviders(...)` in [com.learnian.app.MainApplication].
 */
class FirebaseAnalyticsProvider : AnalyticsProvider {
    override val id: String = "firebase"

    override fun logScreen(screenName: String, screenClass: String) {
        Firebase.analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
            param(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            param(FirebaseAnalytics.Param.SCREEN_CLASS, screenClass)
        }
        Firebase.crashlytics.setCustomKey("last_screen", screenName)
    }

    override fun logEvent(name: String, params: Map<String, Any>) {
        val bundle = Bundle().apply {
            for ((key, value) in params) {
                when (value) {
                    is Long -> putLong(key, value)
                    is Int -> putLong(key, value.toLong())
                    is Double -> putDouble(key, value)
                    is Float -> putDouble(key, value.toDouble())
                    is Boolean -> putLong(key, if (value) 1L else 0L)
                    else -> putString(key, value.toString())
                }
            }
        }
        Firebase.analytics.logEvent(name, bundle)
        Firebase.crashlytics.log("event:$name")
    }

    override fun setUserId(userId: String?) {
        Firebase.analytics.setUserId(userId)
        Firebase.crashlytics.setUserId(userId.orEmpty())
    }

    override fun setUserProperty(name: String, value: String?) {
        Firebase.analytics.setUserProperty(name, value)
        Firebase.crashlytics.setCustomKey("prop_$name", value.orEmpty())
    }

    override fun recordError(throwable: Throwable, context: Map<String, String>) {
        val crashlytics = Firebase.crashlytics
        for ((k, v) in context) {
            crashlytics.setCustomKey(k, v)
        }
        crashlytics.recordException(throwable)
    }

    override fun reset() {
        Firebase.analytics.setUserId(null)
        Firebase.analytics.resetAnalyticsData()
        Firebase.crashlytics.setUserId("")
    }
}
