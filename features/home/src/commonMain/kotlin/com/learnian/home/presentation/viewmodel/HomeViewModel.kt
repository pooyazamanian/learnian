package com.learnian.home.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.learnian.base.BaseViewModel
import com.learnian.base.UiText
import com.learnian.core.system.analytics.Analytics
import com.learnian.core.system.analytics.AnalyticsEvent
import com.learnian.core.system.analytics.AnalyticsUserProperty
import com.learnian.core.system.widget.NoOpWidgetSnapshotUpdater
import com.learnian.core.system.widget.WidgetSnapshotUpdater
import com.learnian.core.system.widget.WidgetStudySnapshot
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.home_error_load
import com.learnian.home.domain.usecase.GetHomeDashboardUseCase
import com.learnian.home.presentation.mvi.HomeEffect
import com.learnian.home.presentation.mvi.HomeIntent
import com.learnian.home.presentation.mvi.HomeState
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getHomeDashboardUseCase: GetHomeDashboardUseCase,
    private val widgetSnapshotUpdater: WidgetSnapshotUpdater = NoOpWidgetSnapshotUpdater,
) : BaseViewModel<HomeState, HomeIntent, HomeEffect>(
    initialState = HomeState(),
) {

    init {
        dispatch(HomeIntent.LoadDashboard)
    }

    override fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.LoadDashboard -> loadDashboardData(isRefresh = false)
            HomeIntent.Refresh -> loadDashboardData(isRefresh = true)
            HomeIntent.StartReview -> {
                Analytics.track(AnalyticsEvent.HomeCtaClicked(target = "review"))
                sendEffect(HomeEffect.NavigateToReview)
            }
            HomeIntent.StartQuiz -> {
                Analytics.track(AnalyticsEvent.HomeCtaClicked(target = "quiz"))
                sendEffect(HomeEffect.NavigateToQuiz)
            }
        }
    }

    private fun loadDashboardData(isRefresh: Boolean = false) {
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
            getHomeDashboardUseCase().fold(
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
                    Analytics.setUserProperty(
                        AnalyticsUserProperty.STREAK_DAYS,
                        dashboard.streakDays.toString(),
                    )
                    Analytics.track(
                        AnalyticsEvent.HomeDashboardLoaded(
                            dueCards = dashboard.totalReadyCards,
                            streakDays = dashboard.streakDays,
                            totalPoints = dashboard.totalPoints,
                            reviewsToday = dashboard.reviewsToday,
                        ),
                    )
                    widgetSnapshotUpdater.publish(
                        WidgetStudySnapshot(
                            streakDays = dashboard.streakDays,
                            totalLurn = dashboard.totalPoints,
                            dueCards = dashboard.totalReadyCards,
                            reviewedToday = dashboard.reviewsToday > 0 || dashboard.pointsToday > 0,
                        ),
                    )
                },
                onFailure = {

                    handleLoadFailure() },
            )
        }
    }

    private suspend fun handleLoadFailure() {
        val message = UiText.Resource(Res.string.home_error_load).asStringAsync()
        val hasCached = currentState.cachedData != null
        updateState {
            copy(
                isLoading = false,
                isRefreshing = false,
                errorMessage = if (hasCached) null else message,
            )
        }
        if (hasCached) {
            sendEffect(HomeEffect.ShowMessage(message))
        }
    }
}
