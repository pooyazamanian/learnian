package com.learnian.widget.domain.usecase

import com.learnian.base.BaseUseCase
import com.learnian.core.system.widget.WidgetStudySnapshot
import com.learnian.widget.domain.model.WidgetDaySlot
import com.learnian.widget.domain.model.WidgetDisplayModel
import com.learnian.widget.domain.model.WidgetMood

/**
 * Pure multiplatform business logic that computes the companion mood and 7-day
 * active/missed slots from the persisted [WidgetStudySnapshot].
 */
class ResolveWidgetDisplayUseCase :
    BaseUseCase<ResolveWidgetDisplayUseCase.Params, WidgetDisplayModel> {

    data class Params(
        val snapshot: WidgetStudySnapshot,
        val isSameCalendarDay: Boolean,
        val currentHourOfDay: Int,
        val fallbackDayCodes: List<String>,
    )

    override suspend fun invoke(params: Params): WidgetDisplayModel {
        val snap = params.snapshot
        val streakDays = (snap.streakDays ?: 0).coerceAtLeast(0)
        val totalLurn = (snap.totalLurn ?: 0).coerceAtLeast(0)
        val dueCards = (snap.dueCards ?: 0).coerceAtLeast(0)
        val weeklyQuizzes = (snap.weeklyQuizzes ?: 0).coerceAtLeast(0)
        val reviewedToday = params.isSameCalendarDay && (snap.reviewedToday == true)

        val days = buildSevenDaySlots(
            storedFlags = snap.weeklyActiveFlags.orEmpty(),
            storedCodes = snap.weeklyDayCodes.orEmpty(),
            fallbackCodes = params.fallbackDayCodes,
            isSameDay = params.isSameCalendarDay,
            reviewedToday = reviewedToday,
        )

        val missedYesterday = days.size >= 2 && !days[days.lastIndex - 1].isActive
        val mood = resolveMood(
            reviewedToday = reviewedToday,
            dueCards = dueCards,
            streakDays = streakDays,
            missedYesterday = missedYesterday,
            hourOfDay = params.currentHourOfDay,
        )

        return WidgetDisplayModel(
            mood = mood,
            streakDays = streakDays,
            totalLurn = totalLurn,
            dueCards = dueCards,
            reviewedToday = reviewedToday,
            weeklyQuizzes = weeklyQuizzes,
            days = days,
        )
    }

    private fun resolveMood(
        reviewedToday: Boolean,
        dueCards: Int,
        streakDays: Int,
        missedYesterday: Boolean,
        hourOfDay: Int,
    ): WidgetMood = when {
        reviewedToday && (dueCards == 0 || streakDays > 0) -> WidgetMood.HAPPY
        !reviewedToday && (hourOfDay >= LATE_NIGHT_HOUR || (streakDays == 0 && missedYesterday)) -> WidgetMood.ANGRY
        !reviewedToday && hourOfDay >= EVENING_HOUR -> WidgetMood.WAITING
        else -> WidgetMood.READY
    }

    private fun buildSevenDaySlots(
        storedFlags: List<Boolean>,
        storedCodes: List<String>,
        fallbackCodes: List<String>,
        isSameDay: Boolean,
        reviewedToday: Boolean,
    ): List<WidgetDaySlot> {
        if (storedFlags.size == DAYS_COUNT && storedCodes.size == DAYS_COUNT && isSameDay) {
            return List(DAYS_COUNT) { index ->
                val isToday = index == DAYS_COUNT - 1
                WidgetDaySlot(
                    dayCode = storedCodes[index],
                    isActive = if (isToday) (storedFlags[index] || reviewedToday) else storedFlags[index],
                    isToday = isToday,
                )
            }
        }

        val codes = if (fallbackCodes.size == DAYS_COUNT) fallbackCodes else DEFAULT_DAY_CODES
        return List(DAYS_COUNT) { index ->
            val isToday = index == DAYS_COUNT - 1
            WidgetDaySlot(
                dayCode = codes[index],
                isActive = isToday && reviewedToday,
                isToday = isToday,
            )
        }
    }

    private companion object {
        const val DAYS_COUNT = 7
        const val EVENING_HOUR = 18
        const val LATE_NIGHT_HOUR = 21
        val DEFAULT_DAY_CODES = listOf("SAT", "SUN", "MON", "TUE", "WED", "THU", "FRI")
    }
}
