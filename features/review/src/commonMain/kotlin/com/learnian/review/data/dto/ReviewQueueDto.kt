package com.learnian.review.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Today's review queue (`GET /api/review/queue`).
 *
 * The server chooses the cards, their order and the review direction; the app
 * only renders them.
 */
@Serializable
data class ReviewQueueDto(
    @SerialName("cards") val cards: List<ReviewQueueCardDto> = emptyList(),
    @SerialName("new_remaining_today") val newRemainingToday: Int = 0,
    @SerialName("review_remaining_today") val reviewRemainingToday: Int = 0,
)

@Serializable
data class ReviewQueueCardDto(
    @SerialName("card_id") val cardId: String? = null,
    @SerialName("vocabulary_id") val vocabularyId: String? = null,
    @SerialName("sense_id") val senseId: String? = null,
    @SerialName("mode") val mode: String? = null,
    @SerialName("prompt") val prompt: String? = null,
    @SerialName("answer") val answer: String? = null,
    @SerialName("state") val state: String? = null,
    @SerialName("due_at") val dueAt: String? = null,
)

/** One answer for one queue card (`POST /api/review/answers`). */
@Serializable
data class ReviewAnswerRequestDto(
    @SerialName("card_id") val cardId: String,
    @SerialName("rating") val rating: Int,
    @SerialName("idempotency_key") val idempotencyKey: String,
)
