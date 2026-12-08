package com.learnian.auth.data.remote

import com.learnian.auth.data.dto.AuthResponseDto
import com.learnian.auth.data.dto.CurrentUserDto
import com.learnian.auth.data.dto.OtpSendRequest
import com.learnian.auth.data.dto.OtpSentDto
import com.learnian.auth.data.dto.OtpVerifyRequest
import com.learnian.auth.data.dto.PasswordVerifyRequest
import com.learnian.auth.data.dto.RefreshTokenDto
import com.learnian.auth.data.dto.RefreshTokenRequest
import com.learnian.auth.data.dto.SsoAuthorizeDto
import com.learnian.auth.data.dto.SsoAuthorizeRequest
import com.learnian.auth.data.dto.SsoCallbackRequest
import com.learnian.auth.domain.model.SsoAuthorization
import com.learnian.auth.domain.model.SsoRedirect
import com.learnian.core.network.auth.AuthToken
import com.learnian.core.network.auth.TokenStorage
import com.learnian.core.network.config.AppConfig
import com.learnian.core.network.util.KtorClientWrapper
import com.learnian.core.network.util.networkCall

/**
 * Ktor implementation of the auth endpoints.
 *
 * Mirrors the other remote APIs: each call is bounded by
 * [AppConfig.API_TIMEOUT_MS] and failures surface as a [Result] so the caller
 * keeps control of the funnel state. The paths are relative because the client
 * already carries [AppConfig.currentBaseUrl].
 *
 * This is the only place the session pair is written: sign-in, rotation and
 * logout all land here, so the repository never touches stored tokens.
 */
class AuthRemoteApi(
    private val client: KtorClientWrapper,
    /** Carries no bearer plugin: `auth/refresh` must not trigger a refresh. */
    private val refreshClient: KtorClientWrapper = client,
    private val tokenStorage: TokenStorage,
) {

    suspend fun sendOtp(phoneNumber: String): kotlin.Result<OtpSentDto> = networkCall {
        client.post<OtpSentDto>(
            urlString = SEND_OTP_PATH,
            body = OtpSendRequest(phoneNumber = phoneNumber),
        )
    }

    suspend fun verifyOtp(phoneNumber: String, code: String): kotlin.Result<AuthResponseDto> = networkCall {
        client.post<AuthResponseDto>(
            urlString = VERIFY_OTP_PATH,
            body = OtpVerifyRequest(phoneNumber = phoneNumber, code = code),
        )
    }.onSuccess { it.rememberSession() }

    suspend fun verifyPassword(
        phoneNumber: String,
        password: String,
    ): kotlin.Result<AuthResponseDto> = networkCall {
        client.post<AuthResponseDto>(
            urlString = VERIFY_PASSWORD_PATH,
            body = PasswordVerifyRequest(phoneNumber = phoneNumber, password = password),
        )
    }.onSuccess { it.rememberSession() }

    suspend fun currentUser(): kotlin.Result<CurrentUserDto> = networkCall {
        client.get<CurrentUserDto>(urlString = ME_PATH)
    }

    suspend fun logout(): kotlin.Result<Unit> = networkCall {
        // No body is read: a 200 or 204 revoke both count as success.
        client.postUnit(urlString = LOGOUT_PATH)
    }.also { tokenStorage.clearToken() }

    suspend fun refreshToken(refreshToken: String): kotlin.Result<RefreshTokenDto> = networkCall {
        refreshClient.post<RefreshTokenDto>(
            urlString = REFRESH_PATH,
            body = RefreshTokenRequest(refreshToken = refreshToken),
        )
    }.onSuccess { response ->
        tokenStorage.saveToken(
            AuthToken(
                accessToken = response.accessToken,
                // A backend that does not rotate keeps the current refresh token usable.
                refreshToken = response.refreshToken ?: refreshToken,
                tokenType = response.tokenType,
                expiresIn = response.expiresIn,
            ),
        )
    }

    suspend fun ssoAuthorize(provider: String, redirectUri: String): kotlin.Result<SsoAuthorizeDto> = networkCall {
        client.post<SsoAuthorizeDto>(
            urlString = SSO_AUTHORIZE_PATH,
            body = SsoAuthorizeRequest(provider = provider, redirectUri = redirectUri),
        )
    }

    suspend fun ssoCallback(
        provider: String,
        redirectUri: String,
        redirect: SsoRedirect,
        authorization: SsoAuthorization,
    ): kotlin.Result<AuthResponseDto> = networkCall {
        client.post<AuthResponseDto>(
            urlString = SSO_CALLBACK_PATH,
            body = SsoCallbackRequest(
                provider = provider,
                redirectUri = redirectUri,
                code = redirect.code.orEmpty(),
                codeVerifier = authorization.codeVerifier,
                state = redirect.state.orEmpty(),
            ),
        )
    }.onSuccess { it.rememberSession() }

    /** Sign-in answers carry the pair the client attaches from then on. */
    private fun AuthResponseDto.rememberSession() {
        tokenStorage.saveToken(
            AuthToken(
                accessToken = accessToken,
                refreshToken = refreshToken,
                tokenType = tokenType,
                expiresIn = expiresIn,
            ),
        )
    }

    private companion object {
        const val SEND_OTP_PATH = "auth/otp/send"
        const val VERIFY_OTP_PATH = "auth/otp/verify"
        const val VERIFY_PASSWORD_PATH = "auth/password/verify"
        const val ME_PATH = "auth/me"
        const val LOGOUT_PATH = "auth/logout"
        const val REFRESH_PATH = "auth/refresh"
        const val SSO_AUTHORIZE_PATH = "auth/sso/authorize"
        const val SSO_CALLBACK_PATH = "auth/sso/callback"
    }
}