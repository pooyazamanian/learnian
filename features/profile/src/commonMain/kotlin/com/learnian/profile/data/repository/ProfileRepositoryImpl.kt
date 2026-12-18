package com.learnian.profile.data.repository

import com.learnian.base.ResourceKey
import com.learnian.core.database.me.MeLocalSource
import com.learnian.profile.data.mapper.hasProfile
import com.learnian.profile.data.mapper.toDomain
import com.learnian.profile.data.remote.ProfileRemoteApi
import com.learnian.profile.domain.model.ProfilePatch
import com.learnian.profile.domain.model.ReferralInfo
import com.learnian.profile.domain.model.UserProfile
import com.learnian.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

//
// * Offline-first [ProfileRepository] backed by `GET users/me`, `PATCH profile/me`
// * and `/api/billing/*`.
// *
// * Emits the cached `Me` row first when available so the header renders immediately,
// * then always emits the fresh `GET users/me` snapshot (including live plan status
// * and formatted CEFR level) and updates local SQLite storage.

class ProfileRepositoryImpl(
    private val api: ProfileRemoteApi,
    private val meLocalSource: MeLocalSource,
) : ProfileRepository {

    override val resourceKey: ResourceKey = ResourceKey("user_profile")

    override fun getProfile(): Flow<UserProfile> = flow {
        val cached = meLocalSource.read()?.takeIf { it.hasProfile() }?.toDomain()
        if (cached != null) {
            emit(cached)
        }

        val remote = api.fetchUserMe().getOrElse { error ->
            if (cached == null) throw error
            return@flow
        }

        meLocalSource.saveProfile(
            username = remote.username,
            displayName = remote.displayName,
            avatarUrl = remote.avatarUrl,
            cefrLevel = remote.cefrLevel,
            levelSource = remote.levelSource,
            countryCode = remote.countryCode,
            bio = remote.bio,
        )
        emit(remote.toDomain())
    }

    override suspend fun updateProfile(patch: ProfilePatch): Result<UserProfile> {
        return api.updateProfile(patch).map { updated ->
            meLocalSource.saveProfile(
                username = updated.username,
                displayName = updated.displayName,
                avatarUrl = updated.avatarUrl,
                cefrLevel = updated.cefrLevel,
                levelSource = updated.levelSource,
                countryCode = updated.countryCode,
                bio = updated.bio,
            )
            // Re-fetch users/me so level_label and plan stay in sync; fall back to patch response.
            api.fetchUserMe().getOrNull()?.toDomain() ?: updated.toDomain()
        }
    }

    override suspend fun getReferral(): Result<ReferralInfo> {
        return api.fetchMyReferral().map { it.toDomain() }
    }

    override suspend fun redeemDiscount(code: String): Result<Unit> {
        return api.redeemDiscount(code)
    }

    override suspend fun applyReferral(code: String): Result<Unit> {
        return api.applyReferral(code)
    }
}
