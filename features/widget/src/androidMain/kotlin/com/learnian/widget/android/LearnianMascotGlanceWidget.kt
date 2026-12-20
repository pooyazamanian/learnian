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
 * Compact 2x2 Jetpack Glance Compose Home-Screen Widget.
 * Full-bleed mood-driven atmospheric gradient, real 3D clay flame & Lurn gem pills,
 * oversized 3D clay companion seated over a luminous halo, and zero wasted space.
 */
class LearnianMascotGlanceWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val bundle = WidgetGlanceLoader.load(context)
        provideContent {
            CompactWidgetContent(bundle)
        }
    }

    @Composable
    private fun CompactWidgetContent(bundle: GlanceWidgetBundle) {
        val size = LocalSize.current
        val bgBitmap = remember(size.width, size.height, bundle.mood) {
            WidgetSceneRenderer.renderSceneBackground(
                palette = bundle.palette,
                aspectWidthDp = size.width.value,
                aspectHeightDp = size.height.value,
                isCompact = true,
            )
        }
        val mascotDp = (minOf(size.width.value, size.height.value) * 0.56f).coerceIn(70f, 118f).dp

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
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Top frosted stat badges with real 3D clay Flame & Lurn Gem
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlanceIconStatPill(
                        icon = bundle.fireBitmap,
                        value = bundle.streakNumber,
                    )
                    Spacer(modifier = GlanceModifier.width(6.dp))
                    GlanceIconStatPill(
                        icon = bundle.lurnBitmap,
                        value = bundle.lurnNumber,
                    )
                }

                // Hero 3D clay mascot centered inside the remaining vertical space
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight(),
                    contentAlignment = Alignment.Center,
                ) {
                    val mascot = bundle.mascotBitmap
                    if (mascot != null) {
                        Image(
                            provider = ImageProvider(mascot),
                            contentDescription = bundle.compactCaption,
                            contentScale = ContentScale.Fit,
                            modifier = GlanceModifier.size(mascotDp),
                        )
                    }
                }

                // Sleek translucent bottom caption ribbon
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .cornerRadius(14.dp)
                        .background(ColorProvider(Color(0x30FFFFFF)))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = bundle.compactCaption,
                        style = TextStyle(
                            color = ColorProvider(Color.White),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
internal fun GlanceIconStatPill(
    icon: Bitmap?,
    value: String,
) {
    Row(
        modifier = GlanceModifier
            .cornerRadius(14.dp)
            .background(ColorProvider(Color(0x33FFFFFF)))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Image(
                provider = ImageProvider(icon),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = GlanceModifier.size(16.dp),
            )
            Spacer(modifier = GlanceModifier.width(4.dp))
        }
        Text(
            text = value,
            style = TextStyle(
                color = ColorProvider(Color.White),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
    }
}
