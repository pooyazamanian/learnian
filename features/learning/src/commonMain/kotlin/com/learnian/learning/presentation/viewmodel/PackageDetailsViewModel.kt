package com.learnian.learning.presentation.viewmodel

import com.learnian.base.BaseViewModel
import com.learnian.base.UiText
import com.learnian.core.system.analytics.Analytics
import com.learnian.core.system.analytics.AnalyticsEvent
import com.learnian.core.ui.component.toast.ClayToastType
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.learning_details_enrolled_success
import com.learnian.core.view.resources.learning_details_error
import com.learnian.core.view.resources.learning_settings_reset_done
import com.learnian.core.view.resources.learning_settings_saved
import com.learnian.learning.domain.model.MAX_DAILY_QUOTA
import com.learnian.learning.domain.model.MIN_DAILY_QUOTA
import com.learnian.learning.domain.model.PackageStudySettings
import com.learnian.learning.domain.model.PracticeMode
import com.learnian.learning.domain.usecase.GetPackageDetailsUseCase
import com.learnian.learning.domain.usecase.RestorePackageDefaultPlanUseCase
import com.learnian.learning.domain.usecase.SavePackageStudyPlanUseCase
import com.learnian.learning.presentation.mapper.toUiMessage
import com.learnian.learning.presentation.mvi.PackageDetailsEffect
import com.learnian.learning.presentation.mvi.PackageDetailsIntent
import com.learnian.learning.presentation.mvi.PackageDetailsState
import kotlinx.coroutines.Job
import org.jetbrains.compose.resources.StringResource

/**
 * Drives the package detail page through domain UseCases: loads package details,
 * saves daily new-word count changes inline, or restores the default (10 words).
 */
class PackageDetailsViewModel(
    private val getPackageDetails: GetPackageDetailsUseCase,
    private val savePackageStudyPlan: SavePackageStudyPlanUseCase,
    private val restorePackageDefaultPlan: RestorePackageDefaultPlanUseCase,
) : BaseViewModel<PackageDetailsState, PackageDetailsIntent, PackageDetailsEffect>(
    PackageDetailsState(),
) {

    private var loadJob: Job? = null
    private var submitJob: Job? = null

    override fun onIntent(intent: PackageDetailsIntent) {
        when (intent) {
            is PackageDetailsIntent.Load -> load(packageId = intent.packageId, resetPlan = true)
            is PackageDetailsIntent.Refresh -> load(packageId = intent.packageId, resetPlan = false)
            PackageDetailsIntent.Retry -> load(
                packageId = currentState.packageId,
                resetPlan = currentState.data == null,
            )

            is PackageDetailsIntent.QuotaSelected -> {
                val quota = intent.quota.coerceIn(MIN_DAILY_QUOTA, currentState.maxQuota)
                updateState { copy(selectedQuota = quota) }
            }

            PackageDetailsIntent.Enroll -> submitPlan(
                successMessage = Res.string.learning_details_enrolled_success,
                isInitialEnroll = true,
            )
            PackageDetailsIntent.SavePlan -> submitPlan(
                successMessage = Res.string.learning_settings_saved,
                isInitialEnroll = false,
            )
            PackageDetailsIntent.ResetToDefault -> resetToDefault()
        }
    }

    private fun load(packageId: String, resetPlan: Boolean) {
        if (packageId.isBlank()) return
        loadJob?.cancel()
        loadJob = launchWithHandler {
            updateState { copy(packageId = packageId, isLoading = true, errorMessage = null) }
            getPackageDetails(packageId).fold(
                onSuccess = { details ->
                    val enrollment = details.enrollment
                    updateState {
                        val initialQuota = when {
                            resetPlan && enrollment != null -> enrollment.dailyQuota
                            resetPlan -> details.recommendedPlan.dailyNewWords
                            else -> selectedQuota
                        }
                        copy(
                            isLoading = false,
                            data = details,
                            cachedData = details,
                            errorMessage = null,
                            selectedQuota = initialQuota.coerceIn(
                                MIN_DAILY_QUOTA,
                                minOf(MAX_DAILY_QUOTA, details.dailyCapacity),
                            ),
                        )
                    }
                },
                onFailure = { error ->
                    val message = error.toUiMessage(Res.string.learning_details_error).asStringAsync()
                    updateState { copy(isLoading = false, errorMessage = message) }
                },
            )
        }
    }

    private fun submitPlan(successMessage: StringResource, isInitialEnroll: Boolean) {
        val details = currentState.data ?: return
        if (currentState.isSubmitting) return
        submitJob?.cancel()
        submitJob = launchWithHandler {
            updateState { copy(isSubmitting = true) }
            val settings = PackageStudySettings(
                dailyQuota = currentState.selectedQuota,
                practiceMode = PracticeMode.FLASHCARDS,
                isActive = true,
                dailyCapacity = details.dailyCapacity,
            )
            savePackageStudyPlan(
                SavePackageStudyPlanUseCase.Params(
                    packageId = details.packageInfo.id,
                    settings = settings,
                ),
            ).fold(
                onSuccess = {
                    Analytics.track(
                        if (isInitialEnroll) {
                            AnalyticsEvent.PackageEnrolled(
                                packageId = details.packageInfo.id,
                                dailyQuota = settings.dailyQuota,
                            )
                        } else {
                            AnalyticsEvent.PackagePlanSaved(
                                packageId = details.packageInfo.id,
                                dailyQuota = settings.dailyQuota,
                            )
                        },
                    )
                    updateState { copy(isSubmitting = false) }
                    sendEffect(
                        PackageDetailsEffect.ShowToast(
                            message = UiText.Resource(successMessage),
                            type = ClayToastType.Success,
                        ),
                    )
                    load(packageId = details.packageInfo.id, resetPlan = true)
                },
                onFailure = { error ->
                    updateState { copy(isSubmitting = false) }
                    sendEffect(
                        PackageDetailsEffect.ShowToast(
                            message = error.toUiMessage(Res.string.learning_details_error),
                            type = ClayToastType.Error,
                        ),
                    )
                },
            )
        }
    }

    private fun resetToDefault() {
        val packageId = currentState.data?.packageInfo?.id ?: return
        if (currentState.isSubmitting) return
        submitJob?.cancel()
        submitJob = launchWithHandler {
            updateState { copy(isSubmitting = true) }
            restorePackageDefaultPlan(packageId).fold(
                onSuccess = {
                    Analytics.track(AnalyticsEvent.PackagePlanReset(packageId = packageId))
                    updateState { copy(isSubmitting = false) }
                    sendEffect(
                        PackageDetailsEffect.ShowToast(
                            message = UiText.Resource(Res.string.learning_settings_reset_done),
                            type = ClayToastType.Success,
                        ),
                    )
                    load(packageId = packageId, resetPlan = true)
                },
                onFailure = { error ->
                    updateState { copy(isSubmitting = false) }
                    sendEffect(
                        PackageDetailsEffect.ShowToast(
                            message = error.toUiMessage(Res.string.learning_details_error),
                            type = ClayToastType.Error,
                        ),
                    )
                },
            )
        }
    }
}
