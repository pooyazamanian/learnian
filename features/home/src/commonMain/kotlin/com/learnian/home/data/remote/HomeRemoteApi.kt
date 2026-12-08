package com.learnian.home.data.remote

import com.learnian.core.network.config.AppConfig
import com.learnian.core.network.util.KtorClientWrapper
import com.learnian.core.network.util.networkCall
import com.learnian.home.data.dto.HomeDashboardDto

/**
 * Remote data source for the home tab.
 *
 * Endpoint (relative to [AppConfig.currentBaseUrl]):
 * - `GET home/dashboard` → the daily snapshot in one read
 *
 * The call is bounded by [AppConfig.API_TIMEOUT_MS] so an unreachable backend
 * degrades to the bundled placeholder instead of blocking the home tab.
 */
class HomeRemoteApi(
    private val client: KtorClientWrapper,
) {

    suspend fun fetchDashboard(): kotlin.Result<HomeDashboardDto> {
        return networkCall { client.get<HomeDashboardDto>(urlString = DASHBOARD_PATH) }
    }

    private companion object {
        const val DASHBOARD_PATH = "home/dashboard"
    }
}
