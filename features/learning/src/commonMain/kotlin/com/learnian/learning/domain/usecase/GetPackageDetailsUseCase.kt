package com.learnian.learning.domain.usecase

import com.learnian.base.BaseUseCase
import com.learnian.base.UiText
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.learning_details_error
import com.learnian.learning.domain.model.LearningValidationException
import com.learnian.learning.domain.model.PackageDetails
import com.learnian.learning.domain.repository.LearningRepository

/**
 * Resolves a single [PackageDetails] snapshot (package + active enrollment +
 * recommended plan) from the live learning catalog.
 */
class GetPackageDetailsUseCase(
    private val repository: LearningRepository,
) : BaseUseCase<String, Result<PackageDetails>> {

    override suspend fun invoke(params: String): Result<PackageDetails> {
        val packageId = params.trim()
        if (packageId.isEmpty()) {
            return Result.failure(
                LearningValidationException(UiText.Resource(Res.string.learning_details_error)),
            )
        }
        return repository.getCatalog().mapCatching { catalog ->
            catalog.detailsOf(packageId)
                ?: throw LearningValidationException(UiText.Resource(Res.string.learning_details_error))
        }
    }
}
