package com.learnian.auth.domain.usecase

import com.learnian.auth.domain.model.UserSession
import com.learnian.auth.domain.repository.AuthRepository
import com.learnian.base.BaseNoParamsUseCase
import com.learnian.core.network.auth.TokenStorage

/**
 * Decide whether the app can skip the auth funnel on launch.
 *
 * A stored access token is validated against the backend's current-user
 * endpoint: only a token the server still accepts restores a session. An
 * absent token short-circuits without a network call; an unusable token fails
 * the check and the caller sends the user to sign in (the network layer will
 * already have cleared it).
 */
class RestoreSessionUseCase(
    private val authRepository: AuthRepository,
    private val tokenStorage: TokenStorage,
) : BaseNoParamsUseCase<UserSession?> {

    override suspend fun invoke(): UserSession? {
        if (tokenStorage.getToken() == null) return null
        return authRepository.currentUser().getOrNull()
    }
}
