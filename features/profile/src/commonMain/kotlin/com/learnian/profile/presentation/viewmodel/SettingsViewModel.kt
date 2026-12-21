package com.learnian.profile.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.learnian.base.BaseViewModel
import com.learnian.base.UiText
import com.learnian.core.datastore.repository.UserSettingsRepository
import com.learnian.core.network.notification.PushNotificationManager
import com.learnian.core.system.analytics.Analytics
import com.learnian.core.system.analytics.AnalyticsEvent
import com.learnian.core.system.analytics.AnalyticsUserProperty
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.profile_edit_error
import com.learnian.core.view.resources.profile_edit_saved
import com.learnian.core.view.resources.profile_load_error
import com.learnian.core.view.resources.profile_promo_applied
import com.learnian.core.view.resources.profile_promo_error
import com.learnian.core.view.resources.profile_push_disabled_toast
import com.learnian.core.view.resources.profile_push_enabled_toast
import com.learnian.core.view.resources.profile_push_error_toast
import com.learnian.core.view.resources.profile_sync_done
import com.learnian.profile.domain.model.ProfilePatch
import com.learnian.profile.domain.repository.ProfileRepository
import com.learnian.profile.domain.usecase.SubmitPromoCodeUseCase
import com.learnian.profile.domain.usecase.UpdateProfileUseCase
import com.learnian.profile.domain.usecase.UpdateStudyReminderUseCase
import com.learnian.profile.presentation.mvi.SettingsEffect
import com.learnian.profile.presentation.mvi.SettingsIntent
import com.learnian.profile.presentation.mvi.SettingsState
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

