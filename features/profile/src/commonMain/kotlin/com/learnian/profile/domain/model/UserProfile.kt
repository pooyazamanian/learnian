package com.learnian.profile.domain.model

/**
 * The signed-in learner's live account, profile and active subscription plan
 * (`GET users/me`).
 */
data class UserProfile(
    val username: String? = null,
    val displayName: String? = null,
    val phoneNumber: String? = null,
    val email: String? = null,
    val avatarUrl: String? = null,
    val levelLabel: String? = null,
    val cefrLevel: String? = null,
    val levelSource: String? = null,
    val countryCode: String? = null,
    val bio: String? = null,
    val plan: UserPlan? = null,
) {
    /** Best available human-readable identity for header display. */
    val primaryName: String?
        get() = displayName?.takeIf { it.isNotBlank() }
            ?: username?.takeIf { it.isNotBlank() }
            ?: phoneNumber?.takeIf { it.isNotBlank() }
}

/**
 * Effective subscription plan returned by `GET users/me` (`plan`).
 */
data class UserPlan(
    val code: String,
    val name: String,
    val status: String,
    val expiresAt: String? = null,
) {
    val isPaid: Boolean
        get() = code.lowercase() != FREE_PLAN_CODE

    private companion object {
        const val FREE_PLAN_CODE = "free"
    }
}

/**
 * Caller's referral code summary from `GET billing/me/referral`.
 */
data class ReferralInfo(
    val code: String,
    val referrerDays: Int,
    val referredDays: Int,
    val isActive: Boolean,
    val rewardedCount: Int,
)

/**
 * Subset of editable profile fields sent to `PATCH profile/me`.
 */
data class ProfilePatch(
    val displayName: String? = null,
    val username: String? = null,
    val bio: String? = null,
    val cefrLevel: String? = null,
)
