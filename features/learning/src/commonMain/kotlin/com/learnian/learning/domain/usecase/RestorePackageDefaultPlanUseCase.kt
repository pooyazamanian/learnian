package com.learnian.learning.domain.usecase

import com.learnian.base.BaseUseCase
import com.learnian.base.UiText
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.learning_details_error
import com.learnian.learning.domain.model.LearningValidationException
import com.learnian.learning.domain.repository.LearningRepository

/**
 * Restores an active package's daily new-word quota back to the server default
 * (10 words/day) without deactivating the package.
 */
class RestorePackageDefaultPlanUseCase(
    private val repository: LearningRepository,
) : BaseUseCase<String, Result<Unit>> {

    override suspend fun invoke(params: String): Result<Unit> {
        val packageId = params.trim()
        if (packageId.isEmpty()) {
            return Result.failure(
                LearningValidationException(UiText.Resource(Res.string.learning_details_error)),
            )
        }
        return repository.restoreDefaultPlan(packageId)
    }
}
