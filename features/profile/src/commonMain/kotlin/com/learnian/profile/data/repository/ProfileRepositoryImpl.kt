package com.learnian.profile.data.repository

import com.learnian.base.ResourceKey
import com.learnian.profile.data.mapper.toDomain
import com.learnian.profile.data.remote.ProfileRemoteApi
import com.learnian.profile.domain.model.UserProfile
import com.learnian.profile.domain.repository.ProfileRepository

/**
 * Remote-backed [ProfileRepository].
 *
 * The profile screen is not offline-first: when the backend cannot answer the
 * failure is surfaced to the ViewModel, which keeps the neutral placeholders.
 */
class ProfileRepositoryImpl(
    private val api: ProfileRemoteApi,
) : ProfileRepository {

    override val resourceKey: ResourceKey = ResourceKey("user_profile")

    override suspend fun getProfile(): Result<UserProfile> {
        return api.fetchProfile().map { it.toDomain() }
    }
}
