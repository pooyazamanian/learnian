package com.learnian.home.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnian.core.ui.component.card.ClayCard
import com.learnian.core.ui.component.chip.ClayChipStyle
import com.learnian.core.ui.component.chip.ClayStatusChip
import com.learnian.core.ui.component.image.BaseImage
import com.learnian.core.ui.theme.AppCorners
import com.learnian.core.ui.theme.AppPaddings
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.home_owl_retention_label
import com.learnian.core.view.resources.home_owl_title
import com.learnian.core.view.resources.owl
import org.jetbrains.compose.resources.stringResource

/**
 * Custom Speech Bubble Shape featuring plump curved corners and a rightward triangular callout arrow
 * pointing directly at the mascot.
 */
class RightArrowSpeechBubbleShape(
    private val cornerRadius: Dp = 24.dp,
    private val arrowWidth: Dp = 9.dp,
    private val arrowHeight: Dp = 16.dp,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val r = with(density) { cornerRadius.toPx() }
        val aw = with(density) { arrowWidth.toPx() }
        val ah = with(density) { arrowHeight.toPx() }

        val bodyRight = size.width - aw
        val centerY = size.height / 2f

        val path = Path().apply {
            moveTo(r, 0f)
            lineTo(bodyRight - r, 0f)
            quadraticTo(bodyRight, 0f, bodyRight, r)

            lineTo(bodyRight, centerY - ah / 2f)
            lineTo(size.width, centerY)
            lineTo(bodyRight, centerY + ah / 2f)

            lineTo(bodyRight, size.height - r)
            quadraticTo(bodyRight, size.height, bodyRight - r, size.height)

            lineTo(r, size.height)
            quadraticTo(0f, size.height, 0f, size.height - r)

            lineTo(0f, r)
            quadraticTo(0f, 0f, r, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}

/**
 * Learnyan Wise Owl Coach Card (جغد دانا لرنیان).
 *
 * Driven purely by measured queue counts (`dueCount`, `newWordsCount`) and
 * measured `retentionRate` (omitted when null before the first recorded review).
 */
@Composable
fun HomeOwlCoachCard(
    dueCount: Int,
    newWordsCount: Int,
    retentionRate: Int?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val bubbleShape = RightArrowSpeechBubbleShape(
        cornerRadius = 24.dp,
        arrowWidth = 9.dp,
        arrowHeight = 16.dp,
    )

    val currentDirection = LocalLayoutDirection.current
    val highlightColor = ClayTheme.colors.primary

    ClayCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = ClayTheme.colors.surface,
        cornerRadius = AppCorners.XL,
        padding = AppPaddings.CardPadding,
        shadowColor = ClayTheme.colors.shadowOuter,
        onClick = onClick,
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                // 1. Speech Bubble with Arrow on the Right
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .dropShadow(
                            shape = bubbleShape,
                            shadow = Shadow(
                                radius = 10.dp,
                                spread = 0.dp,
                                color = ClayTheme.colors.shadowOuter,
                                offset = DpOffset(0.dp, 3.dp),
                            ),
                        )
                        .background(
                            color = ClayTheme.colors.surface,
                            shape = bubbleShape,
                        )
                        .padding(start = 14.dp, end = 14.dp + 9.dp, top = 14.dp, bottom = 14.dp),
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides currentDirection) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            val speechText = buildCoachSpeech(
                                isPersian = currentDirection == LayoutDirection.Rtl,
                                dueCount = dueCount,
                                newWordsCount = newWordsCount,
                                highlightStyle = SpanStyle(
                                    color = highlightColor,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                ),
                            )

                            Text(
                                text = speechText,
                                style = AppTypography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    lineHeight = 22.sp,
                                ),
                                color = ClayTheme.colors.textPrimary,
                            )

                            if (retentionRate != null) {
                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    ClayStatusChip(
                                        text = "$retentionRate%",
                                        style = ClayChipStyle.Resting,
                                        textColor = ClayTheme.colors.secondary,
                                        backgroundColor = ClayTheme.colors.secondaryContainer,
                                        borderColor = ClayTheme.colors.secondary.copy(alpha = 0.25f),
                                    )

                                    Text(
                                        text = stringResource(Res.string.home_owl_retention_label),
                                        style = AppTypography.bodySmall.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.5.sp,
                                        ),
                                        color = ClayTheme.colors.textSecondary,
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Owl Mascot Container on the Right
                Column(
                    modifier = Modifier
                        .width(114.dp)
                        .fillMaxHeight()
                        .background(
                            color = ClayTheme.colors.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(AppCorners.Large),
                        )
                        .padding(vertical = 10.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = ClayTheme.colors.surface.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(AppCorners.Pill),
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.home_owl_title),
                            style = AppTypography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                            ),
                            color = ClayTheme.colors.primary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        BaseImage(
                            resource = Res.drawable.owl,
                            contentDescription = stringResource(Res.string.home_owl_title),
                            modifier = Modifier.size(90.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun buildCoachSpeech(
    isPersian: Boolean,
    dueCount: Int,
    newWordsCount: Int,
    highlightStyle: SpanStyle,
): AnnotatedString = buildAnnotatedString {
    if (isPersian) {
        when {
            dueCount > 0 -> {
                append("«امروز ")
                withStyle(highlightStyle) { append("$dueCount لغت") }
                append(" در نوبت مرور داری! همین حالا مرور رو شروع کن تا در حافظه تثبیت بشن»")
            }

            newWordsCount > 0 -> {
                append("«مرورهای امروزت انجام شده! ")
                withStyle(highlightStyle) { append("$newWordsCount واژه جدید") }
                append(" آماده یادگیری داری»")
            }

            else -> {
                append("«همه مرورها و واژه‌های امروزت انجام شده! برای شروع بسته جدید، به تب آموزش سر بزن»")
            }
        }
    } else {
        when {
            dueCount > 0 -> {
                append("Today you have ")
                withStyle(highlightStyle) { append("$dueCount words") }
                append(" due for review! Start now to keep them fresh in memory.")
            }

            newWordsCount > 0 -> {
                append("All due reviews are done! You have ")
                withStyle(highlightStyle) { append("$newWordsCount new words") }
                append(" ready to learn.")
            }

            else -> {
                append("You're all caught up for today! Activate a word pack to learn more.")
            }
        }
    }
}
