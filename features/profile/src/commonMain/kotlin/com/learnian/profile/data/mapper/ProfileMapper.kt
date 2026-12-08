package com.learnian.profile.data.mapper

import com.learnian.core.database.Me
import com.learnian.profile.data.dto.ProfileDto
import com.learnian.profile.domain.model.UserProfile

/** Maps the wire profile onto the domain; absent fields stay `null`. */
fun ProfileDto.toDomain(): UserProfile {
    return UserProfile(
        username = username,
        displayName = displayName,
        avatarUrl = avatarUrl,
        cefrLevel = cefrLevel,
        levelSource = levelSource,
        countryCode = countryCode,
        bio = bio,
    )
}

/** Maps the cached `Me` row back onto the domain shape the screen already uses. */
fun Me.toDomain(): UserProfile {
    return UserProfile(
        username = username,
        displayName = display_name,
        avatarUrl = avatar_url,
        cefrLevel = cefr_level,
        levelSource = level_source,
        countryCode = country_code,
        bio = bio,
    )
}

/** True once `profile/me` has saved at least one field into the row. */
fun Me.hasProfile(): Boolean {
    return username != null || display_name != null || avatar_url != null ||
        cefr_level != null || level_source != null || country_code != null || bio != null
}