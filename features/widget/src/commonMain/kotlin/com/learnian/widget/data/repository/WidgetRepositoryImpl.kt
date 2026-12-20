package com.learnian.widget.data.repository

import com.learnian.core.datastore.SettingsWrapper
import com.learnian.core.system.widget.WidgetStudySnapshot
import com.learnian.widget.domain.repository.WidgetRepository

/**
 * Multiplatform [WidgetRepository] backed by [SettingsWrapper] (`:core-datastore`),
 * sharing identical persistence semantics across Android and iOS.
 */
class WidgetRepositoryImpl(
    private val settings: SettingsWrapper,
) : WidgetRepository {

    override suspend fun getSnapshot(): WidgetStudySnapshot {
        val flags = (settings.getString(KEY_WEEKLY_FLAGS) ?: "")
            .split(",")
            .filter { it.isNotBlank() }
            .map { it == "1" }
            .takeIf { it.isNotEmpty() }

        val codes = (settings.getString(KEY_WEEKLY_CODES) ?: "")
            .split(",")
            .filter { it.isNotBlank() }
            .takeIf { it.isNotEmpty() }

        return WidgetStudySnapshot(
            streakDays = settings.getInt(KEY_STREAK_DAYS) ?: 0,
            totalLurn = settings.getInt(KEY_TOTAL_LURN) ?: 0,
            dueCards = settings.getInt(KEY_DUE_CARDS) ?: 0,
            reviewedToday = settings.getBoolean(KEY_REVIEWED_TODAY) ?: false,
            weeklyActiveFlags = flags,
            weeklyDayCodes = codes,
            weeklyQuizzes = settings.getInt(KEY_WEEKLY_QUIZZES) ?: 0,
        )
    }

    override suspend fun getUpdatedDayKey(): String? =
        settings.getString(KEY_UPDATED_DAY)?.ifBlank { null }

    override suspend fun mergeAndSave(snapshot: WidgetStudySnapshot, todayKey: String) {
        val processed = processBeforeDatabaseSave(snapshot)
        processed.streakDays?.let { settings.saveInt(KEY_STREAK_DAYS, it.coerceAtLeast(0)) }
        processed.totalLurn?.let { settings.saveInt(KEY_TOTAL_LURN, it.coerceAtLeast(0)) }
        processed.dueCards?.let { settings.saveInt(KEY_DUE_CARDS, it.coerceAtLeast(0)) }
        processed.reviewedToday?.let { settings.saveBoolean(KEY_REVIEWED_TODAY, it) }
        processed.weeklyQuizzes?.let { settings.saveInt(KEY_WEEKLY_QUIZZES, it.coerceAtLeast(0)) }

        processed.weeklyActiveFlags?.let { flags ->
            settings.saveString(
                KEY_WEEKLY_FLAGS,
                flags.joinToString(",") { if (it) "1" else "0" },
            )
        }
        processed.weeklyDayCodes?.let { codes ->
            settings.saveString(KEY_WEEKLY_CODES, codes.joinToString(","))
        }
        settings.saveString(KEY_UPDATED_DAY, todayKey)
    }

    private companion object {
        const val KEY_STREAK_DAYS = "widget_snapshot_streak_days"
        const val KEY_TOTAL_LURN = "widget_snapshot_total_lurn"
        const val KEY_DUE_CARDS = "widget_snapshot_due_cards"
        const val KEY_REVIEWED_TODAY = "widget_snapshot_reviewed_today"
        const val KEY_WEEKLY_FLAGS = "widget_snapshot_weekly_flags"
        const val KEY_WEEKLY_CODES = "widget_snapshot_weekly_codes"
        const val KEY_WEEKLY_QUIZZES = "widget_snapshot_weekly_quizzes"
        const val KEY_UPDATED_DAY = "widget_snapshot_updated_day"
    }
}
