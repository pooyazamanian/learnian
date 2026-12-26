package com.learnian.review.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.learnian.base.UiText
import com.learnian.core.ui.component.button.ClayButton
import com.learnian.core.ui.component.button.ClayButtonVariant
import com.learnian.core.ui.component.chip.ClayChipStyle
import com.learnian.core.ui.component.chip.ClayStatusChip
import com.learnian.core.ui.component.shimmer.ShimmerBox
import com.learnian.core.ui.component.shimmer.ShimmerCard
import com.learnian.core.ui.component.shimmer.ShimmerCircle
import com.learnian.core.ui.component.shimmer.rememberShimmerBrush
import com.learnian.core.ui.component.toast.ClayToastType
import com.learnian.core.ui.component.toast.rememberClayToastHostState
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.ui.theme.Spacing
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.review_finish_browse
import com.learnian.core.view.resources.review_free_browse_badge
import com.learnian.core.view.resources.review_free_mode_quiz
import com.learnian.core.view.resources.review_free_mode_read
import com.learnian.core.view.resources.review_next_word
import com.learnian.core.view.resources.review_rated_success
import com.learnian.core.view.resources.review_show_answer
import com.learnian.review.presentation.component.ReviewCardContent
import com.learnian.review.presentation.component.ReviewCoachBanner
import com.learnian.review.presentation.component.ReviewFsrsRatingBar
import com.learnian.review.presentation.component.ReviewTopHeader
import com.learnian.review.presentation.mvi.ReviewEffect
import com.learnian.review.presentation.mvi.ReviewIntent
import com.learnian.review.presentation.viewmodel.ReviewViewModel
import com.learnian.ui.base.BaseScreen
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Daily review flashcard screen.
 *
 * - Default (`freeBrowse = false, wordId == null`): standard Anki + FSRS
 *   active-recall session driven by today's server queue (front question ->
 *   Show answer -> 4 FSRS ratings).
 * - Free browse (`freeBrowse = true`): FSRS-safe review over learned words
 *   with a toggle between Read-only and Self-test, stepping through with one
 *   button and never mutating FSRS schedules.
 */
