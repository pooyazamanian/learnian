package com.learnian.quiz.data.remote

import com.learnian.core.network.config.AppConfig
import com.learnian.core.network.util.KtorClientWrapper
import com.learnian.core.network.util.Result as NetworkResult
import com.learnian.quiz.data.dto.QuizAnswerRequest
import com.learnian.quiz.data.dto.QuizCompleteRequestDto
import com.learnian.quiz.data.dto.QuizCompleteResponseDto
import com.learnian.quiz.data.dto.QuizSessionDto
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.milliseconds

/**
 * Remote data source for the quiz feature.
 *
 * Endpoints (relative to [AppConfig.currentBaseUrl]):
 * - `GET  quiz/session` → one round; every question carries its own `type`
 * - `POST quiz/answers` → report one graded answer
 *
 * Calls are bounded by [AppConfig.API_TIMEOUT_MS] so an unreachable backend
 * degrades to the bundled catalog instead of blocking the screen on a spinner.
 * Writes use the `*Unit` wrapper calls: any `2xx` — including `204 No Content`
 * — is a success and the body is never read.
 */
class QuizApi(
    private val client: KtorClientWrapper,
) {

    suspend fun fetchSession(
        source: String = "enrolled",
        deckId: String? = null,
    ): kotlin.Result<QuizSessionDto> {
        val params = buildMap<String, Any> {
            put("source", source.ifBlank { "enrolled" })
            if (!deckId.isNullOrBlank()) {
                put("deck_id", deckId)
            }
        }
        return request {
            client.get<QuizSessionDto>(
                urlString = "quiz/session",
                params = params,
            )
        }
    }

    suspend fun submitAnswer(questionId: String, isCorrect: Boolean): kotlin.Result<Unit> {
        return request {
            client.postUnit(
                urlString = "quiz/answers",
                body = QuizAnswerRequest(questionId = questionId, isCorrect = isCorrect),
            )
        }
    }

    suspend fun completeSession(
        requestBody: QuizCompleteRequestDto,
    ): kotlin.Result<QuizCompleteResponseDto> {
        return request {
            client.post<QuizCompleteResponseDto>(
                urlString = "quiz/complete",
                body = requestBody,
            )
        }
    }

    private suspend fun <T> request(block: suspend () -> NetworkResult<T>): kotlin.Result<T> {
        return try {
            when (val response = withTimeout(AppConfig.API_TIMEOUT_MS.milliseconds) { block() }) {
                is NetworkResult.Success -> kotlin.Result.success(response.data)
                is NetworkResult.Error -> kotlin.Result.failure(
                    QuizApiException(response.message, response.cause),
                )

                is NetworkResult.Loading -> kotlin.Result.failure(
                    QuizApiException("Request is still loading"),
                )
            }
        } catch (timeout: TimeoutCancellationException) {
            kotlin.Result.failure(QuizApiException("Request timed out", timeout))
        }
    }
}

class QuizApiException(message: String, cause: Throwable? = null) : Exception(message, cause)
