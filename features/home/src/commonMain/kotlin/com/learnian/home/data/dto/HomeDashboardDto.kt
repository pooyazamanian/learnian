package com.learnian.home.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Wire model of `GET home/dashboard` (`docs/api/dashboard-v1.md`).
 *
 * Every field holds a server-measured value; nullable fields stay `null`
 * until the learner has profile data or recorded reviews.
 */
@Serializable
data class HomeDashboardDto(
    @SerialName("user_name") val userName: String? = null,
    @SerialName("level_label") val levelLabel: String? = null,
    @SerialName("streak_days") val streakDays: Int = 0,
    @SerialName("reviews_today") val reviewsToday: Int = 0,
    @SerialName("due_reviews") val dueReviewsCount: Int = 0,
    @SerialName("new_words_count") val newWordsCount: Int = 0,
    @SerialName("retention_rate") val retentionRate: Int? = null,
    @SerialName("total_points") val totalPoints: Int = 0,
    @SerialName("points_today") val pointsToday: Int = 0,
    @SerialName("greeting_title") val greetingTitle: String? = null,
    @SerialName("greeting_subtitle") val greetingSubtitle: String? = null,
)
