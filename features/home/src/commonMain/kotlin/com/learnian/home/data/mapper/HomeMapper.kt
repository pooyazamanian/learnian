package com.learnian.home.data.mapper

import com.learnian.home.data.dto.HomeDashboardDto
import com.learnian.home.domain.model.HomeDashboard

/**
 * Maps the `GET home/dashboard` wire snapshot onto the domain model without
 * fabricating placeholder numbers for absent/null measurements.
 */
fun HomeDashboardDto.toDomain(): HomeDashboard = HomeDashboard(
    userName = userName?.takeIf { it.isNotBlank() },
    levelLabel = levelLabel?.takeIf { it.isNotBlank() },
    streakDays = streakDays.coerceAtLeast(0),
    reviewsToday = reviewsToday.coerceAtLeast(0),
    dueReviewsCount = dueReviewsCount.coerceAtLeast(0),
    newWordsCount = newWordsCount.coerceAtLeast(0),
    retentionRate = retentionRate?.coerceIn(0, 100),
    totalPoints = totalPoints.coerceAtLeast(0),
    pointsToday = pointsToday.coerceAtLeast(0),
    greetingTitle = greetingTitle?.takeIf { it.isNotBlank() },
    greetingSubtitle = greetingSubtitle?.takeIf { it.isNotBlank() },
)
