package com.learnian.auth.domain.model

/**
 * Single sign-on providers Learnian can sign a user in with.
 *
 * [wireName] is the `provider` value of the backend `IdentityProvider` enum.
 */
enum class SsoProvider(val wireName: String) {
    GOOGLE("google"),
    APPLE("apple"),

    ;

    companion object {
        fun fromWireName(name: String): SsoProvider? =
            entries.firstOrNull { it.wireName.equals(name, ignoreCase = true) }
    }
}

/** The provider authorization page to show, plus the one-time values the exchange needs. */
data class SsoAuthorization(
    val provider: SsoProvider,
    val authorizeUrl: String,
    val codeVerifier: String,
    val state: String,
)

/** What the provider redirect carried back: a `code` on success, an `error` on failure. */
data class SsoRedirect(
    val code: String?,
    val state: String?,
    val error: String?,
) {
    companion object {
        /** Reads `?code=&state=` (or `?error=`) out of [url]. */
        fun fromUrl(url: String): SsoRedirect {
            val params = url.substringAfter('?', "")
                .substringBefore('#')
                .split('&')
                .filter { '=' in it }
                .associate { it.substringBefore('=') to it.substringAfter('=') }
            return SsoRedirect(
                code = params["code"],
                state = params["state"],
                error = params["error"],
            )
        }
    }
}