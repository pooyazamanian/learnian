package com.learnian.profile.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.learnian.core.system.analytics.Analytics
import com.learnian.core.system.analytics.AnalyticsEvent
import com.learnian.core.system.app.rememberAppVersionInfo
import com.learnian.core.system.notification.rememberPushPermissionController
import com.learnian.core.system.reminder.CalendarSyncOutcome
import com.learnian.core.system.reminder.StudyReminderStatus
import com.learnian.core.system.reminder.rememberStudyReminderController
import com.learnian.core.ui.component.icon.BaseIcon
import com.learnian.core.ui.component.shimmer.ShimmerBox
import com.learnian.core.ui.component.shimmer.ShimmerCard
import com.learnian.core.ui.component.shimmer.ShimmerCircle
import com.learnian.core.ui.component.shimmer.rememberShimmerBrush
import com.learnian.core.ui.component.toast.rememberClayToastHostState
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.ui.theme.Spacing
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.app_update_up_to_date
import com.learnian.core.view.resources.ic_palette
import com.learnian.core.view.resources.ic_tune
import com.learnian.core.view.resources.profile_app_version_format
import com.learnian.core.view.resources.profile_calendar_event_desc
import com.learnian.core.view.resources.profile_calendar_event_title
import com.learnian.core.view.resources.profile_calendar_no_calendar
import com.learnian.core.view.resources.profile_calendar_permission_denied
import com.learnian.core.view.resources.profile_calendar_sync_error
import com.learnian.core.view.resources.profile_calendar_synced_toast
import com.learnian.core.view.resources.profile_learning_settings_title
import com.learnian.core.view.resources.profile_push_permission_denied_toast
import com.learnian.core.view.resources.profile_reminder_saved_toast
import com.learnian.core.view.resources.profile_support_info
import com.learnian.core.view.resources.settings_appearance
import com.learnian.profile.presentation.component.ProfileAppearanceCard
import com.learnian.profile.presentation.component.ProfileEditDialog
import com.learnian.profile.presentation.component.ProfileFooterSection
import com.learnian.profile.presentation.component.ProfileHeaderCard
import com.learnian.profile.presentation.component.ProfileLearningSettingsCard
import com.learnian.profile.presentation.component.ProfileProBannerCard
import com.learnian.profile.presentation.component.ProfilePromoDialog
import com.learnian.profile.presentation.component.ProfileQuickActionsCard
import com.learnian.profile.presentation.component.ReminderTimeBottomSheet
import com.learnian.profile.presentation.component.parseReminderTime
import com.learnian.profile.presentation.mvi.SettingsEffect
import com.learnian.profile.presentation.mvi.SettingsIntent
import com.learnian.profile.presentation.viewmodel.SettingsViewModel
import com.learnian.ui.base.BaseScreen
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel


