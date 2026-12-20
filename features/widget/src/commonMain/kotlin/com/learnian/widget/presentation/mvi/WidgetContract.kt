package com.learnian.widget.presentation.mvi

import com.learnian.base.LoadableUiState
import com.learnian.base.UiEffect
import com.learnian.base.UiIntent
import com.learnian.widget.domain.model.WidgetGalleryPayload
import com.learnian.widget.domain.model.WidgetMood
import com.learnian.widget.domain.model.WidgetStyle

data class WidgetGalleryState(
    override val isLoading: Boolean = true,
    override val data: WidgetGalleryPayload? = null,
    override val cachedData: WidgetGalleryPayload? = null,
    override val errorMessage: String? = null,
    override val supportsCache: Boolean = true,
    override val isRefreshing: Boolean = false,
) : LoadableUiState<WidgetGalleryPayload>

sealed interface WidgetGalleryIntent : UiIntent {
    data object Load : WidgetGalleryIntent
    data object Refresh : WidgetGalleryIntent
    data class PreviewMood(val mood: WidgetMood?) : WidgetGalleryIntent
    data class PinWidget(val style: WidgetStyle) : WidgetGalleryIntent
    data object NavigateBack : WidgetGalleryIntent
}

sealed interface WidgetGalleryEffect : UiEffect {
    data object NavigateBack : WidgetGalleryEffect
    data class ShowMessage(val message: String) : WidgetGalleryEffect
}
