package com.learnian.review.domain.usecase

import com.learnian.base.BaseNoParamsUseCase
import com.learnian.review.domain.model.ReviewLibrary
import com.learnian.review.domain.repository.ReviewRepository

/**
 * Loads the review hub snapshot. An empty study plan is a valid state and is
 * returned as an empty library, not as an error.
 */
class GetReviewLibraryUseCase(
    private val repository: ReviewRepository,
) : BaseNoParamsUseCase<Result<ReviewLibrary>> {

    override suspend fun invoke(): Result<ReviewLibrary> =
        repository.getLibrary()
}