// * Claymorphic Profile & Settings Screen driven by live `GET users/me`,
// * `PATCH profile/me`, `/api/billing/*` and local DataStore preferences.
//
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onLoggedOut: () -> Unit = {},
    onCheckUpdate: ((onUpToDate: () -> Unit) -> Unit)? = null,
    onOpenWidgets: (() -> Unit)? = null,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val toastHostState = rememberClayToastHostState()
    val scope = rememberCoroutineScope()
    val appVersionInfo = rememberAppVersionInfo()
    val supportMessage = stringResource(Res.string.profile_support_info)
    val upToDateMessage = stringResource(Res.string.app_update_up_to_date)
    val versionMessage = stringResource(
        Res.string.profile_app_version_format,
        appVersionInfo.versionName,
        appVersionInfo.versionCode.toString(),
    )
    val calendarEventTitle = stringResource(Res.string.profile_calendar_event_title)
    val calendarEventDesc = stringResource(Res.string.profile_calendar_event_desc)
    val calendarSyncedMsg = stringResource(Res.string.profile_calendar_synced_toast)
    val calendarNoCalMsg = stringResource(Res.string.profile_calendar_no_calendar)
    val calendarDeniedMsg = stringResource(Res.string.profile_calendar_permission_denied)
    val calendarErrorMsg = stringResource(Res.string.profile_calendar_sync_error)
    val reminderSavedMsg = stringResource(Res.string.profile_reminder_saved_toast)
    val pushPermissionDeniedMsg = stringResource(Res.string.profile_push_permission_denied_toast)

    var reminderStatus by remember { mutableStateOf(StudyReminderStatus()) }
    var pendingPostGrantSync by remember { mutableStateOf(false) }

    val pushPermissionController = rememberPushPermissionController { granted ->
        if (granted) {
            viewModel.dispatch(SettingsIntent.SetPushNotificationsEnabled(true))
        } else {
            scope.launch { toastHostState.showInfo(pushPermissionDeniedMsg) }
        }
    }

    val reminderController = rememberStudyReminderController { granted ->
        if (granted) {
            pendingPostGrantSync = true
        } else {
            scope.launch { toastHostState.showInfo(calendarDeniedMsg) }
        }
    }

    val syncRemindersNow: (Int, Int) -> Unit = { hour, minute ->
        reminderController.scheduleDailyNotification(
            hour = hour,
            minute = minute,
            title = calendarEventTitle,
            body = calendarEventDesc,
        )
        val outcome = reminderController.syncWeeklyCalendarReminders(
            hour = hour,
            minute = minute,
            title = calendarEventTitle,
            description = calendarEventDesc,
        )
        reminderStatus = reminderController.currentStatus()
        Analytics.track(AnalyticsEvent.CalendarSyncCompleted(outcome = outcome.name.lowercase()))
        val message = when (outcome) {
            CalendarSyncOutcome.SYNCED -> calendarSyncedMsg
            CalendarSyncOutcome.NO_PERMISSION -> reminderSavedMsg
            CalendarSyncOutcome.NO_CALENDAR_FOUND -> calendarNoCalMsg
            CalendarSyncOutcome.UNAVAILABLE -> reminderSavedMsg
            CalendarSyncOutcome.ERROR -> calendarErrorMsg
        }
        scope.launch { toastHostState.showInfo(message) }
    }

    LaunchedEffect(reminderController) {
        reminderStatus = reminderController.currentStatus()
    }

    LaunchedEffect(pendingPostGrantSync) {
        if (pendingPostGrantSync) {
            pendingPostGrantSync = false
            reminderStatus = reminderController.currentStatus()
            val (hour, minute) = parseReminderTime(state.userSettings.dailyReminderTime)
            syncRemindersNow(hour, minute)
        }
    }

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SettingsEffect.ShowToast -> {
                    toastHostState.showInfo(effect.message)
                }
            }
        }
    }

    if (state.showEditProfileDialog) {
        ProfileEditDialog(
            profile = state.profile,
            isSaving = state.isSavingProfile,
            onDismiss = { viewModel.dispatch(SettingsIntent.DismissEditProfile) },
            onSave = { patch -> viewModel.dispatch(SettingsIntent.SaveProfile(patch)) },
        )
    }

    if (state.showPromoDialog) {
        ProfilePromoDialog(
            referral = state.referral,
            isSubmitting = state.isSubmittingPromo,
            onDismiss = { viewModel.dispatch(SettingsIntent.DismissPromoDialog) },
            onRedeemDiscount = { code -> viewModel.dispatch(SettingsIntent.RedeemDiscount(code)) },
            onApplyReferral = { code -> viewModel.dispatch(SettingsIntent.ApplyReferral(code)) },
        )
    }

    if (state.showReminderSheet) {
        ReminderTimeBottomSheet(
            initialTime = state.userSettings.dailyReminderTime,
            onDismiss = { viewModel.dispatch(SettingsIntent.DismissReminderSheet) },
            onConfirm = { hour, minute ->
                viewModel.dispatch(SettingsIntent.ConfirmReminderTime(hour = hour, minute = minute))
                syncRemindersNow(hour, minute)
            },
        )
    }

    BaseScreen(
        state = state,
        isRefreshing = state.isRefreshing,
        toastHostState = toastHostState,
        onRefresh = { viewModel.dispatch(SettingsIntent.Refresh) },
        loadingContent = { ProfileSkeleton() },
        modifier = modifier.fillMaxSize(),
    ) { settings ->
        val profile = state.profile

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
        ) {
            // 1. Live Profile Overview Header Card
            ProfileHeaderCard(
                userName = profile?.primaryName,
                userAvatarUrl = profile?.avatarUrl,
                username = profile?.username,
                phoneNumber = profile?.phoneNumber,
                bio = profile?.bio,
                plan = profile?.plan,
                levelLabel = profile?.levelLabel,
                onEditProfileClick = { viewModel.dispatch(SettingsIntent.OpenEditProfile) },
                modifier = Modifier.fillMaxWidth(),
            )

            // 2. Live Plan, Referral & Discount Banner Card
            ProfileProBannerCard(
                plan = profile?.plan,
                onManagePlanClick = { viewModel.dispatch(SettingsIntent.OpenPromoDialog) },
                modifier = Modifier.fillMaxWidth(),
            )

            // 3. Learning & Spaced Repetition Settings Section Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BaseIcon(
                    resource = Res.drawable.ic_tune,
                    contentDescription = null,
                    tint = ClayTheme.colors.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = stringResource(Res.string.profile_learning_settings_title),
                    style = AppTypography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = ClayTheme.colors.textPrimary,
                )
            }

            // 4. Learning & Repetition Settings Card
            ProfileLearningSettingsCard(
                autoFsrsEnabled = settings.autoFsrsEnabled,
                audioAccent = settings.audioAccent,
                dailyReminderTime = settings.dailyReminderTime,
                isCalendarConnected = reminderStatus.isCalendarConnected,
                scheduledCalendarDays = reminderStatus.scheduledDaysCount,
                isPushEnabled = state.isPushEnabled,
                isPushBusy = state.isPushBusy,
                onAutoFsrsChange = { viewModel.dispatch(SettingsIntent.SetAutoFsrsEnabled(it)) },
                onAudioAccentChange = { viewModel.dispatch(SettingsIntent.SetAudioAccent(it)) },
                onPushEnabledChange = { targetEnabled ->
                    if (targetEnabled && !pushPermissionController.hasPermission()) {
                        pushPermissionController.requestPermission()
                    } else {
                        viewModel.dispatch(SettingsIntent.SetPushNotificationsEnabled(targetEnabled))
                    }
                },
                onDailyReminderClick = { viewModel.dispatch(SettingsIntent.OpenReminderSheet) },
                onConnectCalendarClick = { reminderController.requestCalendarConnection() },
                onSyncCalendarClick = {
                    val (hour, minute) = parseReminderTime(settings.dailyReminderTime)
                    syncRemindersNow(hour, minute)
                },
                modifier = Modifier.fillMaxWidth(),
            )

            // 5. Appearance & System Settings Section Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BaseIcon(
                    resource = Res.drawable.ic_palette,
                    contentDescription = null,
                    tint = ClayTheme.colors.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = stringResource(Res.string.settings_appearance),
                    style = AppTypography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = ClayTheme.colors.textPrimary,
                )
            }

            // 6. Unified Appearance and Customization Card
            ProfileAppearanceCard(
                settings = settings,
                onThemeModeChange = { viewModel.dispatch(SettingsIntent.SetThemeMode(it)) },
                onLanguageChange = { viewModel.dispatch(SettingsIntent.SetLanguage(it)) },
                onFontSizeScaleChange = { viewModel.dispatch(SettingsIntent.SetFontSizeScale(it)) },
                onFontChange = { viewModel.dispatch(SettingsIntent.SetFont(it)) },
                modifier = Modifier.fillMaxWidth(),
            )

            // 7. Live Sync, Widgets, Support & App Version Card
            ProfileQuickActionsCard(
                isSyncing = state.isSyncing,
                isSynced = state.isSynced,
                onCloudSyncClick = { viewModel.dispatch(SettingsIntent.SyncNow) },
                onSupportClick = { scope.launch { toastHostState.showInfo(supportMessage) } },
                onCheckUpdateClick = {
                    val checker = onCheckUpdate
                    if (checker != null) {
                        checker { scope.launch { toastHostState.showInfo(upToDateMessage) } }
                    } else {
                        scope.launch { toastHostState.showInfo(versionMessage) }
                    }
                },
                onWidgetsClick = onOpenWidgets,
                appVersionInfo = appVersionInfo,
                modifier = Modifier.fillMaxWidth(),
            )

            // 8. Logout Button & Version Footer
            ProfileFooterSection(
                modifier = Modifier.fillMaxWidth(),
                onLogoutClick = onLoggedOut,
                appVersionInfo = appVersionInfo,
            )
        }
    }
}

/**
 * Skeleton loading mirroring the real profile layout: header card, pro
 * banner and the settings sections.
 */
@Composable
private fun ProfileSkeleton(modifier: Modifier = Modifier) {
    val shimmer = rememberShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(PaddingValues(16.dp)),
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.Comfortable),
        ) {
            ShimmerCircle(size = 64.dp, brush = shimmer)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.Small),
            ) {
                ShimmerBox(
                    modifier = Modifier.fillMaxWidth(0.55f).height(16.dp),
                    brush = shimmer,
                )
                ShimmerBox(
                    modifier = Modifier.fillMaxWidth(0.4f).height(12.dp),
                    brush = shimmer,
                )
            }
        }

        ShimmerCard(
            modifier = Modifier.fillMaxWidth().height(84.dp),
            brush = shimmer,
        )

        repeat(2) {
            ShimmerBox(
                modifier = Modifier.fillMaxWidth(0.42f).height(16.dp),
                brush = shimmer,
            )
            ShimmerCard(
                modifier = Modifier.fillMaxWidth().height(150.dp),
                brush = shimmer,
            )
        }
    }
}
