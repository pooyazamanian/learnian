package com.learnian.profile.domain.model

/**
 * The signed-in learner's own profile (`GET profile/me`).
 *
 * Every field is optional on the wire, so an omitted value stays `null` and the
 * UI keeps its neutral placeholder instead of inventing an identity.
 */
data class UserProfile(
    val username: String? = null,
    val displayName: String? = null,
    val avatarUrl: String? = null,
    val cefrLevel: String? = null,
    val levelSource: String? = null,
    val countryCode: String? = null,
    val bio: String? = null,
)
