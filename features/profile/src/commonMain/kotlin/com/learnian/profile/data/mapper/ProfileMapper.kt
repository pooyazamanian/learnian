package com.learnian.profile.data.mapper

import com.learnian.core.database.Me
import com.learnian.profile.data.dto.PlanDto
import com.learnian.profile.data.dto.ProfileDto
import com.learnian.profile.data.dto.ReferralSummaryDto
import com.learnian.profile.data.dto.UserMeDto
import com.learnian.profile.domain.model.ReferralInfo
import com.learnian.profile.domain.model.UserPlan
import com.learnian.profile.domain.model.UserProfile

fun UserMeDto.toDomain(): UserProfile = UserProfile(
    username = username?.takeIf { it.isNotBlank() },
    displayName = displayName?.takeIf { it.isNotBlank() },
    phoneNumber = phoneNumber?.takeIf { it.isNotBlank() },
    email = email?.takeIf { it.isNotBlank() },
    avatarUrl = avatarUrl?.takeIf { it.isNotBlank() },
    levelLabel = levelLabel?.takeIf { it.isNotBlank() },
    cefrLevel = cefrLevel?.takeIf { it.isNotBlank() },
    levelSource = levelSource?.takeIf { it.isNotBlank() },
    countryCode = countryCode?.takeIf { it.isNotBlank() },
    bio = bio?.takeIf { it.isNotBlank() },
    plan = plan?.toDomain(),
)

fun PlanDto.toDomain(): UserPlan = UserPlan(
    code = code,
    name = name,
    status = status,
    expiresAt = expiresAt?.takeIf { it.isNotBlank() },
)

fun ProfileDto.toDomain(previous: UserProfile? = null): UserProfile = UserProfile(
    username = username?.takeIf { it.isNotBlank() },
    displayName = displayName?.takeIf { it.isNotBlank() },
    phoneNumber = previous?.phoneNumber,
    email = previous?.email,
    avatarUrl = avatarUrl?.takeIf { it.isNotBlank() },
    levelLabel = cefrLevel?.uppercase(),
    cefrLevel = cefrLevel?.takeIf { it.isNotBlank() },
    levelSource = levelSource?.takeIf { it.isNotBlank() },
    countryCode = countryCode?.takeIf { it.isNotBlank() },
    bio = bio?.takeIf { it.isNotBlank() },
    plan = previous?.plan,
)

fun ReferralSummaryDto.toDomain(): ReferralInfo = ReferralInfo(
    code = code,
    referrerDays = referrerDays.coerceAtLeast(0),
    referredDays = referredDays.coerceAtLeast(0),
    isActive = isActive,
    rewardedCount = rewardedCount.coerceAtLeast(0),
)

/** Maps the cached `Me` row back onto the domain shape. */
fun Me.toDomain(): UserProfile = UserProfile(
    username = username,
    displayName = display_name,
    phoneNumber = phone_number,
    avatarUrl = avatar_url,
    levelLabel = cefr_level?.uppercase(),
    cefrLevel = cefr_level,
    levelSource = level_source,
    countryCode = country_code,
    bio = bio,
)

/** True once the cached `Me` row has at least one profile or identity field. */
fun Me.hasProfile(): Boolean {
    return username != null || display_name != null || phone_number != null ||
        avatar_url != null || cefr_level != null || level_source != null ||
        country_code != null || bio != null
}
