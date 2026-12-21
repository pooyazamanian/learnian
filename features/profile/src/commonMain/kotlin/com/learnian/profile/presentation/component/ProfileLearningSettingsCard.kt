package com.learnian.profile.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnian.core.datastore.model.AudioAccent
import com.learnian.core.ui.component.card.ClayCard
import com.learnian.core.ui.component.chip.ChipIconPosition
import com.learnian.core.ui.component.chip.ClayChipStyle
import com.learnian.core.ui.component.chip.ClayStatusChip
import com.learnian.core.ui.component.icon.BaseIcon
import com.learnian.core.ui.component.radio.ClayRadioCard
import com.learnian.core.ui.component.switch.ClaySwitch
import com.learnian.core.ui.theme.AppCorners
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.ic_brain_ai
import com.learnian.core.view.resources.ic_clock
import com.learnian.core.view.resources.ic_link
import com.learnian.core.view.resources.ic_notifications
import com.learnian.core.view.resources.ic_update_check
import com.learnian.core.view.resources.ic_volume_up
import com.learnian.core.view.resources.profile_accent_uk
import com.learnian.core.view.resources.profile_accent_us
import com.learnian.core.view.resources.profile_audio_accent_label
import com.learnian.core.view.resources.profile_audio_title
import com.learnian.core.view.resources.profile_calendar_connect_btn
import com.learnian.core.view.resources.profile_calendar_connected_title
import com.learnian.core.view.resources.profile_calendar_disconnected_desc
import com.learnian.core.view.resources.profile_calendar_disconnected_title
import com.learnian.core.view.resources.profile_calendar_ready_desc
import com.learnian.core.view.resources.profile_calendar_resync_btn
import com.learnian.core.view.resources.profile_calendar_synced_desc_format
import com.learnian.core.view.resources.profile_fsrs_desc
import com.learnian.core.view.resources.profile_fsrs_title
import com.learnian.core.view.resources.profile_push_active_desc
import com.learnian.core.view.resources.profile_push_inactive_desc
import com.learnian.core.view.resources.profile_push_syncing_desc
import com.learnian.core.view.resources.profile_push_title
import com.learnian.core.view.resources.profile_reminder_desc
import com.learnian.core.view.resources.profile_reminder_title
import org.jetbrains.compose.resources.stringResource

/**
 * Learning and Spaced Repetition Settings Card.
 *
 * Implements:
 * 1. Daily new word goal (Option pills)
 * 2. Automatic FSRS v5 algorithm (ClaySwitch)
 * 3. Audio pronunciation default accent (ClayRadioCard)
 * 4. Daily review reminder time (ClayStatusChip)
 */
