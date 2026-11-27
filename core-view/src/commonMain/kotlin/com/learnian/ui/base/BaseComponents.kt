package com.learnian.ui.base

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnian.core.ui.component.button.ClayButton
import com.learnian.core.ui.component.button.ClayButtonVariant
import com.learnian.core.ui.component.card.ClayCard
import com.learnian.core.ui.component.shimmer.ShimmerBox
import com.learnian.core.ui.component.shimmer.ShimmerCard
import com.learnian.core.ui.component.shimmer.ShimmerCircle
import com.learnian.core.ui.component.shimmer.rememberShimmerBrush
import com.learnian.core.ui.theme.AppCorners
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.ui.theme.Spacing

/**
 * Default skeleton loader for [BaseScreen.loadingContent]: a generic
 * shimmer layout (header, hero card, list rows) sized like Clay cards.
 *
 * Screens with a distinct layout override it with their own skeleton, e.g.
 * `loadingContent = { HomeSkeleton() }` built from the same shimmer boxes.
 */
@Composable
fun BaseLoadingIndicator(
    modifier: Modifier = Modifier,
) {
    val shimmer = rememberShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.Medium, vertical = Spacing.Small),
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.Comfortable),
        ) {
            ShimmerCircle(size = 44.dp, brush = shimmer)
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth(0.45f)
                        .height(16.dp),
                    brush = shimmer,
                )
                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth(0.28f)
                        .height(12.dp),
                    brush = shimmer,
                )
            }
        }

        ShimmerCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            brush = shimmer,
        )

        repeat(SHIMMER_ROW_COUNT) {
            ShimmerCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                brush = shimmer,
            )
        }
    }
}

private const val SHIMMER_ROW_COUNT = 3

/**
 * Reusable default claymorphic error view for BaseScreen.
 */
@Composable
fun BaseErrorView(
    message: String?,
    onRetry: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        ClayCard(
            cornerRadius = AppCorners.XL,
            padding = 20.dp,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = message ?: "خطایی رخ داد. لطفاً مجدداً تلاش کنید.",
                    style = AppTypography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    ),
                    color = ClayTheme.colors.error,
                    textAlign = TextAlign.Center,
                )
                if (onRetry != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    ClayButton(
                        onClick = onRetry,
                        variant = ClayButtonVariant.Primary,
                    ) {
                        Text("تلاش مجدد")
                    }
                }
            }
        }
    }
}

/**
 * Reusable default empty state view for BaseScreen.
 */
@Composable
fun BaseEmptyView(
    modifier: Modifier = Modifier,
    message: String = "اطلاعاتی یافت نشد.",
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        ClayCard(
            cornerRadius = AppCorners.XL,
            padding = 20.dp,
        ) {
            Text(
                text = message,
                style = AppTypography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                ),
                color = ClayTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}
