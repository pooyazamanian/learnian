package com.learnian.auth.domain.usecase

import com.learnian.auth.domain.model.UserSession
import com.learnian.auth.domain.repository.AuthRepository
import com.learnian.base.BaseNoParamsUseCase
import com.learnian.core.database.me.MeLocalSource
import com.learnian.core.network.auth.TokenStorage
import com.learnian.core.network.util.ApiHttpException
import com.learnian.core.network.util.HttpCacheStore
import com.learnian.core.network.util.currentEpochMillis

/**
 * Decide whether the app can skip the auth funnel on launch.
 *
 * - No stored token -> return `null` (go to Auth).
 * - Server accepts token -> return the live/cached [UserSession].
 * - Server explicitly rejects token (`401`/`403`) -> wipe local session & return `null`.
 * - Backend unreachable / timeout / `5xx`:
 *   - If offline for more than 30 days since the last server contact -> wipe token,
 *     SQLite `HttpCache`, and `Me` row, then return `null` (sign out).
 *   - Otherwise -> return an offline [UserSession] so cached data remains usable.
 */
class RestoreSessionUseCase(
    private val authRepository: AuthRepository,
    private val tokenStorage: TokenStorage,
    private val httpCacheStore: HttpCacheStore,
    private val meLocalSource: MeLocalSource,
) : BaseNoParamsUseCase<UserSession?> {

    override suspend fun invoke(): UserSession? {
        if (tokenStorage.getToken() == null) return null
        return authRepository.currentUser().fold(
            onSuccess = { it },
            onFailure = { error ->
                val status = (error as? ApiHttpException)?.statusCode
                if (status == 401 || status == 403 || tokenStorage.getToken() == null) {
                    wipeLocalData()
                    return null
                }

                val lastOnline = httpCacheStore.getLastOnlineMs()
                val expiredOffline = lastOnline != null &&
                    (currentEpochMillis() - lastOnline) > MAX_OFFLINE_DURATION_MS
                if (expiredOffline) {
                    wipeLocalData()
                    null
                } else {
                    UserSession()
                }
            },
        )
    }

    private suspend fun wipeLocalData() {
        tokenStorage.clearToken()
        runCatching { httpCacheStore.clear() }
        runCatching { meLocalSource.clear() }
    }

    private companion object {
        const val MAX_OFFLINE_DURATION_MS: Long = 30L * 24L * 60L * 60L * 1000L
    }
}
