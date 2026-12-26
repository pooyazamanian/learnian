package com.learnian.review.domain.repository

import com.learnian.base.BaseRepository
import com.learnian.review.domain.model.FsrsRating
import com.learnian.review.domain.model.ReviewLibrary
import com.learnian.review.domain.model.ReviewQueuePage
import com.learnian.review.domain.model.WordReviewData

/**
 * Repository interface for vocabulary review, spaced repetition scheduling, and deep word analysis.
 */
interface ReviewRepository : BaseRepository<WordReviewData> {

    /**
     * Retrieves the complete vocabulary and review data for the specified [wordId].
     */
    suspend fun getWordDetail(wordId: String, cardId: String? = null): Result<WordReviewData>

    /**
     * Loads the review hub snapshot: every vocabulary card enriched with its
     * FSRS progress and saved state. All three hub sections read this one list.
     */
    suspend fun getLibrary(): Result<ReviewLibrary>

    /**
     * Loads the next page of today's review queue exactly as the server ordered it,
     * along with how many additional cards remain due after this page.
     */
    suspend fun getReviewQueue(
        deckId: String? = null,
        scope: String? = null,
    ): Result<ReviewQueuePage>

    /**
     * Grades one queue card, so the server can schedule it and report the next
     * card on the following queue read.
     */
    suspend fun submitReviewAnswer(cardId: String, rating: FsrsRating): Result<Unit>

    /**
     * Submits an FSRS rating for [wordId], updating the spaced repetition schedule.
     */
    suspend fun submitRating(wordId: String, rating: FsrsRating): Result<Unit>

    /**
     * Toggles the bookmark status for [wordId].
     * @return The updated bookmark state (true if bookmarked, false if unbookmarked).
     */
    suspend fun toggleBookmark(wordId: String): Result<Boolean>
}
