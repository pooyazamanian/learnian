package com.learnian.review.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnian.base.UiText
import com.learnian.core.ui.component.card.ClayCard
import com.learnian.core.ui.component.header.ClayScreenHeader
import com.learnian.core.ui.component.shimmer.ShimmerBox
import com.learnian.core.ui.component.shimmer.ShimmerCard
import com.learnian.core.ui.component.shimmer.ShimmerCircle
import com.learnian.core.ui.component.shimmer.rememberShimmerBrush
import com.learnian.core.ui.component.toast.ClayToastType
import com.learnian.core.ui.component.toast.rememberClayToastHostState
import com.learnian.core.ui.theme.AppCorners
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.ui.theme.Spacing
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.review_level_lesson_format
import com.learnian.core.view.resources.review_rated_success
import com.learnian.core.view.resources.word_detail_rating_prompt
import com.learnian.core.view.resources.word_detail_title
import com.learnian.review.presentation.component.ReviewFsrsRatingBar
import com.learnian.review.presentation.component.WordDetailContent
import com.learnian.review.presentation.mvi.ReviewEffect
import com.learnian.review.presentation.mvi.ReviewIntent
import com.learnian.review.presentation.viewmodel.ReviewViewModel
import com.learnian.ui.base.BaseScreen
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Deep-dive word detail screen (the "دیدن جزئیات کلمه" flow).
 *
 * Navigation passes only a `wordId`; the ViewModel resolves the full payload
 * from the server (falling back to the offline catalog) and renders every
 * available section. A sticky FSRS bar lets the user grade the word right after
 * reading it.
 */
@Composable
fun WordDetailScreen(
    wordId: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReviewViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val toastHostState = rememberClayToastHostState()
    val toastScope = rememberCoroutineScope()

    LaunchedEffect(wordId) {
        viewModel.dispatch(ReviewIntent.LoadWord(wordId))
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ReviewEffect.NavigateBack -> onBackClick()
                is ReviewEffect.WordRatedSuccessfully -> {
                    val message = UiText.Resource(Res.string.review_rated_success).asStringAsync()
                    toastHostState.show(toastScope, message, ClayToastType.Success)
                }

                is ReviewEffect.NavigateToWordDetail -> Unit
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
        onRetry = { viewModel.dispatch(ReviewIntent.LoadWord(wordId)) },
        loadingContent = { WordDetailSkeleton() },
        modifier = modifier.fillMaxSize(),
    ) { word ->
        Column(modifier = Modifier.fillMaxSize()) {
            ClayScreenHeader(
                title = stringResource(Res.string.word_detail_title),
                subtitle = if (word.level.isNotBlank() || word.lesson.isNotBlank()) {
                    stringResource(
                        Res.string.review_level_lesson_format,
                        word.level,
                        word.lesson,
                    )
                } else {
                    null
                },
                onBackClick = { viewModel.dispatch(ReviewIntent.NavigateBack) },
                modifier = Modifier.padding(
                    horizontal = Spacing.Medium,
                    vertical = Spacing.Small,
                ),
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.Medium),
                verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
            ) {
                WordDetailContent(
                    wordData = word,
                    onToggleBookmark = { viewModel.dispatch(ReviewIntent.ToggleBookmark) },
                    onPlayAudio = { locale -> viewModel.dispatch(ReviewIntent.PlayAudio(locale)) },
                    bookmarkEnabled = !state.isBookmarkUpdating,
                )

                Spacer(modifier = Modifier.height(Spacing.Large))
            }

            ClayCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.Medium, vertical = Spacing.Small),
                backgroundColor = ClayTheme.colors.surface,
                cornerRadius = AppCorners.XL,
                padding = Spacing.Comfortable,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                    Text(
                        text = stringResource(Res.string.word_detail_rating_prompt),
                        style = AppTypography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                        ),
                        color = ClayTheme.colors.textSecondary,
                    )

                    ReviewFsrsRatingBar(
                        intervals = word.fsrsIntervals,
                        onRateClick = { rating ->
                            viewModel.dispatch(ReviewIntent.RateWord(rating))
                        },
                        enabled = !state.isRating,
                    )
                }
            }
        }
    }
}

/**
 * Skeleton loading mirroring the real word-detail layout: header row, word
 * hero card, section cards and the sticky FSRS rating card.
 */
@Composable
private fun WordDetailSkeleton(modifier: Modifier = Modifier) {
    val shimmer = rememberShimmerBrush()
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.Medium, vertical = Spacing.Small),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        ) {
            ShimmerCircle(size = 40.dp, brush = shimmer)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.Small),
            ) {
                ShimmerBox(
                    modifier = Modifier.fillMaxWidth(0.45f).height(16.dp),
                    brush = shimmer,
                )
                ShimmerBox(
                    modifier = Modifier.fillMaxWidth(0.3f).height(12.dp),
                    brush = shimmer,
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = Spacing.Medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
        ) {
            ShimmerCard(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                brush = shimmer,
            )
            repeat(3) {
                ShimmerCard(
                    modifier = Modifier.fillMaxWidth().height(110.dp),
                    brush = shimmer,
                )
            }
        }

        ShimmerCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.Medium, vertical = Spacing.Small)
                .height(96.dp),
            brush = shimmer,
        )
    }
}
