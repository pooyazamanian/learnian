package com.learnian.review.presentation.viewmodel

import com.learnian.base.BaseViewModel
import com.learnian.base.UiText
import com.learnian.core.system.analytics.Analytics
import com.learnian.core.system.analytics.AnalyticsEvent
import com.learnian.core.ui.component.toast.ClayToastType
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.review_again_requeued
import com.learnian.core.view.resources.review_audio_playing
import com.learnian.core.view.resources.review_bookmark_added
import com.learnian.core.view.resources.review_bookmark_removed
import com.learnian.core.view.resources.review_browse_done
import com.learnian.core.view.resources.review_browse_empty
import com.learnian.core.view.resources.review_error_bookmark
import com.learnian.core.view.resources.review_error_load
import com.learnian.core.view.resources.review_error_rate
import com.learnian.core.view.resources.review_session_done
import com.learnian.core.view.resources.review_session_done_with_lurn
import com.learnian.core.view.resources.review_session_empty
import com.learnian.review.domain.model.FsrsRating
import com.learnian.review.domain.model.ReviewQueueCard
import com.learnian.review.domain.usecase.GetFreeBrowseWordIdsUseCase
import com.learnian.review.domain.usecase.GetReviewQueueUseCase
import com.learnian.review.domain.usecase.GetWordDetailUseCase
import com.learnian.review.domain.usecase.RateWordUseCase
import com.learnian.review.domain.usecase.SubmitReviewAnswerUseCase
import com.learnian.review.domain.usecase.ToggleBookmarkUseCase
import com.learnian.review.presentation.mvi.ReviewEffect
import com.learnian.review.presentation.mvi.ReviewIntent
import com.learnian.review.presentation.mvi.ReviewState
import kotlinx.coroutines.delay

/**
 * Shared ViewModel behind the flashcard review screen and the word-detail screen.
 *
 * Two review modes share one state:
 * - **Session**: [ReviewIntent.StartSession] reads today's queue from the
 *   server, shows the first card and moves to the next server card after every
 *   grade, until the queue ends.
 * - **Single word**: [ReviewIntent.LoadWord] opens the wordid taken from
 *   navigation, e.g. from the review hub.
 *
 * In both modes the backend owns the word content, the schedule and the
 * bookmark flag.
 */
