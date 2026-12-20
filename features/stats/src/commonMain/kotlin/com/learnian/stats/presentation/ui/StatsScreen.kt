package com.learnian.stats.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.learnian.core.ui.component.shimmer.ShimmerBox
import com.learnian.core.ui.component.shimmer.ShimmerCard
import com.learnian.core.ui.component.shimmer.ShimmerCircle
import com.learnian.core.ui.component.shimmer.rememberShimmerBrush
import com.learnian.core.ui.component.toast.ClayToastType
import com.learnian.core.ui.component.toast.rememberClayToastHostState
import com.learnian.core.ui.theme.AppPaddings
import com.learnian.core.ui.theme.Spacing
import com.learnian.stats.presentation.component.StatsMasteryCard
import com.learnian.stats.presentation.component.StatsMemoryCard
import com.learnian.stats.presentation.component.StatsMetricsSection
import com.learnian.stats.presentation.component.StatsQuizCard
import com.learnian.stats.presentation.component.StatsStabilityCard
import com.learnian.stats.presentation.component.StatsWeeklyActivityCard
import com.learnian.stats.presentation.mvi.StatsEffect
import com.learnian.stats.presentation.mvi.StatsIntent
import com.learnian.stats.presentation.viewmodel.StatsViewModel
import com.learnian.ui.base.BaseScreen
import org.koin.compose.viewmodel.koinViewModel

/**
 * Stats tab: memory status, four metric cards, weekly activity, mastery split and stability
 * — all driven by one live `GET stats/dashboard` snapshot.
 */
@Composable
fun StatsScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = AppPaddings.ScreenHorizontal,
        vertical = AppPaddings.ScreenVertical,
    ),
    viewModel: StatsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val toastHostState = rememberClayToastHostState()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is StatsEffect.ShowMessage -> {
                    toastHostState.showToast(message = effect.text, type = ClayToastType.Info)
                }
            }
        }
    }

    BaseScreen(
        state = uiState,
        isRefreshing = uiState.isRefreshing,
        toastHostState = toastHostState,
        onRefresh = { viewModel.dispatch(StatsIntent.Refresh) },
        onRetry = { viewModel.dispatch(StatsIntent.LoadDashboard) },
        loadingContent = { StatsSkeleton() },
        modifier = modifier.fillMaxSize(),
    ) { dashboard ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
        ) {
            StatsMemoryCard(
                memory = dashboard.memory,
                modifier = Modifier.fillMaxWidth(),
            )

            StatsMetricsSection(
                vocabulary = dashboard.vocabulary,
                accuracy = dashboard.accuracy,
                streak = dashboard.streak,
                modifier = Modifier.fillMaxWidth(),
            )

            StatsQuizCard(
                quizzes = dashboard.quizzes,
                modifier = Modifier.fillMaxWidth(),
            )

            StatsWeeklyActivityCard(
                activity = dashboard.weeklyActivity,
                modifier = Modifier.fillMaxWidth(),
            )

            StatsMasteryCard(
                mastery = dashboard.mastery,
                modifier = Modifier.fillMaxWidth(),
            )

            StatsStabilityCard(
                stability = dashboard.stability,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(Spacing.Small))
        }
    }
}

/**
 * Skeleton loading mirroring the real stats layout: hero memory card, metric
 * rows and the weekly activity chart card.
 */
@Composable
private fun StatsSkeleton(modifier: Modifier = Modifier) {
    val shimmer = rememberShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AppPaddings.ScreenHorizontal, vertical = AppPaddings.ScreenVertical),
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        ShimmerCard(
            modifier = Modifier.fillMaxWidth().height(150.dp),
            brush = shimmer,
        )

        repeat(3) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.Comfortable),
            ) {
                ShimmerCircle(size = 36.dp, brush = shimmer)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.Small),
                ) {
                    ShimmerBox(
                        modifier = Modifier.fillMaxWidth(0.5f).height(13.dp),
                        brush = shimmer,
                    )
                    ShimmerBox(
                        modifier = Modifier.fillMaxWidth(0.35f).height(11.dp),
                        brush = shimmer,
                    )
                }
                ShimmerBox(
                    modifier = Modifier.height(28.dp).width(52.dp),
                    brush = shimmer,
                )
            }
        }

        ShimmerCard(
            modifier = Modifier.fillMaxWidth().height(180.dp),
            brush = shimmer,
        )
    }
}
