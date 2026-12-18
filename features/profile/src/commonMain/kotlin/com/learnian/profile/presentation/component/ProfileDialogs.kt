package com.learnian.profile.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.learnian.core.ui.component.button.ClayButton
import com.learnian.core.ui.component.button.ClayButtonVariant
import com.learnian.core.ui.component.chip.ClayChipStyle
import com.learnian.core.ui.component.chip.ClayStatusChip
import com.learnian.core.ui.theme.AppCorners
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.ui.theme.Spacing
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.profile_edit_bio
import com.learnian.core.view.resources.profile_edit_cancel
import com.learnian.core.view.resources.profile_edit_display_name
import com.learnian.core.view.resources.profile_edit_level
import com.learnian.core.view.resources.profile_edit_save
import com.learnian.core.view.resources.profile_edit_title
import com.learnian.core.view.resources.profile_edit_username
import com.learnian.core.view.resources.profile_promo_apply_discount
import com.learnian.core.view.resources.profile_promo_apply_referral
import com.learnian.core.view.resources.profile_promo_input_label
import com.learnian.core.view.resources.profile_promo_title
import com.learnian.core.view.resources.profile_referral_reward_format
import com.learnian.core.view.resources.profile_referral_your_code
import com.learnian.profile.domain.model.ProfilePatch
import com.learnian.profile.domain.model.ReferralInfo
import com.learnian.profile.domain.model.UserProfile
import org.jetbrains.compose.resources.stringResource

/**
 * Dialog for editing the caller's profile (`PATCH profile/me`).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileEditDialog(
    profile: UserProfile?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (ProfilePatch) -> Unit,
) {
    var displayName by remember(profile) { mutableStateOf(profile?.displayName.orEmpty()) }
    var username by remember(profile) { mutableStateOf(profile?.username.orEmpty()) }
    var bio by remember(profile) { mutableStateOf(profile?.bio.orEmpty()) }
    var selectedLevel by remember(profile) { mutableStateOf(profile?.cefrLevel?.lowercase()) }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        containerColor = ClayTheme.colors.surface,
        title = {
            Text(
                text = stringResource(Res.string.profile_edit_title),
                style = AppTypography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = ClayTheme.colors.textPrimary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text(stringResource(Res.string.profile_edit_display_name)) },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(stringResource(Res.string.profile_edit_username)) },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text(stringResource(Res.string.profile_edit_bio)) },
                    maxLines = 3,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = stringResource(Res.string.profile_edit_level),
                    style = AppTypography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = ClayTheme.colors.textSecondary,
                    modifier = Modifier.padding(top = 4.dp),
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CEFR_LEVELS.forEach { level ->
                        val isSelected = selectedLevel == level
                        ClayStatusChip(
                            text = level.uppercase(),
                            style = if (isSelected) ClayChipStyle.Embossed else ClayChipStyle.Resting,
                            textColor = if (isSelected) ClayTheme.colors.onPrimary else ClayTheme.colors.textPrimary,
                            backgroundColor = if (isSelected) ClayTheme.colors.primary else ClayTheme.colors.surfaceSunken,
                            onClick = { if (!isSaving) selectedLevel = level },
                        )
                    }
                }
            }
        },
        confirmButton = {
            ClayButton(
                onClick = {
                    onSave(
                        ProfilePatch(
                            displayName = displayName.trim().takeIf { it.isNotEmpty() && it != profile?.displayName },
                            username = username.trim().lowercase().takeIf { it.isNotEmpty() && it != profile?.username },
                            bio = bio.trim().takeIf { it != profile?.bio.orEmpty() },
                            cefrLevel = selectedLevel?.takeIf { it != profile?.cefrLevel?.lowercase() },
                        ),
                    )
                },
                enabled = !isSaving,
                variant = ClayButtonVariant.Primary,
                cornerRadius = AppCorners.Pill,
            ) {
                Text(
                    text = stringResource(Res.string.profile_edit_save),
                    style = AppTypography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = ClayTheme.colors.onPrimary,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text(
                    text = stringResource(Res.string.profile_edit_cancel),
                    color = ClayTheme.colors.textSecondary,
                )
            }
        },
    )
}

/**
 * Dialog displaying the user's real referral code (`GET billing/me/referral`)
 * and allowing redemption of discount codes (`POST billing/discounts/redeem`)
 * or referral codes (`POST billing/referrals/apply`).
 */
@Composable
fun ProfilePromoDialog(
    referral: ReferralInfo?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onRedeemDiscount: (String) -> Unit,
    onApplyReferral: (String) -> Unit,
) {
    var codeInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        containerColor = ClayTheme.colors.surface,
        title = {
            Text(
                text = stringResource(Res.string.profile_promo_title),
                style = AppTypography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = ClayTheme.colors.textPrimary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.Standard)) {
                if (referral != null && referral.code.isNotBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(Res.string.profile_referral_your_code),
                            style = AppTypography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ClayTheme.colors.textSecondary,
                        )
                        ClayStatusChip(
                            text = referral.code,
                            style = ClayChipStyle.Embossed,
                            textColor = ClayTheme.colors.primary,
                            backgroundColor = ClayTheme.colors.primaryContainer,
                            textStyle = AppTypography.titleMedium.copy(fontWeight = FontWeight.Black),
                        )
                        Text(
                            text = stringResource(
                                Res.string.profile_referral_reward_format,
                                referral.referrerDays,
                                referral.referredDays,
                                referral.rewardedCount,
                            ),
                            style = AppTypography.bodySmall,
                            color = ClayTheme.colors.textSecondary,
                        )
                    }
                }

                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { codeInput = it },
                    label = { Text(stringResource(Res.string.profile_promo_input_label)) },
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ClayButton(
                        onClick = { onRedeemDiscount(codeInput) },
                        enabled = !isSubmitting && codeInput.isNotBlank(),
                        variant = ClayButtonVariant.Primary,
                        cornerRadius = AppCorners.Pill,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = stringResource(Res.string.profile_promo_apply_discount),
                            style = AppTypography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ClayTheme.colors.onPrimary,
                            maxLines = 1,
                        )
                    }

                    ClayButton(
                        onClick = { onApplyReferral(codeInput) },
                        enabled = !isSubmitting && codeInput.isNotBlank(),
                        variant = ClayButtonVariant.Secondary,
                        cornerRadius = AppCorners.Pill,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = stringResource(Res.string.profile_promo_apply_referral),
                            style = AppTypography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ClayTheme.colors.onSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text(
                    text = stringResource(Res.string.profile_edit_cancel),
                    color = ClayTheme.colors.textSecondary,
                )
            }
        },
    )
}

private val CEFR_LEVELS = listOf("a1", "a2", "b1", "b2", "c1", "c2")