class ReviewViewModel(
    private val getWordDetailUseCase: GetWordDetailUseCase,
    private val rateWordUseCase: RateWordUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase,
    private val getReviewQueueUseCase: GetReviewQueueUseCase,
    private val submitReviewAnswerUseCase: SubmitReviewAnswerUseCase,
    private val getFreeBrowseWordIdsUseCase: GetFreeBrowseWordIdsUseCase,
) : BaseViewModel<ReviewState, ReviewIntent, ReviewEffect>(ReviewState()) {

    override fun onIntent(intent: ReviewIntent) {
        when (intent) {
            is ReviewIntent.StartSession -> startSession(intent.deckId, intent.scope)
            is ReviewIntent.StartFreeBrowse -> startFreeBrowse(
                startWordId = intent.startWordId,
                savedOnly = intent.savedOnly,
            )
            is ReviewIntent.LoadWord -> loadWord(wordId = intent.wordId, force = false)
            is ReviewIntent.RefreshWord -> loadWord(
                wordId = currentState.currentWordId,
                force = true,
                cardId = currentState.sessionCard?.cardId,
            )

            is ReviewIntent.RevealAnswer -> {
                updateState { copy(isAnswerRevealed = true) }
                Analytics.track(
                    AnalyticsEvent.ReviewAnswerRevealed(
                        mode = if (currentState.isFreeBrowse) "free_browse" else "fsrs",
                    ),
                )
            }
            is ReviewIntent.SetBrowseSelfTest -> updateState {
                copy(
                    isBrowseSelfTest = intent.enabled,
                    isAnswerRevealed = !intent.enabled,
                )
            }

            is ReviewIntent.NextBrowseWord -> nextBrowseWord()
            is ReviewIntent.RateWord -> rateCurrent(rating = intent.rating)
            is ReviewIntent.ToggleBookmark -> toggleBookmark()
            is ReviewIntent.PlayAudio -> playAudio(intent.locale)
            is ReviewIntent.NavigateToWordDetail -> {
                val wordId = currentState.wordData?.wordId ?: currentState.currentWordId
                if (wordId.isNotBlank()) {
                    Analytics.track(AnalyticsEvent.WordDetailOpened(wordId = wordId))
                    sendEffect(ReviewEffect.NavigateToWordDetail(wordId))
                }
            }

            is ReviewIntent.NavigateBack -> sendEffect(ReviewEffect.NavigateBack)
        }
    }

    // ------------------------------------------------------------------
    // Server session
    // ------------------------------------------------------------------

    private fun startSession(deckId: String? = null, scope: String? = null) {
        updateState { ReviewState(isLoading = true, sessionDeckId = deckId, sessionScope = scope) }

        launchWithHandler {
            getReviewQueueUseCase(deckId = deckId, scope = scope).fold(
                onSuccess = { page ->
                    if (page.cards.isEmpty()) {
                        updateState { copy(isLoading = false) }
                        sendEffect(
                            ReviewEffect.ShowToast(
                                message = UiText.Resource(Res.string.review_session_empty),
                                type = ClayToastType.Info,
                            ),
                        )
                        sendEffect(ReviewEffect.NavigateBack)
                    } else {
                        Analytics.track(
                            AnalyticsEvent.ReviewSessionStarted(
                                mode = "fsrs",
                                initialCount = page.cards.size + page.remainingAfterPage,
                            ),
                        )
                        updateState {
                            copy(
                                sessionCards = page.cards,
                                sessionIndex = 0,
                                sessionCompletedOffset = 0,
                                sessionRemainingOnServer = page.remainingAfterPage,
                                isAnswerRevealed = false,
                                isFreeBrowse = false,
                            )
                        }
                        loadSessionCard(page.cards.first())
                    }
                },
                onFailure = {
                    val message = UiText.Resource(Res.string.review_error_load).asStringAsync()
                    updateState { copy(isLoading = false, errorMessage = message) }
                },
            )
        }
    }

    private fun loadNextSessionPage(completedCount: Int) {
        updateState {
            copy(
                isLoading = true,
                isRating = false,
                isAnswerRevealed = false,
                errorMessage = null,
            )
        }

        launchWithHandler {
            getReviewQueueUseCase(
                deckId = currentState.sessionDeckId,
                scope = currentState.sessionScope,
            ).fold(
                onSuccess = { page ->
                    if (page.cards.isEmpty()) {
                        finishSession()
                    } else {
                        updateState {
                            copy(
                                sessionCards = page.cards,
                                sessionIndex = 0,
                                sessionCompletedOffset = completedCount,
                                sessionRemainingOnServer = page.remainingAfterPage,
                                isAnswerRevealed = false,
                            )
                        }
                        loadSessionCard(page.cards.first())
                    }
                },
                onFailure = {
                    val message = UiText.Resource(Res.string.review_error_load).asStringAsync()
                    updateState { copy(isLoading = false, errorMessage = message) }
                },
            )
        }
    }

    private fun finishSession() {
        val earned = currentState.sessionLurnEarned
        Analytics.track(
            AnalyticsEvent.ReviewSessionCompleted(mode = "fsrs", lurnEarned = earned),
        )
        updateState {
            copy(
                isLoading = false,
                isRating = false,
                isAnswerRevealed = false,
                sessionCards = emptyList(),
                sessionIndex = 0,
                sessionCompletedOffset = 0,
                sessionRemainingOnServer = 0,
                sessionLurnEarned = 0,
            )
        }
        sendEffect(
            ReviewEffect.ShowToast(
                message = if (earned > 0) {
                    UiText.Resource(Res.string.review_session_done_with_lurn, earned.toString())
                } else {
                    UiText.Resource(Res.string.review_session_done)
                },
                type = ClayToastType.Success,
            ),
        )
        sendEffect(ReviewEffect.NavigateBack)
    }

    private fun loadSessionCard(card: ReviewQueueCard) {
        updateState { copy(isAnswerRevealed = false) }
        loadWord(wordId = card.vocabularyId, force = true, cardId = card.cardId)
    }

    private fun rateSessionCard(rating: FsrsRating) {
        val card = currentState.sessionCard ?: return
        if (currentState.wordData == null || currentState.isRating) return

        updateState { copy(isRating = true) }

        launchWithHandler {
            submitReviewAnswerUseCase(card.cardId, rating).fold(
                onSuccess = {
                    Analytics.track(
                        AnalyticsEvent.ReviewCardRated(
                            rating = rating.name.lowercase(),
                            mode = "fsrs",
                            wordId = card.vocabularyId,
                        ),
                    )
                    val existingCards = currentState.sessionCards
                    val cards = if (rating == FsrsRating.AGAIN) {
                        // Standard Anki/FSRS intra-session re-queue: Again puts the
                        // card into short learning/relearning so it returns later
                        // in this same session.
                        existingCards + card
                    } else {
                        existingCards
                    }
                    if (rating == FsrsRating.AGAIN) {
                        sendEffect(
                            ReviewEffect.ShowToast(
                                message = UiText.Resource(Res.string.review_again_requeued),
                                type = ClayToastType.Info,
                            ),
                        )
                    }
                    val updatedLurn = currentState.sessionLurnEarned + REVIEW_LURN_PER_CARD
                    val nextIndex = currentState.sessionIndex + 1
                    if (nextIndex >= cards.size) {
                        updateState { copy(sessionLurnEarned = updatedLurn) }
                        if (currentState.hasMoreSessionCards) {
                            // Automatically load the next page of due cards from the server.
                            loadNextSessionPage(
                                completedCount = currentState.sessionCompletedOffset + cards.size,
                            )
                        } else {
                            finishSession()
                        }
                    } else {
                        updateState {
                            copy(
                                isRating = false,
                                isAnswerRevealed = false,
                                sessionCards = cards,
                                sessionIndex = nextIndex,
                                sessionLurnEarned = updatedLurn,
                            )
                        }
                        loadSessionCard(cards[nextIndex])
                    }
                },
                onFailure = {
                    updateState { copy(isRating = false) }
                    sendEffect(
                        ReviewEffect.ShowToast(
                            message = UiText.Resource(Res.string.review_error_rate),
                            type = ClayToastType.Error,
                        ),
                    )
                },
            )
        }
    }

    // ------------------------------------------------------------------
    // FSRS-safe free browse & self-test
    // ------------------------------------------------------------------

    private fun startFreeBrowse(startWordId: String?, savedOnly: Boolean = false) {
        updateState {
            ReviewState(
                isLoading = true,
                isFreeBrowse = true,
                isBrowseSelfTest = false,
                isAnswerRevealed = true,
            )
        }

        launchWithHandler {
            getFreeBrowseWordIdsUseCase(startWordId = startWordId, savedOnly = savedOnly).fold(
                onSuccess = { wordIds ->
                    if (wordIds.isEmpty()) {
                        updateState { copy(isLoading = false) }
                        sendEffect(
                            ReviewEffect.ShowToast(
                                message = UiText.Resource(Res.string.review_browse_empty),
                                type = ClayToastType.Info,
                            ),
                        )
                        sendEffect(ReviewEffect.NavigateBack)
                    } else {
                        Analytics.track(
                            AnalyticsEvent.ReviewSessionStarted(
                                mode = "free_browse",
                                initialCount = wordIds.size,
                            ),
                        )
                        updateState {
                            copy(
                                isFreeBrowse = true,
                                isBrowseSelfTest = false,
                                isAnswerRevealed = true,
                                browseWordIds = wordIds,
                                browseIndex = 0,
                            )
                        }
                        loadWord(wordId = wordIds.first(), force = true)
                    }
                },
                onFailure = {
                    val message = UiText.Resource(Res.string.review_error_load).asStringAsync()
                    updateState { copy(isLoading = false, errorMessage = message) }
                },
            )
        }
    }

    private fun nextBrowseWord() {
        val wordIds = currentState.browseWordIds
        val nextIndex = currentState.browseIndex + 1
        if (nextIndex >= wordIds.size) {
            Analytics.track(
                AnalyticsEvent.ReviewSessionCompleted(mode = "free_browse", lurnEarned = 0),
            )
            sendEffect(
                ReviewEffect.ShowToast(
                    message = UiText.Resource(Res.string.review_browse_done),
                    type = ClayToastType.Success,
                ),
            )
            sendEffect(ReviewEffect.NavigateBack)
            return
        }
        val shouldReveal = !currentState.isBrowseSelfTest
        updateState {
            copy(
                browseIndex = nextIndex,
                isAnswerRevealed = shouldReveal,
            )
        }
        loadWord(wordId = wordIds[nextIndex], force = true)
    }

    // ------------------------------------------------------------------
    // Single word
    // ------------------------------------------------------------------

    private fun loadWord(wordId: String, force: Boolean, cardId: String? = null) {
        if (wordId.isBlank()) return
        if (!force && currentState.currentWordId == wordId && currentState.wordData != null) return

        val isSameWord = currentState.currentWordId == wordId
        val visibleWord = if (isSameWord) currentState.safeData else null
        updateState {
            copy(
                isLoading = true,
                currentWordId = wordId,
                data = if (isSameWord) data else null,
                cachedData = visibleWord,
                errorMessage = null,
            )
        }

        launchWithHandler {
            getWordDetailUseCase(wordId, cardId).fold(
                onSuccess = { word ->
                    updateState {
                        copy(
                            isLoading = false,
                            data = word,
                            cachedData = word,
                            errorMessage = null,
                        )
                    }
                },
                onFailure = {
                    val message = UiText.Resource(Res.string.review_error_load).asStringAsync()
                    updateState {
                        copy(
                            isLoading = false,
                            errorMessage = message,
                        )
                    }
                },
            )
        }
    }

    private fun rateCurrent(rating: FsrsRating) {
        // Inside a session the server card is the unit that gets graded.
        if (currentState.sessionCard != null) {
            rateSessionCard(rating)
            return
        }
        rateWord(rating)
    }

    private fun rateWord(rating: FsrsRating) {
        val word = currentState.wordData ?: return
        if (currentState.isRating) return

        updateState { copy(isRating = true) }

        launchWithHandler {
            rateWordUseCase(word.wordId, rating).fold(
                onSuccess = {
                    Analytics.track(
                        AnalyticsEvent.ReviewCardRated(
                            rating = rating.name.lowercase(),
                            mode = "single_word",
                            wordId = word.wordId,
                        ),
                    )
                    updateState { copy(isRating = false) }
                    sendEffect(ReviewEffect.WordRatedSuccessfully)
                    // The due date, progress and interval labels are owned by
                    // the backend; re-read them instead of showing stale ones.
                    loadWord(word.wordId, force = true)
                },
                onFailure = {
                    updateState { copy(isRating = false) }
                    sendEffect(
                        ReviewEffect.ShowToast(
                            message = UiText.Resource(Res.string.review_error_rate),
                            type = ClayToastType.Error,
                        ),
                    )
                },
            )
        }
    }

    private fun toggleBookmark() {
        val word = currentState.wordData ?: return
        if (currentState.isBookmarkUpdating) return

        updateState { copy(isBookmarkUpdating = true) }

        launchWithHandler {
            toggleBookmarkUseCase(word.wordId).fold(
                onSuccess = { isBookmarked ->
                    Analytics.track(
                        AnalyticsEvent.WordBookmarkToggled(
                            wordId = word.wordId,
                            bookmarked = isBookmarked,
                        ),
                    )
                    val updated = word.copy(isBookmarked = isBookmarked)
                    updateState {
                        copy(
                            isBookmarkUpdating = false,
                            data = updated,
                            cachedData = updated,
                        )
                    }
                    sendEffect(
                        ReviewEffect.ShowToast(
                            message = UiText.Resource(
                                if (isBookmarked) {
                                    Res.string.review_bookmark_added
                                } else {
                                    Res.string.review_bookmark_removed
                                },
                            ),
                            type = ClayToastType.Success,
                        ),
                    )
                },
                onFailure = {
                    updateState { copy(isBookmarkUpdating = false) }
                    sendEffect(
                        ReviewEffect.ShowToast(
                            message = UiText.Resource(Res.string.review_error_bookmark),
                            type = ClayToastType.Error,
                        ),
                    )
                },
            )
        }
    }

    private fun playAudio(locale: String) {
        if (currentState.isAudioPlaying) return

        Analytics.track(AnalyticsEvent.WordAudioPlayed(locale = locale))
        updateState { copy(isAudioPlaying = true, playingLocale = locale) }
        sendEffect(
            ReviewEffect.ShowToast(
                message = UiText.Resource(Res.string.review_audio_playing, locale),
                type = ClayToastType.Info,
            ),
        )

        launchWithHandler {
            delay(1_200)
            updateState { copy(isAudioPlaying = false, playingLocale = null) }
        }
    }

    private companion object {
        const val REVIEW_LURN_PER_CARD = 5
    }
}
