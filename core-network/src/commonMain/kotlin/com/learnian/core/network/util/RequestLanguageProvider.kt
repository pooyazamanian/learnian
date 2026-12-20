package com.learnian.core.network.util

import com.learnian.core.datastore.SettingsWrapper
import com.learnian.core.datastore.repository.SettingsKeys

/**
 * Resolves the active ISO language code (`fa`, `en`, ...) for HTTP `Accept-Language`
 * headers and locale-scoped HTTP caching.
 *
 * Uses the user's explicit in-app language preference when saved, falling back to
 * the real OS/device locale so requests always match the visible UI language.
 */
class RequestLanguageProvider(
    private val settings: SettingsWrapper,
) {
    fun currentLanguage(): String {
        val saved = settings.getString(SettingsKeys.KEY_LANGUAGE)
            ?.trim()
            ?.lowercase()
            ?.takeIf { it.isNotBlank() }
        return saved ?: currentDeviceLanguage()
    }
}
