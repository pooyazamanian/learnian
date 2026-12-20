package com.learnian.learning.presentation.component.hub

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnian.core.ui.component.card.ClayCard
import com.learnian.core.ui.component.chip.ChipIconPosition
import com.learnian.core.ui.component.chip.ClayChipStyle
import com.learnian.core.ui.component.chip.ClayStatusChip
import com.learnian.core.ui.component.header.ClaySectionHeader
import com.learnian.core.ui.component.icon.BaseIcon
import com.learnian.core.ui.theme.AppCorners
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.ui.theme.Spacing
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.ic_check
import com.learnian.core.view.resources.ic_chevron_left
import com.learnian.core.view.resources.ic_chevron_right
import com.learnian.core.view.resources.learning_level_active_filter
import com.learnian.core.view.resources.learning_level_packs_words
import com.learnian.core.view.resources.learning_level_view_packs
import com.learnian.core.view.resources.learning_levels_subtitle
import com.learnian.core.view.resources.learning_levels_title
import com.learnian.learning.domain.model.CefrBand
import com.learnian.learning.domain.model.CefrLevel
import com.learnian.learning.presentation.mapper.asGroupedCount
import com.learnian.learning.presentation.mapper.codeRes
import com.learnian.learning.presentation.mapper.containerColor
import com.learnian.learning.presentation.mapper.contentColor
import com.learnian.learning.presentation.mapper.glyphRes
import com.learnian.learning.presentation.mapper.titleRes
import org.jetbrains.compose.resources.stringResource

/**
 * Real CEFR level filter cards backed strictly by database decks (`cefr_bands`).
 * Tapping a level filters the discovery catalog to every pack covering that level
 * (including multi-level packs such as A1–C1), rather than jumping into one pack.
 */
@Composable
fun LearningCefrLevelSection(
    levels: List<CefrLevel>,
    selectedBand: CefrBand?,
    onLevelClick: (CefrBand) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (levels.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.Standard),
    ) {
        ClaySectionHeader(
            title = stringResource(Res.string.learning_levels_title),
            subtitle = stringResource(Res.string.learning_levels_subtitle),
        )

        levels.chunked(2).forEach { rowLevels ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(Spacing.Standard),
            ) {
                rowLevels.forEach { level ->
                    LearningCefrLevelCard(
                        level = level,
                        isSelected = selectedBand == level.band,
                        onClick = { onLevelClick(level.band) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
                if (rowLevels.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun LearningCefrLevelCard(
    level: CefrLevel,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val band = level.band
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    ClayCard(
        modifier = modifier,
        backgroundColor = band.containerColor(),
        cornerRadius = AppCorners.Large,
        padding = 14.dp,
        borderColor = if (isSelected) ClayTheme.colors.primary else null,
        shadowColor = if (isSelected) ClayTheme.colors.primary.copy(alpha = 0.22f) else ClayTheme.colors.shadowOuter,
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(band.codeRes()),
                    style = AppTypography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                    ),
                    color = band.contentColor(),
                )
                Spacer(Modifier.weight(1f))
                BaseIcon(
                    resource = band.glyphRes(),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = band.contentColor().copy(alpha = 0.8f),
                )
            }

            Text(
                text = stringResource(band.titleRes()),
                style = AppTypography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                ),
                color = band.contentColor(),
            )
            Text(
                text = stringResource(
                    Res.string.learning_level_packs_words,
                    level.packageCount,
                    level.wordCount.asGroupedCount(),
                ),
                style = AppTypography.bodySmall.copy(fontSize = 11.sp, lineHeight = 16.sp),
                color = ClayTheme.colors.textSecondary,
            )

            Spacer(Modifier.weight(1f))

            ClayStatusChip(
                text = stringResource(
                    if (isSelected) Res.string.learning_level_active_filter
                    else Res.string.learning_level_view_packs,
                ),
                style = if (isSelected) ClayChipStyle.Embossed else ClayChipStyle.Resting,
                backgroundColor = if (isSelected) ClayTheme.colors.primary else ClayTheme.colors.surface,
                textColor = if (isSelected) ClayTheme.colors.onPrimary else ClayTheme.colors.primary,
                textStyle = AppTypography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.5.sp,
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                icon = {
                    BaseIcon(
                        resource = when {
                            isSelected -> Res.drawable.ic_check
                            isRtl -> Res.drawable.ic_chevron_left
                            else -> Res.drawable.ic_chevron_right
                        },
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = if (isSelected) ClayTheme.colors.onPrimary else ClayTheme.colors.primary,
                    )
                },
                iconPosition = ChipIconPosition.End,
            )
        }
    }
}
