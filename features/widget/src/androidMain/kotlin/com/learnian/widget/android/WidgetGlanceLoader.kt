package com.learnian.widget.android

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import com.learnian.core.view.resources.Res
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
import com.learnian.widget.domain.model.WidgetClayAssets
import com.learnian.widget.domain.model.WidgetDisplayModel
import com.learnian.widget.domain.model.WidgetMood
import com.learnian.widget.domain.model.WidgetMoodPalette
import com.learnian.widget.domain.repository.WidgetRepository
import com.learnian.widget.domain.usecase.ResolveWidgetDisplayUseCase
import com.learnian.widget.platform.WidgetPlatformBridge
import com.learnian.widget.presentation.component.formatWidgetDigits
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.getString
import org.koin.mp.KoinPlatform
import java.util.Locale

internal data class GlanceDayCell(
    val label: String,
    val isActive: Boolean,
    val isToday: Boolean,
)

internal data class GlanceMedallions(
    val active: Bitmap,
    val todayActive: Bitmap,
    val todayPending: Bitmap,
    val missed: Bitmap,
)

internal data class GlanceWidgetBundle(
    val mood: WidgetMood,
    val palette: WidgetMoodPalette,
    val mascotBitmap: Bitmap?,
    val fireBitmap: Bitmap?,
    val lurnBitmap: Bitmap?,
    val medallions: GlanceMedallions,
    val streakNumber: String,
    val streakUnit: String,
    val lurnNumber: String,
    val lurnUnit: String,
    val headline: String,
    val compactCaption: String,
    val dueCardsPill: String?,
    val stripTitle: String,
    val stripProgressPill: String,
    val days: List<GlanceDayCell>,
    val launchIntent: Intent?,
)

/**
 * Loads live widget data from the shared KMP [WidgetRepository] + [ResolveWidgetDisplayUseCase],
 * decodes all 3D polymer-clay assets directly from `:core-view` Compose resources, and resolves
 * emoji-free, BiDi-safe localized strings so zero duplicate resources live in `androidApp`.
 */
@OptIn(ExperimentalResourceApi::class)
internal object WidgetGlanceLoader {

    suspend fun load(context: Context): GlanceWidgetBundle {
        val isPersian = Locale.getDefault().language.equals("fa", ignoreCase = true)
        val bridge = WidgetPlatformBridge(context)

        val model = runCatching {
            val koin = KoinPlatform.getKoinOrNull()
            if (koin != null) {
                val repo: WidgetRepository = koin.get()
                val resolver: ResolveWidgetDisplayUseCase = koin.get()
                resolver(
                    ResolveWidgetDisplayUseCase.Params(
                        snapshot = repo.getSnapshot(),
                        isSameCalendarDay = repo.getUpdatedDayKey() == bridge.currentDateKey(),
                        currentHourOfDay = bridge.currentHourOfDay(),
                        fallbackDayCodes = bridge.recentSevenDayCodes(),
                    ),
                )
            } else {
                WidgetDisplayModel()
            }
        }.getOrElse { WidgetDisplayModel() }

        val palette = model.mood.palette
        val mascotBitmap = runCatching {
            val bytes = Res.readBytes(model.mood.drawableAssetPath)
            WidgetSceneRenderer.composeMascotWithHalo(bytes, palette)
        }.getOrNull()

        val fireBitmap = runCatching {
            val bytes = Res.readBytes(WidgetClayAssets.FIRE_PATH)
            WidgetSceneRenderer.decodeScaled(bytes, ICON_BITMAP_SIZE)
        }.getOrNull()

        val lurnBitmap = runCatching {
            val bytes = Res.readBytes(WidgetClayAssets.LURN_PATH)
            WidgetSceneRenderer.decodeScaled(bytes, ICON_BITMAP_SIZE)
        }.getOrNull()

        val medallions = GlanceMedallions(
            active = WidgetSceneRenderer.renderDayMedallion(DayMedallionKind.ACTIVE, palette),
            todayActive = WidgetSceneRenderer.renderDayMedallion(DayMedallionKind.TODAY_ACTIVE, palette),
            todayPending = WidgetSceneRenderer.renderDayMedallion(DayMedallionKind.TODAY_PENDING, palette),
            missed = WidgetSceneRenderer.renderDayMedallion(DayMedallionKind.MISSED, palette),
        )

        val streakNumber = formatWidgetDigits(model.streakDays, isPersian)
        val lurnNumber = formatWidgetDigits(model.totalLurn, isPersian)
        val dueNumber = formatWidgetDigits(model.dueCards, isPersian)
        val activeNumber = formatWidgetDigits(model.activeDaysCount, isPersian)

        val headline = when (model.mood) {
            WidgetMood.HAPPY -> getString(Res.string.widget_mood_happy_caption)
            WidgetMood.WAITING -> getString(Res.string.widget_mood_waiting_caption)
            WidgetMood.ANGRY -> getString(Res.string.widget_mood_angry_caption)
            WidgetMood.READY -> if (model.dueCards > 0) {
                getString(Res.string.widget_mood_ready_due_caption)
            } else {
                getString(Res.string.widget_mood_ready_empty_caption)
            }
        }

        val compactCaption = when (model.mood) {
            WidgetMood.HAPPY -> getString(Res.string.widget_compact_happy_caption)
            WidgetMood.READY -> getString(Res.string.widget_compact_ready_caption)
            WidgetMood.WAITING -> getString(Res.string.widget_compact_waiting_caption)
            WidgetMood.ANGRY -> getString(Res.string.widget_compact_angry_caption)
        }

        val dueCardsPill = if (model.dueCards > 0) {
            getString(Res.string.widget_due_cards_pill, dueNumber)
        } else {
            null
        }

        val dayCells = model.days.map { slot ->
            GlanceDayCell(
                label = resolveDayLabel(slot.dayCode),
                isActive = slot.isActive,
                isToday = slot.isToday,
            )
        }

        val launchIntent = context.packageManager
            .getLaunchIntentForPackage(context.packageName)
            ?.apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }

        return GlanceWidgetBundle(
            mood = model.mood,
            palette = palette,
            mascotBitmap = mascotBitmap,
            fireBitmap = fireBitmap,
            lurnBitmap = lurnBitmap,
            medallions = medallions,
            streakNumber = streakNumber,
            streakUnit = getString(Res.string.widget_streak_unit),
            lurnNumber = lurnNumber,
            lurnUnit = getString(Res.string.widget_lurn_unit),
            headline = headline,
            compactCaption = compactCaption,
            dueCardsPill = dueCardsPill,
            stripTitle = getString(Res.string.widget_weekly_strip_title),
            stripProgressPill = getString(Res.string.widget_weekly_progress_pill, activeNumber),
            days = dayCells,
            launchIntent = launchIntent,
        )
    }

    private suspend fun resolveDayLabel(code: String): String = when (code.uppercase(Locale.US)) {
        "SAT" -> getString(Res.string.stats_day_sat)
        "SUN" -> getString(Res.string.stats_day_sun)
        "MON" -> getString(Res.string.stats_day_mon)
        "TUE" -> getString(Res.string.stats_day_tue)
        "WED" -> getString(Res.string.stats_day_wed)
        "THU" -> getString(Res.string.stats_day_thu)
        else -> getString(Res.string.stats_day_fri)
    }

    private const val ICON_BITMAP_SIZE = 56
}
