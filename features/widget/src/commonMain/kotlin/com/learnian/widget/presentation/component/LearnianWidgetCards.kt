package com.learnian.widget.presentation.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnian.core.ui.component.icon.BaseIcon
import com.learnian.core.ui.component.image.BaseImage
import com.learnian.core.ui.theme.AppCorners
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.Spacing
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.fire
import com.learnian.core.view.resources.ic_check
import com.learnian.core.view.resources.lurn_emblem
import com.learnian.core.view.resources.stats_day_fri
import com.learnian.core.view.resources.stats_day_mon
import com.learnian.core.view.resources.stats_day_sat
import com.learnian.core.view.resources.stats_day_sun
import com.learnian.core.view.resources.stats_day_thu
import com.learnian.core.view.resources.stats_day_tue
import com.learnian.core.view.resources.stats_day_wed
import com.learnian.core.view.resources.widget_compact_angry_caption
import com.learnian.core.view.resources.widget_compact_happy_caption
import com.learnian.core.view.resources.widget_compact_ready_caption
import com.learnian.core.view.resources.widget_compact_waiting_caption
import com.learnian.core.view.resources.widget_due_cards_pill
import com.learnian.core.view.resources.widget_lurn_unit
import com.learnian.core.view.resources.widget_mood_angry_caption
import com.learnian.core.view.resources.widget_mood_happy_caption
import com.learnian.core.view.resources.widget_mood_ready_due_caption
import com.learnian.core.view.resources.widget_mood_ready_empty_caption
import com.learnian.core.view.resources.widget_mood_waiting_caption
import com.learnian.core.view.resources.widget_streak_unit
import com.learnian.core.view.resources.widget_weekly_progress_pill
import com.learnian.core.view.resources.widget_weekly_strip_title
import com.learnian.widget.domain.model.WidgetDaySlot
import com.learnian.widget.domain.model.WidgetDisplayModel
import com.learnian.widget.domain.model.WidgetMood
import com.learnian.widget.domain.model.WidgetMoodPalette
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Multiplatform Compose 2x2 Compact Companion Widget Card (Android & iOS previews).
 * Shares the exact mood-driven atmospheric gradient, 3D clay flame/Lurn badges,
 * glowing mascot halo, and zero-emoji typography as the Android Glance home widget.
 */
