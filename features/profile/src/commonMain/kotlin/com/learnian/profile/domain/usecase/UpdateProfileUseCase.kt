package com.learnian.profile.domain.usecase

import com.learnian.base.BaseUseCase
import com.learnian.profile.domain.model.ProfilePatch
import com.learnian.profile.domain.model.UserProfile
import com.learnian.profile.domain.repository.ProfileRepository

/**
 * Validates and normalizes editable profile fields before sending `PATCH profile/me`.
 */
class UpdateProfileUseCase(
    private val repository: ProfileRepository,
) : BaseUseCase<ProfilePatch, Result<UserProfile>> {

    override suspend fun invoke(params: ProfilePatch): Result<UserProfile> {
        val displayName = params.displayName?.trim()
        if (displayName != null && displayName.length !in 1..MAX_DISPLAY_NAME) {
            return Result.failure(IllegalArgumentException("Invalid display name length"))
        }

        val username = params.username?.trim()?.lowercase()
        if (username != null && !USERNAME_REGEX.matches(username)) {
            return Result.failure(IllegalArgumentException("Invalid username format"))
        }

        val bio = params.bio?.trim()
        if (bio != null && bio.length > MAX_BIO) {
            return Result.failure(IllegalArgumentException("Bio is too long"))
        }

        val cefrLevel = params.cefrLevel?.trim()?.lowercase()
        if (cefrLevel != null && cefrLevel !in VALID_CEFR_LEVELS) {
            return Result.failure(IllegalArgumentException("Invalid CEFR level"))
        }

        val normalized = ProfilePatch(
            displayName = displayName,
            username = username,
            bio = bio,
            cefrLevel = cefrLevel,
        )
        return repository.updateProfile(normalized)
    }

    private companion object {
        const val MAX_DISPLAY_NAME = 64
        const val MAX_BIO = 280
        val USERNAME_REGEX = Regex("^[a-z0-9_]{3,32}$")
        val VALID_CEFR_LEVELS = setOf("a1", "a2", "b1", "b2", "c1", "c2")
    }
}
