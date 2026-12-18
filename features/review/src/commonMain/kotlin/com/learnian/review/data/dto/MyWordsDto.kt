package com.learnian.review.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One entry of the caller's own study plan (`GET learning/words`).
 *
 * Every value comes from a stored row: content from the word and its learning
 * sense, progress from the FSRS card states, and the bookmark flag from the
 * caller's own bookmark row. Missing values stay null/default instead of being
 * filled with a sample.
 */
@Serializable
data class MyWordDto(
    @SerialName("vocabulary_id") val vocabularyId: String,
    @SerialName("lemma") val lemma: String,
    @SerialName("part_of_speech") val partOfSpeech: String? = null,
    @SerialName("part_of_speech_fa") val partOfSpeechFa: String? = null,
    @SerialName("cefr_level") val cefrLevel: String? = null,
    @SerialName("pronunciation_ipa") val pronunciationIpa: String? = null,
    @SerialName("translation") val translation: String? = null,
    @SerialName("definition") val definition: String? = null,
    @SerialName("example") val example: String? = null,
    @SerialName("example_translation") val exampleTranslation: String? = null,
    @SerialName("status") val status: String? = null,
    @SerialName("deck_title") val deckTitle: String? = null,
    @SerialName("is_bookmarked") val isBookmarked: Boolean = false,
    @SerialName("review_count") val reviewCount: Int = 0,
    @SerialName("stability_days") val stabilityDays: Double? = null,
    @SerialName("difficulty") val difficulty: Double? = null,
    @SerialName("last_reviewed_hours_ago") val lastReviewedHoursAgo: Int? = null,
    @SerialName("next_review_days") val nextReviewDays: Double? = null,
    @SerialName("mastery_percent") val masteryPercent: Int? = null,
)

@Serializable
data class MyWordsResponseDto(
    @SerialName("total") val total: Int = 0,
    @SerialName("offset") val offset: Int = 0,
    @SerialName("limit") val limit: Int = 0,
    @SerialName("items") val items: List<MyWordDto> = emptyList(),
)
