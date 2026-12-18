package com.learnian.profile.data.remote

import com.learnian.core.network.config.AppConfig
import com.learnian.core.network.util.KtorClientWrapper
import com.learnian.core.network.util.NetworkCallException
import com.learnian.core.network.util.networkCall
import com.learnian.profile.data.dto.ProfileDto
import com.learnian.profile.data.dto.PromoCodeRequestDto
import com.learnian.profile.data.dto.ReferralSummaryDto
import com.learnian.profile.data.dto.UserMeDto
import com.learnian.profile.domain.model.ProfilePatch
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.time.Duration.Companion.milliseconds

/**
 * Remote data source for the profile, account and billing promotion endpoints.
 *
 * Endpoints (relative to [AppConfig.currentBaseUrl]):
 * - `GET users/me` -> account, profile, CEFR level and effective plan
 * - `PATCH profile/me` -> update display name, username, bio, CEFR level
 * - `GET billing/me/referral` -> caller's own referral code and rewards
 * - `POST billing/discounts/redeem` -> redeem a discount/bonus-days code
 * - `POST billing/referrals/apply` -> apply a friend's referral code
 */
class ProfileRemoteApi(
    private val client: KtorClientWrapper,
) {

    suspend fun fetchUserMe(): kotlin.Result<UserMeDto> = timed {
        networkCall { client.get<UserMeDto>(urlString = USERS_ME_PATH) }
    }

    suspend fun updateProfile(patch: ProfilePatch): kotlin.Result<ProfileDto> = timed {
        val body = buildJsonObject {
            patch.displayName?.trim()?.takeIf { it.isNotEmpty() }?.let { put("display_name", it) }
            patch.username?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }?.let { put("username", it) }
            patch.bio?.trim()?.let { put("bio", it) }
            patch.cefrLevel?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }?.let { put("cefr_level", it) }
        }
        networkCall { client.patch<ProfileDto>(urlString = PROFILE_ME_PATH, body = body) }
    }

    suspend fun fetchMyReferral(): kotlin.Result<ReferralSummaryDto> = timed {
        networkCall { client.get<ReferralSummaryDto>(urlString = BILLING_REFERRAL_PATH) }
    }

    suspend fun redeemDiscount(code: String): kotlin.Result<Unit> = timed {
        networkCall {
            client.postUnit(
                urlString = BILLING_DISCOUNT_REDEEM_PATH,
                body = PromoCodeRequestDto(code = code.trim()),
            )
        }
    }

    suspend fun applyReferral(code: String): kotlin.Result<Unit> = timed {
        networkCall {
            client.postUnit(
                urlString = BILLING_REFERRAL_APPLY_PATH,
                body = PromoCodeRequestDto(code = code.trim()),
            )
        }
    }

    private suspend inline fun <T> timed(crossinline block: suspend () -> kotlin.Result<T>): kotlin.Result<T> {
        return try {
            withTimeout(AppConfig.API_TIMEOUT_MS.milliseconds) { block() }
        } catch (timeout: TimeoutCancellationException) {
            kotlin.Result.failure(NetworkCallException("Request timed out", timeout))
        }
    }

    private companion object {
        const val USERS_ME_PATH = "users/me"
        const val PROFILE_ME_PATH = "profile/me"
        const val BILLING_REFERRAL_PATH = "billing/me/referral"
        const val BILLING_DISCOUNT_REDEEM_PATH = "billing/discounts/redeem"
        const val BILLING_REFERRAL_APPLY_PATH = "billing/referrals/apply"
    }
}
