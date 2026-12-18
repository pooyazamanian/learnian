package com.learnian.review.domain.model

/**
 * One card of today's review queue, chosen and ordered by the server.
 */
data class ReviewQueueCard(
    val cardId: String,
    val vocabularyId: String,
    val senseId: String,
    val mode: String,
)
