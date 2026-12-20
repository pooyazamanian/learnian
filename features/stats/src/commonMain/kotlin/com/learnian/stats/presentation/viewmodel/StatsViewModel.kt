package com.learnian.stats.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.learnian.base.BaseViewModel
import com.learnian.base.UiText
import com.learnian.core.system.widget.NoOpWidgetSnapshotUpdater
import com.learnian.core.system.widget.WidgetSnapshotUpdater
import com.learnian.core.system.widget.WidgetStudySnapshot
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.stats_error_load
import com.learnian.stats.domain.usecase.GetStatsDashboardUseCase
import com.learnian.stats.presentation.mvi.StatsEffect
import com.learnian.stats.presentation.mvi.StatsIntent
import com.learnian.stats.presentation.mvi.StatsState
import kotlinx.coroutines.launch

/**
 * Loads the live stats snapshot and keeps the last successful one in
 * state while a pull-to-refresh is running.
 */
class StatsViewModel(
    private val getStatsDashboard: GetStatsDashboardUseCase,
    private val widgetSnapshotUpdater: WidgetSnapshotUpdater = NoOpWidgetSnapshotUpdater,
) : BaseViewModel<StatsState, StatsIntent, StatsEffect>(StatsState()) {

    init {
        dispatch(StatsIntent.LoadDashboard)
    }

    override fun onIntent(intent: StatsIntent) {
        when (intent) {
            StatsIntent.LoadDashboard -> loadDashboard(isRefresh = false)
            StatsIntent.Refresh -> loadDashboard(isRefresh = true)
        }
    }

    private fun loadDashboard(isRefresh: Boolean) {
        val existingData = currentState.safeData ?: currentState.cachedData

        updateState {
            copy(
                isLoading = !isRefresh && existingData == null,
                isRefreshing = isRefresh,
                errorMessage = null,
                cachedData = existingData,
            )
        }

        launchWithHandler(
            onError = {
                viewModelScope.launch {
                    handleLoadFailure()
                }
            },
        ) {
            getStatsDashboard().fold(
                onSuccess = { dashboard ->
                    updateState {
                        copy(
                            isLoading = false,
                            isRefreshing = false,
                            data = dashboard,
                            cachedData = dashboard,
                            errorMessage = null,
                        )
                    }
                    widgetSnapshotUpdater.publish(
                        WidgetStudySnapshot(
                            streakDays = dashboard.streak.currentDays,
                            reviewedToday = dashboard.weeklyActivity.days.lastOrNull()?.isActive,
                            weeklyActiveFlags = dashboard.weeklyActivity.days.map { it.isActive },
                            weeklyDayCodes = dashboard.weeklyActivity.days.map { it.day.name },
                            weeklyQuizzes = dashboard.weeklyActivity.totalQuizzes,
                        ),
                    )
                },
                onFailure = { handleLoadFailure() },
            )
        }
    }

    private suspend fun handleLoadFailure() {
        val message = UiText.Resource(Res.string.stats_error_load).asStringAsync()
        val hasCached = currentState.cachedData != null
        updateState {
            copy(
                isLoading = false,
                isRefreshing = false,
                errorMessage = if (hasCached) null else message,
            )
        }
        if (hasCached) {
            sendEffect(StatsEffect.ShowMessage(message))
        }
    }
}
