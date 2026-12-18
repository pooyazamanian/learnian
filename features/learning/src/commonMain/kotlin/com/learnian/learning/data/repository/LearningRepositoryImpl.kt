package com.learnian.learning.data.repository

import com.learnian.base.ResourceKey
import com.learnian.learning.data.mapper.toDomain
import com.learnian.learning.data.remote.LearningApi
import com.learnian.learning.domain.model.LearningCatalog
import com.learnian.learning.domain.model.PackageStudySettings
import com.learnian.learning.domain.repository.LearningRepository

/**
 * Server-backed [LearningRepository].
 *
 * Reads come directly from the catalog endpoint and surface failures instead of
 * falling back to bundled fake sample packages. Writes are reported successful
 * only after the backend acknowledges them.
 */
class LearningRepositoryImpl(
    private val api: LearningApi,
) : LearningRepository {

    override val resourceKey: ResourceKey = ResourceKey("learning_catalog")

    override suspend fun getCatalog(): Result<LearningCatalog> =
        api.fetchCatalog().map { it.toDomain() }

    override suspend fun saveStudyPlan(
        packageId: String,
        settings: PackageStudySettings,
    ): Result<Unit> = api.saveStudyPlan(packageId = packageId, settings = settings)

    override suspend fun resetStudyPlan(packageId: String): Result<Unit> =
        api.resetStudyPlan(packageId = packageId)

    override suspend fun restoreDefaultPlan(packageId: String): Result<Unit> =
        api.restoreDefaultPlan(packageId = packageId)
}
