package com.learnian.review.presentation.mvi

import com.learnian.base.LoadableUiState
import com.learnian.base.UiEffect
import com.learnian.base.UiIntent
import com.learnian.base.UiText
import com.learnian.core.ui.component.toast.ClayToastType
import com.learnian.review.domain.model.ReviewLibrary

/** The three sub-pages of the review tab. */
enum class ReviewSection {
    NOTEBOOK,
    DICTIONARY,
    SAVED,
}

/** Quick filters of the review notebook. */
enum class NotebookFilter {
    ALL,
    FREQUENT,
    NEEDS_REVIEW,
}

/** User actions of the review hub. */
sealed interface ReviewHubIntent : UiIntent {
    data object LoadLibrary : ReviewHubIntent
    data object Refresh : ReviewHubIntent

    /** Re-reads the library silently (e.g. after returning from a word detail). */
    data object SyncLibrary : ReviewHubIntent
    data class SelectSection(val section: ReviewSection) : ReviewHubIntent
    data class SelectNotebookFilter(val filter: NotebookFilter) : ReviewHubIntent
    data class SelectPartOfSpeech(val partOfSpeech: String?) : ReviewHubIntent
    data class SelectTag(val tag: String?) : ReviewHubIntent
    data class Search(val query: String) : ReviewHubIntent
    data class ToggleSaved(val wordId: String) : ReviewHubIntent
    data class OpenWord(val wordId: String) : ReviewHubIntent
    data class StartReview(val wordId: String) : ReviewHubIntent
    data object StartSavedReview : ReviewHubIntent
    data object StartFreeBrowse : ReviewHubIntent
    data object StartSavedQuiz : ReviewHubIntent
    data object OpenLearningPacks : ReviewHubIntent
}

/** Immutable MVI state of the hub. */
data class ReviewHubState(
    override val isLoading: Boolean = true,
    override val data: ReviewLibrary? = null,
    override val cachedData: ReviewLibrary? = null,
    override val errorMessage: String? = null,
    override val supportsCache: Boolean = true,
    val section: ReviewSection = ReviewSection.NOTEBOOK,
    val notebookFilter: NotebookFilter = NotebookFilter.ALL,
    val partOfSpeech: String? = null,
    val tag: String? = null,
    val searchQuery: String = "",
) : LoadableUiState<ReviewLibrary> {
    val library: ReviewLibrary? get() = safeData
}

/** One-off hub side effects: navigation and Clay toasts. */
sealed interface ReviewHubEffect : UiEffect {
    data class OpenWordDetail(val wordId: String) : ReviewHubEffect
    data class StartQuickReview(val wordId: String) : ReviewHubEffect
    data object OpenSavedReview : ReviewHubEffect
    data object OpenFreeBrowse : ReviewHubEffect
    data object OpenSavedQuiz : ReviewHubEffect
    data object OpenLearningPacks : ReviewHubEffect
    data class ShowToast(
        val message: UiText,
        val type: ClayToastType = ClayToastType.Info,
    ) : ReviewHubEffect
}
