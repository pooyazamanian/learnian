package com.learnian.stats.data.mapper

import com.learnian.stats.data.dto.AccuracySummaryDto
import com.learnian.stats.data.dto.DayActivityDto
import com.learnian.stats.data.dto.MasterySegmentDto
import com.learnian.stats.data.dto.MasterySummaryDto
import com.learnian.stats.data.dto.MemorySummaryDto
import com.learnian.stats.data.dto.QuizSummaryDto
import com.learnian.stats.data.dto.StabilitySummaryDto
import com.learnian.stats.data.dto.StatsDashboardDto
import com.learnian.stats.data.dto.StreakSummaryDto
import com.learnian.stats.data.dto.VocabularySummaryDto
import com.learnian.stats.data.dto.WeeklyActivityDto
import com.learnian.stats.domain.model.AccuracySummary
import com.learnian.stats.domain.model.DayActivity
import com.learnian.stats.domain.model.MasterySegment
import com.learnian.stats.domain.model.MasterySummary
import com.learnian.stats.domain.model.MasteryTier
import com.learnian.stats.domain.model.MemorySummary
import com.learnian.stats.domain.model.QuizSummary
import com.learnian.stats.domain.model.StabilitySummary
import com.learnian.stats.domain.model.StatsDashboard
import com.learnian.stats.domain.model.StreakSummary
import com.learnian.stats.domain.model.VocabularySummary
import com.learnian.stats.domain.model.Weekday
import com.learnian.stats.domain.model.WeeklyActivitySummary
import kotlin.math.roundToInt

/**
 * Maps the `GET stats/dashboard` wire snapshot onto the domain model without
 * fabricating placeholder numbers for absent/null measurements.
 */
fun StatsDashboardDto.toDomain(): StatsDashboard = StatsDashboard(
    memory = memory.toDomain(),
    vocabulary = vocabulary.toDomain(),
    accuracy = accuracy.toDomain(),
    streak = streak.toDomain(),
    weeklyActivity = weeklyActivity.toDomain(),
    quizzes = quizzes.toDomain(),
    mastery = mastery.toDomain(),
    stability = stability.toDomain(),
)

private fun MemorySummaryDto.toDomain() = MemorySummary(
    studiedWords = studiedWords.coerceAtLeast(0),
    promotedThisWeek = promotedThisWeek.coerceAtLeast(0),
)

private fun VocabularySummaryDto.toDomain() = VocabularySummary(
    totalWords = totalWords.coerceAtLeast(0),
    addedThisWeek = addedThisWeek.coerceAtLeast(0),
    masteredWords = masteredWords.coerceAtLeast(0),
    masteredPercent = masteredPercent?.coerceIn(0, 100),
)

private fun AccuracySummaryDto.toDomain() = AccuracySummary(
    answered = answered.coerceAtLeast(0),
    correct = correct.coerceAtLeast(0),
    correctPercent = correctPercent?.coerceIn(0, 100),
)

private fun StreakSummaryDto.toDomain() = StreakSummary(
    currentDays = currentDays.coerceAtLeast(0),
    recordDays = recordDays.coerceAtLeast(0),
)

private fun WeeklyActivityDto.toDomain(): WeeklyActivitySummary {
    val lastIndex = days.lastIndex
    val mappedDays = days.mapIndexedNotNull { index, item ->
        item.toDomain(isToday = index == lastIndex)
    }
    val safeActiveDays = activeDays.coerceAtLeast(mappedDays.count { it.isActive })
    return WeeklyActivitySummary(
        totalReviews = totalReviews.coerceAtLeast(0),
        totalWords = totalWords.coerceAtLeast(0),
        totalQuizzes = totalQuizzes.coerceAtLeast(0),
        activeDays = safeActiveDays.coerceIn(0, mappedDays.size.coerceAtLeast(7)),
        days = mappedDays,
    )
}

