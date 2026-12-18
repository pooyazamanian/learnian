package com.learnian.stats.domain.usecase

import com.learnian.base.BaseNoParamsUseCase
import com.learnian.stats.domain.model.StatsDashboard
import com.learnian.stats.domain.repository.StatsRepository

/**
 * Loads the live stats dashboard snapshot.
 */
class GetStatsDashboardUseCase(
    private val repository: StatsRepository,
) : BaseNoParamsUseCase<Result<StatsDashboard>> {

    override suspend fun invoke(): Result<StatsDashboard> = repository.getDashboard()
}
