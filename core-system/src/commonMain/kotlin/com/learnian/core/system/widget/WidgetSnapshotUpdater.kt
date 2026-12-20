package com.learnian.core.system.widget

/**
 * Shared study snapshot persisted for home-screen widgets.
 * Non-null fields merge cleanly into the stored snapshot so Home and Stats tabs
 * can independently keep their own metrics fresh without overwriting each other.
 */
data class WidgetStudySnapshot(
    val streakDays: Int? = null,
    val totalLurn: Int? = null,
    val dueCards: Int? = null,
    val reviewedToday: Boolean? = null,
    val weeklyActiveFlags: List<Boolean>? = null,
    val weeklyDayCodes: List<String>? = null,
    val weeklyQuizzes: Int? = null,
)

/** Publishes updated learner metrics to platform home-screen widgets. */
interface WidgetSnapshotUpdater {
    fun publish(snapshot: WidgetStudySnapshot)
}

/** No-op implementation for platforms without home-screen widgets or unit tests. */
object NoOpWidgetSnapshotUpdater : WidgetSnapshotUpdater {
    override fun publish(snapshot: WidgetStudySnapshot) = Unit
}
