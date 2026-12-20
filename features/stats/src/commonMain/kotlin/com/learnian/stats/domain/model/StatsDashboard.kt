package com.learnian.stats.domain.model

/** A day inside the weekly review activity chart. */
enum class Weekday {
    SAT,
    SUN,
    MON,
    TUE,
    WED,
    THU,
    FRI,
}

/** FSRS mastery bucket a vocabulary card currently sits in. */
enum class MasteryTier {
    MASTERED,
    REVIEWING,
    LEARNING,
    NEW,
}

/** Memory security classification derived from measured retrievability. */
enum class MemorySecurity {
    SECURE,
    MODERATE,
    AT_RISK,
}

/**
 * Everything the stats tab renders, delivered as one immutable measured snapshot.
 *
 * Nullable metrics remain `null` until the learner has enough history to measure them,
 * so the UI never displays fabricated percentages or targets.
 */
data class StatsDashboard(
    val memory: MemorySummary,
    val vocabulary: VocabularySummary,
    val accuracy: AccuracySummary,
    val streak: StreakSummary,
    val weeklyActivity: WeeklyActivitySummary,
    val quizzes: QuizSummary = QuizSummary(),
    val mastery: MasterySummary,
    val stability: StabilitySummary,
)

/** Long-term memory highlight shown in the FSRS hero card. */
data class MemorySummary(
    val studiedWords: Int,
    val promotedThisWeek: Int,
)

/** Vocabulary counters shared by the two vocabulary metric cards. */
data class VocabularySummary(
    val totalWords: Int,
    val addedThisWeek: Int,
    val masteredWords: Int,
    val masteredPercent: Int?,
)

/** Measured recall accuracy over all recorded answers. */
data class AccuracySummary(
    val answered: Int,
    val correct: Int,
    val correctPercent: Int?,
)

/** Current and all-time study streak. */
data class StreakSummary(
    val currentDays: Int,
    val recordDays: Int,
)

/** Completed daily vocabulary quiz challenges. */
data class QuizSummary(
    val totalCompleted: Int = 0,
    val completedThisWeek: Int = 0,
)

/** One day inside the last seven days of study activity. */
data class DayActivity(
    val day: Weekday,
    val reviews: Int,
    val wordsStudied: Int = 0,
    val quizzes: Int = 0,
    val isActive: Boolean = reviews > 0 || quizzes > 0,
    val isToday: Boolean = false,
) {
    /** Total study actions recorded on this day (distinct words studied + quiz rounds). */
    val totalActivityUnits: Int
        get() = (if (wordsStudied > 0) wordsStudied else reviews) + quizzes
}

/** Weekly study activity measured by words seen, reviews, daily quizzes, and active days. */
data class WeeklyActivitySummary(
    val totalReviews: Int,
    val totalWords: Int,
    val totalQuizzes: Int,
    val activeDays: Int,
    val days: List<DayActivity>,
) {
    /** Headline word count: distinct words studied this week (falls back to review count). */
    val displayWordsCount: Int
        get() = if (totalWords > 0) totalWords else totalReviews
}

/** One colored slice of the vocabulary mastery donut. */
data class MasterySegment(
    val tier: MasteryTier,
    val count: Int,
    val percent: Int,
)

/** Vocabulary split by FSRS mastery level. */
data class MasterySummary(
    val totalWords: Int,
    val segments: List<MasterySegment>,
)

/** Measured memory stability and current recall chance. */
data class StabilitySummary(
    val retrievabilityPercent: Int?,
    val stabilityDays: Float?,
) {
    /** Derived security state, or `null` before any review-state card exists. */
    val security: MemorySecurity?
        get() = retrievabilityPercent?.let { r ->
            when {
                r >= SECURE_RETRIEVABILITY_THRESHOLD -> MemorySecurity.SECURE
                r >= MODERATE_RETRIEVABILITY_THRESHOLD -> MemorySecurity.MODERATE
                else -> MemorySecurity.AT_RISK
            }
        }

    /** Progress toward the 21-day FSRS mastered stability threshold. */
    val stabilityProgress: Float
        get() = stabilityDays
            ?.let { (it / MASTERED_STABILITY_DAYS).coerceIn(0f, 1f) }
            ?: 0f

    private companion object {
        const val MASTERED_STABILITY_DAYS = 21f
        const val SECURE_RETRIEVABILITY_THRESHOLD = 85
        const val MODERATE_RETRIEVABILITY_THRESHOLD = 70
    }
}
