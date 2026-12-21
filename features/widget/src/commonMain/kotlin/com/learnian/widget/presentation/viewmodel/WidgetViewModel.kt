package com.learnian.widget.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.learnian.base.BaseViewModel
import com.learnian.base.UiText
import com.learnian.core.system.analytics.Analytics
import com.learnian.core.system.analytics.AnalyticsEvent
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.widget_pin_requested_toast
import com.learnian.core.view.resources.widget_pin_unsupported_toast
import com.learnian.widget.domain.model.WidgetGalleryPayload
import com.learnian.widget.domain.model.WidgetMood
import com.learnian.widget.domain.model.WidgetStyle
import com.learnian.widget.domain.repository.WidgetRepository
import com.learnian.widget.domain.usecase.ResolveWidgetDisplayUseCase
import com.learnian.widget.platform.WidgetPlatformBridge
import com.learnian.widget.presentation.mvi.WidgetGalleryEffect
import com.learnian.widget.presentation.mvi.WidgetGalleryIntent
import com.learnian.widget.presentation.mvi.WidgetGalleryState
import kotlinx.coroutines.launch

class WidgetViewModel(
    private val repository: WidgetRepository,
    private val resolveWidgetDisplayUseCase: ResolveWidgetDisplayUseCase,
    private val bridge: WidgetPlatformBridge,
) : BaseViewModel<WidgetGalleryState, WidgetGalleryIntent, WidgetGalleryEffect>(
    initialState = WidgetGalleryState(),
) {

    init {
        dispatch(WidgetGalleryIntent.Load)
    }

    override fun onIntent(intent: WidgetGalleryIntent) {
        when (intent) {
            WidgetGalleryIntent.Load -> load(isRefresh = false)
            WidgetGalleryIntent.Refresh -> load(isRefresh = true)
            is WidgetGalleryIntent.PreviewMood -> selectMoodPreview(intent.mood)
            is WidgetGalleryIntent.PinWidget -> pinWidget(intent.style)
            WidgetGalleryIntent.NavigateBack -> sendEffect(WidgetGalleryEffect.NavigateBack)
        }
    }

    private fun load(isRefresh: Boolean) {
        val previous = currentState.safeData
        updateState {
            copy(
                isLoading = !isRefresh && previous == null,
                isRefreshing = isRefresh,
                cachedData = previous,
                errorMessage = null,
            )
        }

        launchWithHandler(
            onError = {
                updateState { copy(isLoading = false, isRefreshing = false) }
            },
        ) {
            val snapshot = repository.getSnapshot()
            val todayKey = bridge.currentDateKey()
            val updatedKey = repository.getUpdatedDayKey()
            val displayModel = resolveWidgetDisplayUseCase(
                ResolveWidgetDisplayUseCase.Params(
                    snapshot = snapshot,
                    isSameCalendarDay = updatedKey == todayKey,
                    currentHourOfDay = bridge.currentHourOfDay(),
                    fallbackDayCodes = bridge.recentSevenDayCodes(),
                ),
            )
            val payload = WidgetGalleryPayload(
                liveModel = displayModel,
                previewMood = previous?.previewMood,
                isPinSupported = bridge.isPinSupported,
            )
            updateState {
                copy(
                    isLoading = false,
                    isRefreshing = false,
                    data = payload,
                    cachedData = payload,
                    errorMessage = null,
                )
            }
        }
    }

    private fun selectMoodPreview(mood: WidgetMood?) {
        val current = currentState.safeData ?: return
        val updated = current.copy(previewMood = mood)
        updateState { copy(data = updated, cachedData = updated) }
    }

    private fun pinWidget(style: WidgetStyle) {
        val requested = bridge.requestPinWidget(style)
        Analytics.track(
            AnalyticsEvent.WidgetPinRequested(
                style = style.name.lowercase(),
                supported = requested,
            ),
        )
        viewModelScope.launch {
            val res = if (requested) {
                Res.string.widget_pin_requested_toast
            } else {
                Res.string.widget_pin_unsupported_toast
            }
            sendEffect(WidgetGalleryEffect.ShowMessage(UiText.Resource(res).asStringAsync()))
        }
    }
}
