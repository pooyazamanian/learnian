package com.learnian.core.ui.component.shimmer

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.learnian.core.ui.theme.AppCorners
import com.learnian.core.ui.theme.ClayTheme

/**
 * Skeleton / shimmer loading primitives for [com.learnian.ui.base.BaseScreen]
 * `loadingContent` slots.
 *
 * A screenshot-accurate way to build screen loaders:
 * boxes sized like the real cards, with a light sweep moving across them.
 * Colors come from Clay tokens (sunken base + surface highlight), so shimmer
 * adapts to Light/Dark automatically — never branch on `ClayTheme.isDark`.
 *
 * Usage — create ONE brush per skeleton and share it between all boxes so a
 * single animation drives the whole screen:
 *
 * ```kotlin
 * @Composable
 * private fun HomeSkeleton(modifier: Modifier = Modifier) {
 *     val shimmer = rememberShimmerBrush()
 *     Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
 *         ShimmerCard(modifier = Modifier.fillMaxWidth().height(120.dp), brush = shimmer)
 *         ShimmerBox(modifier = Modifier.fillMaxWidth(0.6f).height(14.dp), brush = shimmer)
 *     }
 * }
 * ```
 */
@Composable
fun rememberShimmerBrush(): Brush {
    val base = ClayTheme.colors.surfaceSunken
    val highlight = ClayTheme.colors.surface
    val transition = rememberInfiniteTransition(label = "shimmer")

    val offset by transition.animateFloat(
        initialValue = 0f,
        targetValue = SHIMMER_TRAVEL,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = SHIMMER_DURATION_MS,
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerOffset",
    )

    return Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(offset - SHIMMER_BAND, 0f),
        end = Offset(offset, 0f),
    )
}

/**
 * Single animated shimmer placeholder box.
 *
 * Size it with [Modifier] (`fillMaxWidth`, `height`, `size`, …) to match the
 * real content; [cornerRadius] follows the Clay radius matrix by default.
 */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = AppCorners.Medium,
    brush: Brush? = null,
) {
    val effectiveBrush = brush ?: rememberShimmerBrush()
    Box(
        modifier = modifier.background(
            brush = effectiveBrush,
            shape = RoundedCornerShape(cornerRadius),
        ),
    )
}

/**
 * Card-sized shimmer placeholder (same corner radius as `ClayCard`).
 *
 * Pair with a fixed [Modifier.height] approximating the real card height.
 */
@Composable
fun ShimmerCard(
    modifier: Modifier = Modifier,
    brush: Brush? = null,
) {
    ShimmerBox(
        modifier = modifier,
        cornerRadius = AppCorners.XL,
        brush = brush,
    )
}

/**
 * Circular shimmer placeholder (avatars, icon chips).
 */
@Composable
fun ShimmerCircle(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    brush: Brush? = null,
) {
    ShimmerBox(
        modifier = modifier.size(size),
        cornerRadius = size / 2,
        brush = brush,
    )
}

private const val SHIMMER_DURATION_MS = 1_400
private const val SHIMMER_TRAVEL = 1_000f
private const val SHIMMER_BAND = 320f
