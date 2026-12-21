package com.learnian.core.network

import com.learnian.core.network.auth.AuthEvent
import com.learnian.core.network.auth.AuthEventBus
import com.learnian.core.network.auth.RefreshResult
import com.learnian.core.network.auth.TokenRefresher
import com.learnian.core.network.auth.TokenStorage
import com.learnian.core.network.config.AppConfig
import com.learnian.core.network.performance.HttpPerformancePlugin
import com.learnian.core.network.util.BuildInfo
import com.learnian.core.network.util.RequestLanguageProvider
import com.learnian.core.network.util.currentDeviceLanguage
import com.learnian.core.network.util.currentDeviceModel
import com.learnian.core.network.util.currentPlatformName
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class HttpClientFactory(
    private val tokenStorage: TokenStorage,
    private val tokenRefresher: TokenRefresher? = null,
    private val buildInfo: BuildInfo? = null,
    private val languageProvider: RequestLanguageProvider? = null,
) {
    fun create(): HttpClient = build(attachesToken = true)

    /**
     * The same client without the bearer plugin. Only the auth feature needs it:
     * `auth/refresh` carries its own credential and must never be answered by
     * another refresh request.
     */
    fun createUnauthenticated(): HttpClient = build(attachesToken = false)

    private fun build(attachesToken: Boolean): HttpClient {
        return HttpClient {
            defaultRequest {
                url(AppConfig.currentBaseUrl)
                header(
                    HttpHeaders.AcceptLanguage,
                    languageProvider?.currentLanguage() ?: currentDeviceLanguage(),
                )
                header("X-Platform", currentPlatformName())
                header("X-Device-Model", currentDeviceModel())
                buildInfo?.let {
                    header("X-App-Version", it.versionName)
                    header("X-App-Build", it.versionCode.toString())
                }
            }

            install(HttpPerformancePlugin)

            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    prettyPrint = true
                    isLenient = true
                    encodeDefaults = true
                })
            }

            install(Logging) {
                level = LogLevel.ALL
                logger = object : Logger {
                    override fun log(message: String) {
                        println("[KtorClient] $message")
                    }
                }
            }

            // Network-level safety net: no request may hang forever, even if a
            // caller forgot its own withTimeout guard. Feature data sources
            // still apply the tighter AppConfig.API_TIMEOUT_MS budget.
            install(HttpTimeout) {
                connectTimeoutMillis = AppConfig.API_TIMEOUT_MS
                socketTimeoutMillis = AppConfig.API_TIMEOUT_MS
                requestTimeoutMillis = AppConfig.API_TIMEOUT_MS * 3
            }

            if (!attachesToken) return@HttpClient

            install(Auth) {
                bearer {
                    loadTokens {
                        val token = tokenStorage.getToken() ?: return@loadTokens null
                        BearerTokens(
                            accessToken = token.accessToken,
                            refreshToken = token.refreshToken ?: ""
                        )
                    }

                    refreshTokens {
                        val currentToken = tokenStorage.getToken() ?: run {
                            AuthEventBus.emit(AuthEvent.Unauthorized)
                            return@refreshTokens null
                        }

                        when (val result = tokenRefresher?.refreshToken(currentToken)) {
                            is RefreshResult.Success -> BearerTokens(
                                accessToken = result.token.accessToken,
                                refreshToken = result.token.refreshToken ?: "",
                            )

                            RefreshResult.Rejected -> {
                                tokenStorage.clearToken()
                                AuthEventBus.emit(AuthEvent.SessionExpired)
                                null
                            }

                            RefreshResult.TransientError, null -> {
                                // Backend is unreachable/5xx: keep the stored token so
                                // the user stays signed in and can read cached data.
                                null
                            }
                        }
                    }
                }
            }
        }
    }
}