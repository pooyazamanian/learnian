package com.learnian.app.analytics

import com.learnian.core.system.analytics.Analytics
import com.learnian.core.system.analytics.AnalyticsEvent
import com.learnian.core.system.analytics.AnalyticsProvider
import com.learnian.core.system.analytics.AnalyticsUserProperty

/**
 * Swift-friendly bridge exported by the `Shared` framework so iOS can register
 * one or multiple analytics providers (Firebase, AdTrace, Metrix, etc.) into
 * the shared [Analytics] dispatcher without exposing Kotlin generics/collections
 * directly to Swift.
 */
object AnalyticsBridge {
    fun registerProvider(
        id: String,
        onScreen: (screenName: String, screenClass: String) -> Unit,
        onEvent: (name: String, params: Map<String, Any>) -> Unit,
        onUserId: (userId: String?) -> Unit,
        onUserProperty: (name: String, value: String?) -> Unit,
        onError: (message: String, context: Map<String, String>) -> Unit,
        onReset: () -> Unit,
    ) {
        Analytics.addProvider(
            object : AnalyticsProvider {
                override val id: String = id

                override fun logScreen(screenName: String, screenClass: String) {
                    onScreen(screenName, screenClass)
                }

                override fun logEvent(name: String, params: Map<String, Any>) {
                    onEvent(name, params)
                }

                override fun setUserId(userId: String?) {
                    onUserId(userId)
                }

                override fun setUserProperty(name: String, value: String?) {
                    onUserProperty(name, value)
                }

                override fun recordError(throwable: Throwable, context: Map<String, String>) {
                    onError(throwable.message ?: throwable.toString(), context)
                }

                override fun reset() {
                    onReset()
                }
            },
        )
    }

    fun removeProvider(id: String) {
        Analytics.removeProvider(id)
    }

    fun setInstallMetadata(storeChannel: String, installAbi: String) {
        Analytics.setUserProperty(AnalyticsUserProperty.STORE_CHANNEL, storeChannel)
        Analytics.setUserProperty(AnalyticsUserProperty.INSTALL_ABI, installAbi)
    }

    fun trackFirstInstall(storeChannel: String, installAbi: String) {
        Analytics.track(AnalyticsEvent.FirstInstall(storeChannel = storeChannel, installAbi = installAbi))
    }
}
