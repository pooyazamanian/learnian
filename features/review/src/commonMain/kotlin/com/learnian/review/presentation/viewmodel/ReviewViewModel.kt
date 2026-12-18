package com.learnian.review.presentation.viewmodel

import com.learnian.base.BaseViewModel
import com.learnian.base.UiText
import com.learnian.core.ui.component.toast.ClayToastType
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.review_audio_playing
import com.learnian.core.view.resources.review_bookmark_added
import com.learnian.core.view.resources.review_bookmark_removed
import com.learnian.core.view.resources.review_error_bookmark
import com.learnian.core.view.resources.review_error_load
import com.learnian.core.view.resources.review_error_rate
import com.learnian.core.view.resources.review_session_done
import com.learnian.core.view.resources.review_session_empty
import com.learnian.review.domain.model.FsrsRating
import com.learnian.review.domain.model.ReviewQueueCard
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
) : BaseViewModel<ReviewState, ReviewIntent, ReviewEffect>(ReviewState()) {

    override fun onIntent(intent: ReviewIntent) {
        when (intent) {
            is ReviewIntent.StartSession -> startSession()
            is ReviewIntent.LoadWord -> loadWord(wordId = intent.wordId, force = false)
            is ReviewIntent.RefreshWord -> loadWord(wordId = currentState.currentWordId, force = true)
            is ReviewIntent.RateWord -> rateCurrent(rating = intent.rating)
            is ReviewIntent.ToggleBookmark -> toggleBookmark()
            is ReviewIntent.PlayAudio -> playAudio(intent.locale)
            is ReviewIntent.NavigateToWordDetail -> {
                val wordId = currentState.wordData?.wordId ?: currentState.currentWordId
                if (wordId.isNotBlank()) {
                    sendEffect(ReviewEffect.NavigateToWordDetail(wordId))
                }
            }

            is ReviewIntent.NavigateBack -> sendEffect(ReviewEffect.NavigateBack)
        }
    }

    // ------------------------------------------------------------------
    // Server session
    // ------------------------------------------------------------------

    private fun startSession() {
        updateState { ReviewState(isLoading = true) }

        launchWithHandler {
            getReviewQueueUseCase().fold(
                onSuccess = { cards ->
                    if (cards.isEmpty()) {
                        updateState { copy(isLoading = false) }
                        sendEffect(
                            ReviewEffect.ShowToast(
                                message = UiText.Resource(Res.string.review_session_empty),
                                type = ClayToastType.Info,
                            ),
                        )
                        sendEffect(ReviewEffect.NavigateBack)
                    } else {
                        updateState { copy(sessionCards = cards, sessionIndex = 0) }
                        loadSessionCard(cards.first())
                    }
                },
                onFailure = {
                    val message = UiText.Resource(Res.string.review_error_load).asStringAsync()
                    updateState { copy(isLoading = false, errorMessage = message) }
                },
            )
        }
    }

    private fun loadSessionCard(card: ReviewQueueCard) {
        loadWord(wordId = card.vocabularyId, force = true)
    }

    private fun rateSessionCard(rating: FsrsRating) {
        val card = currentState.sessionCard ?: return
        if (currentState.wordData == null || currentState.isRating) return

        updateState { copy(isRating = true) }

        launchWithHandler {
            submitReviewAnswerUseCase(card.cardId, rating).fold(
                onSuccess = {
                    val cards = currentState.sessionCards
                    val nextIndex = currentState.sessionIndex + 1
                    if (nextIndex >= cards.size) {
                        // The server queue is finished: leave the session
                        // instead of showing a stale card again.
                        updateState {
                            copy(
                                isRating = false,
                                sessionCards = emptyList(),
                                sessionIndex = 0,
                            )
                        }
                        sendEffect(
                            ReviewEffect.ShowToast(
                                message = UiText.Resource(Res.string.review_session_done),
                                type = ClayToastType.Success,
                            ),
                        )
                        sendEffect(ReviewEffect.NavigateBack)
                    } else {
                        updateState { copy(isRating = false, sessionIndex = nextIndex) }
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
    // Single word
    // ------------------------------------------------------------------

    private fun loadWord(wordId: String, force: Boolean) {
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
            getWordDetailUseCase(wordId).fold(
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
}
