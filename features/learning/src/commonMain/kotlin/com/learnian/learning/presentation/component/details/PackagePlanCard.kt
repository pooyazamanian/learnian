package com.learnian.learning.presentation.component.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnian.core.ui.component.button.ClayButton
import com.learnian.core.ui.component.button.ClayButtonVariant
import com.learnian.core.ui.component.card.ClayCard
import com.learnian.core.ui.component.icon.BaseIcon
import com.learnian.core.ui.component.tile.ClaySelectableTile
import com.learnian.core.ui.theme.AppCorners
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.ui.theme.Spacing
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.ic_check
import com.learnian.core.view.resources.ic_plus
import com.learnian.core.view.resources.ic_settings
import com.learnian.core.view.resources.learning_details_enroll
import com.learnian.core.view.resources.learning_details_enrolled
import com.learnian.core.view.resources.learning_details_plan_days
import com.learnian.core.view.resources.learning_details_plan_subtitle
import com.learnian.core.view.resources.learning_details_plan_title
import com.learnian.core.view.resources.learning_details_plan_words_label
import com.learnian.core.view.resources.learning_details_plan_words_option
import com.learnian.core.view.resources.learning_details_price_free
import com.learnian.core.view.resources.learning_settings_reset
import com.learnian.core.view.resources.learning_settings_save
import com.learnian.learning.domain.model.LearningPackage
import org.jetbrains.compose.resources.stringResource

/** Daily new-word presets (count-based, default is 10). */
private val QUOTA_PRESETS = listOf(10, 20, 30)

/**
 * Count-based plan card: pick daily new words (10 / 20 / 30).
 * When the package is already enrolled and the user taps a different count,
 * a Save button appears right below the options.
 */
@Composable
fun PackagePlanCard(
    packageInfo: LearningPackage,
    selectedQuota: Int,
    showSaveButton: Boolean,
    isSubmitting: Boolean,
    onQuotaSelected: (Int) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val quotaOptions = (QUOTA_PRESETS + selectedQuota).distinct().sorted()

    ClayCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = AppCorners.XL,
        padding = Spacing.Medium,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Spacing.Comfortable),
        ) {
            Text(
                text = stringResource(Res.string.learning_details_plan_title),
                style = AppTypography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                ),
                color = ClayTheme.colors.textPrimary,
            )
            Text(
                text = stringResource(Res.string.learning_details_plan_subtitle),
                style = AppTypography.bodySmall.copy(fontSize = 9.5.sp),
                color = ClayTheme.colors.textSecondary,
            )

            Text(
                text = stringResource(Res.string.learning_details_plan_words_label),
                style = AppTypography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                ),
                color = ClayTheme.colors.textPrimary,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
            ) {
                quotaOptions.forEach { quota ->
                    ClaySelectableTile(
                        title = stringResource(Res.string.learning_details_plan_words_option, quota),
                        subtitle = stringResource(
                            Res.string.learning_details_plan_days,
                            packageInfo.estimatedDays(quota),
                        ),
                        selected = quota == selectedQuota,
                        onClick = { onQuotaSelected(quota) },
                        modifier = Modifier
                            .weight(1f)
                            .height(70.dp),
                    )
                }
            }

            if (showSaveButton) {
                ClayButton(
                    onClick = onSaveClick,
                    enabled = !isSubmitting,
                    variant = ClayButtonVariant.Primary,
                    cornerRadius = AppCorners.Large,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    BaseIcon(
                        resource = Res.drawable.ic_check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = ClayTheme.colors.onPrimary,
                    )
                    Spacer(Modifier.size(Spacing.Compact))
                    Text(
                        text = stringResource(Res.string.learning_settings_save),
                        style = AppTypography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                        ),
                        color = ClayTheme.colors.onPrimary,
                    )
                }
            }
        }
    }
}

/**
 * Sticky action bar of the detail page:
 * - Before enrollment: estimated duration + "Enroll" button.
 * - After enrollment: enrolled badge + "Reset to defaults (10 words)" button.
 */
@Composable
fun PackageActionBar(
    isEnrolled: Boolean,
    estimatedDays: Int,
    isSubmitting: Boolean,
    onEnroll: () -> Unit,
    onResetToDefault: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ClayCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = AppCorners.XL,
        padding = Spacing.Medium,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Comfortable),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.Tiny),
            ) {
                if (isEnrolled) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(Spacing.Compact),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BaseIcon(
                            resource = Res.drawable.ic_check,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = ClayTheme.colors.secondary,
                        )
                        Text(
                            text = stringResource(Res.string.learning_details_enrolled),
                            style = AppTypography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                            ),
                            color = ClayTheme.colors.textPrimary,
                        )
                    }
                } else {
                    Text(
                        text = stringResource(Res.string.learning_details_plan_days, estimatedDays),
                        style = AppTypography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                        ),
                        color = ClayTheme.colors.primary,
                    )
                    Text(
                        text = stringResource(Res.string.learning_details_price_free),
                        style = AppTypography.bodySmall.copy(fontSize = 9.sp),
                        color = ClayTheme.colors.textSecondary,
                    )
                }
            }

            ClayButton(
                onClick = if (isEnrolled) onResetToDefault else onEnroll,
                enabled = !isSubmitting,
                variant = if (isEnrolled) ClayButtonVariant.Secondary else ClayButtonVariant.Primary,
                cornerRadius = AppCorners.Large,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            ) {
                BaseIcon(
                    resource = if (isEnrolled) Res.drawable.ic_settings else Res.drawable.ic_plus,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = if (isEnrolled) ClayTheme.colors.onSecondary else ClayTheme.colors.onPrimary,
                )
                Spacer(Modifier.size(Spacing.Compact))
                Text(
                    text = stringResource(
                        if (isEnrolled) {
                            Res.string.learning_settings_reset
                        } else {
                            Res.string.learning_details_enroll
                        },
                    ),
                    style = AppTypography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                    ),
                    color = if (isEnrolled) ClayTheme.colors.onSecondary else ClayTheme.colors.onPrimary,
                )
            }
        }
    }
}
