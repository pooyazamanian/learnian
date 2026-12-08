package com.learnian.profile.data.repository

import com.learnian.base.ResourceKey
import com.learnian.core.database.me.MeLocalSource
import com.learnian.profile.data.mapper.hasProfile
import com.learnian.profile.data.mapper.toDomain
import com.learnian.profile.data.remote.ProfileRemoteApi
import com.learnian.profile.domain.model.UserProfile
import com.learnian.profile.domain.repository.ProfileRepository

/**
 * Cache-backed [ProfileRepository].
 *
 * The server answer owns the cache: a successful `GET profile/me` overwrites the
 * profile columns of the local `Me` row, so a reload renders the last synced
 * header instead of falling back to placeholders when the network is gone.
 */
class ProfileRepositoryImpl(
    private val api: ProfileRemoteApi,
    private val meLocalSource: MeLocalSource,
) : ProfileRepository {

    override val resourceKey: ResourceKey = ResourceKey("user_profile")

    override suspend fun getProfile(): Result<UserProfile> {
        return api.fetchProfile().fold(
            onSuccess = { dto ->
                meLocalSource.saveProfile(
                    username = dto.username,
                    displayName = dto.displayName,
                    avatarUrl = dto.avatarUrl,
                    cefrLevel = dto.cefrLevel,
                    levelSource = dto.levelSource,
                    countryCode = dto.countryCode,
                    bio = dto.bio,
                )
                Result.success(dto.toDomain())
            },
            onFailure = { error ->
                // Offline: keep the last synced profile, and only surface the
                // failure when there is genuinely nothing to show.
                val cached = meLocalSource.read()?.takeIf { it.hasProfile() }?.toDomain()
                if (cached != null) Result.success(cached) else Result.failure(error)
            },
        )
    }
}