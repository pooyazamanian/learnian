package com.learnian.widget.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.learnian.core.ui.component.button.ClayButton
import com.learnian.core.ui.component.button.ClayButtonVariant
import com.learnian.core.ui.component.chip.ClayChipStyle
import com.learnian.core.ui.component.chip.ClayStatusChip
import com.learnian.core.ui.component.header.ClayScreenHeader
import com.learnian.core.ui.component.toast.rememberClayToastHostState
import com.learnian.core.ui.theme.AppCorners
import com.learnian.core.ui.theme.AppPaddings
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.ui.theme.Spacing
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.widget_add_compact_btn
import com.learnian.core.view.resources.widget_add_weekly_btn
import com.learnian.core.view.resources.widget_gallery_moods_label
import com.learnian.core.view.resources.widget_gallery_subtitle
import com.learnian.core.view.resources.widget_gallery_title
import com.learnian.core.view.resources.widget_mascot_label
import com.learnian.core.view.resources.widget_mood_angry_name
import com.learnian.core.view.resources.widget_mood_auto_name
import com.learnian.core.view.resources.widget_mood_happy_name
import com.learnian.core.view.resources.widget_mood_ready_name
import com.learnian.core.view.resources.widget_mood_waiting_name
import com.learnian.core.view.resources.widget_weekly_label
import com.learnian.ui.base.BaseScreen
import com.learnian.widget.domain.model.WidgetMood
import com.learnian.widget.domain.model.WidgetStyle
import com.learnian.widget.presentation.component.LearnianCompactWidgetCard
import com.learnian.widget.presentation.component.LearnianWeeklyWidgetCard
import com.learnian.widget.presentation.mvi.WidgetGalleryEffect
import com.learnian.widget.presentation.mvi.WidgetGalleryIntent
import com.learnian.widget.presentation.viewmodel.WidgetViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Multiplatform Home-Screen Widget Gallery screen: lets learners preview both
 * 3D-clay widget layouts across all animal moods and pin them to their home screen.
 */
@Composable
fun WidgetGalleryScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WidgetViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val toastHostState = rememberClayToastHostState()

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                WidgetGalleryEffect.NavigateBack -> onBackClick()
                is WidgetGalleryEffect.ShowMessage -> toastHostState.showInfo(effect.message)
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        ClayScreenHeader(
            title = stringResource(Res.string.widget_gallery_title),
            onBackClick = { viewModel.dispatch(WidgetGalleryIntent.NavigateBack) },
        )

        BaseScreen(
            state = uiState,
            isRefreshing = uiState.isRefreshing,
            toastHostState = toastHostState,
            onRefresh = { viewModel.dispatch(WidgetGalleryIntent.Refresh) },
            onRetry = { viewModel.dispatch(WidgetGalleryIntent.Load) },
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) { payload ->
            val model = payload.displayedModel

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = AppPaddings.ScreenHorizontal,
                        vertical = Spacing.Medium,
                    ),
                verticalArrangement = Arrangement.spacedBy(Spacing.Large),
            ) {
                Text(
                    text = stringResource(Res.string.widget_gallery_subtitle),
                    style = AppTypography.bodyMedium,
                    color = ClayTheme.colors.textSecondary,
                )

                // Mood selector chips so users can preview every 3D clay animal companion
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                    Text(
                        text = stringResource(Res.string.widget_gallery_moods_label),
                        style = AppTypography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = ClayTheme.colors.textPrimary,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        MoodChip(
                            label = stringResource(Res.string.widget_mood_auto_name),
                            selected = payload.previewMood == null,
                            onClick = { viewModel.dispatch(WidgetGalleryIntent.PreviewMood(null)) },
                        )
                        MoodChip(
                            label = stringResource(Res.string.widget_mood_happy_name),
                            selected = payload.previewMood == WidgetMood.HAPPY,
                            onClick = { viewModel.dispatch(WidgetGalleryIntent.PreviewMood(WidgetMood.HAPPY)) },
                        )
                        MoodChip(
                            label = stringResource(Res.string.widget_mood_ready_name),
                            selected = payload.previewMood == WidgetMood.READY,
                            onClick = { viewModel.dispatch(WidgetGalleryIntent.PreviewMood(WidgetMood.READY)) },
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        MoodChip(
                            label = stringResource(Res.string.widget_mood_waiting_name),
                            selected = payload.previewMood == WidgetMood.WAITING,
                            onClick = { viewModel.dispatch(WidgetGalleryIntent.PreviewMood(WidgetMood.WAITING)) },
                        )
                        MoodChip(
                            label = stringResource(Res.string.widget_mood_angry_name),
                            selected = payload.previewMood == WidgetMood.ANGRY,
                            onClick = { viewModel.dispatch(WidgetGalleryIntent.PreviewMood(WidgetMood.ANGRY)) },
                        )
                    }
                }

                // Style 1: 4x2 Weekly Tracker Widget
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                    Text(
                        text = stringResource(Res.string.widget_weekly_label),
                        style = AppTypography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = ClayTheme.colors.textPrimary,
                    )
                    LearnianWeeklyWidgetCard(model = model)
                    if (payload.isPinSupported) {
                        ClayButton(
                            onClick = { viewModel.dispatch(WidgetGalleryIntent.PinWidget(WidgetStyle.WEEKLY)) },
                            variant = ClayButtonVariant.Primary,
                            cornerRadius = AppCorners.Pill,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(vertical = 12.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.widget_add_weekly_btn),
                                style = AppTypography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = ClayTheme.colors.onPrimary,
                            )
                        }
                    }
                }

                // Style 2: 2x2 Compact Companion Widget
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.Small),
                ) {
                    Text(
                        text = stringResource(Res.string.widget_mascot_label),
                        style = AppTypography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = ClayTheme.colors.textPrimary,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    LearnianCompactWidgetCard(model = model)
                    if (payload.isPinSupported) {
                        ClayButton(
                            onClick = { viewModel.dispatch(WidgetGalleryIntent.PinWidget(WidgetStyle.COMPACT)) },
                            variant = ClayButtonVariant.Secondary,
                            cornerRadius = AppCorners.Pill,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(vertical = 12.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.widget_add_compact_btn),
                                style = AppTypography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = ClayTheme.colors.onSecondary,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.Medium))
            }
        }
    }
}

@Composable
private fun MoodChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    ClayStatusChip(
        text = label,
        style = if (selected) ClayChipStyle.Embossed else ClayChipStyle.Resting,
        textColor = if (selected) ClayTheme.colors.primary else ClayTheme.colors.textSecondary,
        backgroundColor = if (selected) ClayTheme.colors.primaryContainer else ClayTheme.colors.surfaceSunken,
        onClick = onClick,
    )
}
