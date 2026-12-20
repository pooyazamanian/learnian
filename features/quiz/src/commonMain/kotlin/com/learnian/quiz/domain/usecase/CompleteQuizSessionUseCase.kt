package com.learnian.quiz.domain.usecase

import com.learnian.base.BaseUseCase
import com.learnian.quiz.domain.model.QuizCompletionSummary
import com.learnian.quiz.domain.repository.QuizRepository
import kotlin.math.roundToInt

data class CompleteQuizParams(
    val sessionId: String,
    val correctCount: Int,
    val totalCount: Int,
    val durationMs: Long,
)

/**
 * Finalizes a completed quiz round on the backend to compute and persist Lurn points.
 *
 * If the completion request fails transiently, returns a non-mutating local summary
 * with 0 server-awarded points so the learner still sees their accuracy and duration.
 */
class CompleteQuizSessionUseCase(
    private val repository: QuizRepository,
) : BaseUseCase<CompleteQuizParams, Result<QuizCompletionSummary>> {

    override suspend fun invoke(params: CompleteQuizParams): Result<QuizCompletionSummary> {
        val safeTotal = params.totalCount.coerceAtLeast(1)
        val safeCorrect = params.correctCount.coerceIn(0, safeTotal)
        val safeDurationMs = params.durationMs.coerceAtLeast(0L)

        return repository.completeSession(
            sessionId = params.sessionId.ifBlank { "local_round" },
            correctCount = safeCorrect,
            totalCount = safeTotal,
            durationMs = safeDurationMs,
        ).recover {
            val accuracy = ((safeCorrect.toDouble() / safeTotal) * 100.0).roundToInt()
            QuizCompletionSummary(
                correctCount = safeCorrect,
                totalCount = safeTotal,
                accuracyPercent = accuracy,
                durationSeconds = (safeDurationMs / 1_000L).toInt(),
                basePoints = 0,
                accuracyBonus = 0,
                speedBonus = 0,
                earnedPoints = 0,
                totalPoints = 0,
                dailyCapReached = false,
            )
        }
    }
}
