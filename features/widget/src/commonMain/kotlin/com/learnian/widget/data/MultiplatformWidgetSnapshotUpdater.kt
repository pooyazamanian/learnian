package com.learnian.widget.data

import com.learnian.core.system.widget.WidgetSnapshotUpdater
import com.learnian.core.system.widget.WidgetStudySnapshot
import com.learnian.widget.domain.repository.WidgetRepository
import com.learnian.widget.platform.WidgetPlatformBridge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Multiplatform implementation of [WidgetSnapshotUpdater] that merges incoming
 * Home / Stats metrics into [WidgetRepository] (`:core-datastore`) and notifies
 * platform home-screen widgets to redraw.
 */
class MultiplatformWidgetSnapshotUpdater(
    private val repository: WidgetRepository,
    private val bridge: WidgetPlatformBridge,
) : WidgetSnapshotUpdater {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun publish(snapshot: WidgetStudySnapshot) {
        scope.launch {
            runCatching {
                repository.mergeAndSave(
                    snapshot = snapshot,
                    todayKey = bridge.currentDateKey(),
                )
                bridge.notifyWidgetsUpdated()
            }
        }
    }
}
