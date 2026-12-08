package com.learnian.review.data.remote

import com.learnian.core.network.config.AppConfig
import com.learnian.core.network.util.KtorClientWrapper
import com.learnian.core.network.util.Result as NetworkResult
import com.learnian.review.data.dto.BookmarkRequest
import com.learnian.review.data.dto.MyWordDto
import com.learnian.review.data.dto.MyWordsResponseDto
import com.learnian.review.data.dto.RatingRequest
import com.learnian.review.data.dto.WordDetailDto
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.milliseconds

/**
 * Remote data source for the vocabulary review feature.
 *
 * Endpoints (relative to [AppConfig.currentBaseUrl]):
 * - `GET  words/{wordId}`           → full word detail payload
 * - `POST words/{wordId}/reviews`   → submit an FSRS grade
 * - `POST words/{wordId}/bookmark`  → persist bookmark state
 *
 * Calls are bounded by [AppConfig.API_TIMEOUT_MS] so an unreachable backend
 * degrades to the offline catalog instead of blocking the screen on a spinner.
 * Writes use the `*Unit` wrapper calls: any `2xx` — including `204 No Content`
 * — is a success and the body is never read.
 */
class ReviewApi(
    private val client: KtorClientWrapper,
) {

    suspend fun fetchWordDetail(wordId: String): kotlin.Result<WordDetailDto> {
        return request { client.get<WordDetailDto>(urlString = "words/$wordId") }
    }

    suspend fun submitRating(wordId: String, rating: Int): kotlin.Result<Unit> {
        return request {
            client.postUnit(
                urlString = "words/$wordId/reviews",
                body = RatingRequest(rating = rating),
            )
        }
    }

    suspend fun setBookmark(wordId: String, bookmarked: Boolean): kotlin.Result<Unit> {
        return request {
            client.postUnit(
                urlString = "words/$wordId/bookmark",
                body = BookmarkRequest(bookmarked = bookmarked),
            )
        }
    }

    /**
     * The caller's real vocabulary from the learning plan. Returns `null` when
     * the backend is unreachable, so the repository keeps its bundled fallback
     * (offline-first) instead of showing an empty library.
     */
    suspend fun fetchMyWords(): List<MyWordDto>? {
        return request { client.get<MyWordsResponseDto>(urlString = MY_WORDS_PATH) }.getOrNull()?.items
    }

    private suspend fun <T> request(block: suspend () -> NetworkResult<T>): kotlin.Result<T> {
        return try {
            when (val response = withTimeout(AppConfig.API_TIMEOUT_MS.milliseconds) { block() }) {
                is NetworkResult.Success -> kotlin.Result.success(response.data)
                is NetworkResult.Error -> kotlin.Result.failure(
                    ReviewApiException(response.message, response.cause),
                )

                is NetworkResult.Loading -> kotlin.Result.failure(
                    ReviewApiException("Request is still loading"),
                )
            }
        } catch (timeout: TimeoutCancellationException) {
            kotlin.Result.failure(ReviewApiException("Request timed out", timeout))
        }
    }

    private companion object {
        const val MY_WORDS_PATH = "learning/words"
    }
}

class ReviewApiException(message: String, cause: Throwable? = null) : Exception(message, cause)
