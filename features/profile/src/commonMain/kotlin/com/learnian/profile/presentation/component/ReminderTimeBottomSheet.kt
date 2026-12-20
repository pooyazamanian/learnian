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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnian.core.ui.component.button.ClayButton
import com.learnian.core.ui.component.button.ClayButtonVariant
import com.learnian.core.ui.component.button.ClayIconButton
import com.learnian.core.ui.component.chip.ClayChipStyle
import com.learnian.core.ui.component.chip.ClayStatusChip
import com.learnian.core.ui.component.icon.BaseIcon
import com.learnian.core.ui.theme.AppCorners
import com.learnian.core.ui.theme.AppPaddings
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.ui.theme.Spacing
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.ic_minus
import com.learnian.core.view.resources.ic_plus
import com.learnian.core.view.resources.profile_reminder_confirm
import com.learnian.core.view.resources.profile_reminder_hour_label
import com.learnian.core.view.resources.profile_reminder_minute_label
import com.learnian.core.view.resources.profile_reminder_sheet_subtitle
import com.learnian.core.view.resources.profile_reminder_sheet_title
import org.jetbrains.compose.resources.stringResource

/**
 * Bottom sheet for choosing the daily study reminder hour and minute, with quick presets.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderTimeBottomSheet(
    initialTime: String,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
) {
    val (parsedHour, parsedMinute) = remember(initialTime) { parseReminderTime(initialTime) }
    var selectedHour by remember(initialTime) { mutableIntStateOf(parsedHour) }
    var selectedMinute by remember(initialTime) { mutableIntStateOf(parsedMinute) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ClayTheme.colors.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = AppPaddings.ScreenHorizontal, vertical = Spacing.Medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
        ) {
            Text(
                text = stringResource(Res.string.profile_reminder_sheet_title),
                style = AppTypography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = ClayTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
            )

            Text(
                text = stringResource(Res.string.profile_reminder_sheet_subtitle),
                style = AppTypography.bodySmall,
                color = ClayTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            // Keep HH : MM left-to-right regardless of app RTL direction so clock reads naturally.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TimeUnitStepper(
                        value = formatTwoDigits(selectedHour, isRtl),
                        label = stringResource(Res.string.profile_reminder_hour_label),
                        onIncrement = { selectedHour = (selectedHour + 1) % 24 },
                        onDecrement = { selectedHour = (selectedHour + 23) % 24 },
                    )

                    Text(
                        text = ":",
                        style = AppTypography.displaySmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 36.sp,
                        ),
                        color = ClayTheme.colors.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )

                    TimeUnitStepper(
                        value = formatTwoDigits(selectedMinute, isRtl),
                        label = stringResource(Res.string.profile_reminder_minute_label),
                        onIncrement = { selectedMinute = (selectedMinute + MINUTE_STEP) % 60 },
                        onDecrement = { selectedMinute = (selectedMinute + 60 - MINUTE_STEP) % 60 },
                    )
                }
            }

            // Quick presets for one-tap selection
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                QUICK_PRESETS.forEach { (presetHour, presetMinute) ->
                    val isSelected = selectedHour == presetHour && selectedMinute == presetMinute
                    val raw = "${presetHour.toString().padStart(2, '0')}:${presetMinute.toString().padStart(2, '0')}"
                    ClayStatusChip(
                        text = if (isRtl) toPersianDigits(raw) else raw,
                        style = if (isSelected) ClayChipStyle.Embossed else ClayChipStyle.Resting,
                        textColor = if (isSelected) ClayTheme.colors.primary else ClayTheme.colors.textSecondary,
                        backgroundColor = if (isSelected) {
                            ClayTheme.colors.primaryContainer
                        } else {
                            ClayTheme.colors.surfaceSunken
                        },
                        onClick = {
                            selectedHour = presetHour
                            selectedMinute = presetMinute
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.Tiny))

            ClayButton(
                onClick = { onConfirm(selectedHour, selectedMinute) },
                variant = ClayButtonVariant.Primary,
                cornerRadius = AppCorners.Pill,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 14.dp),
            ) {
                Text(
                    text = stringResource(Res.string.profile_reminder_confirm),
                    style = AppTypography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = ClayTheme.colors.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun TimeUnitStepper(
    value: String,
    label: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = AppTypography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = ClayTheme.colors.textSecondary,
        )

        ClayIconButton(
            onClick = onIncrement,
            size = 40.dp,
            cornerRadius = AppCorners.Pill,
            backgroundColor = ClayTheme.colors.primaryContainer,
        ) {
            BaseIcon(
                resource = Res.drawable.ic_plus,
                contentDescription = null,
                tint = ClayTheme.colors.primary,
                modifier = Modifier.size(18.dp),
            )
        }

        Box(
            modifier = Modifier
                .width(84.dp)
                .height(64.dp)
                .clip(RoundedCornerShape(AppCorners.Large))
                .background(ClayTheme.colors.surfaceSunken),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = value,
                style = AppTypography.displaySmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                ),
                color = ClayTheme.colors.textPrimary,
            )
        }

        ClayIconButton(
            onClick = onDecrement,
            size = 40.dp,
            cornerRadius = AppCorners.Pill,
            backgroundColor = ClayTheme.colors.primaryContainer,
        ) {
            BaseIcon(
                resource = Res.drawable.ic_minus,
                contentDescription = null,
                tint = ClayTheme.colors.primary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

internal fun parseReminderTime(raw: String): Pair<Int, Int> {
    val parts = raw.trim().split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 21
    val minute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 30
    return hour to minute
}

private fun formatTwoDigits(value: Int, isRtl: Boolean): String {
    val padded = value.toString().padStart(2, '0')
    return if (isRtl) toPersianDigits(padded) else padded
}

private fun toPersianDigits(text: String): String = text.map { ch ->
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

private const val MINUTE_STEP = 5

private val QUICK_PRESETS = listOf(
    8 to 0,
    13 to 0,
    19 to 30,
    21 to 30,
)