@Composable
fun WordReviewScreen(
    wordId: String?,
    onBackClick: () -> Unit,
    onNavigateToWordDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    freeBrowse: Boolean = false,
    deckId: String? = null,
    scope: String? = null,
    viewModel: ReviewViewModel = koinViewModel(
        key = "review-${wordId.orEmpty()}-$freeBrowse-${deckId.orEmpty()}-${scope.orEmpty()}",
    ),
) {
    val state by viewModel.uiState.collectAsState()
    val toastHostState = rememberClayToastHostState()
    val toastScope = rememberCoroutineScope()

    LaunchedEffect(wordId, freeBrowse, deckId, scope) {
        val isSavedOnly = scope == "saved"
        when {
            freeBrowse -> viewModel.dispatch(
                ReviewIntent.StartFreeBrowse(startWordId = wordId, savedOnly = isSavedOnly),
            )
            wordId == null -> viewModel.dispatch(
                ReviewIntent.StartSession(deckId = deckId, scope = scope),
            )
            else -> viewModel.dispatch(
                ReviewIntent.StartFreeBrowse(startWordId = wordId, savedOnly = isSavedOnly),
            )
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ReviewEffect.NavigateBack -> onBackClick()
                is ReviewEffect.NavigateToWordDetail -> onNavigateToWordDetail(effect.wordId)
                is ReviewEffect.WordRatedSuccessfully -> {
                    val message = UiText.Resource(Res.string.review_rated_success).asStringAsync()
                    toastHostState.show(toastScope, message, ClayToastType.Success)
                }

                is ReviewEffect.ShowToast -> {
                    val message = effect.message.asStringAsync()
                    toastHostState.show(toastScope, message, effect.type)
                }
            }
        }
    }

    BaseScreen(
        state = state,
        isRefreshing = state.isRefreshing,
        toastHostState = toastHostState,
        onRefresh = { viewModel.dispatch(ReviewIntent.RefreshWord) },
        onRetry = {
            val isSavedOnly = scope == "saved"
            when {
                freeBrowse -> viewModel.dispatch(
                    ReviewIntent.StartFreeBrowse(startWordId = wordId, savedOnly = isSavedOnly),
                )
                wordId == null -> viewModel.dispatch(
                    ReviewIntent.StartSession(deckId = deckId, scope = scope),
                )
                else -> viewModel.dispatch(
                    ReviewIntent.StartFreeBrowse(startWordId = wordId, savedOnly = isSavedOnly),
                )
            }
        },
        loadingContent = { WordReviewSkeleton() },
        modifier = modifier.fillMaxSize(),
    ) { word ->
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.Medium, vertical = Spacing.Small),
                verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
            ) {
                val headerProgress = when {
                    state.isFreeBrowse && state.browseWordIds.isNotEmpty() -> {
                        word.reviewProgress.copy(
                            currentIndex = state.browseIndex + 1,
                            totalCount = state.browseWordIds.size,
                        )
                    }

                    state.sessionCards.isNotEmpty() -> {
                        word.reviewProgress.copy(
                            currentIndex = state.sessionCurrentPosition,
                            totalCount = state.sessionTotalCount,
                        )
                    }

                    else -> word.reviewProgress
                }
                ReviewTopHeader(
                    progressInfo = headerProgress,
                    level = word.level,
                    lesson = word.lesson,
                    onBackClick = { viewModel.dispatch(ReviewIntent.NavigateBack) },
                )

                if (state.isFreeBrowse) {
                    FreeBrowseModeBar(
                        isSelfTest = state.isBrowseSelfTest,
                        onSelectSelfTest = { enabled ->
                            viewModel.dispatch(ReviewIntent.SetBrowseSelfTest(enabled))
                        },
                    )
                }

                // The page endpoint carries no coach tip; an empty banner
                // would look like content the server never sent.
                if (word.reviewProgress.coachTip.isNotBlank()) {
                    ReviewCoachBanner(progressInfo = word.reviewProgress)
                }

                ReviewCardContent(
                    wordData = word,
                    onToggleBookmark = { viewModel.dispatch(ReviewIntent.ToggleBookmark) },
                    onPlayAudio = { locale -> viewModel.dispatch(ReviewIntent.PlayAudio(locale)) },
                    onViewDetailClick = { viewModel.dispatch(ReviewIntent.NavigateToWordDetail) },
                    bookmarkEnabled = !state.isBookmarkUpdating,
                    isAnswerRevealed = state.isAnswerRevealed,
                    cardMode = state.sessionCard?.mode.orEmpty(),
                    promptOverride = state.sessionCard?.prompt,
                )

                Spacer(modifier = Modifier.height(Spacing.Small))
            }

            if (state.isFreeBrowse) {
                val buttonText = when {
                    state.isBrowseSelfTest && !state.isAnswerRevealed -> {
                        stringResource(Res.string.review_show_answer)
                    }

                    state.hasNextBrowseWord -> stringResource(Res.string.review_next_word)
                    else -> stringResource(Res.string.review_finish_browse)
                }
                ClayButton(
                    text = buttonText,
                    onClick = {
                        if (state.isBrowseSelfTest && !state.isAnswerRevealed) {
                            viewModel.dispatch(ReviewIntent.RevealAnswer)
                        } else {
                            viewModel.dispatch(ReviewIntent.NextBrowseWord)
                        }
                    },
                    variant = if (state.isBrowseSelfTest && !state.isAnswerRevealed) {
                        ClayButtonVariant.Primary
                    } else {
                        ClayButtonVariant.Secondary
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.Medium, vertical = Spacing.Small),
                )
            } else if (!state.isAnswerRevealed) {
                ClayButton(
                    text = stringResource(Res.string.review_show_answer),
                    onClick = { viewModel.dispatch(ReviewIntent.RevealAnswer) },
                    variant = ClayButtonVariant.Primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.Medium, vertical = Spacing.Small),
                )
            } else {
                ReviewFsrsRatingBar(
                    intervals = word.fsrsIntervals,
                    onRateClick = { rating -> viewModel.dispatch(ReviewIntent.RateWord(rating)) },
                    enabled = !state.isRating,
                    modifier = Modifier.padding(horizontal = Spacing.Medium, vertical = Spacing.Small),
                )
            }
        }
    }
}

