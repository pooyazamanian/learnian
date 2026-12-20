package com.learnian.quiz.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.learnian.core.ui.component.chip.ClayChipStyle
import com.learnian.core.ui.component.chip.ClayStatusChip
import com.learnian.core.ui.component.header.ClayScreenHeader
import com.learnian.core.ui.component.icon.BaseIcon
import com.learnian.core.ui.component.progress.ClayProgressBar
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.ui.theme.Spacing
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.ic_streak_flame
import com.learnian.core.view.resources.quiz_question_of_format
import com.learnian.core.view.resources.quiz_streak_days_format
import com.learnian.core.view.resources.quiz_streak_icon_desc
import com.learnian.core.view.resources.quiz_title
import org.jetbrains.compose.resources.stringResource

/**
 * Quiz header: the shared [ClayScreenHeader] plus the round progress bar.
 */
@Composable
fun QuizHeader(
    currentIndex: Int,
    totalCount: Int,
    streakDays: Int,
    progress: Float,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.Comfortable),
    ) {
        ClayScreenHeader(
            title = stringResource(Res.string.quiz_title),
            subtitle = stringResource(
                Res.string.quiz_question_of_format,
                (currentIndex + 1).toString(),
                totalCount.toString(),
            ),
            onBackClick = onBackClick,
            trailing = {
                ClayStatusChip(
                    text = stringResource(Res.string.quiz_streak_days_format, streakDays.toString()),
                    style = ClayChipStyle.Resting,
                    icon = {
                        BaseIcon(
                            resource = Res.drawable.ic_streak_flame,
                            contentDescription = stringResource(Res.string.quiz_streak_icon_desc),
                            modifier = Modifier.size(14.dp),
                            tint = ClayTheme.colors.tertiary,
                        )
                    },
                )
            },
        )

        ClayProgressBar(
            progress = progress.coerceIn(0f, 1f),
            height = 10.dp,
        )
    }
}