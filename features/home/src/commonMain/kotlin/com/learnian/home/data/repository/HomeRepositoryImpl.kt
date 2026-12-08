package com.learnian.home.data.repository

import com.learnian.base.ResourceKey
import com.learnian.home.data.dto.HomeDashboardDto
import com.learnian.home.data.mapper.toDomain
import com.learnian.home.data.remote.HomeRemoteApi
import com.learnian.home.domain.model.HomeDashboard
import com.learnian.home.domain.repository.HomeRepository

/**
 * Offline-first [HomeRepository].
 *
 * The snapshot is requested from the real backend first; when it is
 * unreachable (or returns nothing) the bundled placeholder keeps the tab
 * usable, so the home screen never blocks on a spinner.
 */
class HomeRepositoryImpl(
    private val api: HomeRemoteApi,
) : HomeRepository {
    override val resourceKey: ResourceKey = ResourceKey("home_dashboard")

    override suspend fun getHomeDashboard(): HomeDashboard {
        val remote = api.fetchDashboard().getOrNull()
        if (remote != null) {
            return remote.toDomain()
        }
        return FALLBACK.toDomain()
    }

    private companion object {
        val FALLBACK = HomeDashboardDto(
            userName = "",
            streakDays = 0,
            dueReviewsCount = 0,
            xpPoints = 0,
            currentLevel = 1,
            targetLevelXp = 0,
            userLevel = "",
            newWordsCount = 0,
            dailyGoalCompleted = 0,
            dailyGoalTarget = 0,
            retentionRate = 0,
            estimatedReviewMinutes = 0,
        )
    }
}
