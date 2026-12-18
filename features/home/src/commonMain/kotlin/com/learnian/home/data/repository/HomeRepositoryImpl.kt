package com.learnian.home.data.repository

import com.learnian.base.ResourceKey
import com.learnian.home.data.mapper.toDomain
import com.learnian.home.data.remote.HomeRemoteApi
import com.learnian.home.domain.model.HomeDashboard
import com.learnian.home.domain.repository.HomeRepository

/**
 * Remote-backed [HomeRepository].
 *
 * Returns real server data or surfaces the failure to the ViewModel so
 * [com.learnian.ui.base.BaseScreen] can keep cached data or offer retry
 * instead of showing fabricated zeros.
 */
class HomeRepositoryImpl(
    private val api: HomeRemoteApi,
) : HomeRepository {
    override val resourceKey: ResourceKey = ResourceKey("home_dashboard")

    override suspend fun getHomeDashboard(): Result<HomeDashboard> {
        return api.fetchDashboard().map { it.toDomain() }
    }
}
