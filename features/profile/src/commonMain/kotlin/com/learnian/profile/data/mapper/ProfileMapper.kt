package com.learnian.profile.data.mapper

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
