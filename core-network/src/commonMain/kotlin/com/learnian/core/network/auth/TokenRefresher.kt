package com.learnian.core.network.auth

sealed interface RefreshResult {
    data class Success(val token: AuthToken) : RefreshResult

    /** The server explicitly rejected the refresh token (401/403) or none exists. */
    data object Rejected : RefreshResult

    /** Network unreachable, timeout, or 5xx: keep the stored session for offline use. */
    data object TransientError : RefreshResult
}

interface TokenRefresher {
    suspend fun refreshToken(currentToken: AuthToken): RefreshResult
}
