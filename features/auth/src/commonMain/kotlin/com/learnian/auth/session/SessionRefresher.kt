package com.learnian.auth.session

import com.learnian.auth.domain.repository.AuthRepository
import com.learnian.core.network.auth.AuthToken
import com.learnian.core.network.auth.RefreshResult
import com.learnian.core.network.auth.TokenRefresher
import com.learnian.core.network.auth.TokenStorage
import com.learnian.core.network.util.ApiHttpException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Rotates the stored session when a request comes back `401`.
 *
 * Only an explicit auth rejection (`401`/`403`) or missing refresh token ends the
 * session. Network failures, timeouts, and `5xx` responses return
 * [RefreshResult.TransientError] so the learner stays signed in offline.
 */
class SessionRefresher(
    private val authRepository: () -> AuthRepository,
    private val tokenStorage: TokenStorage,
) : TokenRefresher {

    private val lock = Mutex()

    override suspend fun refreshToken(currentToken: AuthToken): RefreshResult = lock.withLock {
        val stored = tokenStorage.getToken()
        if (stored != null && stored.accessToken != currentToken.accessToken) {
            return RefreshResult.Success(stored)
        }

        val refreshToken = currentToken.refreshToken
        if (refreshToken.isNullOrBlank()) {
            println("[Auth] refresh skipped - no refresh token stored")
            return RefreshResult.Rejected
        }

        authRepository().refreshToken(refreshToken).fold(
            onSuccess = { token ->
                println("[Auth] session refreshed")
                RefreshResult.Success(token)
            },
            onFailure = { error ->
                val status = (error as? ApiHttpException)?.statusCode
                if (status == 401 || status == 403) {
                    println("[Auth] refresh rejected (HTTP $status)")
                    RefreshResult.Rejected
                } else {
                    println("[Auth] refresh transient failure - ${error.message}")
                    RefreshResult.TransientError
                }
            },
        )
    }
}
