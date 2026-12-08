package com.learnian.auth.data.repository

import com.learnian.auth.data.dto.AuthResponseDto
import com.learnian.auth.data.remote.AuthRemoteApi
import com.learnian.auth.domain.model.InvalidOtpException
import com.learnian.auth.domain.model.SsoAuthorization
import com.learnian.auth.domain.model.SsoProvider
import com.learnian.auth.domain.model.SsoRedirect
import com.learnian.auth.domain.model.UserSession
import com.learnian.auth.domain.repository.AuthRepository
import com.learnian.base.ResourceKey
import com.learnian.core.network.auth.AuthToken
import com.learnian.core.network.util.ApiHttpException

/**
 * Real auth repository backed by the Lurnian auth endpoints.
 *
 * Tokens are not handled here at all: [AuthRemoteApi] is the one place the pair
 * is stored, and the HTTP client attaches it from then on. This layer only maps
 * wire answers onto the domain, and the identity always comes from the backend
 * response — nothing here fabricates a session.
 */
class AuthRepositoryImpl(
    private val remoteApi: AuthRemoteApi,
) : AuthRepository {

    override val resourceKey: ResourceKey = ResourceKey("user_session")

    override suspend fun sendOtp(phoneNumber: String): Result<Unit> {
        return remoteApi.sendOtp(phoneNumber).map { }
    }

    override suspend fun verifyOtp(phoneNumber: String, code: String): Result<UserSession> {
        return remoteApi.verifyOtp(phoneNumber, code).fold(
            onSuccess = { response -> Result.success(response.toUserSession()) },
            onFailure = { error -> Result.failure(error.asOtpFailure()) },
        )
    }

    override suspend fun verifyPassword(phoneNumber: String, password: String): Result<UserSession> {
        return remoteApi.verifyPassword(phoneNumber, password).map { response ->
            response.toUserSession()
        }
    }

    override suspend fun currentUser(): Result<UserSession> {
        return remoteApi.currentUser().map { user ->
            UserSession(
                userId = user.id,
                phoneNumber = user.phoneNumber ?: user.phone.orEmpty(),
                isVerified = user.isVerified,
            )
        }
    }

    override suspend fun logout(): Result<Unit> {
        // The stored session is dropped inside the remote call, even when the
        // revoke fails: staying signed in after tapping logout is worse than a
        // stale server-side token.
        return remoteApi.logout()
    }

    override suspend fun refreshToken(refreshToken: String): Result<AuthToken> {
        return remoteApi.refreshToken(refreshToken).map { response ->
            AuthToken(
                accessToken = response.accessToken,
                // A backend that does not rotate keeps the current refresh token usable.
                refreshToken = response.refreshToken ?: refreshToken,
                tokenType = response.tokenType,
                expiresIn = response.expiresIn,
            )
        }
    }

    override suspend fun ssoAuthorize(
        provider: SsoProvider,
        redirectUri: String,
    ): Result<SsoAuthorization> {
        return remoteApi.ssoAuthorize(provider.wireName, redirectUri).map { response ->
            SsoAuthorization(
                provider = provider,
                authorizeUrl = response.authorizeUrl,
                codeVerifier = response.codeVerifier,
                state = response.state,
            )
        }
    }

    override suspend fun ssoCallback(
        provider: SsoProvider,
        redirectUri: String,
        redirect: SsoRedirect,
        authorization: SsoAuthorization,
    ): Result<UserSession> {
        return remoteApi.ssoCallback(provider.wireName, redirectUri, redirect, authorization)
            .map { response -> response.toUserSession() }
    }

    /**
     * A `4xx` from the verify endpoint means the code itself was rejected, not
     * that the stored session broke: surface it as [InvalidOtpException] so the
     * UI can say the code expired instead of blaming the network.
     */
    private fun Throwable.asOtpFailure(): Throwable {
        val status = (this as? ApiHttpException)?.statusCode
        return if (status == 400 || status == 401 || status == 422) {
            InvalidOtpException()
        } else {
            this
        }
    }

    private fun AuthResponseDto.toUserSession(): UserSession = UserSession(
        userId = user.id,
        phoneNumber = user.phoneNumber ?: user.phone.orEmpty(),
        isVerified = user.isVerified,
    )
}