class SettingsViewModel(
    private val userSettingsRepository: UserSettingsRepository,
    private val profileRepository: ProfileRepository,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val submitPromoCodeUseCase: SubmitPromoCodeUseCase,
    private val updateStudyReminderUseCase: UpdateStudyReminderUseCase,
    private val pushNotificationManager: PushNotificationManager,
) : BaseViewModel<SettingsState, SettingsIntent, SettingsEffect>(
    initialState = SettingsState(),
) {

    init {
        observeSettings()
        observePushState()
        dispatch(SettingsIntent.LoadProfile)
        dispatch(SettingsIntent.VerifyPushStatus)
    }

    private fun observePushState() {
        pushNotificationManager.state
            .onEach { pushState ->
                updateState {
                    copy(
                        isPushEnabled = pushState.isActiveOnServer,
                        isPushBusy = pushState.isBusy,
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun observeSettings() {
        userSettingsRepository.userSettingsFlow
            .onEach { settings ->
                updateState {
                    copy(
                        data = settings,
                        cachedData = settings,
                        isLoading = false,
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: SettingsIntent) {
        when (intent) {
            SettingsIntent.Refresh -> {
                loadProfile(isRefresh = true, notifyOnSync = false)
                verifyPushStatus()
            }
            SettingsIntent.LoadProfile -> loadProfile(isRefresh = false, notifyOnSync = false)
            SettingsIntent.SyncNow -> loadProfile(isRefresh = false, notifyOnSync = true)

            SettingsIntent.OpenEditProfile -> updateState { copy(showEditProfileDialog = true) }
            SettingsIntent.DismissEditProfile -> updateState { copy(showEditProfileDialog = false) }
            is SettingsIntent.SaveProfile -> saveProfile(intent.patch)

            SettingsIntent.OpenPromoDialog -> {
                updateState { copy(showPromoDialog = true) }
                loadReferral()
            }

            SettingsIntent.DismissPromoDialog -> updateState { copy(showPromoDialog = false) }
            is SettingsIntent.RedeemDiscount -> submitPromo(isDiscount = true, code = intent.code)
            is SettingsIntent.ApplyReferral -> submitPromo(isDiscount = false, code = intent.code)

            SettingsIntent.OpenReminderSheet -> updateState { copy(showReminderSheet = true) }
            SettingsIntent.DismissReminderSheet -> updateState { copy(showReminderSheet = false) }
            is SettingsIntent.ConfirmReminderTime -> confirmReminderTime(intent.hour, intent.minute)
            SettingsIntent.CycleDailyReminderTime -> updateState { copy(showReminderSheet = true) }

            is SettingsIntent.SetThemeMode -> launchWithHandler {
                userSettingsRepository.setThemeMode(intent.themeMode)
                Analytics.track(
                    AnalyticsEvent.PreferenceChanged("theme", intent.themeMode.name.lowercase()),
                )
            }

            is SettingsIntent.SetLanguage -> launchWithHandler {
                userSettingsRepository.setLanguage(intent.language)
                Analytics.track(
                    AnalyticsEvent.PreferenceChanged("language", intent.language.name.lowercase()),
                )
            }

            is SettingsIntent.SetFont -> launchWithHandler {
                userSettingsRepository.setFont(intent.font)
                Analytics.track(
                    AnalyticsEvent.PreferenceChanged("font", intent.font.name.lowercase()),
                )
            }

            is SettingsIntent.SetFontSizeScale -> launchWithHandler {
                userSettingsRepository.setFontSizeScale(intent.scale)
                Analytics.track(
                    AnalyticsEvent.PreferenceChanged("font_size", intent.scale.name.lowercase()),
                )
            }

            is SettingsIntent.SetCustomThemeId -> launchWithHandler {
                userSettingsRepository.setCustomThemeId(intent.customThemeId)
            }

            is SettingsIntent.SetDailyWordGoal -> launchWithHandler {
                userSettingsRepository.setDailyWordGoal(intent.goal)
            }

            is SettingsIntent.SetAutoFsrsEnabled -> launchWithHandler {
                userSettingsRepository.setAutoFsrsEnabled(intent.enabled)
                Analytics.track(
                    AnalyticsEvent.PreferenceChanged("auto_fsrs", intent.enabled.toString()),
                )
            }

            is SettingsIntent.SetAudioAccent -> launchWithHandler {
                userSettingsRepository.setAudioAccent(intent.accent)
                Analytics.track(
                    AnalyticsEvent.PreferenceChanged("audio_accent", intent.accent.name.lowercase()),
                )
            }

            is SettingsIntent.SetDailyReminderTime -> launchWithHandler {
                userSettingsRepository.setDailyReminderTime(intent.time)
            }

            is SettingsIntent.SetDailyReminderEnabled -> launchWithHandler {
                userSettingsRepository.setDailyReminderEnabled(intent.enabled)
            }

            SettingsIntent.VerifyPushStatus -> verifyPushStatus()
            is SettingsIntent.SetPushNotificationsEnabled -> togglePushNotifications(intent.enabled)
        }
    }

    private fun loadProfile(isRefresh: Boolean, notifyOnSync: Boolean) {
        updateState {
            copy(
                isRefreshing = isRefresh,
                isSyncing = true,
            )
        }

        launchWithHandler(
            onError = {
                updateState { copy(isRefreshing = false, isSyncing = false) }
                showToast(Res.string.profile_load_error)
            },
        ) {
            var failed = false
            profileRepository.getProfile()
                .catch {
                    failed = true
                    updateState { copy(isRefreshing = false, isSyncing = false) }
                    showToast(Res.string.profile_load_error)
                }
                .collect { profile ->
                    updateState { copy(profile = profile) }
                    Analytics.setUserProperty(
                        AnalyticsUserProperty.PLAN_TIER,
                        profile.plan?.code?.lowercase() ?: "free",
                    )
                    Analytics.setUserProperty(
                        AnalyticsUserProperty.CEFR_LEVEL,
                        profile.cefrLevel?.lowercase(),
                    )
                }

            if (!failed) {
                updateState { copy(isRefreshing = false, isSyncing = false, isSynced = true) }
                if (notifyOnSync) {
                    showToast(Res.string.profile_sync_done)
                }
            }
        }
    }

    private fun saveProfile(patch: ProfilePatch) {
        updateState { copy(isSavingProfile = true) }
        launchWithHandler(
            onError = {
                updateState { copy(isSavingProfile = false) }
                showToast(Res.string.profile_edit_error)
            },
        ) {
            updateProfileUseCase(patch).fold(
                onSuccess = { updated ->
                    Analytics.track(AnalyticsEvent.ProfileUpdated)
                    updateState {
                        copy(
                            profile = updated,
                            isSavingProfile = false,
                            showEditProfileDialog = false,
                            isSynced = true,
                        )
                    }
                    showToast(Res.string.profile_edit_saved)
                },
                onFailure = {
                    updateState { copy(isSavingProfile = false) }
                    showToast(Res.string.profile_edit_error)
                },
            )
        }
    }

    private fun loadReferral() {
        launchWithHandler {
            profileRepository.getReferral().onSuccess { info ->
                updateState { copy(referral = info) }
            }
        }
    }

    private fun submitPromo(isDiscount: Boolean, code: String) {
        val trimmed = code.trim()
        if (trimmed.isEmpty()) return

        updateState { copy(isSubmittingPromo = true) }
        launchWithHandler(
            onError = {
                updateState { copy(isSubmittingPromo = false) }
                showToast(Res.string.profile_promo_error)
            },
        ) {
            val kind = if (isDiscount) {
                SubmitPromoCodeUseCase.Kind.DISCOUNT
            } else {
                SubmitPromoCodeUseCase.Kind.REFERRAL
            }
            val result = submitPromoCodeUseCase(
                SubmitPromoCodeUseCase.Params(code = trimmed, kind = kind),
            )

            result.fold(
                onSuccess = {
                    Analytics.track(
                        AnalyticsEvent.PromoCodeSubmitted(
                            kind = kind.name.lowercase(),
                            success = true,
                        ),
                    )
                    updateState {
                        copy(
                            isSubmittingPromo = false,
                            showPromoDialog = false,
                        )
                    }
                    showToast(Res.string.profile_promo_applied)
                    // Refresh profile so the updated plan / expiry shows immediately.
                    loadProfile(isRefresh = false, notifyOnSync = false)
                },
                onFailure = {
                    Analytics.track(
                        AnalyticsEvent.PromoCodeSubmitted(
                            kind = kind.name.lowercase(),
                            success = false,
                        ),
                    )
                    updateState { copy(isSubmittingPromo = false) }
                    showToast(Res.string.profile_promo_error)
                },
            )
        }
    }

    private fun showToast(res: StringResource) {
        viewModelScope.launch {
            val message = UiText.Resource(res).asStringAsync()
            sendEffect(SettingsEffect.ShowToast(message))
        }
    }

    private fun confirmReminderTime(hour: Int, minute: Int) {
        updateState { copy(showReminderSheet = false) }
        Analytics.track(AnalyticsEvent.StudyReminderUpdated(hour = hour, minute = minute))
        launchWithHandler {
            updateStudyReminderUseCase(
                UpdateStudyReminderUseCase.Params(
                    hour = hour,
                    minute = minute,
                    enabled = true,
                ),
            )
        }
    }

    private fun verifyPushStatus() {
        launchWithHandler {
            pushNotificationManager.verifyAndSyncWithServer()
        }
    }

    private fun togglePushNotifications(enabled: Boolean) {
        launchWithHandler(
            onError = { showToast(Res.string.profile_push_error_toast) },
        ) {
            pushNotificationManager.setPushEnabled(enabled).fold(
                onSuccess = { confirmedActive ->
                    Analytics.setUserProperty(
                        AnalyticsUserProperty.PUSH_ENABLED,
                        confirmedActive.toString(),
                    )
                    Analytics.track(
                        AnalyticsEvent.PushNotificationsToggled(
                            enabled = confirmedActive,
                            success = true,
                        ),
                    )
                    showToast(
                        if (confirmedActive) {
                            Res.string.profile_push_enabled_toast
                        } else {
                            Res.string.profile_push_disabled_toast
                        },
                    )
                },
                onFailure = {
                    Analytics.track(
                        AnalyticsEvent.PushNotificationsToggled(
                            enabled = enabled,
                            success = false,
                        ),
                    )
                    showToast(Res.string.profile_push_error_toast)
                },
            )
        }
    }
}
