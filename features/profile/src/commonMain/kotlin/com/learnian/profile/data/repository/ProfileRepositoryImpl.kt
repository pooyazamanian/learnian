package com.learnian.profile.data.repository

import com.learnian.base.ResourceKey
import com.learnian.core.database.me.MeLocalSource
import com.learnian.profile.data.mapper.hasProfile
import com.learnian.profile.data.mapper.toDomain
import com.learnian.profile.data.remote.ProfileRemoteApi
import com.learnian.profile.domain.model.UserProfile
import com.learnian.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow

/**
 * Offline-first [ProfileRepository].
 *
 * [BaseRepository.cachedFirst] owns the whole order of events: the stored row
 * first, the server answer only when the local write actually needed one, and
 * then completion. This class only says where the data lives and how to map it.
 */
class ProfileRepositoryImpl(
    private val api: ProfileRemoteApi,
    private val meLocalSource: MeLocalSource,
) : ProfileRepository {

    override val resourceKey: ResourceKey = ResourceKey("user_profile")

    override fun getProfile(): Flow<UserProfile> = cachedFirst(
        cached = { meLocalSource.read()?.takeIf { it.hasProfile() }?.toDomain() },
        fetch = { api.fetchProfile() },
        save = { dto ->
            meLocalSource.saveProfile(
                username = dto.username,
                displayName = dto.displayName,
                avatarUrl = dto.avatarUrl,
                cefrLevel = dto.cefrLevel,
                levelSource = dto.levelSource,
                countryCode = dto.countryCode,
                bio = dto.bio,
            )
        },
        map = { dto -> dto.toDomain() },
    )
}