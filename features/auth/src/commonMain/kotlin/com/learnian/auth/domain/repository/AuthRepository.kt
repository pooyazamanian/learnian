package com.learnian.auth.domain.repository

import com.learnian.auth.domain.model.SsoAuthorization
import com.learnian.auth.domain.model.SsoProvider
import com.learnian.auth.domain.model.SsoRedirect
import com.learnian.auth.domain.model.UserSession
import com.learnian.core.network.auth.AuthToken
import com.learnian.base.BaseRepository

/**
 * Domain repository contract for Authentication, OTP verification, and Session management.
 */
interface AuthRepository : BaseRepository<UserSession> {
    suspend fun sendOtp(phoneNumber: String): Result<Unit>
    suspend fun verifyOtp(phoneNumber: String, code: String): Result<UserSession>
    suspend fun verifyPassword(phoneNumber: String, password: String): Result<UserSession>

    /** Restore the signed-in identity from the stored access token. */
    suspend fun currentUser(): Result<UserSession>

    /** Revoke the current session on the backend and drop the local tokens. */
    suspend fun logout(): Result<Unit>

    /** Exchange a refresh token for a new pair (the old one is single-use). */
    suspend fun refreshToken(refreshToken: String): Result<AuthToken>

    /** URL to open in the browser for [provider]; the backend owns the client id and PKCE. */
    suspend fun ssoAuthorize(provider: SsoProvider, redirectUri: String): Result<SsoAuthorization>

    /** Exchange the redirect the browser landed on for a session (stored like an OTP sign-in). */
    suspend fun ssoCallback(
        provider: SsoProvider,
        redirectUri: String,
        redirect: SsoRedirect,
        authorization: SsoAuthorization,
    ): Result<UserSession>
}
