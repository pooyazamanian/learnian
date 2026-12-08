package com.learnian.core.database.me

import com.learnian.core.database.AppDatabase
import com.learnian.core.database.Me
import com.learnian.core.database.cache.writeIfChanged

/**
 * The single stored row describing the signed-in learner.
 *
 * Writes are column-scoped: `auth/me` owns the identity columns and `profile/me`
 * owns the profile columns, so a stale answer from one endpoint can never erase
 * what the other one saved. Each writer also compares first, so a repeated
 * answer does not touch the database at all.
 */
class MeLocalSource(private val database: AppDatabase) {

    fun read(): Me? = database.meQueries.selectMe().executeAsOneOrNull()

    fun saveIdentity(userId: String?, phoneNumber: String?, isVerified: Boolean) {
        val next = IdentitySnapshot(userId, phoneNumber, isVerified)
        writeIfChanged(read()?.identitySnapshot(), next) {
            database.transaction {
                database.meQueries.ensureMeRow()
                database.meQueries.updateIdentity(userId, phoneNumber, isVerified)
            }
        }
    }

    fun saveProfile(
        username: String?,
        displayName: String?,
        avatarUrl: String?,
        cefrLevel: String?,
        levelSource: String?,
        countryCode: String?,
        bio: String?,
    ) {
        val next = ProfileSnapshot(
            username = username,
            displayName = displayName,
            avatarUrl = avatarUrl,
            cefrLevel = cefrLevel,
            levelSource = levelSource,
            countryCode = countryCode,
            bio = bio,
        )
        writeIfChanged(read()?.profileSnapshot(), next) {
            database.transaction {
                database.meQueries.ensureMeRow()
                database.meQueries.updateProfile(
                    username = username,
                    display_name = displayName,
                    avatar_url = avatarUrl,
                    cefr_level = cefrLevel,
                    level_source = levelSource,
                    country_code = countryCode,
                    bio = bio,
                )
            }
        }
    }

    /** Dropping the session must not leave the previous learner on disk. */
    fun clear() = database.meQueries.deleteMe()

    /** Only the columns one endpoint owns, so the comparison stays column-scoped. */
    private data class IdentitySnapshot(
        val userId: String?,
        val phoneNumber: String?,
        val isVerified: Boolean,
    )

    private data class ProfileSnapshot(
        val username: String?,
        val displayName: String?,
        val avatarUrl: String?,
        val cefrLevel: String?,
        val levelSource: String?,
        val countryCode: String?,
        val bio: String?,
    )

    private fun Me.identitySnapshot() = IdentitySnapshot(user_id, phone_number, is_verified)

    private fun Me.profileSnapshot() = ProfileSnapshot(
        username = username,
        displayName = display_name,
        avatarUrl = avatar_url,
        cefrLevel = cefr_level,
        levelSource = level_source,
        countryCode = country_code,
        bio = bio,
    )
}