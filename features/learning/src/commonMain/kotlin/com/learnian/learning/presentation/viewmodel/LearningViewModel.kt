package com.learnian.learning.presentation.viewmodel

import com.learnian.base.BaseViewModel
import com.learnian.core.system.analytics.Analytics
import com.learnian.core.system.analytics.AnalyticsEvent
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.learning_error_load
import com.learnian.learning.domain.repository.LearningRepository
import com.learnian.learning.presentation.mapper.toUiMessage
import com.learnian.learning.presentation.mvi.LearningEffect
import com.learnian.learning.presentation.mvi.LearningIntent
import com.learnian.learning.presentation.mvi.LearningState
import kotlinx.coroutines.Job

/**
 * Drives the learning hub: loads the catalog snapshot and keeps the discovery
 * filters (search + category) in the UI state.
 */
class LearningViewModel(
    private val repository: LearningRepository,
) : BaseViewModel<LearningState, LearningIntent, LearningEffect>(LearningState()) {

    private var loadJob: Job? = null

    init {
        dispatch(LearningIntent.Refresh)
    }

    override fun onIntent(intent: LearningIntent) {
        when (intent) {
            LearningIntent.Refresh, LearningIntent.Retry -> loadCatalog()
            is LearningIntent.SearchQueryChanged -> updateState { copy(searchQuery = intent.query) }
            is LearningIntent.CategorySelected -> {
                updateState { copy(category = intent.category) }
                Analytics.track(
                    AnalyticsEvent.LearningFilterChanged(
                        filterType = "category",
                        value = intent.category?.name?.lowercase() ?: "unknown",
                    ),
                )
            }
            is LearningIntent.PackageClicked -> {
                Analytics.track(
                    AnalyticsEvent.PackageOpened(packageId = intent.packageId, source = "hub"),
                )
                sendEffect(LearningEffect.OpenPackage(intent.packageId))
            }
            is LearningIntent.PackageSettingsClicked -> {
                Analytics.track(
                    AnalyticsEvent.PackageOpened(packageId = intent.packageId, source = "settings"),
                )
                sendEffect(LearningEffect.OpenPackageSettings(intent.packageId))
            }

            is LearningIntent.LevelClicked -> {
                val nextBand = if (currentState.cefrBand == intent.band) null else intent.band
                updateState { copy(cefrBand = nextBand) }
                Analytics.track(
                    AnalyticsEvent.LearningFilterChanged(
                        filterType = "cefr",
                        value = nextBand?.name?.lowercase() ?: "all",
                    ),
                )
                if (nextBand != null) {
                    sendEffect(LearningEffect.ScrollToDiscovery)
                }
            }

            LearningIntent.ClearCefrFilter -> updateState { copy(cefrBand = null) }
            LearningIntent.StartStudy -> sendEffect(LearningEffect.StartStudySession)
        }
    }

    private fun loadCatalog() {
        if (loadJob?.isActive == true) return
        loadJob = launchWithHandler {
            updateState { copy(isLoading = true, errorMessage = null) }
            repository.getCatalog().fold(
                onSuccess = { catalog ->
                    updateState {
                        copy(
                            isLoading = false,
                            data = catalog,
                            cachedData = catalog,
                            errorMessage = null,
                        )
                    }
                },
                onFailure = { error ->
                    val message = error.toUiMessage(Res.string.learning_error_load).asStringAsync()
                    updateState { copy(isLoading = false, errorMessage = message) }
                },
            )
        }
    }
}