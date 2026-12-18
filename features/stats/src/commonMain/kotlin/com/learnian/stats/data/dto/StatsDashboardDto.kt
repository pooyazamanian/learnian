package com.learnian.stats.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Wire model of `GET stats/dashboard` (`docs/api/dashboard-v1.md`).
 *
 * Every field holds a server-measured value; nullable fields remain `null`
 * until the learner has enough history to compute them.
 */
@Serializable
data class StatsDashboardDto(
    @SerialName("memory") val memory: MemorySummaryDto = MemorySummaryDto(),
    @SerialName("vocabulary") val vocabulary: VocabularySummaryDto = VocabularySummaryDto(),
    @SerialName("accuracy") val accuracy: AccuracySummaryDto = AccuracySummaryDto(),
    @SerialName("streak") val streak: StreakSummaryDto = StreakSummaryDto(),
    @SerialName("weekly_activity") val weeklyActivity: WeeklyActivityDto = WeeklyActivityDto(),
    @SerialName("mastery") val mastery: MasterySummaryDto = MasterySummaryDto(),
    @SerialName("stability") val stability: StabilitySummaryDto = StabilitySummaryDto(),
)

@Serializable
data class MemorySummaryDto(
    @SerialName("studied_words") val studiedWords: Int = 0,
    @SerialName("promoted_this_week") val promotedThisWeek: Int = 0,
)

@Serializable
data class VocabularySummaryDto(
    @SerialName("total_words") val totalWords: Int = 0,
    @SerialName("added_this_week") val addedThisWeek: Int = 0,
    @SerialName("mastered_words") val masteredWords: Int = 0,
    @SerialName("mastered_percent") val masteredPercent: Int? = null,
)

@Serializable
data class AccuracySummaryDto(
    @SerialName("answered") val answered: Int = 0,
    @SerialName("correct") val correct: Int = 0,
    @SerialName("correct_percent") val correctPercent: Int? = null,
)

@Serializable
data class StreakSummaryDto(
    @SerialName("current_days") val currentDays: Int = 0,
    @SerialName("record_days") val recordDays: Int = 0,
)

@Serializable
data class WeeklyActivityDto(
    @SerialName("total_reviews") val totalReviews: Int = 0,
    @SerialName("total_minutes") val totalMinutes: Int = 0,
    @SerialName("average_minutes") val averageMinutes: Double? = null,
    @SerialName("days") val days: List<DayActivityDto> = emptyList(),
)

@Serializable
data class DayActivityDto(
    @SerialName("day") val day: String = "",
    @SerialName("reviews") val reviews: Int = 0,
    @SerialName("minutes") val minutes: Int = 0,
)

@Serializable
data class MasterySummaryDto(
    @SerialName("total_words") val totalWords: Int = 0,
    @SerialName("segments") val segments: List<MasterySegmentDto> = emptyList(),
)

@Serializable
data class MasterySegmentDto(
    @SerialName("key") val key: String = "",
    @SerialName("label") val label: String = "",
    @SerialName("count") val count: Int = 0,
)

@Serializable
data class StabilitySummaryDto(
    @SerialName("stability_days") val stabilityDays: Float? = null,
    @SerialName("retrievability_percent") val retrievabilityPercent: Int? = null,
)
