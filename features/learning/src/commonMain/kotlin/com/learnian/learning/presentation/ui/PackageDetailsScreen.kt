package com.learnian.learning.presentation.ui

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.learnian.core.ui.component.button.ClayButton
import com.learnian.core.ui.component.button.ClayButtonVariant
import com.learnian.core.ui.component.header.ClayScreenHeader
import com.learnian.core.ui.component.shimmer.ShimmerBox
import com.learnian.core.ui.component.shimmer.ShimmerCard
import com.learnian.core.ui.component.shimmer.ShimmerCircle
import com.learnian.core.ui.component.shimmer.rememberShimmerBrush
import com.learnian.core.ui.component.toast.rememberClayToastHostState
import com.learnian.core.ui.theme.AppPaddings
import com.learnian.core.ui.theme.Spacing
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.learning_details_start_quiz
import com.learnian.core.view.resources.learning_details_title
import com.learnian.learning.presentation.component.details.PackageActionBar
import com.learnian.learning.presentation.component.details.PackageHeroCard
import com.learnian.learning.presentation.component.details.PackageMetricsGrid
import com.learnian.learning.presentation.component.details.PackagePlanCard
import com.learnian.learning.presentation.component.details.PackageRatingStrip
import com.learnian.learning.presentation.component.details.PackageTestimonialCard
import com.learnian.learning.presentation.component.details.PackageWhyCard
import com.learnian.learning.presentation.mvi.PackageDetailsEffect
import com.learnian.learning.presentation.mvi.PackageDetailsIntent
import com.learnian.learning.presentation.viewmodel.PackageDetailsViewModel
import com.learnian.ui.base.BaseScreen
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Detail and inline plan-settings page of a package.
 */
@Composable
fun PackageDetailsScreen(
    packageId: String,
    onBackClick: () -> Unit,
    onStartPackageQuiz: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: PackageDetailsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val toastHostState = rememberClayToastHostState()
    val toastScope = rememberCoroutineScope()

    LaunchedEffect(packageId) {
        viewModel.dispatch(PackageDetailsIntent.Load(packageId))
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is PackageDetailsEffect.ShowToast -> toastHostState.show(
                    toastScope,
                    effect.message.asStringAsync(),
                    effect.type,
                )
            }
        }
    }

    BaseScreen(
        state = uiState,
        isRefreshing = uiState.isRefreshing,
        toastHostState = toastHostState,
        onRefresh = { viewModel.dispatch(PackageDetailsIntent.Refresh(packageId)) },
        onRetry = { viewModel.dispatch(PackageDetailsIntent.Retry) },
        loadingContent = { PackageDetailsSkeleton() },
        modifier = modifier.fillMaxSize(),
    ) { details ->
        val packageInfo = details.packageInfo
        Column(modifier = Modifier.fillMaxSize()) {
            ClayScreenHeader(
                title = stringResource(Res.string.learning_details_title),
                onBackClick = onBackClick,
                modifier = Modifier.padding(
                    horizontal = AppPaddings.ScreenHorizontal,
                    vertical = Spacing.Small,
                ),
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AppPaddings.ScreenHorizontal),
                verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
            ) {
                PackageHeroCard(packageInfo = packageInfo)

                PackageRatingStrip(packageInfo = packageInfo)

                PackageMetricsGrid(packageInfo = packageInfo)

                PackageWhyCard(packageInfo = packageInfo)

                PackagePlanCard(
                    packageInfo = packageInfo,
                    selectedQuota = uiState.selectedQuota,
                    showSaveButton = uiState.hasUnsavedChanges,
                    isSubmitting = uiState.isSubmitting,
                    onQuotaSelected = { quota ->
                        viewModel.dispatch(PackageDetailsIntent.QuotaSelected(quota))
                    },
                    onSaveClick = {
                        viewModel.dispatch(PackageDetailsIntent.SavePlan)
                    },
                )

                if (details.isEnrolled) {
                    ClayButton(
                        text = stringResource(Res.string.learning_details_start_quiz),
                        onClick = { onStartPackageQuiz(packageId) },
                        variant = ClayButtonVariant.Primary,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                PackageTestimonialCard(packageInfo = packageInfo)

                Spacer(Modifier.height(Spacing.Tiny))
            }

            PackageActionBar(
                isEnrolled = details.isEnrolled,
                estimatedDays = packageInfo.estimatedDays(uiState.selectedQuota),
                isSubmitting = uiState.isSubmitting,
                onEnroll = { viewModel.dispatch(PackageDetailsIntent.Enroll) },
                onResetToDefault = { viewModel.dispatch(PackageDetailsIntent.ResetToDefault) },
                modifier = Modifier.padding(
                    horizontal = AppPaddings.ScreenHorizontal,
                    vertical = Spacing.Small,
                ),
            )
        }
    }
}

@Composable
private fun PackageDetailsSkeleton(modifier: Modifier = Modifier) {
    val shimmer = rememberShimmerBrush()
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(horizontal = AppPaddings.ScreenHorizontal, vertical = Spacing.Small),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        ) {
            ShimmerCircle(size = 40.dp, brush = shimmer)
            ShimmerBox(
                modifier = Modifier.fillMaxWidth(0.4f).height(16.dp),
                brush = shimmer,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = AppPaddings.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
        ) {
            ShimmerCard(
                modifier = Modifier.fillMaxWidth().height(180.dp),
                brush = shimmer,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Comfortable)) {
                repeat(2) {
                    ShimmerCard(
                        modifier = Modifier.weight(1f).height(88.dp),
                        brush = shimmer,
                    )
                }
            }

            repeat(2) {
                ShimmerCard(
                    modifier = Modifier.fillMaxWidth().height(110.dp),
                    brush = shimmer,
                )
            }
        }
    }
}