@Composable
fun LearnianCompactWidgetCard(
    model: WidgetDisplayModel,
    modifier: Modifier = Modifier,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val palette = model.mood.palette
    val shape = RoundedCornerShape(AppCorners.XL)

    Box(
        modifier = modifier
            .widthIn(max = 200.dp)
            .aspectRatio(1f)
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = Color(palette.gradientStartArgb).copy(alpha = 0.45f),
                spotColor = Color(palette.gradientMidArgb).copy(alpha = 0.55f),
            )
            .clip(shape)
            .border(1.dp, Color.White.copy(alpha = 0.28f), shape),
    ) {
        MoodSceneCanvas(palette = palette, isCompact = true, modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FrostedIconPill(
                    icon = Res.drawable.fire,
                    value = formatWidgetDigits(model.streakDays, isRtl),
                )
                FrostedIconPill(
                    icon = Res.drawable.lurn_emblem,
                    value = formatWidgetDigits(model.totalLurn, isRtl),
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(palette.haloColorArgb).copy(alpha = 0.50f),
                                    Color.Transparent,
                                ),
                                radius = size.minDimension * 0.52f,
                            ),
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                BaseImage(
                    resource = model.mood.drawableRes,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(96.dp),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.20f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = widgetCompactCaption(model),
                    style = AppTypography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Multiplatform Compose 4x2 Weekly Tracker Widget Card (Android & iOS previews).
 * Lush mood-driven scene, hero 3D clay mascot with glowing aura, bold frosted Streak & Lurn
 * tiles with real 3D clay icons, and a glossy 7-day worked/missed streak dock.
 */
@Composable
fun LearnianWeeklyWidgetCard(
    model: WidgetDisplayModel,
    modifier: Modifier = Modifier,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val palette = model.mood.palette
    val shape = RoundedCornerShape(AppCorners.XL)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = Color(palette.gradientStartArgb).copy(alpha = 0.45f),
                spotColor = Color(palette.gradientMidArgb).copy(alpha = 0.55f),
            )
            .clip(shape)
            .border(1.dp, Color.White.copy(alpha = 0.28f), shape),
    ) {
        MoodSceneCanvas(palette = palette, isCompact = false, modifier = Modifier.matchParentSize())

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(palette.haloColorArgb).copy(alpha = 0.52f),
                                        Color.Transparent,
                                    ),
                                    radius = size.minDimension * 0.54f,
                                ),
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    BaseImage(
                        resource = model.mood.drawableRes,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(86.dp),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = widgetMoodCaption(model),
                        style = AppTypography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (model.dueCards > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.20f))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = stringResource(
                                    Res.string.widget_due_cards_pill,
                                    formatWidgetDigits(model.dueCards, isRtl),
                                ),
                                style = AppTypography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White.copy(alpha = 0.95f),
                                maxLines = 1,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FrostedHeroStatTile(
                            icon = Res.drawable.fire,
                            value = formatWidgetDigits(model.streakDays, isRtl),
                            unit = stringResource(Res.string.widget_streak_unit),
                            modifier = Modifier.weight(1f),
                        )
                        FrostedHeroStatTile(
                            icon = Res.drawable.lurn_emblem,
                            value = formatWidgetDigits(model.totalLurn, isRtl),
                            unit = stringResource(Res.string.widget_lurn_unit),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Frosted 7-day streak rail
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.18f))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(Res.string.widget_weekly_strip_title),
                        style = AppTypography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White.copy(alpha = 0.90f),
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.22f))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = stringResource(
                                Res.string.widget_weekly_progress_pill,
                                formatWidgetDigits(model.activeDaysCount, isRtl),
                            ),
                            style = AppTypography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                            ),
                            color = Color.White,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    model.days.forEach { slot ->
                        WidgetDayPill(slot = slot, palette = palette)
                    }
                }
            }
        }
    }
}

@Composable
private fun MoodSceneCanvas(
    palette: WidgetMoodPalette,
    isCompact: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.linearGradient(
                colorStops = arrayOf(
                    0f to Color(palette.gradientStartArgb),
                    0.55f to Color(palette.gradientMidArgb),
                    1f to Color(palette.gradientEndArgb),
                ),
                start = Offset.Zero,
                end = Offset(w, h),
            ),
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(palette.haloColorArgb).copy(alpha = 0.28f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.88f, h * 0.08f),
                radius = maxOf(w, h) * 0.56f,
            ),
        )

        val wavePath = Path().apply {
            moveTo(0f, h * 0.72f)
            cubicTo(w * 0.30f, h * 0.54f, w * 0.65f, h * 0.84f, w, h * 0.60f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(wavePath, color = Color(palette.waveColorArgb))

        val starColor = Color(palette.sparkleColorArgb).copy(alpha = 0.82f)
        val starRadius = min(w, h) * 0.040f
        drawFourPointSparkle(Offset(w * 0.06f, h * 0.11f), starRadius, starColor)
        drawFourPointSparkle(Offset(w * 0.91f, h * 0.16f), starRadius * 0.85f, Color.White.copy(alpha = 0.68f))
        if (!isCompact) {
            drawFourPointSparkle(Offset(w * 0.45f, h * 0.12f), starRadius * 0.66f, starColor)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFourPointSparkle(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val path = Path()
    val inner = radius * 0.34f
    for (i in 0 until 8) {
        val angle = i * PI / 4.0 - PI / 2.0
        val r = if (i % 2 == 0) radius else inner
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}

@Composable
private fun FrostedIconPill(
    icon: DrawableResource,
    value: String,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.22f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        BaseImage(
            resource = icon,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = value,
            style = AppTypography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = Color.White,
            maxLines = 1,
        )
    }
}

@Composable
private fun FrostedHeroStatTile(
    icon: DrawableResource,
    value: String,
    unit: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.20f))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        BaseImage(
            resource = icon,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(25.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Text(
                text = value,
                style = AppTypography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                ),
                color = Color.White,
                maxLines = 1,
            )
            Text(
                text = unit,
                style = AppTypography.labelSmall.copy(fontSize = 9.5.sp),
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun WidgetDayPill(slot: WidgetDaySlot, palette: WidgetMoodPalette) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.Tiny),
    ) {
        val badgeModifier = when {
            slot.isActive -> Modifier
                .size(28.dp)
                .then(
                    if (slot.isToday) {
                        Modifier.border(2.dp, Color.White, CircleShape).padding(2.dp)
                    } else {
                        Modifier
                    },
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(palette.activeDayStartArgb),
                            Color(palette.activeDayEndArgb),
                        ),
                    ),
                )
            slot.isToday -> Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.26f))
                .border(2.dp, Color.White.copy(alpha = 0.92f), CircleShape)
            else -> Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.16f))
                .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
        }

        Box(
            modifier = badgeModifier,
            contentAlignment = Alignment.Center,
        ) {
            when {
                slot.isActive -> BaseIcon(
                    resource = Res.drawable.ic_check,
                    contentDescription = null,
                    tint = Color(palette.activeDayCheckArgb),
                    modifier = Modifier.size(14.dp),
                )
                slot.isToday -> Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                )
                else -> Spacer(
                    modifier = Modifier
                        .size(width = 8.dp, height = 2.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.50f)),
                )
            }
        }

        Text(
            text = localizedDayShortLabel(slot.dayCode),
            style = AppTypography.labelSmall.copy(
                fontWeight = if (slot.isToday) FontWeight.ExtraBold else FontWeight.Medium,
                fontSize = 10.sp,
            ),
            color = if (slot.isToday) Color.White else Color.White.copy(alpha = 0.80f),
        )
    }
}

