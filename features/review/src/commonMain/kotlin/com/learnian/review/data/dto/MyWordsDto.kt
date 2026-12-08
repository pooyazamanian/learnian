package com.learnian.review.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One entry of the caller's own study plan (`GET learning/words`).
 *
 * The endpoint returns the learner's real vocabulary; the FSRS numbers come
 * from the review domain, not from this list, so the card model keeps neutral
 * scheduling values here instead of fabricating them.
 */
@Serializable
data class MyWordDto(
    @SerialName("vocabulary_id") val vocabularyId: String,
    @SerialName("lemma") val lemma: String,
    @SerialName("part_of_speech") val partOfSpeech: String? = null,
    @SerialName("cefr_level") val cefrLevel: String? = null,
    @SerialName("translation") val translation: String? = null,
    @SerialName("status") val status: String? = null,
    @SerialName("deck_title") val deckTitle: String? = null,
)

@Serializable
data class MyWordsResponseDto(
    @SerialName("items") val items: List<MyWordDto> = emptyList(),
)
