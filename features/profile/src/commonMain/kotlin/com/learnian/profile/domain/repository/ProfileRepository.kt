package com.learnian.profile.domain.repository

import com.learnian.base.BaseRepository
import com.learnian.profile.domain.model.UserProfile

interface ProfileRepository : BaseRepository<UserProfile> {
    /** The caller's own profile; a failure keeps the header on its placeholders. */
    suspend fun getProfile(): Result<UserProfile>
}
