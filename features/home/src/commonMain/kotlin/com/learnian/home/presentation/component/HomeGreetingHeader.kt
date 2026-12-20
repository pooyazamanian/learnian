package com.learnian.home.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import com.learnian.core.ui.component.chip.ClayChipStyle
import com.learnian.core.ui.component.chip.ClayStatusChip
import com.learnian.core.ui.component.image.BaseImage
import com.learnian.core.ui.modifiers.clayActionRaised
import com.learnian.core.ui.modifiers.clayPillRaised
import com.learnian.core.ui.modifiers.clayPressable
import com.learnian.core.ui.theme.AppCorners
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.ui.theme.Spacing
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.fire
import com.learnian.core.view.resources.home_greeting_format
import com.learnian.core.view.resources.home_greeting_subtitle
import com.learnian.core.view.resources.home_greeting_welcome
import com.learnian.core.view.resources.home_streak_continuous
import com.learnian.core.view.resources.lurn_balance_label
import com.learnian.core.view.resources.lurn_emblem
import com.learnian.core.view.resources.lurn_today_format
import com.learnian.core.view.resources.lurn_unit
import com.learnian.core.view.resources.owl
import com.learnian.core.view.resources.streak_days_format
import org.jetbrains.compose.resources.stringResource

/**
 * Top Home Greeting Header:
 * - Row 1: Playful pastel clay avatar (cute owl emblem when unnamed, initial when named),
 *   warm greeting, cozy subtitle and optional CEFR level pill.
 * - Row 2: Balanced twin Claymorphism reward pills — Lurn balance (with custom 3D gem)
 *   and daily streak (with flame icon), giving both plenty of room to breathe.
 */
@Composable
fun HomeGreetingHeader(
    userName: String?,
    streakDays: Int,
    modifier: Modifier = Modifier,
    levelLabel: String? = null,
    totalPoints: Int = 0,
    pointsToday: Int = 0,
    greetingTitle: String? = null,
    greetingSubtitle: String? = null,
    onStreakClick: (() -> Unit)? = null,
    onAvatarClick: (() -> Unit)? = null,
) {
    val cleanName = userName?.trim()?.takeIf { it.isNotBlank() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.Standard),
    ) {
        // Row 1: Playful Avatar + Warm Greeting + Optional Level Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier.size(52.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .then(
                                if (onAvatarClick != null) {
                                    Modifier.clayPressable(onClick = onAvatarClick)
                                } else {
                                    Modifier
                                },
                            )
                            .clayActionRaised(
                                backgroundColor = if (cleanName != null) {
                                    ClayTheme.colors.primary
                                } else {
                                    ClayTheme.colors.primaryContainer
                                },
                                cornerRadius = AppCorners.Large,
                                shadowColor = ClayTheme.colors.shadowOuter,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (cleanName != null) {
                            Text(
                                text = cleanName.first().toString(),
                                style = AppTypography.headlineMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 21.sp,
                                ),
                                color = ClayTheme.colors.onPrimary,
                            )
                        } else {
                            BaseImage(
                                resource = Res.drawable.owl,
                                contentDescription = stringResource(Res.string.home_greeting_welcome),
                                modifier = Modifier.size(36.dp),
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(13.dp)
                            .align(Alignment.BottomEnd)
                            .background(ClayTheme.colors.secondary, CircleShape)
                            .border(2.dp, ClayTheme.colors.background, CircleShape),
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    val resolvedTitle = greetingTitle?.takeIf { it.isNotBlank() }
                        ?: if (cleanName != null) {
                            stringResource(Res.string.home_greeting_format, cleanName)
                        } else {
                            stringResource(Res.string.home_greeting_welcome)
                        }
                    val resolvedSubtitle = greetingSubtitle?.takeIf { it.isNotBlank() }
                        ?: stringResource(Res.string.home_greeting_subtitle)

                    Text(
                        text = resolvedTitle,
                        style = AppTypography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                        ),
                        color = ClayTheme.colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Text(
                        text = resolvedSubtitle,
                        style = AppTypography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                        ),
                        color = ClayTheme.colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (!levelLabel.isNullOrBlank()) {
                ClayStatusChip(
                    text = levelLabel,
                    style = ClayChipStyle.Resting,
                    backgroundColor = ClayTheme.colors.primaryContainer,
                    textColor = ClayTheme.colors.primary,
                    borderColor = ClayTheme.colors.primary.copy(alpha = 0.22f),
                    textStyle = AppTypography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                )
            }
        }

        // Row 2: Balanced Twin Clay Pills (Lurn Gem + Daily Streak)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Standard),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Lurn Balance Pill
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clayPillRaised(
                        backgroundColor = ClayTheme.colors.surface,
                        cornerRadius = AppCorners.Large,
                        borderColor = ClayTheme.colors.primary.copy(alpha = 0.2f),
                        borderWidth = 1.dp,
                        shadowColor = ClayTheme.colors.shadowOuter,
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(AppCorners.Medium))
                            .background(ClayTheme.colors.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        BaseImage(
                            resource = Res.drawable.lurn_emblem,
                            contentDescription = stringResource(Res.string.lurn_unit),
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(AppCorners.Small)),
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = totalPoints.toString(),
                                style = AppTypography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                ),
                                color = ClayTheme.colors.primary,
                                maxLines = 1,
                            )
                            Text(
                                text = stringResource(Res.string.lurn_unit),
                                style = AppTypography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                ),
                                color = ClayTheme.colors.primary.copy(alpha = 0.85f),
                                maxLines = 1,
                            )
                        }

                        Text(
                            text = if (pointsToday > 0) {
                                stringResource(Res.string.lurn_today_format, pointsToday.toString())
                            } else {
                                stringResource(Res.string.lurn_balance_label)
                            },
                            style = AppTypography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.5.sp,
                            ),
                            color = if (pointsToday > 0) {
                                ClayTheme.colors.secondary
                            } else {
                                ClayTheme.colors.textSecondary
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Daily Streak Pill
            Box(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (onStreakClick != null) {
                            Modifier.clayPressable(onClick = onStreakClick)
                        } else {
                            Modifier
                        },
                    )
                    .clayPillRaised(
                        backgroundColor = ClayTheme.colors.surface,
                        cornerRadius = AppCorners.Large,
                        borderColor = ClayTheme.colors.tertiary.copy(alpha = 0.28f),
                        borderWidth = 1.dp,
                        shadowColor = ClayTheme.colors.shadowOuter,
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(AppCorners.Medium))
                            .background(ClayTheme.colors.tertiaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        BaseImage(
                            resource = Res.drawable.fire,
                            contentDescription = stringResource(Res.string.home_streak_continuous),
                            modifier = Modifier.size(24.dp),
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.streak_days_format, streakDays.toString()),
                            style = AppTypography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                            ),
                            color = ClayTheme.colors.onTertiaryContainer,
                            maxLines = 1,
                        )

                        Text(
                            text = stringResource(Res.string.home_streak_continuous),
                            style = AppTypography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.5.sp,
                            ),
                            color = ClayTheme.colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
