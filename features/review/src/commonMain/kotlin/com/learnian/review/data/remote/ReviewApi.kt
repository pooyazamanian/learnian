package com.learnian.review.data.remote

import com.learnian.core.network.config.AppConfig
import com.learnian.core.network.util.KtorClientWrapper
import com.learnian.core.network.util.Result as NetworkResult
import com.learnian.review.data.dto.BookmarkRequest
import com.learnian.review.data.dto.MyWordDto
import com.learnian.review.data.dto.MyWordsResponseDto
import com.learnian.review.data.dto.RatingRequest
import com.learnian.review.data.dto.ReviewAnswerRequestDto
import com.learnian.review.data.dto.ReviewQueueDto
import com.learnian.review.data.dto.WordDetailDto
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.milliseconds

/**
 * Remote data source for the vocabulary review feature.
 *
 * Endpoints (relative to [AppConfig.currentBaseUrl]):
 * - `GET  review/queue`             → today's cards, chosen by the server
 * - `POST review/answers`           → grade one queue card
 * - `GET  words?word={wordId}`      → full word detail payload
 * - `POST words/{wordId}/reviews`   → submit an FSRS grade for one word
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

    /**
     * Reads one word by its public identifier. The identifier is a query
     * parameter, so a value the server does not know is a plain `404`; the
     * server never validates its shape.
     */
    suspend fun fetchWordDetail(
        wordId: String,
        cardId: String? = null,
    ): kotlin.Result<WordDetailDto> {
        val params = buildMap<String, Any> {
            put("word", wordId)
            if (!cardId.isNullOrBlank()) {
                put("card_id", cardId)
            }
        }
        return request {
            client.get<WordDetailDto>(
                urlString = "words",
                params = params,
            )
        }
    }

    /**
     * Reads today's queue. The order and the review direction belong to the
     * server; the app never builds its own list.
     */
    suspend fun fetchQueue(
        limit: Int = QUEUE_LIMIT,
        deckId: String? = null,
        scope: String? = null,
    ): kotlin.Result<ReviewQueueDto> {
        val params = buildMap<String, Any> {
            put("limit", limit)
            if (!deckId.isNullOrBlank()) {
                put("deck_id", deckId)
            }
            if (!scope.isNullOrBlank()) {
                put("scope", scope)
            }
        }
        return request {
            client.get<ReviewQueueDto>(
                urlString = QUEUE_PATH,
                params = params,
            )
        }
    }

    /**
     * Grades one queue card. The card id carries the word, the meaning and the
     * review direction, so no other field is needed.
     */
    suspend fun submitAnswer(
        cardId: String,
        rating: Int,
        idempotencyKey: String,
    ): kotlin.Result<Unit> {
        return request {
            client.postUnit(
                urlString = ANSWERS_PATH,
                body = ReviewAnswerRequestDto(
                    cardId = cardId,
                    rating = rating,
                    idempotencyKey = idempotencyKey,
                ),
            )
        }
    }

    suspend fun submitRating(
        wordId: String,
        rating: Int,
        senseId: String? = null,
    ): kotlin.Result<Unit> {
        return request {
            client.postUnit(
                urlString = "words/$wordId/reviews",
                body = RatingRequest(rating = rating, senseId = senseId),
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
     * The caller's real vocabulary from the learning plan. The failure is
     * returned as-is: the repository must not turn an unreachable backend into
     * a sample library.
     */
    suspend fun fetchMyWords(): kotlin.Result<List<MyWordDto>> {
        return try {
            val words = mutableListOf<MyWordDto>()
            var offset = 0
            while (true) {
                val page = request {
                    client.get<MyWordsResponseDto>(
                        urlString = MY_WORDS_PATH,
                        params = mapOf("offset" to offset, "limit" to PAGE_SIZE),
                    )
                }.getOrThrow()
                words += page.items
                offset += page.items.size
                // A shorter page means the list ended. Reaching ``total`` is
                // the normal end; an empty page also stops a stale total.
                if (page.items.isEmpty() || offset >= page.total) break
            }
            kotlin.Result.success(words)
        } catch (error: Exception) {
            kotlin.Result.failure(error)
        }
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
        const val QUEUE_PATH = "review/queue"
        const val ANSWERS_PATH = "review/answers"

        /** The queue endpoint accepts 1..100 cards. */
        const val QUEUE_LIMIT = 100

        /** The endpoint's documented maximum page size. */
        const val PAGE_SIZE = 200
    }
}

class ReviewApiException(message: String, cause: Throwable? = null) : Exception(message, cause)