@Composable
fun ProfileLearningSettingsCard(
    autoFsrsEnabled: Boolean,
    audioAccent: AudioAccent,
    dailyReminderTime: String,
    isCalendarConnected: Boolean,
    scheduledCalendarDays: Int,
    isPushEnabled: Boolean,
    isPushBusy: Boolean,
    onAutoFsrsChange: (Boolean) -> Unit,
    onAudioAccentChange: (AudioAccent) -> Unit,
    onPushEnabledChange: (Boolean) -> Unit,
    onDailyReminderClick: () -> Unit,
    onConnectCalendarClick: () -> Unit,
    onSyncCalendarClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val dividerColor = ClayTheme.colors.surfaceSunken.copy(alpha = 0.5f)

    ClayCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = AppCorners.XL,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ---------------- 1. Automatic FSRS v5 Algorithm ----------------
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    BaseIcon(
                        resource = Res.drawable.ic_brain_ai,
                        contentDescription = null,
                        tint = Color(0xFF00A86B),
                        modifier = Modifier.size(22.dp),
                    )
                    Column {
                        Text(
                            text = stringResource(Res.string.profile_fsrs_title),
                            style = AppTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ClayTheme.colors.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(Res.string.profile_fsrs_desc),
                            style = AppTypography.bodySmall.copy(
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                            ),
                            color = ClayTheme.colors.textSecondary,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                ClaySwitch(
                    checked = autoFsrsEnabled,
                    onCheckedChange = onAutoFsrsChange,
                )
            }

            HorizontalDivider(color = dividerColor, thickness = 1.dp)

            // ---------------- 3. Audio Pronunciation & Default Accent ----------------
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BaseIcon(
                            resource = Res.drawable.ic_volume_up,
                            contentDescription = null,
                            tint = Color(0xFFB87B16),
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(Res.string.profile_audio_title),
                            style = AppTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ClayTheme.colors.textPrimary,
                        )
                    }

                    Text(
                        text = stringResource(Res.string.profile_audio_accent_label),
                        style = AppTypography.bodySmall,
                        color = ClayTheme.colors.textSecondary,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ClayRadioCard(
                        selected = audioAccent == AudioAccent.US,
                        onClick = { onAudioAccentChange(AudioAccent.US) },
                        title = stringResource(Res.string.profile_accent_us),
                        modifier = Modifier.weight(1f),
                    )

                    ClayRadioCard(
                        selected = audioAccent == AudioAccent.UK,
                        onClick = { onAudioAccentChange(AudioAccent.UK) },
                        title = stringResource(Res.string.profile_accent_uk),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            HorizontalDivider(color = dividerColor, thickness = 1.dp)

            // ---------------- 3b. Smart Push Notifications (FCM) ----------------
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    BaseIcon(
                        resource = Res.drawable.ic_notifications,
                        contentDescription = null,
                        tint = if (isPushEnabled) {
                            Color(0xFF00A86B)
                        } else {
                            ClayTheme.colors.textSecondary
                        },
                        modifier = Modifier.size(22.dp),
                    )
                    Column {
                        Text(
                            text = stringResource(Res.string.profile_push_title),
                            style = AppTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ClayTheme.colors.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(
                                when {
                                    isPushBusy -> Res.string.profile_push_syncing_desc
                                    isPushEnabled -> Res.string.profile_push_active_desc
                                    else -> Res.string.profile_push_inactive_desc
                                },
                            ),
                            style = AppTypography.bodySmall.copy(
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                            ),
                            color = ClayTheme.colors.textSecondary,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                ClaySwitch(
                    checked = isPushEnabled,
                    enabled = !isPushBusy,
                    onCheckedChange = onPushEnabledChange,
                )
            }

            HorizontalDivider(color = dividerColor, thickness = 1.dp)

            // ---------------- 4. Daily Review Reminder + 7-Day Calendar Sync ----------------
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        BaseIcon(
                            resource = Res.drawable.ic_notifications,
                            contentDescription = null,
                            tint = ClayTheme.colors.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Column {
                            Text(
                                text = stringResource(Res.string.profile_reminder_title),
                                style = AppTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = ClayTheme.colors.textPrimary,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(Res.string.profile_reminder_desc),
                                style = AppTypography.bodySmall,
                                color = ClayTheme.colors.textSecondary,
                            )
                        }
                    }

                    val reminderFormatted = if (isRtl) {
                        formatLocalizedDigits(dailyReminderTime)
                    } else {
                        dailyReminderTime
                    }

                    ClayStatusChip(
                        text = reminderFormatted,
                        icon = {
                            BaseIcon(
                                resource = Res.drawable.ic_clock,
                                contentDescription = null,
                                tint = ClayTheme.colors.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        iconPosition = ChipIconPosition.Start,
                        style = ClayChipStyle.Resting,
                        textColor = ClayTheme.colors.primary,
                        backgroundColor = ClayTheme.colors.primaryContainer,
                        onClick = onDailyReminderClick,
                    )
                }

                // Phone Calendar connection & rolling 7-day schedule status
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(AppCorners.Large))
                        .background(
                            if (isCalendarConnected) {
                                ClayTheme.colors.secondaryContainer.copy(alpha = 0.55f)
                            } else {
                                ClayTheme.colors.surfaceSunken.copy(alpha = 0.75f)
                            },
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        BaseIcon(
                            resource = if (isCalendarConnected) {
                                Res.drawable.ic_update_check
                            } else {
                                Res.drawable.ic_link
                            },
                            contentDescription = null,
                            tint = if (isCalendarConnected) {
                                ClayTheme.colors.secondary
                            } else {
                                ClayTheme.colors.primary
                            },
                            modifier = Modifier.size(20.dp),
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = stringResource(
                                    if (isCalendarConnected) {
                                        Res.string.profile_calendar_connected_title
                                    } else {
                                        Res.string.profile_calendar_disconnected_title
                                    },
                                ),
                                style = AppTypography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = ClayTheme.colors.textPrimary,
                            )
                            Text(
                                text = when {
                                    !isCalendarConnected -> stringResource(
                                        Res.string.profile_calendar_disconnected_desc,
                                    )
                                    scheduledCalendarDays > 0 -> stringResource(
                                        Res.string.profile_calendar_synced_desc_format,
                                        if (isRtl) {
                                            formatLocalizedDigits(scheduledCalendarDays.toString())
                                        } else {
                                            scheduledCalendarDays.toString()
                                        },
                                    )
                                    else -> stringResource(Res.string.profile_calendar_ready_desc)
                                },
                                style = AppTypography.bodySmall.copy(
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp,
                                ),
                                color = ClayTheme.colors.textSecondary,
                            )
                        }

                        ClayStatusChip(
                            text = stringResource(
                                if (isCalendarConnected) {
                                    Res.string.profile_calendar_resync_btn
                                } else {
                                    Res.string.profile_calendar_connect_btn
                                },
                            ),
                            style = ClayChipStyle.Resting,
                            textColor = if (isCalendarConnected) {
                                ClayTheme.colors.secondary
                            } else {
                                ClayTheme.colors.onPrimary
                            },
                            backgroundColor = if (isCalendarConnected) {
                                ClayTheme.colors.surface
                            } else {
                                ClayTheme.colors.primary
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                            onClick = if (isCalendarConnected) {
                                onSyncCalendarClick
                            } else {
                                onConnectCalendarClick
                            },
                        )
                    }
                }
            }
        }
    }
}

private fun formatLocalizedDigits(text: String): String {
    return text.map { ch ->
        when (ch) {
            '0' -> '۰'
            '1' -> '۱'
            '2' -> '۲'
            '3' -> '۳'
            '4' -> '۴'
            '5' -> '۵'
            '6' -> '۶'
            '7' -> '۷'
            '8' -> '۸'
            '9' -> '۹'
            else -> ch
        }
    }.joinToString("")
}
