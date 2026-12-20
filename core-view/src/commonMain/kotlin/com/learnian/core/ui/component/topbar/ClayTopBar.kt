package com.learnian.core.ui.component.topbar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnian.core.ui.component.button.ClayIconButton
import com.learnian.core.ui.component.chip.ClayStatusChip
import com.learnian.core.ui.component.icon.BaseIcon
import com.learnian.core.ui.component.image.BaseImage
import com.learnian.core.ui.modifiers.clayRestingFloat
import com.learnian.core.ui.theme.AppCorners
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.app_name
import com.learnian.core.view.resources.ic_gem
import com.learnian.core.view.resources.ic_learnian_logo
import com.learnian.core.view.resources.ic_person
import com.learnian.core.view.resources.ic_streak_flame
import com.learnian.core.view.resources.topbar_gem_desc
import com.learnian.core.view.resources.topbar_logo_desc
import com.learnian.core.view.resources.topbar_profile_desc
import com.learnian.core.view.resources.topbar_streak_desc
import org.jetbrains.compose.resources.stringResource

/**
 * Claymorphism Floating Top App Bar (clay-topbar).
 *
 * Minimal, clean chrome for the tab shell:
 * - Start: Brand 2D icon + localized brand or section title (tappable to jump Home)
 * - Optional Center: Status pills only when explicitly provided by caller
 * - End: Circular profile action button (and optional custom actions)
 */
@Composable
fun ClayTopBar(
    modifier: Modifier = Modifier,
    title: String? = null,
    brandText: String = stringResource(Res.string.app_name),
    showLogo: Boolean = true,
    logo: (@Composable () -> Unit)? = null,
    onLogoClick: (() -> Unit)? = null,
    streakText: String? = null,
    gemText: String? = null,
    onStreakClick: (() -> Unit)? = null,
    onGemClick: (() -> Unit)? = null,
    onProfileClick: (() -> Unit)? = null,
    onMoreClick: (() -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    cornerRadius: Dp = AppCorners.XL,
    flat: Boolean = false,
) {
    val containerModifier = if (flat) {
        modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .background(ClayTheme.colors.surface)
            .height(60.dp)
            .padding(horizontal = 20.dp)
    } else {
        modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clayRestingFloat(
                backgroundColor = ClayTheme.colors.surface,
                cornerRadius = cornerRadius,
            )
            .height(58.dp)
            .padding(horizontal = 12.dp)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = containerModifier,
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // Start section: 2D Brand Icon + Brand Name (tappable to go Home)
                val brandClickModifier = if (onLogoClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(AppCorners.Medium))
                        .clickable(onClick = onLogoClick)
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                } else {
                    Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                }

                Row(
                    modifier = brandClickModifier,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                ) {
                    if (showLogo) {
                        if (logo != null) {
                            logo()
                        } else {
                            BaseImage(
                                resource = Res.drawable.ic_learnian_logo,
                                contentDescription = stringResource(Res.string.topbar_logo_desc),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                    }

                    val displayTitle = title ?: brandText
                    AnimatedContent(
                        targetState = displayTitle,
                        transitionSpec = {
                            (slideInVertically(animationSpec = tween(240)) { -it / 2 } + fadeIn(
                                animationSpec = tween(240),
                            ))
                                .togetherWith(
                                    slideOutVertically(animationSpec = tween(180)) { it / 2 } + fadeOut(
                                        animationSpec = tween(180),
                                    ),
                                )
                        },
                        label = "TopBarTitleAnimation",
                    ) { animatedTitle ->
                        Text(
                            text = animatedTitle,
                            style = AppTypography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                letterSpacing = (-0.3).sp,
                            ),
                            color = ClayTheme.colors.textPrimary,
                        )
                    }
                }

                if (gemText != null || streakText != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (gemText != null) {
                            ClayStatusChip(
                                text = gemText,
                                textColor = ClayTheme.colors.secondary,
                                icon = {
                                    BaseIcon(
                                        resource = Res.drawable.ic_gem,
                                        contentDescription = stringResource(Res.string.topbar_gem_desc),
                                        tint = Color.Unspecified,
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                                onClick = onGemClick,
                            )
                        }

                        if (streakText != null) {
                            ClayStatusChip(
                                text = streakText,
                                textColor = ClayTheme.colors.tertiary,
                                icon = {
                                    BaseIcon(
                                        resource = Res.drawable.ic_streak_flame,
                                        contentDescription = stringResource(Res.string.topbar_streak_desc),
                                        tint = Color.Unspecified,
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                                onClick = onStreakClick,
                            )
                        }
                    }
                }

                // End section: Clean circular Profile button & Custom Actions
                if ((actions != null) || (onProfileClick != null) || (onMoreClick != null)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (actions != null) {
                            actions()
                        }

                        val profileClickAction = onProfileClick ?: onMoreClick
                        if (profileClickAction != null) {
                            ClayIconButton(
                                onClick = profileClickAction,
                                size = 40.dp,
                                cornerRadius = AppCorners.Pill,
                                backgroundColor = ClayTheme.colors.primaryContainer,
                            ) {
                                BaseIcon(
                                    resource = Res.drawable.ic_person,
                                    contentDescription = stringResource(Res.string.topbar_profile_desc),
                                    tint = ClayTheme.colors.primary,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }
                }
            }
            if (flat) {
                HorizontalDivider(
                    color = ClayTheme.colors.surfaceSunken.copy(alpha = 0.6f),
                    thickness = 1.dp,
                )
            }
        }
    }
}

