package com.learnian.home.data.remote

import com.learnian.core.network.config.AppConfig
import com.learnian.core.network.util.KtorClientWrapper
import com.learnian.core.network.util.NetworkCallException
import com.learnian.core.network.util.networkCall
import com.learnian.home.data.dto.HomeDashboardDto
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.milliseconds

/**
 * Remote data source for the home tab.
 *
 * Endpoint (relative to [AppConfig.currentBaseUrl]):
 * - `GET home/dashboard` -> the caller's daily snapshot in one read.
 */
class HomeRemoteApi(
    private val client: KtorClientWrapper,
) {

    suspend fun fetchDashboard(): kotlin.Result<HomeDashboardDto> {
        return try {
            withTimeout(AppConfig.API_TIMEOUT_MS.milliseconds) {
                networkCall { client.get<HomeDashboardDto>(urlString = DASHBOARD_PATH) }
            }
        } catch (timeout: TimeoutCancellationException) {
            kotlin.Result.failure(NetworkCallException("Request timed out", timeout))
        }
    }

    private companion object {
        const val DASHBOARD_PATH = "home/dashboard"
    }
}
