package com.learnian.widget.android

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.learnian.widget.domain.model.WidgetMoodPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

internal enum class DayMedallionKind {
    ACTIVE,
    TODAY_ACTIVE,
    TODAY_PENDING,
    MISSED,
}

/**
 * Pure Kotlin Canvas renderer for atmospheric multi-stop widget scenes, glowing mascot halos,
 * and glossy 7-day streak medallions. Keeps zero XML drawables in the project while producing
 * Duolingo-caliber visual polish safely under Android's RemoteViews bitmap size budget.
 */
internal object WidgetSceneRenderer {

    fun decodeScaled(bytes: ByteArray, maxDim: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val rawW = bounds.outWidth
        val rawH = bounds.outHeight
        if (rawW <= 0 || rawH <= 0) return null

        var sample = 1
        while (rawW / (sample * 2) >= maxDim && rawH / (sample * 2) >= maxDim) {
            sample *= 2
        }
        val decoded = BitmapFactory.decodeByteArray(
            bytes,
            0,
            bytes.size,
            BitmapFactory.Options().apply { inSampleSize = sample },
        ) ?: return null

        val scale = min(1f, maxDim.toFloat() / maxOf(decoded.width, decoded.height))
        if (scale >= 0.99f) return decoded
        val targetW = (decoded.width * scale).roundToInt().coerceAtLeast(1)
        val targetH = (decoded.height * scale).roundToInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
        if (scaled !== decoded) decoded.recycle()
        return scaled
    }

    /**
     * Composes the 3D clay mascot over a soft luminous radial halo and subtle grounding glow
     * inside a single bitmap so the aura is always 100% centered regardless of launcher RTL/LTR.
     */
    fun composeMascotWithHalo(
        mascotBytes: ByteArray,
        palette: WidgetMoodPalette,
        sizePx: Int = MASCOT_BITMAP_SIZE,
    ): Bitmap? {
        val mascot = decodeScaled(mascotBytes, (sizePx * 0.86f).roundToInt()) ?: return null
        val out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val cx = sizePx / 2f
        val cy = sizePx * 0.50f
        val halo = palette.haloColorArgb.toInt()

        // Luminous radial aura behind the 3D clay companion
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx,
                cy,
                sizePx * 0.49f,
                intArrayOf(
                    withAlpha(halo, 0x7A),
                    withAlpha(halo, 0x33),
                    withAlpha(halo, 0x00),
                ),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawCircle(cx, cy, sizePx * 0.49f, haloPaint)

        // Subtle soft pedestal shadow directly beneath the companion's paws
        val shadowRect = RectF(
            sizePx * 0.24f,
            sizePx * 0.84f,
            sizePx * 0.76f,
            sizePx * 0.94f,
        )
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(46, 15, 10, 35)
        }
        canvas.drawOval(shadowRect, shadowPaint)

