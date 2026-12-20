package com.learnian.quiz.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnian.core.ui.component.button.ClayButton
import com.learnian.core.ui.component.card.ClayCard
import com.learnian.core.ui.component.chip.ClayChipStyle
import com.learnian.core.ui.component.chip.ClayStatusChip
import com.learnian.core.ui.component.image.BaseImage
import com.learnian.core.ui.theme.AppCorners
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.ui.theme.Spacing
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.ic_lurn
import com.learnian.core.view.resources.lurn_amount_format
import com.learnian.core.view.resources.lurn_balance_format
import com.learnian.core.view.resources.lurn_emblem
import com.learnian.core.view.resources.lurn_unit
import com.learnian.core.view.resources.quiz_summary_accuracy_bonus
import com.learnian.core.view.resources.quiz_summary_accuracy_label
import com.learnian.core.view.resources.quiz_summary_back_home
import com.learnian.core.view.resources.quiz_summary_base_points
import com.learnian.core.view.resources.quiz_summary_daily_cap_note
import com.learnian.core.view.resources.quiz_summary_score_format
import com.learnian.core.view.resources.quiz_summary_seconds_format
import com.learnian.core.view.resources.quiz_summary_speed_bonus
import com.learnian.core.view.resources.quiz_summary_time_label
import com.learnian.core.view.resources.quiz_summary_title
import com.learnian.core.view.resources.quiz_summary_total_balance
import com.learnian.core.view.resources.quiz_summary_total_earned
import com.learnian.quiz.domain.model.QuizCompletionSummary
import org.jetbrains.compose.resources.stringResource

/**
 * Celebration summary shown at the end of a quiz round: custom Lurn gem emblem,
 * accuracy, total time, itemized Lurn breakdown and lifetime balance.
 */
@Composable
fun QuizSummaryContent(
    summary: QuizCompletionSummary,
    onDoneClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.Medium, vertical = Spacing.Large),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
        ) {
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = ClayTheme.colors.surface,
                cornerRadius = AppCorners.XL,
                padding = Spacing.Large,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.Small),
                ) {
                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .clip(RoundedCornerShape(AppCorners.XL)),
                        contentAlignment = Alignment.Center,
                    ) {
                        BaseImage(
                            resource = Res.drawable.lurn_emblem,
                            contentDescription = stringResource(Res.string.lurn_unit),
                            modifier = Modifier.size(104.dp),
                        )
                    }

                    Text(
                        text = stringResource(Res.string.quiz_summary_title),
                        style = AppTypography.headlineSmall.copy(fontWeight = FontWeight.Black),
                        color = ClayTheme.colors.textPrimary,
                        textAlign = TextAlign.Center,
                    )

                    ClayStatusChip(
                        text = stringResource(
                            Res.string.lurn_amount_format,
                            summary.earnedPoints.toString(),
                        ),
                        style = ClayChipStyle.Embossed,
                        backgroundColor = ClayTheme.colors.primaryContainer,
                        textColor = ClayTheme.colors.primary,
                        textStyle = AppTypography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                        ),
                        icon = {
                            BaseImage(
                                resource = Res.drawable.ic_lurn,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                    )

                    Spacer(modifier = Modifier.height(Spacing.ExtraSmall))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
                    ) {
                        SummaryMetricTile(
                            label = stringResource(Res.string.quiz_summary_accuracy_label),
                            value = "${summary.accuracyPercent}%",
                            subtitle = stringResource(
                                Res.string.quiz_summary_score_format,
                                summary.correctCount.toString(),
                                summary.totalCount.toString(),
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        SummaryMetricTile(
                            label = stringResource(Res.string.quiz_summary_time_label),
                            value = stringResource(
                                Res.string.quiz_summary_seconds_format,
                                summary.durationSeconds.toString(),
                            ),
                            subtitle = null,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = ClayTheme.colors.surface,
                cornerRadius = AppCorners.XL,
                padding = Spacing.Medium,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Spacing.Small),
                ) {
                    SummaryPointsRow(
                        label = stringResource(Res.string.quiz_summary_base_points),
                        points = summary.basePoints,
                    )
                    SummaryPointsRow(
                        label = stringResource(Res.string.quiz_summary_accuracy_bonus),
                        points = summary.accuracyBonus,
                    )
                    SummaryPointsRow(
                        label = stringResource(Res.string.quiz_summary_speed_bonus),
                        points = summary.speedBonus,
                    )

                    HorizontalDivider(color = ClayTheme.colors.surfaceSunken)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(Res.string.quiz_summary_total_earned),
                            style = AppTypography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = ClayTheme.colors.textPrimary,
                        )
                        Text(
                            text = stringResource(
                                Res.string.lurn_amount_format,
                                summary.earnedPoints.toString(),
                            ),
                            style = AppTypography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = ClayTheme.colors.primary,
                        )
                    }

                    if (summary.totalPoints > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(Res.string.quiz_summary_total_balance),
                                style = AppTypography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = ClayTheme.colors.textSecondary,
                            )
                            Text(
                                text = stringResource(
                                    Res.string.lurn_balance_format,
                                    summary.totalPoints.toString(),
                                ),
                                style = AppTypography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = ClayTheme.colors.secondary,
                            )
                        }
                    }

                    if (summary.dailyCapReached) {
                        Text(
                            text = stringResource(Res.string.quiz_summary_daily_cap_note),
                            style = AppTypography.bodySmall,
                            color = ClayTheme.colors.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = Spacing.ExtraSmall),
                        )
                    }
                }
            }
        }

        ClayButton(
            text = stringResource(Res.string.quiz_summary_back_home),
            onClick = onDoneClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.Medium, vertical = Spacing.Small),
        )
    }
}

@Composable
private fun SummaryMetricTile(
    label: String,
    value: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
) {
    ClayCard(
        modifier = modifier,
        backgroundColor = ClayTheme.colors.surfaceSunken,
        cornerRadius = AppCorners.Large,
        padding = Spacing.Small,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = AppTypography.labelSmall,
                color = ClayTheme.colors.textSecondary,
            )
            Text(
                text = value,
                style = AppTypography.titleLarge.copy(fontWeight = FontWeight.Black),
                color = ClayTheme.colors.textPrimary,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = AppTypography.labelSmall,
                    color = ClayTheme.colors.primary,
                )
            }
        }
    }
}

@Composable
private fun SummaryPointsRow(
    label: String,
    points: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = AppTypography.bodyMedium,
            color = ClayTheme.colors.textSecondary,
        )
        Text(
            text = stringResource(Res.string.lurn_amount_format, points.toString()),
            style = AppTypography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = if (points > 0) ClayTheme.colors.secondary else ClayTheme.colors.textSecondary,
        )
    }
}
