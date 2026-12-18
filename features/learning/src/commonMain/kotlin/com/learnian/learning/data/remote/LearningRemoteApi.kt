package com.learnian.learning.data.remote

import com.learnian.core.network.config.AppConfig
import com.learnian.core.network.util.KtorClientWrapper
import com.learnian.core.network.util.Result as NetworkResult
import com.learnian.learning.data.dto.LearningCatalogDto
import com.learnian.learning.data.dto.StudyPlanRequest
import com.learnian.learning.data.mapper.wireValue
import com.learnian.learning.domain.model.PackageStudySettings
import kotlinx.coroutines.withTimeout

/**
 * Ktor implementation of [LearningApi].
 *
 * Every call is bounded by [AppConfig.API_TIMEOUT_MS] so a missing backend
 * never blocks the offline fallback of the repository. It stays bound in DI
 * until the backend is deployed; [DemoLearningApi] serves the same contract
 * in the meantime. Writes use the `*Unit` wrapper calls: any `2xx` —
 * including `204 No Content` — is a success and the body is never read.
 */
class LearningRemoteApi(
    private val client: KtorClientWrapper,
) : LearningApi {

    override suspend fun fetchCatalog(): Result<LearningCatalogDto> = request {
        client.get<LearningCatalogDto>(urlString = CATALOG_PATH)
    }

    override suspend fun saveStudyPlan(
        packageId: String,
        settings: PackageStudySettings,
    ): Result<Unit> = request {
        client.putUnit(
            urlString = planPath(packageId),
            body = StudyPlanRequest(
                dailyQuota = settings.dailyQuota,
                practiceMode = settings.practiceMode.wireValue,
                isActive = settings.isActive,
            ),
        )
    }

    override suspend fun resetStudyPlan(packageId: String): Result<Unit> = request {
        client.deleteUnit(urlString = planPath(packageId))
    }

    override suspend fun restoreDefaultPlan(packageId: String): Result<Unit> = request {
        client.postUnit(urlString = "${planPath(packageId)}/reset")
    }

    private suspend fun <T> request(block: suspend () -> NetworkResult<T>): Result<T> = try {
        when (val response = withTimeout(AppConfig.API_TIMEOUT_MS) { block() }) {
            is NetworkResult.Success -> Result.success(response.data)
            is NetworkResult.Error -> Result.failure(
                LearningApiException(response.message, response.cause),
            )

            is NetworkResult.Loading -> Result.failure(
                LearningApiException("Request is still loading"),
            )
        }
    } catch (error: Exception) {
        Result.failure(LearningApiException(error.message ?: "Network error", error))
    }

    private companion object {
        const val CATALOG_PATH = "learning/catalog"

        fun planPath(packageId: String): String = "learning/packages/$packageId/plan"
    }
}