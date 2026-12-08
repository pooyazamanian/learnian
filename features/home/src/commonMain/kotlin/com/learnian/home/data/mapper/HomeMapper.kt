package com.learnian.home.data.mapper

import com.learnian.home.data.dto.HomeDashboardDto
import com.learnian.home.domain.model.HomeDashboard

/**
 * Maps the wire snapshot onto the domain model.
 *
 * Every field is optional on the wire and defaults to a neutral value, so a
 * section the server omits simply renders empty instead of showing a fake
 * number. The server owns the real figures.
 */
fun HomeDashboardDto.toDomain(): HomeDashboard {
    return HomeDashboard(
        userName = userName.orEmpty(),
        streakDays = streakDays ?: 0,
        dueReviewsCount = dueReviewsCount ?: 0,
        xpPoints = xpPoints ?: 0,
        currentLevel = currentLevel ?: 1,
        targetLevelXp = targetLevelXp ?: 0,
        userLevel = userLevel.orEmpty(),
        newWordsCount = newWordsCount ?: 0,
        dailyGoalCompleted = dailyGoalCompleted ?: 0,
        dailyGoalTarget = dailyGoalTarget ?: 0,
        retentionRate = retentionRate ?: 0,
        estimatedReviewMinutes = estimatedReviewMinutes ?: 0,
    )
}
