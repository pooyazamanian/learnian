package com.learnian.review.presentation.mvi

import com.learnian.base.LoadableUiState
import com.learnian.base.UiEffect
import com.learnian.base.UiIntent
import com.learnian.base.UiText
import com.learnian.core.ui.component.toast.ClayToastType
import com.learnian.review.domain.model.FsrsRating
import com.learnian.review.domain.model.ReviewQueueCard
import com.learnian.review.domain.model.WordReviewData

/**
 * User actions accepted by the review flow (flashcard + word detail).
 */
sealed interface ReviewIntent : UiIntent {
    /**
     * Starts a review session: the server returns the cards and their order,
     * optionally scoped to one [deckId] (e.g. the Saved Words pack).
     */
    data class StartSession(
        val deckId: String? = null,
        val scope: String? = null,
    ) : ReviewIntent

    /**
     * Starts FSRS-safe free review/self-test over previously studied words,
     * optionally starting at [startWordId]. Never mutates FSRS schedules.
     */
    data class StartFreeBrowse(
        val startWordId: String? = null,
        val savedOnly: Boolean = false,
    ) : ReviewIntent

    /** Loads the word identified by [wordId] (navigation argument). */
    data class LoadWord(val wordId: String) : ReviewIntent

    /** Re-fetches the currently displayed word while keeping it on screen. */
    data object RefreshWord : ReviewIntent

    /** Flips the flashcard from question front to full answer back. */
    data object RevealAnswer : ReviewIntent

    /** Toggles between read-only browsing and hidden-answer self-test in free browse mode. */
    data class SetBrowseSelfTest(val enabled: Boolean) : ReviewIntent

    /** Advances to the next word in FSRS-safe free browse mode. */
    data object NextBrowseWord : ReviewIntent

    /** Submits a 4-tier FSRS grade. */
    data class RateWord(val rating: FsrsRating) : ReviewIntent

    /** Toggles the bookmark flag of the current word. */
    data object ToggleBookmark : ReviewIntent

    /** Plays the pronunciation of the given accent locale ("US" / "UK"). */
    data class PlayAudio(val locale: String) : ReviewIntent

    /** Opens the deep-dive word detail screen for the current word. */
    data object NavigateToWordDetail : ReviewIntent

    /** Pops the current screen. */
    data object NavigateBack : ReviewIntent
}

/**
 * Immutable MVI state with cache retention: a failed refresh or rating never wipes
 * the word that is already visible on screen.
 */
data class ReviewState(
    override val isLoading: Boolean = true,
    override val data: WordReviewData? = null,
    override val cachedData: WordReviewData? = null,
    override val errorMessage: String? = null,
    override val supportsCache: Boolean = true,
    val currentWordId: String = "",
    /** Optional deck/scope filter for the active review session. */
    val sessionDeckId: String? = null,
    val sessionScope: String? = null,
    /** Current page of today's server queue; empty outside a session. */
    val sessionCards: List<ReviewQueueCard> = emptyList(),
    val sessionIndex: Int = 0,
    /** Cards already completed on earlier pages of this session (for >100 card queues). */
    val sessionCompletedOffset: Int = 0,
    /** Additional cards still waiting on the server after the current page. */
    val sessionRemainingOnServer: Int = 0,
    /** Fixed Lurn points accumulated during the active FSRS session (+5 per graded card). */
    val sessionLurnEarned: Int = 0,
    /** Whether the answer side of the flashcard is visible. */
    val isAnswerRevealed: Boolean = false,
    /** FSRS-safe free review mode over learned words (never submits grades). */
    val isFreeBrowse: Boolean = false,
    /** Inside free browse: true hides the answer until "Show answer" is tapped. */
    val isBrowseSelfTest: Boolean = false,
    val browseWordIds: List<String> = emptyList(),
    val browseIndex: Int = 0,
    val isRating: Boolean = false,
    val isBookmarkUpdating: Boolean = false,
    val isAudioPlaying: Boolean = false,
    val playingLocale: String? = null,
) : LoadableUiState<WordReviewData> {
    val wordData: WordReviewData? get() = safeData

    /** The queue card currently on screen, or `null` outside a session. */
    val sessionCard: ReviewQueueCard? get() = sessionCards.getOrNull(sessionIndex)

    val hasMoreSessionCards: Boolean get() = sessionRemainingOnServer > 0

    val sessionCurrentPosition: Int get() = sessionCompletedOffset + sessionIndex + 1

    val sessionTotalCount: Int get() = sessionCompletedOffset + sessionCards.size + sessionRemainingOnServer

    val hasNextBrowseWord: Boolean get() = browseIndex + 1 < browseWordIds.size
}

/**
 * One-off side effects (navigation and Clay toasts).
 */
sealed interface ReviewEffect : UiEffect {
    data object NavigateBack : ReviewEffect
    data class NavigateToWordDetail(val wordId: String) : ReviewEffect
    data class ShowToast(
        val message: UiText,
        val type: ClayToastType = ClayToastType.Info,
    ) : ReviewEffect

    data object WordRatedSuccessfully : ReviewEffect
}
