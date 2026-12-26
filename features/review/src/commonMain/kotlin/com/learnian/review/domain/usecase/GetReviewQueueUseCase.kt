package com.learnian.review.domain.usecase

import com.learnian.base.BaseNoParamsUseCase
import com.learnian.review.domain.model.ReviewQueuePage
import com.learnian.review.domain.repository.ReviewRepository

class GetReviewQueueUseCase(
    private val repository: ReviewRepository,
) : BaseNoParamsUseCase<Result<ReviewQueuePage>> {
    override suspend operator fun invoke(): Result<ReviewQueuePage> {
        return repository.getReviewQueue()
    }

    suspend operator fun invoke(
        deckId: String? = null,
        scope: String? = null,
    ): Result<ReviewQueuePage> {
        return repository.getReviewQueue(deckId = deckId, scope = scope)
    }
}
