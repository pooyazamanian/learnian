package com.learnian.widget.domain.model

import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.mascot_mood_angry
import com.learnian.core.view.resources.mascot_mood_happy
import com.learnian.core.view.resources.mascot_mood_ready
import com.learnian.core.view.resources.mascot_mood_waiting
import org.jetbrains.compose.resources.DrawableResource

/**
 * Shared atmospheric color palette for each companion mood, consumed identically
 * by both Compose Multiplatform widget previews (Android & iOS) and Android Glance widgets.
 */
data class WidgetMoodPalette(
    val gradientStartArgb: Long,
    val gradientMidArgb: Long,
    val gradientEndArgb: Long,
    val haloColorArgb: Long,
    val waveColorArgb: Long,
    val sparkleColorArgb: Long,
    val activeDayStartArgb: Long,
    val activeDayEndArgb: Long,
    val activeDayCheckArgb: Long,
    val isNightScene: Boolean = false,
    val isUrgentScene: Boolean = false,
)

/**
 * Dynamic companion moods represented by distinct 3D polymer-clay animals
 * (stored centrally in `:core-view` and shared across Android & iOS).
 */
enum class WidgetMood(
    val drawableRes: DrawableResource,
    val drawableAssetPath: String,
    val palette: WidgetMoodPalette,
) {
    /** Today's practice complete / active streak -> 3D Clay Fox on lush emerald-mint aurora. */
    HAPPY(
        drawableRes = Res.drawable.mascot_mood_happy,
        drawableAssetPath = "drawable/mascot_mood_happy.png",
        palette = WidgetMoodPalette(
            gradientStartArgb = 0xFF0A6B5E,
            gradientMidArgb = 0xFF12A58C,
            gradientEndArgb = 0xFF39D2B4,
            haloColorArgb = 0xFFFFEAB0,
            waveColorArgb = 0x24FFFFFF,
            sparkleColorArgb = 0xFFFFE27A,
            activeDayStartArgb = 0xFFFFE07A,
            activeDayEndArgb = 0xFFFF9A3C,
            activeDayCheckArgb = 0xFF5A3100,
        ),
    ),

    /** Cards ready during daytime -> 3D Clay Cat on vibrant royal lavender-violet. */
    READY(
        drawableRes = Res.drawable.mascot_mood_ready,
        drawableAssetPath = "drawable/mascot_mood_ready.png",
        palette = WidgetMoodPalette(
            gradientStartArgb = 0xFF4231B8,
            gradientMidArgb = 0xFF6653E4,
            gradientEndArgb = 0xFF9685FF,
            haloColorArgb = 0xFFFFF0DB,
            waveColorArgb = 0x22FFFFFF,
            sparkleColorArgb = 0xFF7AF0CF,
            activeDayStartArgb = 0xFF33E8BC,
            activeDayEndArgb = 0xFF0BB892,
            activeDayCheckArgb = 0xFFFFFFFF,
        ),
    ),

    /** Evening gentle nudge -> 3D Clay Red Panda on cozy twilight midnight-indigo. */
    WAITING(
        drawableRes = Res.drawable.mascot_mood_waiting,
        drawableAssetPath = "drawable/mascot_mood_waiting.png",
        palette = WidgetMoodPalette(
            gradientStartArgb = 0xFF16123B,
            gradientMidArgb = 0xFF2B2466,
            gradientEndArgb = 0xFF4E4098,
            haloColorArgb = 0xFFA5F2E0,
            waveColorArgb = 0x1EFFFFFF,
            sparkleColorArgb = 0xFFFFE9A3,
            activeDayStartArgb = 0xFF41ECC2,
            activeDayEndArgb = 0xFF10B995,
            activeDayCheckArgb = 0xFFFFFFFF,
            isNightScene = true,
        ),
    ),

    /** Missed day or late-night streak risk -> 3D Clay Grumpy Bunny on vibrant coral-crimson. */
    ANGRY(
        drawableRes = Res.drawable.mascot_mood_angry,
        drawableAssetPath = "drawable/mascot_mood_angry.png",
        palette = WidgetMoodPalette(
            gradientStartArgb = 0xFFA11F3B,
            gradientMidArgb = 0xFFDC4558,
            gradientEndArgb = 0xFFFF8360,
            haloColorArgb = 0xFFFFD8C4,
            waveColorArgb = 0x22FFFFFF,
            sparkleColorArgb = 0xFFFFE8A3,
            activeDayStartArgb = 0xFFFFE27B,
            activeDayEndArgb = 0xFFFF9B3A,
            activeDayCheckArgb = 0xFF5A2A00,
            isUrgentScene = true,
        ),
    ),
}

/** Shared `:core-view` 3D clay icon asset paths reused across widgets without duplication. */
object WidgetClayAssets {
    const val FIRE_PATH = "drawable/fire.png"
    const val LURN_PATH = "drawable/lurn_emblem.png"
    const val LOGO_PATH = "drawable/ic_learnian_logo.png"
}

/** Available home-screen widget layouts. */
enum class WidgetStyle {
    COMPACT,
    WEEKLY,
}

/** Single day cell inside the 7-day weekly tracker widget. */
data class WidgetDaySlot(
    val dayCode: String,
    val isActive: Boolean,
    val isToday: Boolean,
)

/** Resolved immutable model rendered by both Compose previews and platform home widgets. */
data class WidgetDisplayModel(
    val mood: WidgetMood = WidgetMood.READY,
    val streakDays: Int = 0,
    val totalLurn: Int = 0,
    val dueCards: Int = 0,
    val reviewedToday: Boolean = false,
    val weeklyQuizzes: Int = 0,
    val days: List<WidgetDaySlot> = emptyList(),
) {
    val activeDaysCount: Int
        get() = days.count { it.isActive }
}

/** Screen state payload for the multiplatform Widget Gallery screen. */
data class WidgetGalleryPayload(
    val liveModel: WidgetDisplayModel = WidgetDisplayModel(),
    val previewMood: WidgetMood? = null,
    val isPinSupported: Boolean = false,
) {
    val displayedModel: WidgetDisplayModel
        get() = if (previewMood != null) liveModel.copy(mood = previewMood) else liveModel
}
