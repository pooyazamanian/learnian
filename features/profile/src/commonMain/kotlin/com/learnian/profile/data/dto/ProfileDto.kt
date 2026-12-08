package com.learnian.profile.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Wire model of `GET profile/me`.
 *
 * The profile screen only needs the identity and level fields; the rest are
 * declared so an unknown-key client still maps the shared facts. Every field
 * is optional on the wire.
 */
@Serializable
data class ProfileDto(
    @SerialName("username") val username: String? = null,
    @SerialName("display_name") val displayName: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("cefr_level") val cefrLevel: String? = null,
    @SerialName("level_source") val levelSource: String? = null,
    @SerialName("country_code") val countryCode: String? = null,
    @SerialName("bio") val bio: String? = null,
)
