package com.learnian.profile.presentation.mvi

import com.learnian.base.LoadableUiState
import com.learnian.base.UiEffect
import com.learnian.base.UiIntent
import com.learnian.core.datastore.model.AppFont
import com.learnian.core.datastore.model.AppLanguage
import com.learnian.core.datastore.model.AudioAccent
import com.learnian.core.datastore.model.FontSizeScale
import com.learnian.core.datastore.model.ThemeMode
import com.learnian.core.datastore.model.UserSettings
import com.learnian.profile.domain.model.ProfilePatch
import com.learnian.profile.domain.model.ReferralInfo
import com.learnian.profile.domain.model.UserProfile

data class SettingsState(
    override val isLoading: Boolean = false,
    override val data: UserSettings? = UserSettings(),
    override val cachedData: UserSettings? = null,
    override val errorMessage: String? = null,
    override val supportsCache: Boolean = true,
    override val isRefreshing: Boolean = false,
    val profile: UserProfile? = null,
    val referral: ReferralInfo? = null,
    val isSavingProfile: Boolean = false,
    val isSubmittingPromo: Boolean = false,
    val isSyncing: Boolean = false,
    val isSynced: Boolean = false,
    val isPushEnabled: Boolean = false,
    val isPushBusy: Boolean = false,
    val showEditProfileDialog: Boolean = false,
    val showPromoDialog: Boolean = false,
    val showReminderSheet: Boolean = false,
) : LoadableUiState<UserSettings> {
    val userSettings: UserSettings
        get() = safeData ?: UserSettings()
}

sealed interface SettingsIntent : UiIntent {
    data object Refresh : SettingsIntent
    data object LoadProfile : SettingsIntent
    data object SyncNow : SettingsIntent
    data object OpenEditProfile : SettingsIntent
    data object DismissEditProfile : SettingsIntent
    data class SaveProfile(val patch: ProfilePatch) : SettingsIntent
    data object OpenPromoDialog : SettingsIntent
    data object DismissPromoDialog : SettingsIntent
    data class RedeemDiscount(val code: String) : SettingsIntent
    data class ApplyReferral(val code: String) : SettingsIntent
    data object OpenReminderSheet : SettingsIntent
    data object DismissReminderSheet : SettingsIntent
    data class ConfirmReminderTime(val hour: Int, val minute: Int) : SettingsIntent
    data object CycleDailyReminderTime : SettingsIntent
    data class SetThemeMode(val themeMode: ThemeMode) : SettingsIntent
    data class SetLanguage(val language: AppLanguage) : SettingsIntent
    data class SetFont(val font: AppFont) : SettingsIntent
    data class SetFontSizeScale(val scale: FontSizeScale) : SettingsIntent
    data class SetCustomThemeId(val customThemeId: String?) : SettingsIntent
    data class SetDailyWordGoal(val goal: Int) : SettingsIntent
    data class SetAutoFsrsEnabled(val enabled: Boolean) : SettingsIntent
    data class SetAudioAccent(val accent: AudioAccent) : SettingsIntent
    data class SetDailyReminderTime(val time: String) : SettingsIntent
    data class SetDailyReminderEnabled(val enabled: Boolean) : SettingsIntent
    data object VerifyPushStatus : SettingsIntent
    data class SetPushNotificationsEnabled(val enabled: Boolean) : SettingsIntent
}

sealed interface SettingsEffect : UiEffect {
    data class ShowToast(val message: String) : SettingsEffect
}
