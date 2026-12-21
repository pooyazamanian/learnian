package com.learnian.core.system.analytics

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * Multi-provider analytics dispatcher.
 *
 * Supports hot-swapping or running multiple backends in parallel (e.g. Firebase
 * + AdTrace + Metrix). Every provider call is isolated with `runCatching` so a
 * misbehaving or network-blocked SDK can never crash the app.
 */
object Analytics : AnalyticsClient {
    private val providersState = MutableStateFlow<List<AnalyticsProvider>>(emptyList())

    /** Replace all active providers in one call (e.g. switching Firebase -> AdTrace/Metrix). */
    fun setProviders(providers: List<AnalyticsProvider>) {
        providersState.value = providers.distinctBy { it.id }
    }

    /** Add or replace a provider by [AnalyticsProvider.id] (supports simultaneous multi-provider fan-out). */
    fun addProvider(provider: AnalyticsProvider) {
        providersState.update { current ->
            current.filterNot { it.id == provider.id } + provider
        }
    }

    /** Remove a provider by [AnalyticsProvider.id]. */
    fun removeProvider(providerId: String) {
        providersState.update { current ->
            current.filterNot { it.id == providerId }
        }
    }

    fun activeProviderIds(): List<String> = providersState.value.map { it.id }

    override fun track(event: AnalyticsEvent) {
        val cleanName = sanitizeName(event.name)
        val cleanParams = sanitizeParams(event.params)
        dispatch { it.logEvent(cleanName, cleanParams) }
    }

    override fun trackScreen(screenName: String, screenClass: String) {
        val cleanName = screenName.trim().take(MAX_STRING_VALUE_LEN).ifEmpty { "Unknown" }
        val cleanClass = screenClass.trim().take(MAX_STRING_VALUE_LEN).ifEmpty { cleanName }
        dispatch { it.logScreen(cleanName, cleanClass) }
    }

    override fun setUserId(userId: String?) {
        val clean = userId?.trim()?.takeIf { it.isNotEmpty() }
        dispatch { it.setUserId(clean) }
    }

    override fun setUserProperty(property: AnalyticsUserProperty, value: String?) {
        val clean = value?.trim()?.take(MAX_USER_PROPERTY_LEN)?.takeIf { it.isNotEmpty() }
        dispatch { it.setUserProperty(property.key, clean) }
    }

    override fun recordError(throwable: Throwable, context: Map<String, String>) {
        val cleanContext = context.entries.associate { (k, v) ->
            sanitizeName(k) to v.take(MAX_STRING_VALUE_LEN)
        }
        dispatch { it.recordError(throwable, cleanContext) }
    }

    override fun reset() {
        dispatch { it.reset() }
    }

    private inline fun dispatch(action: (AnalyticsProvider) -> Unit) {
        for (provider in providersState.value) {
            runCatching { action(provider) }
        }
    }

    private fun sanitizeName(raw: String): String =
        raw.trim().lowercase().replace(NON_IDENTIFIER_REGEX, "_").take(MAX_NAME_LEN)

    private fun sanitizeParams(raw: Map<String, Any?>): Map<String, Any> {
        if (raw.isEmpty()) return emptyMap()
        val out = LinkedHashMap<String, Any>(raw.size)
        for ((key, value) in raw) {
            if (value == null) continue
            val cleanKey = sanitizeName(key)
            if (cleanKey.isEmpty()) continue
            val cleanValue: Any = when (value) {
                is Boolean, is Int, is Long, is Float, is Double -> value
                is String -> value.trim().take(MAX_STRING_VALUE_LEN)
                else -> value.toString().trim().take(MAX_STRING_VALUE_LEN)
            }
            out[cleanKey] = cleanValue
        }
        return out
    }

    private val NON_IDENTIFIER_REGEX = Regex("[^a-z0-9_]")
    private const val MAX_NAME_LEN = 40
    private const val MAX_STRING_VALUE_LEN = 100
    private const val MAX_USER_PROPERTY_LEN = 36
}
