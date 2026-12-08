package com.learnian.review.data.repository

import com.learnian.base.ResourceKey
import com.learnian.review.data.mapper.toDomain
import com.learnian.review.data.mapper.toLibraryWord
import com.learnian.review.data.remote.ReviewApi
import com.learnian.review.data.sample.ReviewLibraryCatalog
import com.learnian.review.data.sample.WordCatalog
import com.learnian.review.domain.model.FsrsRating
import com.learnian.review.domain.model.LibraryWord
import com.learnian.review.domain.model.ReviewLibrary
import com.learnian.review.domain.model.WordMasteryStatus
import com.learnian.review.domain.model.WordReviewData
import com.learnian.review.domain.model.buildReviewLibrary
import com.learnian.review.domain.repository.ReviewRepository

/**
 * Offline-first implementation of [ReviewRepository].
 *
 * Resolution order for [getWordDetail]:
 * 1. Remote API (`GET words/{id}`) — authoritative, variable payload.
 * 2. Last in-memory copy — keeps the screen usable while the process is alive.
 * 3. Bundled [WordCatalog] — keeps the screen usable when the backend is offline.
 *
 * The review index (`review_progress.currentIndex`) is never recomputed here: it
 * is whatever the payload says, so it cannot drift or get stuck.
 * Bookmarks are applied locally first (optimistic) and pushed on a best-effort basis.
 */
class ReviewRepositoryImpl(
    private val api: ReviewApi,
    private val catalog: WordCatalog,
    private val libraryCatalog: ReviewLibraryCatalog,
) : ReviewRepository {

    override val resourceKey: ResourceKey = ResourceKey("word_review")

    private val cache = mutableMapOf<String, WordReviewData>()
    private val bookmarkOverrides = mutableMapOf<String, Boolean>()

    override suspend fun getWordDetail(wordId: String): Result<WordReviewData> {
        val remote = api.fetchWordDetail(wordId)
        val resolved = remote.getOrNull()?.toDomain(wordId)
            ?: cache[wordId]
            ?: catalog.find(wordId)

        if (resolved == null) {
            return Result.failure(
                remote.exceptionOrNull() ?: IllegalStateException("Word not found: $wordId"),
            )
        }

        val merged = resolved.copy(
            isBookmarked = bookmarkOverrides[wordId] ?: resolved.isBookmarked,
        )
        cache[wordId] = merged
        return Result.success(merged)
    }

    /**
     * Builds the hub from the caller's real study-plan vocabulary when the
     * backend is reachable, so the list reflects the words the learner actually
     * studies. This endpoint only carries the card identity plus the learner's
     * mastery state; the FSRS counters stay at the domain defaults (0) because
     * the review domain owns them and the deep-dive screen loads the full word
     * page on open. When the backend is offline the bundled catalog keeps the
     * hub usable.
     */
    override suspend fun getLibrary(): Result<ReviewLibrary> {
        val remoteWords = api.fetchMyWords()
        val words = if (remoteWords != null) {
            remoteWords.map { dto ->
                LibraryWord(
                    wordId = dto.vocabularyId,
                    term = dto.lemma,
                    phonetic = "",
                    level = dto.cefrLevel.orEmpty(),
                    partOfSpeechFa = "",
                    partOfSpeechEn = dto.partOfSpeech.orEmpty(),
                    meaning = dto.translation.orEmpty(),
                    explanation = "",
                    simpleEnglishDefinition = "",
                    example = "",
                    examplePersian = "",
                    tags = listOfNotNull(dto.deckTitle),
                    isSaved = bookmarkOverrides[dto.vocabularyId] ?: false,
                    masteryPercent = 0,
                    reviewCount = 0,
                    stabilityHours = 0,
                    difficulty = 3,
                    lastReviewedHoursAgo = 0,
                    nextReviewDays = 0f,
                    status = dto.status.toMasteryStatus(),
                )
            }
        } else {
            catalog.all().map { word ->
                word.toLibraryWord(
                    progress = libraryCatalog.progressFor(word.wordId),
                    isSaved = bookmarkOverrides[word.wordId] ?: word.isBookmarked,
                )
            }
        }

        return Result.success(buildReviewLibrary(words))
    }

    override suspend fun submitRating(wordId: String, rating: FsrsRating): Result<Unit> {
        // Best effort: the review queue position is owned by the backend, so a
        // network failure must not break the review flow. Nothing is written
        // back into `cache` — the index shown is always the one in the payload.
        api.submitRating(wordId, rating.score)
        return Result.success(Unit)
    }

    override suspend fun toggleBookmark(wordId: String): Result<Boolean> {
        val current = cache[wordId]?.isBookmarked
            ?: catalog.find(wordId)?.isBookmarked
            ?: false
        val isNowBookmarked = !current

        // Local override wins over the server value until the next sync.
        bookmarkOverrides[wordId] = isNowBookmarked

        cache[wordId]?.let { cached ->
            cache[wordId] = cached.copy(isBookmarked = isNowBookmarked)
        }

        api.setBookmark(wordId, isNowBookmarked)
        return Result.success(isNowBookmarked)
    }

    /**
     * `learning/words` reports the mastery state as text. Accept the names the
     * domain already knows (case-insensitively) and otherwise keep the domain
     * default: an unrecognised spelling must not be turned into a new claim.
     */
    private fun String?.toMasteryStatus(): WordMasteryStatus {
        return WordMasteryStatus.entries
            .firstOrNull { status -> status.name.equals(this?.trim(), ignoreCase = true) }
            ?: WordMasteryStatus.CHALLENGING
    }
}
