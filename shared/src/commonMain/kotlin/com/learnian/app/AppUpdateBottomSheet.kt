package com.learnian.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.learnian.core.network.version.VersionCheckDto
import com.learnian.core.ui.component.button.ClayButton
import com.learnian.core.ui.component.button.ClayButtonVariant
import com.learnian.core.ui.theme.AppCorners
import com.learnian.core.ui.theme.AppPaddings
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.ui.theme.Spacing
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.app_update_action
import com.learnian.core.view.resources.app_update_later
import com.learnian.core.view.resources.app_update_optional_title
import com.learnian.core.view.resources.app_update_required_title
import com.learnian.core.view.resources.app_update_version_format
import org.jetbrains.compose.resources.stringResource

/**
 * Single reusable update bottom sheet driven by `GET platform/version-check`.
 *
 * - `isUpdateRequired == true`: non-dismissible (force update for deprecated builds).
 * - `isUpdateAvailable == true`: dismissible with a "Later" button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppUpdateBottomSheet(
    info: VersionCheckDto,
    onDismiss: () -> Unit,
) {
    val required = info.isUpdateRequired
    val uriHandler = LocalUriHandler.current
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { !required },
    )

    ModalBottomSheet(
        onDismissRequest = { if (!required) onDismiss() },
        sheetState = sheetState,
        containerColor = ClayTheme.colors.surface,
        dragHandle = if (required) null else {
            { androidx.compose.material3.BottomSheetDefaults.DragHandle() }
        },
        properties = ModalBottomSheetProperties(
            shouldDismissOnBackPress = !required,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = AppPaddings.ScreenHorizontal, vertical = Spacing.Medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.Standard),
        ) {
            Text(
                text = stringResource(
                    if (required) Res.string.app_update_required_title else Res.string.app_update_optional_title,
                ),
                style = AppTypography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = ClayTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
            )

            val versionName = info.latestVersionName
            if (!versionName.isNullOrBlank()) {
                Text(
                    text = stringResource(Res.string.app_update_version_format, versionName),
                    style = AppTypography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = ClayTheme.colors.primary,
                )
            }

            val notes = info.releaseNotes
            if (!notes.isNullOrBlank()) {
                Text(
                    text = notes,
                    style = AppTypography.bodyMedium,
                    color = ClayTheme.colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.height(Spacing.Small))

            val url = info.downloadUrl
            if (!url.isNullOrBlank()) {
                ClayButton(
                    onClick = { runCatching { uriHandler.openUri(url) } },
                    variant = ClayButtonVariant.Primary,
                    cornerRadius = AppCorners.Pill,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 14.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.app_update_action),
                        style = AppTypography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = ClayTheme.colors.onPrimary,
                    )
                }
            }

            if (!required) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = stringResource(Res.string.app_update_later),
                        style = AppTypography.labelLarge,
                        color = ClayTheme.colors.textSecondary,
                    )
                }
            }
        }
    }
}
