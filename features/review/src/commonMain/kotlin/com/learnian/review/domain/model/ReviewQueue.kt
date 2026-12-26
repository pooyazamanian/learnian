package com.learnian.review.domain.model

/**
 * One page of today's review queue plus how many additional cards remain due on the server.
 */
data class ReviewQueuePage(
    val cards: List<ReviewQueueCard>,
    val remainingAfterPage: Int = 0,
) {
    val hasMore: Boolean get() = remainingAfterPage > 0
}

/**
 * One card of today's review queue, chosen and ordered by the server.
 */
data class ReviewQueueCard(
    val cardId: String,
    val vocabularyId: String,
    val senseId: String,
    val mode: String,
    val prompt: String = "",
    val answer: String = "",
    val state: String = "",
) {
    /** True when the front shows the meaning/definition and the learner recalls the term. */
    val isReversePrompt: Boolean
        get() = mode == "meaning_to_term" ||
            mode == "definition_to_term" ||
            mode == "fa_to_word" ||
            mode == "en_to_word"
}
