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
import androidx.compose.ui.unit.dp
import com.learnian.base.UiText
import com.learnian.core.ui.component.shimmer.ShimmerBox
import com.learnian.core.ui.component.shimmer.ShimmerCard
import com.learnian.core.ui.component.shimmer.ShimmerCircle
import com.learnian.core.ui.component.shimmer.rememberShimmerBrush
import com.learnian.core.ui.component.toast.ClayToastType
import com.learnian.core.ui.component.toast.rememberClayToastHostState
import com.learnian.core.ui.theme.Spacing
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.review_rated_success
import com.learnian.review.presentation.component.ReviewCardContent
import com.learnian.review.presentation.component.ReviewCoachBanner
import com.learnian.review.presentation.component.ReviewFsrsRatingBar
import com.learnian.review.presentation.component.ReviewTopHeader
import com.learnian.review.presentation.mvi.ReviewEffect
import com.learnian.review.presentation.mvi.ReviewIntent
import com.learnian.review.presentation.viewmodel.ReviewViewModel
import com.learnian.ui.base.BaseScreen
import org.koin.compose.viewmodel.koinViewModel

/**
 * Daily review flashcard screen.
 *
 * With no [wordId] the screen runs today's server queue: it asks the server for
 * the due cards, shows them one by one and moves to the next server card after
 * every grade. A word id opens just that one word, e.g. from the review hub.
 */
@Composable
fun WordReviewScreen(
    wordId: String?,
    onBackClick: () -> Unit,
    onNavigateToWordDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReviewViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val toastHostState = rememberClayToastHostState()
    val toastScope = rememberCoroutineScope()

    LaunchedEffect(wordId) {
        if (wordId == null) {
            viewModel.dispatch(ReviewIntent.StartSession)
        } else {
            viewModel.dispatch(ReviewIntent.LoadWord(wordId))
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
            if (wordId == null) {
                viewModel.dispatch(ReviewIntent.RefreshWord)
            } else {
                viewModel.dispatch(ReviewIntent.LoadWord(wordId))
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
                val headerProgress = if (state.sessionCards.isNotEmpty()) {
                    word.reviewProgress.copy(
                        currentIndex = state.sessionIndex + 1,
                        totalCount = state.sessionCards.size,
                    )
                } else {
                    word.reviewProgress
                }
                ReviewTopHeader(
                    progressInfo = headerProgress,
                    level = word.level,
                    lesson = word.lesson,
                    onBackClick = { viewModel.dispatch(ReviewIntent.NavigateBack) },
                )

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
                )

                Spacer(modifier = Modifier.height(Spacing.Small))
            }

            ReviewFsrsRatingBar(
                intervals = word.fsrsIntervals,
                onRateClick = { rating -> viewModel.dispatch(ReviewIntent.RateWord(rating)) },
                enabled = !state.isRating,
                modifier = Modifier.padding(horizontal = Spacing.Medium, vertical = Spacing.Small),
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
