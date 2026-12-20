package com.learnian.home.domain.model

/**
 * Measured daily snapshot of the Home tab.
 *
 * Nullable fields (`userName`, `levelLabel`, `retentionRate`) remain `null`
 * when not yet set or measured, so the UI never displays fabricated values.
 */
data class HomeDashboard(
    val userName: String?,
    val levelLabel: String?,
    val streakDays: Int,
    val reviewsToday: Int,
    val dueReviewsCount: Int,
    val newWordsCount: Int,
    val retentionRate: Int?,
    val totalPoints: Int = 0,
    val pointsToday: Int = 0,
    val greetingTitle: String? = null,
    val greetingSubtitle: String? = null,
) {
    /** Total cards ready for study right now (due reviews + available new words). */
    val totalReadyCards: Int
        get() = dueReviewsCount + newWordsCount
}
