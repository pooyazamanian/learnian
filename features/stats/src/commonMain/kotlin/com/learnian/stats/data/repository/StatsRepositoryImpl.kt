package com.learnian.stats.data.repository

import com.learnian.stats.data.mapper.toDomain
import com.learnian.stats.data.remote.StatsApi
import com.learnian.stats.domain.model.StatsDashboard
import com.learnian.stats.domain.repository.StatsRepository

/**
 * Remote-backed [StatsRepository].
 *
 * Returns the live server snapshot or surfaces the failure so the screen can keep
 * cached data or show a retryable error instead of fabricated catalog numbers.
 */
class StatsRepositoryImpl(
    private val api: StatsApi,
) : StatsRepository {

    override suspend fun getDashboard(): Result<StatsDashboard> {
        return api.fetchDashboard().mapCatching { it.toDomain() }
    }
}
