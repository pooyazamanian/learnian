package com.learnian.learning.presentation.component.hub

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnian.core.ui.component.button.ClayIconButton
import com.learnian.core.ui.component.card.ClayCard
import com.learnian.core.ui.component.chip.ClayChipStyle
import com.learnian.core.ui.component.chip.ClayStatusChip
import com.learnian.core.ui.component.header.ClaySectionHeader
import com.learnian.core.ui.component.icon.BaseIcon
import com.learnian.core.ui.component.image.BaseImage
import com.learnian.core.ui.component.progress.ClayProgressBar
import com.learnian.core.ui.theme.AppCorners
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.ui.theme.Spacing
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.book
import com.learnian.core.view.resources.ic_settings
import com.learnian.core.view.resources.learning_my_packages_count
import com.learnian.core.view.resources.learning_my_packages_title
import com.learnian.core.view.resources.learning_package_due
import com.learnian.core.view.resources.learning_package_inactive
import com.learnian.core.view.resources.learning_package_read_of
import com.learnian.core.view.resources.learning_package_ready
import com.learnian.core.view.resources.learning_package_settings
import com.learnian.core.view.resources.learning_settings_percent
import com.learnian.learning.domain.model.EnrolledPackage
import com.learnian.learning.presentation.mapper.asGroupedCount
import com.learnian.learning.presentation.mapper.packageAccentOf
import org.jetbrains.compose.resources.stringResource

/**
 * Enrolled packages section with clean surface cards, colored category accent badges,
 * live progress percentage, and an end-aligned settings shortcut per package.
 */
@Composable
fun LearningMyPackagesSection(
    packages: List<EnrolledPackage>,
    activeCount: Int,
    onPackageClick: (String) -> Unit,
    onSettingsClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.Standard),
    ) {
        ClaySectionHeader(
            title = stringResource(Res.string.learning_my_packages_title),
            trailing = {
                ClayStatusChip(
                    text = stringResource(Res.string.learning_my_packages_count, activeCount),
                    style = ClayChipStyle.Resting,
                    backgroundColor = ClayTheme.colors.primaryContainer,
                    textColor = ClayTheme.colors.onPrimaryContainer,
                    textStyle = AppTypography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                )
            },
        )

        packages.forEach { enrolled ->
            LearningMyPackageCard(
                enrolled = enrolled,
                onClick = { onPackageClick(enrolled.packageInfo.id) },
                onSettingsClick = { onSettingsClick(enrolled.packageInfo.id) },
            )
        }
    }
}

@Composable
fun LearningMyPackageCard(
    enrolled: EnrolledPackage,
    onClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val info = enrolled.packageInfo
    val progress = enrolled.progress
    val accent = packageAccentOf(info.category)

    ClayCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = ClayTheme.colors.surface,
        cornerRadius = AppCorners.Large,
        padding = 14.dp,
        shadowColor = ClayTheme.colors.shadowOuter,
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(AppCorners.Medium))
                        .background(accent.container),
                    contentAlignment = Alignment.Center,
                ) {
                    BaseImage(
                        resource = Res.drawable.book,
                        contentDescription = null,
                        modifier = Modifier.size(30.dp),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = info.title,
                        style = AppTypography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp,
                            lineHeight = 20.sp,
                        ),
                        color = ClayTheme.colors.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (info.levelLabel.isNotBlank()) {
                            ClayStatusChip(
                                text = info.levelLabel,
                                style = ClayChipStyle.Resting,
                                backgroundColor = accent.container,
                                textColor = accent.strong,
                                textStyle = AppTypography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }

                        if (enrolled.enrollment.isActive) {
                            ClayStatusChip(
                                text = if (progress.dueToday > 0) {
                                    stringResource(Res.string.learning_package_due, progress.dueToday)
                                } else {
                                    stringResource(Res.string.learning_package_ready)
                                },
                                style = ClayChipStyle.Resting,
                                backgroundColor = if (progress.dueToday > 0) {
                                    ClayTheme.colors.tertiaryContainer
                                } else {
                                    ClayTheme.colors.secondaryContainer
                                },
                                textColor = if (progress.dueToday > 0) {
                                    ClayTheme.colors.onTertiaryContainer
                                } else {
                                    ClayTheme.colors.onSecondaryContainer
                                },
                                textStyle = AppTypography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp),
                            )
                        } else {
                            ClayStatusChip(
                                text = stringResource(Res.string.learning_package_inactive),
                                style = ClayChipStyle.Resting,
                                backgroundColor = ClayTheme.colors.surfaceSunken,
                                textColor = ClayTheme.colors.textSecondary,
                                textStyle = AppTypography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                ClayIconButton(
                    onClick = onSettingsClick,
                    size = 38.dp,
                    cornerRadius = AppCorners.Medium,
                    backgroundColor = ClayTheme.colors.surfaceSunken,
                ) {
                    BaseIcon(
                        resource = Res.drawable.ic_settings,
                        contentDescription = stringResource(Res.string.learning_package_settings),
                        modifier = Modifier.size(18.dp),
                        tint = ClayTheme.colors.textSecondary,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(
                            Res.string.learning_package_read_of,
                            progress.learnedWords.asGroupedCount(),
                            progress.totalWords.asGroupedCount(),
                        ),
                        style = AppTypography.bodySmall.copy(fontSize = 11.5.sp),
                        color = ClayTheme.colors.textSecondary,
                    )
                    Text(
                        text = stringResource(Res.string.learning_settings_percent, progress.percent),
                        style = AppTypography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                        ),
                        color = if (enrolled.enrollment.isActive) accent.strong else ClayTheme.colors.textSecondary,
                    )
                }

                ClayProgressBar(
                    progress = progress.fraction,
                    modifier = Modifier.fillMaxWidth(),
                    trackColor = ClayTheme.colors.surfaceSunken,
                    progressColor = if (enrolled.enrollment.isActive) {
                        accent.strong
                    } else {
                        ClayTheme.colors.textSecondary
                    },
                    height = 9.dp,
                )
            }
        }
    }
}
