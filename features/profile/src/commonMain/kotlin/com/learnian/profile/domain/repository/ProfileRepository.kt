package com.learnian.profile.domain.repository

import com.learnian.base.BaseRepository
import com.learnian.profile.domain.model.ProfilePatch
import com.learnian.profile.domain.model.ReferralInfo
import com.learnian.profile.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository : BaseRepository<UserProfile> {
    fun getProfile(): Flow<UserProfile>
    suspend fun updateProfile(patch: ProfilePatch): Result<UserProfile>
    suspend fun getReferral(): Result<ReferralInfo>
    suspend fun redeemDiscount(code: String): Result<Unit>
    suspend fun applyReferral(code: String): Result<Unit>
}