@Composable
internal fun widgetMoodCaption(model: WidgetDisplayModel): String = when (model.mood) {
    WidgetMood.HAPPY -> stringResource(Res.string.widget_mood_happy_caption)
    WidgetMood.WAITING -> stringResource(Res.string.widget_mood_waiting_caption)
    WidgetMood.ANGRY -> stringResource(Res.string.widget_mood_angry_caption)
    WidgetMood.READY -> if (model.dueCards > 0) {
        stringResource(Res.string.widget_mood_ready_due_caption)
    } else {
        stringResource(Res.string.widget_mood_ready_empty_caption)
    }
}

@Composable
private fun widgetCompactCaption(model: WidgetDisplayModel): String = when (model.mood) {
    WidgetMood.HAPPY -> stringResource(Res.string.widget_compact_happy_caption)
    WidgetMood.READY -> stringResource(Res.string.widget_compact_ready_caption)
    WidgetMood.WAITING -> stringResource(Res.string.widget_compact_waiting_caption)
    WidgetMood.ANGRY -> stringResource(Res.string.widget_compact_angry_caption)
}

@Composable
private fun localizedDayShortLabel(code: String): String = when (code.uppercase()) {
    "SAT" -> stringResource(Res.string.stats_day_sat)
    "SUN" -> stringResource(Res.string.stats_day_sun)
    "MON" -> stringResource(Res.string.stats_day_mon)
    "TUE" -> stringResource(Res.string.stats_day_tue)
    "WED" -> stringResource(Res.string.stats_day_wed)
    "THU" -> stringResource(Res.string.stats_day_thu)
    else -> stringResource(Res.string.stats_day_fri)
}

internal fun formatWidgetDigits(value: Int, isRtl: Boolean): String {
    val raw = value.toString()
    if (!isRtl) return raw
    return raw.map { ch ->
        when (ch) {
            '0' -> '۰'
            '1' -> '۱'
            '2' -> '۲'
            '3' -> '۳'
            '4' -> '۴'
            '5' -> '۵'
            '6' -> '۶'
            '7' -> '۷'
            '8' -> '۸'
            '9' -> '۹'
            else -> ch
        }
    }.joinToString("")
}
