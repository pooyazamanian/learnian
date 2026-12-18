package com.learnian.profile.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnian.core.ui.component.button.ClayIconButton
import com.learnian.core.ui.component.card.ClayCard
import com.learnian.core.ui.component.chip.ChipIconPosition
import com.learnian.core.ui.component.chip.ClayChipStyle
import com.learnian.core.ui.component.chip.ClayStatusChip
import com.learnian.core.ui.component.icon.BaseIcon
import com.learnian.core.ui.component.image.BaseImage
import com.learnian.core.ui.modifiers.clayRestingFloat
import com.learnian.core.ui.theme.AppCorners
import com.learnian.core.ui.theme.AppTypography
import com.learnian.core.ui.theme.ClayTheme
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.ic_avatar_default
import com.learnian.core.view.resources.ic_edit_pen
import com.learnian.core.view.resources.ic_ribbon_medal
import com.learnian.core.view.resources.profile_edit_avatar_desc
import com.learnian.core.view.resources.profile_level_unset
import com.learnian.core.view.resources.profile_plan_active_format
import com.learnian.core.view.resources.profile_plan_free
import com.learnian.core.view.resources.profile_user_name_guest
import com.learnian.profile.domain.model.UserPlan
import org.jetbrains.compose.resources.stringResource

/**
 * Claymorphic Profile Header Card driven purely by real `GET users/me` data.
 *
 * Displays:
 * - Floating circular avatar + edit button opening profile editor (`PATCH profile/me`)
 * - Display name, optional `@username` / phone subtitle, and optional bio
 * - Real active plan badge (`Free` vs `Plus`)
 * - Real CEFR level badge (or "Level not set" when null)
 */
@Composable
fun ProfileHeaderCard(
    userName: String?,
    userAvatarUrl: String?,
    username: String?,
    phoneNumber: String?,
    bio: String?,
    plan: UserPlan?,
    levelLabel: String?,
    onEditProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val resolvedName = userName?.takeIf { it.isNotBlank() }
        ?: stringResource(Res.string.profile_user_name_guest)

    val subtitle = buildList {
        username?.takeIf { it.isNotBlank() }?.let { add("@$it") }
        phoneNumber?.takeIf { it.isNotBlank() && it != resolvedName }?.let { add(it) }
    }.joinToString(" • ")

    val vocabBg = ClayTheme.colors.primaryContainer
    val vocabBorder = ClayTheme.colors.primary.copy(alpha = 0.3f)
    val vocabText = ClayTheme.colors.primary

    ClayCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = AppCorners.XL,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. Avatar with overlay Edit Button
            Box(
                modifier = Modifier.size(108.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .clayRestingFloat(
                            backgroundColor = ClayTheme.colors.surface,
                            cornerRadius = AppCorners.Pill,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    BaseImage(
                        url = userAvatarUrl,
                        fallbackResource = Res.drawable.ic_avatar_default,
                        contentDescription = resolvedName,
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop,
                    )
                }

                ClayIconButton(
                    onClick = onEditProfileClick,
                    size = 34.dp,
                    cornerRadius = AppCorners.Pill,
                    backgroundColor = ClayTheme.colors.primary,
                    modifier = Modifier.align(Alignment.BottomEnd),
                ) {
                    BaseIcon(
                        resource = Res.drawable.ic_edit_pen,
                        contentDescription = stringResource(Res.string.profile_edit_avatar_desc),
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // 2. Display Name + optional @username / phone + bio
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = resolvedName,
                    style = AppTypography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                    ),
                    color = ClayTheme.colors.textPrimary,
                    textAlign = TextAlign.Center,
                )

                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = AppTypography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = ClayTheme.colors.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                }

                if (!bio.isNullOrBlank()) {
                    Text(
                        text = bio,
                        style = AppTypography.bodySmall,
                        color = ClayTheme.colors.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                }
            }

            // 3. Real Plan Badge (only shown once server plan is loaded)
            if (plan != null) {
                val isPaid = plan.isPaid
                val planText = if (isPaid) {
                    stringResource(Res.string.profile_plan_active_format, plan.name)
                } else {
                    stringResource(Res.string.profile_plan_free)
                }
                ClayStatusChip(
                    text = planText,
                    style = ClayChipStyle.Embossed,
                    textColor = if (isPaid) ClayTheme.colors.secondary else ClayTheme.colors.textSecondary,
                    backgroundColor = if (isPaid) ClayTheme.colors.secondaryContainer else ClayTheme.colors.surfaceSunken,
                    borderColor = if (isPaid) {
                        ClayTheme.colors.secondary.copy(alpha = 0.3f)
                    } else {
                        ClayTheme.colors.textSecondary.copy(alpha = 0.25f)
                    },
                    borderWidth = 1.dp,
                    shadowColor = ClayTheme.colors.shadowOuter,
                    textStyle = AppTypography.bodyMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 7.dp),
                )
            }

            // 4. Real CEFR Level Ribbon Badge
            ClayStatusChip(
                text = levelLabel?.takeIf { it.isNotBlank() }
                    ?: stringResource(Res.string.profile_level_unset),
                style = ClayChipStyle.Embossed,
                icon = {
                    BaseIcon(
                        resource = Res.drawable.ic_ribbon_medal,
                        contentDescription = null,
                        tint = vocabText,
                        modifier = Modifier.size(18.dp),
                    )
                },
                iconPosition = ChipIconPosition.End,
                textColor = vocabText,
                backgroundColor = vocabBg,
                borderColor = vocabBorder,
                borderWidth = 1.dp,
                shadowColor = ClayTheme.colors.shadowOuter,
                textStyle = AppTypography.bodyMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                ),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 7.dp),
            )
        }
    }
}
