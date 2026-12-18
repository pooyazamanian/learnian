package com.learnian.profile.domain.usecase

import com.learnian.base.BaseUseCase
import com.learnian.profile.domain.repository.ProfileRepository

/**
 * Validates and submits either a discount code (`POST billing/discounts/redeem`)
 * or a referral code (`POST billing/referrals/apply`).
 */
class SubmitPromoCodeUseCase(
    private val repository: ProfileRepository,
) : BaseUseCase<SubmitPromoCodeUseCase.Params, Result<Unit>> {

    enum class Kind {
        DISCOUNT,
        REFERRAL,
    }

    data class Params(
        val code: String,
        val kind: Kind,
    )

    override suspend fun invoke(params: Params): Result<Unit> {
        val normalized = params.code.trim()
        if (normalized.isEmpty()) {
            return Result.failure(IllegalArgumentException("Code cannot be blank"))
        }
        return when (params.kind) {
            Kind.DISCOUNT -> repository.redeemDiscount(normalized)
            Kind.REFERRAL -> repository.applyReferral(normalized)
        }
    }
}
