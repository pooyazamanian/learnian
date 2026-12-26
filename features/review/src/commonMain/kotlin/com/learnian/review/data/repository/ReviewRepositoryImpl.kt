package com.learnian.review.data.repository

import com.learnian.base.ResourceKey
import com.learnian.review.data.dto.MyWordDto
import com.learnian.review.data.mapper.toDomain
import com.learnian.review.data.remote.ReviewApi
import com.learnian.review.domain.model.FsrsRating
import com.learnian.review.domain.model.LibraryWord
import com.learnian.review.domain.model.ReviewLibrary
import com.learnian.review.domain.model.ReviewQueueCard
import com.learnian.review.domain.model.ReviewQueuePage
import com.learnian.review.domain.model.WordMasteryStatus
import com.learnian.review.domain.model.WordReviewData
import com.learnian.review.domain.model.buildReviewLibrary
import com.learnian.review.domain.repository.ReviewRepository
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Server-backed implementation of [ReviewRepository].
 *
 * The backend is the only source of words, progress and bookmarks. A failed read
 * returns the failure so the screen can show its error/empty state; the last
 * server response is held in memory so a refresh can keep it on screen, but no
 * bundled sample is ever presented as the learner's data.
 *
 * Bookmarks are written to the server first. The local copy changes only after
 * the backend acknowledges the write, so a failed call never looks like a saved
 * word.
 */
class ReviewRepositoryImpl(
    private val api: ReviewApi,
) : ReviewRepository {

    override val resourceKey: ResourceKey = ResourceKey("word_review")

    private val cache = mutableMapOf<String, WordReviewData>()
    private val bookmarkOverrides = mutableMapOf<String, Boolean>()

    override suspend fun getWordDetail(
        wordId: String,
        cardId: String?,
    ): Result<WordReviewData> {
        return api.fetchWordDetail(wordId, cardId)
            .map { dto -> dto.toDomain(wordId) }
            .recoverCatching { error -> cache[wordId] ?: throw error }
            .map { resolved ->
                val merged = resolved.copy(
                    isBookmarked = bookmarkOverrides[wordId] ?: resolved.isBookmarked,
                )
                cache[wordId] = merged
                merged
            }
    }

    /**
     * Builds the hub from the caller's real study-plan vocabulary. Every value
     * is copied from the response; the backend already resolved the word's
     * content, its FSRS state and the caller's bookmark.
     */
    override suspend fun getLibrary(): Result<ReviewLibrary> {
        return api.fetchMyWords()
            .map { words -> buildReviewLibrary(words.map(::toLibraryWord)) }
    }

    override suspend fun getReviewQueue(
        deckId: String?,
        scope: String?,
    ): Result<ReviewQueuePage> {
        return api.fetchQueue(deckId = deckId, scope = scope).map { page ->
            val cards = page.cards.mapNotNull { card ->
                val cardId = card.cardId
                val vocabularyId = card.vocabularyId
                if (cardId.isNullOrBlank() || vocabularyId.isNullOrBlank()) {
                    null
                } else {
                    ReviewQueueCard(
                        cardId = cardId,
                        vocabularyId = vocabularyId,
                        senseId = card.senseId.orEmpty(),
                        mode = card.mode.orEmpty(),
                        prompt = card.prompt.orEmpty(),
                        answer = card.answer.orEmpty(),
                        state = card.state.orEmpty(),
                    )
                }
            }
            val remaining = (page.newRemainingToday + page.reviewRemainingToday).coerceAtLeast(0)
            ReviewQueuePage(cards = cards, remainingAfterPage = remaining)
        }
    }

    override suspend fun submitReviewAnswer(cardId: String, rating: FsrsRating): Result<Unit> {
        // A retry must never schedule the same card twice, so every tap sends
        // its own key and a failed call is reported instead of retried silently.
        val key = "review-$cardId-${Random.nextLong()}"
        return api.submitAnswer(cardId = cardId, rating = rating.score, idempotencyKey = key)
    }

    override suspend fun submitRating(wordId: String, rating: FsrsRating): Result<Unit> {
        // The backend owns the schedule; its refusal must reach the caller.
        // A word with several meanings needs the page's sense, otherwise the
        // backend refuses an ambiguous grade with 409.
        return api.submitRating(wordId, rating.score, cache[wordId]?.senseId)
    }

    override suspend fun toggleBookmark(wordId: String): Result<Boolean> {
        val current = cache[wordId]?.isBookmarked
            ?: api.fetchWordDetail(wordId).getOrNull()?.toDomain(wordId)?.isBookmarked
            ?: return Result.failure(
                IllegalStateException("Bookmark state is unknown for $wordId"),
            )
        val isNowBookmarked = !current

        return api.setBookmark(wordId, isNowBookmarked).map {
            bookmarkOverrides[wordId] = isNowBookmarked
            cache[wordId]?.let { cached ->
                cache[wordId] = cached.copy(isBookmarked = isNowBookmarked)
            }
            isNowBookmarked
        }
    }

    private fun toLibraryWord(dto: MyWordDto): LibraryWord {
        // Library rows carry no sense id, so grading always starts from the
        // word page (which caches the sense).
        val masteryPercent = (dto.masteryPercent ?: 0).coerceIn(0, 100)
        return LibraryWord(
            wordId = dto.vocabularyId,
            term = dto.lemma,
            phonetic = dto.pronunciationIpa.orEmpty(),
            level = dto.cefrLevel?.uppercase().orEmpty(),
            partOfSpeechFa = dto.partOfSpeechFa.orEmpty(),
            partOfSpeechEn = dto.partOfSpeech.orEmpty(),
            meaning = dto.translation.orEmpty(),
            explanation = dto.definition.orEmpty(),
            simpleEnglishDefinition = dto.definition.orEmpty(),
            example = dto.example.orEmpty(),
            examplePersian = dto.exampleTranslation.orEmpty(),
            tags = listOfNotNull(dto.deckTitle?.takeIf { it.isNotBlank() }),
            isSaved = bookmarkOverrides[dto.vocabularyId] ?: dto.isBookmarked,
            masteryPercent = masteryPercent,
            reviewCount = dto.reviewCount,
            stabilityHours = ((dto.stabilityDays ?: 0.0) * 24).roundToInt(),
            difficulty = (dto.difficulty ?: 0.0).roundToInt(),
            lastReviewedHoursAgo = dto.lastReviewedHoursAgo ?: 0,
            nextReviewDays = (dto.nextReviewDays ?: 0.0).toFloat(),
            status = masteryStatus(masteryPercent),
        )
    }

    /**
     * The backend's `mastery_percent` is stability against the same threshold
     * the stats tab uses, so the badge follows the stored value instead of the
     * user's enrollment status.
     */
    private fun masteryStatus(percent: Int): WordMasteryStatus = when {
        percent >= 100 -> WordMasteryStatus.STABLE
        percent > 0 -> WordMasteryStatus.NEEDS_REVIEW
        else -> WordMasteryStatus.CHALLENGING
    }
}
