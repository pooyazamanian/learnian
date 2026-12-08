package com.learnian.profile.data.remote

import com.learnian.core.network.config.AppConfig
import com.learnian.core.network.util.KtorClientWrapper
import com.learnian.core.network.util.networkCall
import com.learnian.profile.data.dto.ProfileDto

/**
 * Remote data source for the profile header.
 *
 * Endpoint (relative to [AppConfig.currentBaseUrl]):
 * - `GET profile/me` → the caller's own profile
 *
 * Bounded by [AppConfig.API_TIMEOUT_MS] so an unreachable backend leaves the
 * header on its neutral defaults instead of blocking the screen.
 */
class ProfileRemoteApi(
    private val client: KtorClientWrapper,
) {

    suspend fun fetchProfile(): kotlin.Result<ProfileDto> {
        return networkCall { client.get<ProfileDto>(urlString = ME_PATH) }
    }

    private companion object {
        const val ME_PATH = "profile/me"
    }
}
