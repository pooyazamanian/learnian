package com.learnian.review.domain.usecase

import com.learnian.review.domain.model.ReviewQueueCard
import com.learnian.review.domain.repository.ReviewRepository

class GetReviewQueueUseCase(
    private val repository: ReviewRepository,
) {
    suspend operator fun invoke(): Result<List<ReviewQueueCard>> {
        return repository.getReviewQueue()
    }
}