private fun DayActivityDto.toDomain(isToday: Boolean): DayActivity? {
    val weekday = parseWeekday(day) ?: return null
    val safeReviews = reviews.coerceAtLeast(0)
    val safeWords = wordsStudied.coerceAtLeast(0)
    val safeQuizzes = quizzes.coerceAtLeast(0)
    return DayActivity(
        day = weekday,
        reviews = safeReviews,
        wordsStudied = safeWords,
        quizzes = safeQuizzes,
        isActive = isActive || safeReviews > 0 || safeQuizzes > 0,
        isToday = isToday,
    )
}

private fun QuizSummaryDto.toDomain() = QuizSummary(
    totalCompleted = totalCompleted.coerceAtLeast(0),
    completedThisWeek = completedThisWeek.coerceAtLeast(0),
)

private fun MasterySummaryDto.toDomain(): MasterySummary {
    val safeTotal = totalWords.coerceAtLeast(0)
    val mappedSegments = segments
        .mapNotNull { it.toDomain(totalWords = safeTotal) }
        .sortedBy { it.tier.ordinal }
    return MasterySummary(
        totalWords = safeTotal,
        segments = mappedSegments,
    )
}

private fun MasterySegmentDto.toDomain(totalWords: Int): MasterySegment? {
    val tier = key.toMasteryTier() ?: return null
    val safeCount = count.coerceAtLeast(0)
    val percent = if (totalWords > 0) {
        ((safeCount * 100f) / totalWords).roundToInt().coerceIn(0, 100)
    } else {
        0
    }
    return MasterySegment(
        tier = tier,
        count = safeCount,
        percent = percent,
    )
}

private fun StabilitySummaryDto.toDomain() = StabilitySummary(
    retrievabilityPercent = retrievabilityPercent?.coerceIn(0, 100),
    stabilityDays = stabilityDays?.coerceAtLeast(0f),
)

private fun String.toMasteryTier(): MasteryTier? = when (lowercase()) {
    TIER_MASTERED -> MasteryTier.MASTERED
    TIER_REVIEWING -> MasteryTier.REVIEWING
    TIER_LEARNING -> MasteryTier.LEARNING
    TIER_NEW -> MasteryTier.NEW
    else -> null
}

/**
 * Resolves either an ISO-8601 date (`YYYY-MM-DD`) returned by the backend or a
 * short English weekday name into [Weekday] using Sakamoto's algorithm.
 */
internal fun parseWeekday(raw: String): Weekday? {
    val trimmed = raw.trim()
    when (trimmed.lowercase()) {
        "sat" -> return Weekday.SAT
        "sun" -> return Weekday.SUN
        "mon" -> return Weekday.MON
        "tue" -> return Weekday.TUE
        "wed" -> return Weekday.WED
        "thu" -> return Weekday.THU
        "fri" -> return Weekday.FRI
    }

    val parts = trimmed.split('-')
    if (parts.size != 3) return null
    val year = parts[0].toIntOrNull() ?: return null
    val month = parts[1].toIntOrNull()?.takeIf { it in 1..12 } ?: return null
    val dayOfMonth = parts[2].toIntOrNull()?.takeIf { it in 1..31 } ?: return null

    // Sakamoto's algorithm: 0 = Sunday, 1 = Monday, ..., 6 = Saturday
    val y = if (month < 3) year - 1 else year
    val dayOfWeek = (y + y / 4 - y / 100 + y / 400 + MONTH_OFFSETS[month - 1] + dayOfMonth) % 7
    return when (dayOfWeek) {
        0 -> Weekday.SUN
        1 -> Weekday.MON
        2 -> Weekday.TUE
        3 -> Weekday.WED
        4 -> Weekday.THU
        5 -> Weekday.FRI
        6 -> Weekday.SAT
        else -> null
    }
}

private val MONTH_OFFSETS = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)

private const val TIER_MASTERED = "mastered"
private const val TIER_REVIEWING = "reviewing"
private const val TIER_LEARNING = "learning"
private const val TIER_NEW = "new"
