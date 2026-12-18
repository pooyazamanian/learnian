package com.learnian.home.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.learnian.base.BaseViewModel
import com.learnian.base.UiText
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.home_error_load
import com.learnian.home.domain.usecase.GetHomeDashboardUseCase
import com.learnian.home.presentation.mvi.HomeEffect
import com.learnian.home.presentation.mvi.HomeIntent
import com.learnian.home.presentation.mvi.HomeState
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getHomeDashboardUseCase: GetHomeDashboardUseCase,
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
            HomeIntent.StartReview -> sendEffect(HomeEffect.NavigateToReview)
            HomeIntent.StartQuiz -> sendEffect(HomeEffect.NavigateToQuiz)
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