@Composable
private fun FreeBrowseModeBar(
    isSelfTest: Boolean,
    onSelectSelfTest: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ClayStatusChip(
            text = stringResource(Res.string.review_free_browse_badge),
            style = ClayChipStyle.Resting,
            backgroundColor = ClayTheme.colors.tertiaryContainer,
            textColor = ClayTheme.colors.onTertiaryContainer,
            textStyle = AppTypography.labelSmall.copy(fontWeight = FontWeight.Bold),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ClayStatusChip(
                text = stringResource(Res.string.review_free_mode_read),
                style = if (!isSelfTest) ClayChipStyle.Embossed else ClayChipStyle.Resting,
                backgroundColor = if (!isSelfTest) {
                    ClayTheme.colors.primary
                } else {
                    ClayTheme.colors.surface
                },
                textColor = if (!isSelfTest) {
                    ClayTheme.colors.onPrimary
                } else {
                    ClayTheme.colors.textSecondary
                },
                textStyle = AppTypography.labelMedium.copy(fontWeight = FontWeight.Bold),
                onClick = { onSelectSelfTest(false) },
            )

            ClayStatusChip(
                text = stringResource(Res.string.review_free_mode_quiz),
                style = if (isSelfTest) ClayChipStyle.Embossed else ClayChipStyle.Resting,
                backgroundColor = if (isSelfTest) {
                    ClayTheme.colors.primary
                } else {
                    ClayTheme.colors.surface
                },
                textColor = if (isSelfTest) {
                    ClayTheme.colors.onPrimary
                } else {
                    ClayTheme.colors.textSecondary
                },
                textStyle = AppTypography.labelMedium.copy(fontWeight = FontWeight.Bold),
                onClick = { onSelectSelfTest(true) },
            )
        }
    }
}

/**
 * Skeleton loading mirroring the real flashcard layout: header + progress,
 * coach banner, flashcard and the FSRS rating bar.
 */
@Composable
private fun WordReviewSkeleton(modifier: Modifier = Modifier) {
    val shimmer = rememberShimmerBrush()
    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = Spacing.Medium, vertical = Spacing.Small),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
            ) {
                ShimmerCircle(size = 40.dp, brush = shimmer)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.Small),
                ) {
                    ShimmerBox(
                        modifier = Modifier.fillMaxWidth(0.42f).height(16.dp),
                        brush = shimmer,
                    )
                    ShimmerBox(
                        modifier = Modifier.fillMaxWidth(0.3f).height(12.dp),
                        brush = shimmer,
                    )
                }
                ShimmerBox(
                    modifier = Modifier.height(28.dp).width(56.dp),
                    brush = shimmer,
                )
            }

            ShimmerCard(
                modifier = Modifier.fillMaxWidth().height(72.dp),
                brush = shimmer,
            )

            ShimmerCard(
                modifier = Modifier.fillMaxWidth().height(300.dp),
                brush = shimmer,
            )
        }

        Row(
            modifier = Modifier.padding(horizontal = Spacing.Medium, vertical = Spacing.Small),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        ) {
            repeat(4) {
                ShimmerBox(
                    modifier = Modifier.weight(1f).height(56.dp),
                    brush = shimmer,
                )
            }
        }
    }
}
