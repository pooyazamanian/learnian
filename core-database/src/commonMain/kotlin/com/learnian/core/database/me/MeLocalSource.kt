package com.learnian.core.database.me

import com.learnian.core.database.AppDatabase
import com.learnian.core.database.Me
import com.learnian.core.database.cache.writeIfChanged
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The single stored row describing the signed-in learner.
 *
 * Writes are column-scoped: `auth/me` owns the identity columns and `profile/me`
 * owns the profile columns, so a stale answer from one endpoint can never erase
 * what the other one saved. Each writer reports whether it actually wrote, so
 * the caller knows a repeated answer changed nothing.
 *
 * All access runs off the caller's dispatcher: callers are ViewModel coroutines
 * on Main, and SQLite must not be driven from there.
 */
class MeLocalSource(
    private val database: AppDatabase,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {

    suspend fun read(): Me? = withContext(dispatcher) { readBlocking() }

    /** @return `true` when the identity actually changed on disk. */
    suspend fun saveIdentity(userId: String?, phoneNumber: String?, isVerified: Boolean): Boolean {
        val next = IdentitySnapshot(userId, phoneNumber, isVerified)
        return withContext(dispatcher) {
            writeIfChanged(readBlocking()?.identitySnapshot(), next) {
                database.transaction {
                    database.meQueries.ensureMeRow()
                    database.meQueries.updateIdentity(userId, phoneNumber, isVerified)
                }
            }
        }
    }

    /** @return `true` when the profile actually changed on disk. */
    suspend fun saveProfile(
        username: String?,
        displayName: String?,
        avatarUrl: String?,
        cefrLevel: String?,
        levelSource: String?,
        countryCode: String?,
        bio: String?,
    ): Boolean {
        val next = ProfileSnapshot(
            username = username,
            displayName = displayName,
            avatarUrl = avatarUrl,
            cefrLevel = cefrLevel,
            levelSource = levelSource,
            countryCode = countryCode,
            bio = bio,
        )
        return withContext(dispatcher) {
            writeIfChanged(readBlocking()?.profileSnapshot(), next) {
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
    }

    /** Dropping the session must not leave the previous learner on disk. */
    suspend fun clear() = withContext(dispatcher) { database.meQueries.deleteMe() }

    private fun readBlocking(): Me? = database.meQueries.selectMe().executeAsOneOrNull()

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