        val drawScale = min(
            (sizePx * 0.88f) / mascot.width.toFloat(),
            (sizePx * 0.86f) / mascot.height.toFloat(),
        )
        val dw = mascot.width * drawScale
        val dh = mascot.height * drawScale
        val left = (sizePx - dw) / 2f
        val top = sizePx * 0.90f - dh
        val dest = RectF(left, top, left + dw, top + dh)
        val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(mascot, null, dest, bmpPaint)
        mascot.recycle()
        return out
    }

    /**
     * Paints a lush, full-bleed atmospheric clay card background sized to the exact widget
     * aspect ratio (so rounded corners, waves, and highlights never stretch or distort).
     */
    fun renderSceneBackground(
        palette: WidgetMoodPalette,
        aspectWidthDp: Float,
        aspectHeightDp: Float,
        isCompact: Boolean,
    ): Bitmap {
        val safeW = aspectWidthDp.coerceAtLeast(100f)
        val safeH = aspectHeightDp.coerceAtLeast(80f)
        val maxSide = if (isCompact) 300f else 432f
        val scale = maxSide / maxOf(safeW, safeH)
        val width = (safeW * scale).roundToInt().coerceAtLeast(160)
        val height = (safeH * scale).roundToInt().coerceAtLeast(120)
        val cornerRadius = (24f * scale).coerceIn(18f, 44f)

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val bounds = RectF(0f, 0f, width.toFloat(), height.toFloat())
        val clipPath = Path().apply {
            addRoundRect(bounds, cornerRadius, cornerRadius, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clipPath)

        // 1. Rich 3-stop diagonal gradient sky
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                0f,
                width.toFloat(),
                height.toFloat(),
                intArrayOf(
                    palette.gradientStartArgb.toInt(),
                    palette.gradientMidArgb.toInt(),
                    palette.gradientEndArgb.toInt(),
                ),
                floatArrayOf(0f, 0.54f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(bounds, bgPaint)

        // 2. Soft top-corner atmospheric bloom for editorial depth
        val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                width * 0.88f,
                height * 0.08f,
                maxOf(width, height) * 0.56f,
                intArrayOf(
                    withAlpha(palette.haloColorArgb.toInt(), 0x44),
                    Color.TRANSPARENT,
                ),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(bounds, orbPaint)

        // 3. Soft sweeping clay hill/cloud waves at bottom so the card feels dimensional
        val wavePaint1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.waveColorArgb.toInt()
        }
        val wavePath1 = Path().apply {
            moveTo(0f, height * 0.70f)
            cubicTo(
                width * 0.28f,
                height * 0.52f,
                width * 0.64f,
                height * 0.84f,
                width.toFloat(),
                height * 0.58f,
            )
            lineTo(width.toFloat(), height.toFloat())
            lineTo(0f, height.toFloat())
            close()
        }
        canvas.drawPath(wavePath1, wavePaint1)

        val wavePaint2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(24, 255, 255, 255)
        }
        val wavePath2 = Path().apply {
            moveTo(0f, height * 0.82f)
            cubicTo(
                width * 0.34f,
                height * 0.94f,
                width * 0.70f,
                height * 0.68f,
                width.toFloat(),
                height * 0.80f,
            )
            lineTo(width.toFloat(), height.toFloat())
            lineTo(0f, height.toFloat())
            close()
        }
        canvas.drawPath(wavePath2, wavePaint2)

        // 4. Mood-specific playful ambient artwork (stars / sparkles / urgent burst arcs)
        val sparkleColor = palette.sparkleColorArgb.toInt()
        when {
            palette.isNightScene -> drawNightStars(canvas, width.toFloat(), height.toFloat(), sparkleColor)
            palette.isUrgentScene -> drawUrgentRings(canvas, width.toFloat(), height.toFloat(), sparkleColor, isCompact)
            else -> drawCelebrationSparkles(canvas, width.toFloat(), height.toFloat(), sparkleColor, isCompact)
        }

        // 5. Delicate inner top-edge glass/clay highlight rim
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = maxOf(2f, scale * 1.4f)
            shader = LinearGradient(
                0f,
                0f,
                0f,
                height.toFloat(),
                intArrayOf(
                    Color.argb(110, 255, 255, 255),
                    Color.argb(18, 255, 255, 255),
                ),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        val strokeInset = rimPaint.strokeWidth / 2f
        canvas.drawRoundRect(
            RectF(strokeInset, strokeInset, width - strokeInset, height - strokeInset),
            cornerRadius - strokeInset,
            cornerRadius - strokeInset,
            rimPaint,
        )

        canvas.restore()
        return bitmap
    }

    /** Renders a glossy circular 7-day medallion (`52x52px`). */
    fun renderDayMedallion(kind: DayMedallionKind, palette: WidgetMoodPalette): Bitmap {
        val size = MEDALLION_SIZE
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val c = size / 2f

        when (kind) {
            DayMedallionKind.ACTIVE, DayMedallionKind.TODAY_ACTIVE -> {
                val r = if (kind == DayMedallionKind.TODAY_ACTIVE) size * 0.40f else size * 0.43f
                if (kind == DayMedallionKind.TODAY_ACTIVE) {
                    val outerRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeWidth = 3.2f
                        color = Color.argb(235, 255, 255, 255)
                    }
                    canvas.drawCircle(c, c, size * 0.46f, outerRing)
                }

                // Soft drop shadow
                val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(50, 0, 0, 0)
                }
                canvas.drawCircle(c, c + 1.8f, r, shadowPaint)

                // Vibrant gradient pill fill
                val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f,
                        c - r,
                        size.toFloat(),
                        c + r,
                        palette.activeDayStartArgb.toInt(),
                        palette.activeDayEndArgb.toInt(),
                        Shader.TileMode.CLAMP,
                    )
                }
                canvas.drawCircle(c, c, r, fillPaint)

                // Soft top clay gloss highlight
                val glossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(85, 255, 255, 255)
                }
                canvas.drawOval(
                    RectF(c - r * 0.52f, c - r * 0.78f, c + r * 0.52f, c - r * 0.28f),
                    glossPaint,
                )

                // Crisp thick rounded vector checkmark
                val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = palette.activeDayCheckArgb.toInt()
                    style = Paint.Style.STROKE
                    strokeWidth = size * 0.11f
                    strokeCap = Paint.Cap.ROUND
                    strokeJoin = Paint.Join.ROUND
                }
                val checkPath = Path().apply {
                    moveTo(c - r * 0.36f, c + r * 0.04f)
                    lineTo(c - r * 0.08f, c + r * 0.34f)
                    lineTo(c + r * 0.40f, c - r * 0.26f)
                }
                canvas.drawPath(checkPath, checkPaint)
            }

            DayMedallionKind.TODAY_PENDING -> {
                val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(68, 255, 255, 255)
                }
                canvas.drawCircle(c, c, size * 0.41f, fillPaint)

                val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 3.4f
                    color = Color.argb(235, 255, 255, 255)
                }
                canvas.drawCircle(c, c, size * 0.42f, ringPaint)

                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                }
                canvas.drawCircle(c, c, size * 0.11f, dotPaint)
            }

            DayMedallionKind.MISSED -> {
                val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(36, 255, 255, 255)
                }
                canvas.drawCircle(c, c, size * 0.39f, fillPaint)

                val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 2.0f
                    color = Color.argb(72, 255, 255, 255)
                }
                canvas.drawCircle(c, c, size * 0.39f, ringPaint)

                val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(120, 255, 255, 255)
                    strokeWidth = 3.0f
                    strokeCap = Paint.Cap.ROUND
                }
                canvas.drawLine(c - size * 0.12f, c, c + size * 0.12f, c, dashPaint)
            }
        }
        return bitmap
    }

    private fun drawCelebrationSparkles(
        canvas: Canvas,
        w: Float,
        h: Float,
        sparkleColor: Int,
        isCompact: Boolean,
    ) {
        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(sparkleColor, 0xCC)
        }
        val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(165, 255, 255, 255)
        }
        drawFourPointStar(canvas, w * 0.06f, h * 0.11f, min(w, h) * 0.042f, goldPaint)
        drawFourPointStar(canvas, w * 0.91f, h * 0.17f, min(w, h) * 0.038f, whitePaint)
        drawFourPointStar(
            canvas,
            if (isCompact) w * 0.84f else w * 0.44f,
            if (isCompact) h * 0.36f else h * 0.12f,
            min(w, h) * 0.030f,
            goldPaint,
        )

        val dots = listOf(
            Triple(0.24f, 0.11f, 3.2f),
            Triple(0.76f, 0.14f, 2.8f),
            Triple(0.93f, 0.44f, 2.6f),
            Triple(0.07f, 0.48f, 2.4f),
        )
        dots.forEach { (fx, fy, r) ->
            canvas.drawCircle(w * fx, h * fy, r, whitePaint)
        }
    }

    private fun drawNightStars(canvas: Canvas, w: Float, h: Float, starColor: Int) {
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(starColor, 0xD8)
        }
        val dimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(135, 255, 255, 255)
        }
        drawFourPointStar(canvas, w * 0.06f, h * 0.11f, min(w, h) * 0.044f, starPaint)
        drawFourPointStar(canvas, w * 0.90f, h * 0.15f, min(w, h) * 0.038f, starPaint)
        drawFourPointStar(canvas, w * 0.46f, h * 0.12f, min(w, h) * 0.026f, dimPaint)

        val dots = listOf(
            Triple(0.26f, 0.11f, 2.5f),
            Triple(0.39f, 0.20f, 1.8f),
            Triple(0.66f, 0.16f, 2.4f),
            Triple(0.78f, 0.28f, 1.9f),
            Triple(0.92f, 0.42f, 2.5f),
            Triple(0.08f, 0.46f, 2.0f),
        )
        dots.forEach { (fx, fy, r) ->
            canvas.drawCircle(w * fx, h * fy, r, dimPaint)
        }
    }

    private fun drawUrgentRings(
        canvas: Canvas,
        w: Float,
        h: Float,
        accentColor: Int,
        isCompact: Boolean,
    ) {
        val cx = if (isCompact) w * 0.50f else w * 0.19f
        val cy = if (isCompact) h * 0.48f else h * 0.34f
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.argb(38, 255, 255, 255)
        }
        canvas.drawCircle(cx, cy, min(w, h) * 0.36f, ringPaint)
        canvas.drawCircle(cx, cy, min(w, h) * 0.52f, ringPaint)

        val sparkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(accentColor, 0xCC)
        }
        drawFourPointStar(canvas, w * 0.91f, h * 0.16f, min(w, h) * 0.036f, sparkPaint)
        drawFourPointStar(canvas, w * 0.06f, h * 0.11f, min(w, h) * 0.030f, sparkPaint)
    }

    private fun drawFourPointStar(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        paint: Paint,
    ) {
        val path = Path()
        val inner = radius * 0.34f
        for (i in 0 until 8) {
            val angle = i * PI / 4.0 - PI / 2.0
            val r = if (i % 2 == 0) radius else inner
            val x = cx + (cos(angle) * r).toFloat()
            val y = cy + (sin(angle) * r).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))

    private const val MASCOT_BITMAP_SIZE = 216
    private const val MEDALLION_SIZE = 52
}
