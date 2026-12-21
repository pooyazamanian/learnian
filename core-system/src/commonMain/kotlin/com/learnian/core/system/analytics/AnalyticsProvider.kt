package com.learnian.core.system.analytics

/**
 * Provider-agnostic analytics sink.
 *
 * Implement this interface once per vendor (Firebase, AdTrace, Metrix, PostHog,
 * custom HTTP collector, etc.) and register it with [Analytics.addProvider] or
 * [Analytics.setProviders]. Feature modules never import any vendor SDK.
 */
interface AnalyticsProvider {
    /** Stable identifier used for deduplication and hot-swapping (e.g. "firebase", "adtrace", "metrix"). */
    val id: String

    fun logScreen(screenName: String, screenClass: String)

    fun logEvent(name: String, params: Map<String, Any>)

    fun setUserId(userId: String?)

    fun setUserProperty(name: String, value: String?)

    fun recordError(throwable: Throwable, context: Map<String, String> = emptyMap())

    fun reset()
}

/**
 * Consumer-facing analytics contract used by ViewModels and screens.
 * Passing this as a default parameter (`analytics: AnalyticsClient = Analytics`)
 * keeps feature code decoupled and trivially unit-testable.
 */
interface AnalyticsClient {
    fun track(event: AnalyticsEvent)

    fun trackScreen(screenName: String, screenClass: String = screenName)

    fun setUserId(userId: String?)

    fun setUserProperty(property: AnalyticsUserProperty, value: String?)

    fun recordError(throwable: Throwable, context: Map<String, String> = emptyMap())

    fun reset()
}
