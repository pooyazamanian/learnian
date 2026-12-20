package com.learnian.widget.android

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider

/**
 * Wide 4x2 Jetpack Glance Compose Weekly Tracker Home-Screen Widget.
 * Inspired by Duolingo's bold collectible widgets while 100% faithful to Learnian's
 * 3D polymer-clay identity: lush mood-driven gradient scene, heroic mascot with baked
 * radial halo, frosted glass Flame & Lurn stat tiles, and a glossy 7-day streak rail.
 */
class LearnianWeeklyGlanceWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val bundle = WidgetGlanceLoader.load(context)
        provideContent {
            WeeklyWidgetContent(bundle)
        }
    }

    @Composable
    private fun WeeklyWidgetContent(bundle: GlanceWidgetBundle) {
        val size = LocalSize.current
        val bgBitmap = remember(size.width, size.height, bundle.mood) {
            WidgetSceneRenderer.renderSceneBackground(
                palette = bundle.palette,
                aspectWidthDp = size.width.value,
                aspectHeightDp = size.height.value,
                isCompact = false,
            )
        }
        val isTall = size.height >= 138.dp
        val verticalPad = if (isTall) 12.dp else 8.dp
        val mascotDp = (size.height.value * if (isTall) 0.50f else 0.48f).coerceIn(66f, 108f).dp
        val medallionDp = if (isTall) 27.dp else 23.dp

        val rootModifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(24.dp)
            .let { mod ->
                val intent = bundle.launchIntent
                if (intent != null) mod.clickable(actionStartActivity(intent)) else mod
            }

        Box(
            modifier = rootModifier,
            contentAlignment = Alignment.Center,
        ) {
            Image(
                provider = ImageProvider(bgBitmap),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier.fillMaxSize(),
            )

            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = verticalPad),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Hero top zone: fills all vertical space above the 7-day dock
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val mascot = bundle.mascotBitmap
                    if (mascot != null) {
                        Box(
                            modifier = GlanceModifier.size(mascotDp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                provider = ImageProvider(mascot),
                                contentDescription = bundle.headline,
                                contentScale = ContentScale.Fit,
                                modifier = GlanceModifier.fillMaxSize(),
                            )
                        }
                        Spacer(modifier = GlanceModifier.width(10.dp))
                    }

                    Column(
                        modifier = GlanceModifier.defaultWeight(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = bundle.headline,
                            style = TextStyle(
                                color = ColorProvider(Color.White),
                                fontSize = if (isTall) 15.sp else 13.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )

                        val duePill = bundle.dueCardsPill
                        if (duePill != null && isTall) {
                            Spacer(modifier = GlanceModifier.height(4.dp))
                            Text(
                                text = duePill,
                                modifier = GlanceModifier
                                    .cornerRadius(10.dp)
                                    .background(ColorProvider(Color(0x2EFFFFFF)))
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                                style = TextStyle(
                                    color = ColorProvider(Color(0xF5FFFFFF)),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                maxLines = 1,
                            )
                        }

                        Spacer(modifier = GlanceModifier.height(if (isTall) 8.dp else 5.dp))

                        // Bold frosted Streak & Lurn stat tiles with real 3D clay icons
                        Row(
                            modifier = GlanceModifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            GlanceHeroStatTile(
                                icon = bundle.fireBitmap,
                                value = bundle.streakNumber,
                                unit = bundle.streakUnit,
                                modifier = GlanceModifier.defaultWeight(),
                            )
                            Spacer(modifier = GlanceModifier.width(8.dp))
                            GlanceHeroStatTile(
                                icon = bundle.lurnBitmap,
                                value = bundle.lurnNumber,
                                unit = bundle.lurnUnit,
                                modifier = GlanceModifier.defaultWeight(),
                            )
                        }
                    }
                }

                Spacer(modifier = GlanceModifier.height(if (isTall) 8.dp else 5.dp))

                // Bottom frosted glass 7-day streak rail
                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .cornerRadius(18.dp)
                        .background(ColorProvider(Color(0x2BFFFFFF)))
                        .padding(horizontal = 10.dp, vertical = if (isTall) 8.dp else 5.dp),
                ) {
                    if (isTall) {
                        Row(
                            modifier = GlanceModifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = bundle.stripTitle,
                                modifier = GlanceModifier.defaultWeight(),
                                style = TextStyle(
                                    color = ColorProvider(Color(0xE6FFFFFF)),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                maxLines = 1,
                            )
                            Text(
                                text = bundle.stripProgressPill,
                                modifier = GlanceModifier
                                    .cornerRadius(10.dp)
                                    .background(ColorProvider(Color(0x33FFFFFF)))
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                                style = TextStyle(
                                    color = ColorProvider(Color.White),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                maxLines = 1,
                            )
                        }
                        Spacer(modifier = GlanceModifier.height(6.dp))
                    }

                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        bundle.days.forEach { day ->
                            val medallion = when {
                                day.isActive && day.isToday -> bundle.medallions.todayActive
                                day.isActive -> bundle.medallions.active
                                day.isToday -> bundle.medallions.todayPending
                                else -> bundle.medallions.missed
                            }
                            Column(
                                modifier = GlanceModifier.defaultWeight(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Image(
                                    provider = ImageProvider(medallion),
                                    contentDescription = day.label,
                                    contentScale = ContentScale.Fit,
                                    modifier = GlanceModifier.size(medallionDp),
                                )
                                Spacer(modifier = GlanceModifier.height(3.dp))
                                Text(
                                    text = day.label,
                                    style = TextStyle(
                                        color = ColorProvider(
                                            if (day.isToday) Color.White else Color(0xCCFFFFFF),
                                        ),
                                        fontSize = 10.sp,
                                        fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
                                        textAlign = TextAlign.Center,
                                    ),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlanceHeroStatTile(
    icon: Bitmap?,
    value: String,
    unit: String,
    modifier: GlanceModifier = GlanceModifier,
) {
    Row(
        modifier = modifier
            .cornerRadius(14.dp)
            .background(ColorProvider(Color(0x2EFFFFFF)))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (icon != null) {
            Image(
                provider = ImageProvider(icon),
                contentDescription = unit,
                contentScale = ContentScale.Fit,
                modifier = GlanceModifier.size(26.dp),
            )
            Spacer(modifier = GlanceModifier.width(6.dp))
        }
        Column(horizontalAlignment = Alignment.Start) {
            Text(
                text = value,
                style = TextStyle(
                    color = ColorProvider(Color.White),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Text(
                text = unit,
                style = TextStyle(
                    color = ColorProvider(Color(0xD9FFFFFF)),
                    fontSize = 9.sp,
                ),
                maxLines = 1,
            )
        }
    }
}
