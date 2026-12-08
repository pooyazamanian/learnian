package com.learnian.profile.domain.repository

import com.learnian.base.BaseRepository
import com.learnian.profile.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository : BaseRepository<UserProfile> {

    /**
     * The caller's own profile.
     *
     * Emits what is already known first, then the server answer only when it
     * is actually different, and completes. A failure surfaces only when there
     * was nothing to emit at all, so a screen with known data never sees one.
     */
    fun getProfile(): Flow<UserProfile>
}