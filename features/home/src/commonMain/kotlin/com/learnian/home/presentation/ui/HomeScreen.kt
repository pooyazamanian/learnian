package com.learnian.home.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.learnian.core.ui.component.card.ClayCard
import com.learnian.core.ui.component.chip.ClayStatusChip
import com.learnian.core.ui.component.icon.BaseIcon
import com.learnian.core.ui.component.review.ClayReviewBannerCard
import com.learnian.core.ui.component.shimmer.ShimmerBox
import com.learnian.core.ui.component.shimmer.ShimmerCard
import com.learnian.core.ui.component.shimmer.ShimmerCircle
import com.learnian.core.ui.component.shimmer.rememberShimmerBrush
import com.learnian.core.ui.component.stats.ClayStatCard
import com.learnian.core.ui.component.stats.ClayStatCardVariant
import com.learnian.core.ui.component.stats.ClayStatsRow
import com.learnian.core.ui.component.toast.ClayToastType
import com.learnian.core.ui.component.toast.rememberClayToastHostState
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.ui.theme.Spacing
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.home_fsrs_btn_action
import com.learnian.core.view.resources.home_fsrs_cards_ready_format
import com.learnian.core.view.resources.home_fsrs_desc
import com.learnian.core.view.resources.home_fsrs_tag
import com.learnian.core.view.resources.home_fsrs_title
import com.learnian.core.view.resources.home_quiz_action
import com.learnian.core.view.resources.home_quiz_desc
import com.learnian.core.view.resources.home_quiz_tag
import com.learnian.core.view.resources.home_quiz_title
import com.learnian.core.view.resources.home_stat_done_today
import com.learnian.core.view.resources.home_stat_done_today_unit
import com.learnian.core.view.resources.home_stat_new_words
import com.learnian.core.view.resources.home_stat_new_words_unit
import com.learnian.core.view.resources.home_stat_review_today
import com.learnian.core.view.resources.home_stat_review_unit
import com.learnian.core.view.resources.ic_brain_ai
import com.learnian.core.view.resources.ic_clock
import com.learnian.core.view.resources.ic_update_check
import com.learnian.home.presentation.component.HomeGreetingHeader
import com.learnian.home.presentation.component.HomeOwlCoachCard
import com.learnian.home.presentation.mvi.HomeEffect
import com.learnian.home.presentation.mvi.HomeIntent
import com.learnian.home.presentation.viewmodel.HomeViewModel
import com.learnian.ui.base.BaseScreen
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Claymorphic Home Screen built on top of [BaseScreen].
 *
 * Driven by one live `GET home/dashboard` snapshot:
 * 1. [HomeGreetingHeader]: Avatar, greeting, profile CEFR level (when set) and streak badge.
 * 2. [HomeOwlCoachCard]: Learnyan Wise Owl coach speech card and measured retention rate.
 * 3. [ClayStatsRow]: 3 measured counters (Due Reviews, New Words, Reviews Done Today).
 * 4. [ClayReviewBannerCard]: FSRS Smart Daily Review action banner.
 * 5. Daily vocabulary quiz card.
 */
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onNavigateToReview: () -> Unit = {},
    onNavigateToQuiz: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val toastHostState = rememberClayToastHostState()
    val currentOnNavigateToReview by rememberUpdatedState(onNavigateToReview)
    val currentOnNavigateToQuiz by rememberUpdatedState(onNavigateToQuiz)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is HomeEffect.ShowMessage -> {
                    toastHostState.showToast(message = effect.text, type = ClayToastType.Info)
                }

                is HomeEffect.NavigateToReview -> currentOnNavigateToReview()
                is HomeEffect.NavigateToQuiz -> currentOnNavigateToQuiz()
            }
        }
    }

    BaseScreen(
        state = uiState,
        isRefreshing = uiState.isRefreshing,
        toastHostState = toastHostState,
        onRefresh = { viewModel.dispatch(HomeIntent.Refresh) },
        onRetry = { viewModel.dispatch(HomeIntent.LoadDashboard) },
        loadingContent = { HomeSkeleton() },
        modifier = modifier.fillMaxSize(),
    ) { dashboard ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
        ) {
            // 1. Top User Greeting Header
            HomeGreetingHeader(
                userName = dashboard.userName,
                streakDays = dashboard.streakDays,
                levelLabel = dashboard.levelLabel,
                totalPoints = dashboard.totalPoints,
                pointsToday = dashboard.pointsToday,
                greetingTitle = dashboard.greetingTitle,
                greetingSubtitle = dashboard.greetingSubtitle,
                modifier = Modifier.fillMaxWidth(),
            )

            // 2. Learnyan Wise Owl Mascot Coach Card
            HomeOwlCoachCard(
                dueCount = dashboard.dueReviewsCount,
                newWordsCount = dashboard.newWordsCount,
                retentionRate = dashboard.retentionRate,
                modifier = Modifier.fillMaxWidth(),
                onClick = { viewModel.dispatch(HomeIntent.StartReview) },
            )

            // 3. Quick Stats Row (Due Reviews, New Words, Reviews Done Today)
            ClayStatsRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalSpacing = Spacing.Standard,
            ) {
                ClayStatCard(
                    title = stringResource(Res.string.home_stat_review_today),
                    value = dashboard.dueReviewsCount.toString(),
                    subtitle = stringResource(Res.string.home_stat_review_unit),
                    icon = {
                        BaseIcon(
                            resource = Res.drawable.ic_clock,
                            contentDescription = stringResource(Res.string.home_stat_review_today),
                            tint = ClayStatCardVariant.Purple.primaryColor,
                            modifier = Modifier.size(14.dp),
                        )
                    },
                    variant = ClayStatCardVariant.Purple,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.dispatch(HomeIntent.StartReview) },
                )

                ClayStatCard(
                    title = stringResource(Res.string.home_stat_new_words),
                    value = dashboard.newWordsCount.toString(),
                    subtitle = stringResource(Res.string.home_stat_new_words_unit),
                    icon = {
                        BaseIcon(
                            resource = Res.drawable.ic_brain_ai,
                            contentDescription = stringResource(Res.string.home_stat_new_words),
                            tint = ClayStatCardVariant.Mint.primaryColor,
                            modifier = Modifier.size(14.dp),
                        )
                    },
                    variant = ClayStatCardVariant.Mint,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.dispatch(HomeIntent.StartReview) },
                )

                ClayStatCard(
                    title = stringResource(Res.string.home_stat_done_today),
                    value = dashboard.reviewsToday.toString(),
                    subtitle = stringResource(Res.string.home_stat_done_today_unit),
                    icon = {
                        BaseIcon(
                            resource = Res.drawable.ic_update_check,
                            contentDescription = stringResource(Res.string.home_stat_done_today),
                            tint = ClayStatCardVariant.Amber.primaryColor,
                            modifier = Modifier.size(14.dp),
                        )
                    },
                    variant = ClayStatCardVariant.Amber,
                    modifier = Modifier.weight(1f),
                )
            }

            // 4. FSRS Daily Smart Review Hero Card
            val cardsReadyBadge = dashboard.totalReadyCards
                .takeIf { it > 0 }
                ?.let { count ->
                    stringResource(Res.string.home_fsrs_cards_ready_format, count.toString())
                }

            ClayReviewBannerCard(
                tagText = stringResource(Res.string.home_fsrs_tag),
                title = stringResource(Res.string.home_fsrs_title),
                description = stringResource(Res.string.home_fsrs_desc),
                timeEstimate = cardsReadyBadge,
                actionText = stringResource(Res.string.home_fsrs_btn_action),
                onActionClick = { viewModel.dispatch(HomeIntent.StartReview) },
                modifier = Modifier.fillMaxWidth(),
            )

            // 5. Daily vocabulary quiz entry
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { viewModel.dispatch(HomeIntent.StartQuiz) },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                    ClayStatusChip(
                        text = stringResource(Res.string.home_quiz_tag),
                        textStyle = AppTypography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        textColor = ClayTheme.colors.primary,
                        backgroundColor = ClayTheme.colors.primaryContainer,
                    )

                    Text(
                        text = stringResource(Res.string.home_quiz_title),
                        style = AppTypography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = ClayTheme.colors.textPrimary,
                    )

                    Text(
                        text = stringResource(Res.string.home_quiz_desc),
                        style = AppTypography.bodySmall,
                        color = ClayTheme.colors.textSecondary,
                    )

                    Text(
                        text = stringResource(Res.string.home_quiz_action),
                        style = AppTypography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = ClayTheme.colors.primary,
                    )
                }
            }
        }
    }
}

/**
 * Skeleton loading mirroring the real Home layout: greeting header, owl coach
 * card, 3 stat cards, FSRS banner and quiz card.
 */
@Composable
private fun HomeSkeleton(modifier: Modifier = Modifier) {
    val shimmer = rememberShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(PaddingValues(16.dp)),
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.Comfortable),
        ) {
            ShimmerCircle(size = 44.dp, brush = shimmer)
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                ShimmerBox(
                    modifier = Modifier.fillMaxWidth(0.5f).height(16.dp),
                    brush = shimmer,
                )
                ShimmerBox(
                    modifier = Modifier.fillMaxWidth(0.32f).height(12.dp),
                    brush = shimmer,
                )
            }
        }

        ShimmerCard(
            modifier = Modifier.fillMaxWidth().height(110.dp),
            brush = shimmer,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Standard)) {
            repeat(3) {
                ShimmerCard(
                    modifier = Modifier.weight(1f).height(104.dp),
                    brush = shimmer,
                )
            }
        }

        ShimmerCard(
            modifier = Modifier.fillMaxWidth().height(130.dp),
            brush = shimmer,
        )

        ShimmerCard(
            modifier = Modifier.fillMaxWidth().height(96.dp),
            brush = shimmer,
        )
    }
}
