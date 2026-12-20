package com.learnian.widget.domain.repository

import com.learnian.base.BaseRepository
import com.learnian.base.ResourceKey
import com.learnian.core.system.widget.WidgetStudySnapshot

/**
 * Multiplatform persistence contract for the home-screen widget snapshot.
 */
interface WidgetRepository : BaseRepository<WidgetStudySnapshot> {
    override val resourceKey: ResourceKey
        get() = ResourceKey("home_widget_snapshot")

    suspend fun getSnapshot(): WidgetStudySnapshot
    suspend fun getUpdatedDayKey(): String?
    suspend fun mergeAndSave(snapshot: WidgetStudySnapshot, todayKey: String)
}
