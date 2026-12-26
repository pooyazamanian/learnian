package com.learnian.quiz.domain.usecase

import com.learnian.base.BaseNoParamsUseCase
import com.learnian.quiz.domain.model.QuizSession
import com.learnian.quiz.domain.repository.QuizRepository

/**
 * Loads a server-generated quiz round from the learner's enrolled vocabulary.
 */
class GetQuizSessionUseCase(
    private val repository: QuizRepository,
) : BaseNoParamsUseCase<Result<QuizSession>> {

    override suspend fun invoke(): Result<QuizSession> =
        repository.getSession()

    suspend operator fun invoke(
        source: String = "enrolled",
        deckId: String? = null,
    ): Result<QuizSession> = repository.getSession(source = source, deckId = deckId)
}
