package com.learnian.stats.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnian.core.ui.component.card.ClayCard
import com.learnian.core.ui.component.chip.ClayStatusChip
import com.learnian.core.ui.component.icon.BaseIcon
import com.learnian.core.ui.theme.AppPaddings
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.ui.theme.Spacing
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.ic_lightning
import com.learnian.core.view.resources.stats_quiz_none_this_week
import com.learnian.core.view.resources.stats_quiz_this_week_format
import com.learnian.core.view.resources.stats_quiz_title
import com.learnian.core.view.resources.stats_quiz_total_format
import com.learnian.stats.domain.model.QuizSummary
import org.jetbrains.compose.resources.stringResource

/**
 * Displays completed daily vocabulary quiz challenges (all-time and this week).
 */
@Composable
fun StatsQuizCard(
    quizzes: QuizSummary,
    modifier: Modifier = Modifier,
) {
    ClayCard(
        modifier = modifier,
        padding = AppPaddings.CardPaddingComfortable,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.Comfortable),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(ClayTheme.colors.tertiaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                BaseIcon(
                    resource = Res.drawable.ic_lightning,
                    contentDescription = null,
                    tint = ClayTheme.colors.tertiary,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.Tiny),
            ) {
                Text(
                    text = stringResource(Res.string.stats_quiz_title),
                    style = AppTypography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    ),
                    color = ClayTheme.colors.textPrimary,
                )
                Text(
                    text = if (quizzes.completedThisWeek > 0) {
                        stringResource(
                            Res.string.stats_quiz_this_week_format,
                            quizzes.completedThisWeek,
                        )
                    } else {
                        stringResource(Res.string.stats_quiz_none_this_week)
                    },
                    style = AppTypography.bodySmall,
                    color = ClayTheme.colors.textSecondary,
                )
            }

            ClayStatusChip(
                text = stringResource(
                    Res.string.stats_quiz_total_format,
                    quizzes.totalCompleted,
                ),
                textColor = ClayTheme.colors.tertiary,
                backgroundColor = ClayTheme.colors.tertiaryContainer,
                textStyle = AppTypography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                contentPadding = PaddingValues(
                    horizontal = Spacing.Comfortable,
                    vertical = Spacing.Compact,
                ),
            )
        }
    }
}
