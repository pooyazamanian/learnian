package com.learnian.stats.data.remote

import com.learnian.core.network.config.AppConfig
import com.learnian.core.network.util.KtorClientWrapper
import com.learnian.core.network.util.NetworkCallException
import com.learnian.core.network.util.networkCall
import com.learnian.stats.data.dto.StatsDashboardDto
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.milliseconds

/**
 * Remote data source for the stats feature.
 *
 * Endpoint (relative to [AppConfig.currentBaseUrl]):
 * - `GET stats/dashboard` -> one snapshot with every measured section of the stats tab.
 */
class StatsApi(
    private val client: KtorClientWrapper,
) {

    suspend fun fetchDashboard(): kotlin.Result<StatsDashboardDto> {
        return try {
            withTimeout(AppConfig.API_TIMEOUT_MS.milliseconds) {
                networkCall { client.get<StatsDashboardDto>(urlString = DASHBOARD_PATH) }
            }
        } catch (timeout: TimeoutCancellationException) {
            kotlin.Result.failure(NetworkCallException("Request timed out", timeout))
        }
    }

    private companion object {
        const val DASHBOARD_PATH = "stats/dashboard"
    }
}
