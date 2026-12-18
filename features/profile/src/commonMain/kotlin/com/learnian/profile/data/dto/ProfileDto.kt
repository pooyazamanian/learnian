package com.learnian.profile.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Wire model of `GET users/me` (`lurnian.modules.profile.schemas.UserMeResponse`).
 */
@Serializable
data class UserMeDto(
    @SerialName("phone_number") val phoneNumber: String? = null,
    @SerialName("email") val email: String? = null,
    @SerialName("phone_verified") val phoneVerified: Boolean = false,
    @SerialName("email_verified") val emailVerified: Boolean = false,
    @SerialName("display_name") val displayName: String? = null,
    @SerialName("username") val username: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("bio") val bio: String? = null,
    @SerialName("country_code") val countryCode: String? = null,
    @SerialName("level_label") val levelLabel: String? = null,
    @SerialName("cefr_level") val cefrLevel: String? = null,
    @SerialName("level_source") val levelSource: String? = null,
    @SerialName("plan") val plan: PlanDto? = null,
    @SerialName("settings") val settings: AccountSettingsDto? = null,
)

@Serializable
data class PlanDto(
    @SerialName("code") val code: String = "free",
    @SerialName("name") val name: String = "Free",
    @SerialName("status") val status: String = "active",
    @SerialName("expires_at") val expiresAt: String? = null,
)

@Serializable
data class AccountSettingsDto(
    @SerialName("locale") val locale: String = "fa-IR",
    @SerialName("timezone") val timezone: String = "Asia/Tehran",
)

/**
 * Wire model of `GET profile/me` and `PATCH profile/me`.
 */
@Serializable
data class ProfileDto(
    @SerialName("username") val username: String? = null,
    @SerialName("display_name") val displayName: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("default_avatar_id") val defaultAvatarId: Int? = null,
    @SerialName("default_avatar_url") val defaultAvatarUrl: String? = null,
    @SerialName("cefr_level") val cefrLevel: String? = null,
    @SerialName("level_source") val levelSource: String? = null,
    @SerialName("country_code") val countryCode: String? = null,
    @SerialName("bio") val bio: String? = null,
)

/**
 * Wire model of `GET billing/me/referral`.
 */
@Serializable
data class ReferralSummaryDto(
    @SerialName("code") val code: String = "",
    @SerialName("referrer_days") val referrerDays: Int = 0,
    @SerialName("referred_days") val referredDays: Int = 0,
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("rewarded_count") val rewardedCount: Int = 0,
)

/**
 * Request body for `POST billing/discounts/redeem` and `POST billing/referrals/apply`.
 */
@Serializable
data class PromoCodeRequestDto(
    @SerialName("code") val code: String,
)
