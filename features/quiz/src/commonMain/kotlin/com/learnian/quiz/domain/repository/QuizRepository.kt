package com.learnian.quiz.domain.repository

import com.learnian.base.BaseRepository
import com.learnian.base.ResourceKey
import com.learnian.quiz.domain.model.QuizCompletionSummary
import com.learnian.quiz.domain.model.QuizSession

/**
 * Source of server-backed quiz rounds and Lurn reward completion.
 */
interface QuizRepository : BaseRepository<QuizSession> {

    override val resourceKey: ResourceKey
        get() = ResourceKey("quiz_session")

    /** Loads a fresh daily quiz round from the backend. */
    suspend fun getSession(
        source: String = "enrolled",
        deckId: String? = null,
    ): Result<QuizSession>

    /**
     * Reports a graded answer to the backend.
     *
     * Best effort: a failure must never block the learner, so callers keep the local
     * result and only log the submission error.
     */
    suspend fun submitAnswer(questionId: String, isCorrect: Boolean): Result<Unit>

    /**
     * Completes a quiz round and returns the server-computed Lurn reward breakdown.
     */
    suspend fun completeSession(
        sessionId: String,
        correctCount: Int,
        totalCount: Int,
        durationMs: Long,
    ): Result<QuizCompletionSummary>
}
