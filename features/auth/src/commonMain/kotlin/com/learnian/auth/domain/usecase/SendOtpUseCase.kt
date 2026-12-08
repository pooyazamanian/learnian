package com.learnian.auth.domain.usecase

import com.learnian.auth.domain.repository.AuthRepository
import com.learnian.base.BaseUseCase
import com.learnian.base.UiText
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.auth_error_otp_send_failed

sealed interface SendOtpResult {
    data class Success(val normalizedPhone: String) : SendOtpResult
    data class Error(val error: UiText) : SendOtpResult
}

/**
 * Domain UseCase that validates the phone number and triggers OTP dispatch.
 */
class SendOtpUseCase(
    private val authRepository: AuthRepository,
    private val validatePhoneNumberUseCase: ValidatePhoneNumberUseCase,
) : BaseUseCase<String, SendOtpResult> {

    override suspend fun invoke(params: String): SendOtpResult {
        return when (val validation = validatePhoneNumberUseCase(params)) {
            is PhoneValidationResult.Invalid -> {
                SendOtpResult.Error(validation.error)
            }
            is PhoneValidationResult.Valid -> {
                val result = authRepository.sendOtp(validation.normalizedPhone)
                result.fold(
                    onSuccess = { SendOtpResult.Success(validation.normalizedPhone) },
                    // The backend text is not a user-facing message: show a
                    // localized, actionable error instead of the raw exception.
                    onFailure = {
                        SendOtpResult.Error(UiText.Resource(Res.string.auth_error_otp_send_failed))
                    },
                )
            }
        }
    }
}
