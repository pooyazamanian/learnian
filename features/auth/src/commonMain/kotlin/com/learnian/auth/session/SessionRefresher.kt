package com.learnian.auth.session

import com.learnian.auth.domain.repository.AuthRepository
import com.learnian.core.network.auth.AuthToken
import com.learnian.core.network.auth.TokenRefresher
import com.learnian.core.network.auth.TokenStorage
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Rotates the stored session when a request comes back `401`.
 *
 * The call is an ordinary [AuthRepository.refreshToken], so it goes through the
 * same client, timeout and logging as every other auth call. It is issued on
 * the client without the bearer plugin, so a rejected refresh ends the session
 * instead of starting another refresh.
 *
 * Requests that fail together share one in-flight refresh: the backend treats a
 * reused refresh token as a stolen one and revokes the whole session.
 */
class SessionRefresher(
    // Resolved on demand: the repository needs the client that asks for this
    // refresher, so a constructor field would close a Koin cycle.
    private val authRepository: () -> AuthRepository,
    private val tokenStorage: TokenStorage,
) : TokenRefresher {

    private val lock = Mutex()

    override suspend fun refreshToken(currentToken: AuthToken): AuthToken? = lock.withLock {
        // Another request may already have rotated the pair while this one waited.
        val stored = tokenStorage.getToken()
        if (stored != null && stored.accessToken != currentToken.accessToken) return stored

        val refreshToken = currentToken.refreshToken
        if (refreshToken.isNullOrBlank()) {
            println("[Auth] refresh skipped - no refresh token stored")
            return null
        }

        authRepository().refreshToken(refreshToken).fold(
            onSuccess = { token ->
                println("[Auth] session refreshed")
                token
            },
            onFailure = { error ->
                println("[Auth] refresh failed - ${error.message}")
                null
            },
        )
    }
}