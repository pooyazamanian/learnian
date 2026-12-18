package com.learnian.review.domain.usecase

import com.learnian.review.domain.model.FsrsRating
import com.learnian.review.domain.repository.ReviewRepository

class SubmitReviewAnswerUseCase(
    private val repository: ReviewRepository,
) {
    suspend operator fun invoke(cardId: String, rating: FsrsRating): Result<Unit> {
        return repository.submitReviewAnswer(cardId, rating)
    }
}
