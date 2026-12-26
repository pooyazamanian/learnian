package com.learnian.auth.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.learnian.auth.domain.repository.AuthRepository
import com.learnian.auth.domain.usecase.SendOtpResult
import com.learnian.auth.domain.usecase.SendOtpUseCase
import com.learnian.auth.domain.usecase.VerifyOtpParams
import com.learnian.auth.domain.usecase.VerifyOtpResult
import com.learnian.auth.domain.usecase.VerifyOtpUseCase
import com.learnian.auth.presentation.mvi.AuthEffect
import com.learnian.auth.presentation.mvi.AuthIntent
import com.learnian.auth.presentation.mvi.AuthState
import com.learnian.auth.presentation.mvi.AuthStep
import com.learnian.base.BaseViewModel
import com.learnian.base.UiText
import com.learnian.core.network.util.currentEpochMillis
import com.learnian.core.system.analytics.Analytics
import com.learnian.core.system.analytics.AnalyticsEvent
import com.learnian.core.system.analytics.AnalyticsUserProperty
import com.learnian.core.system.analytics.IdentityHasher
import com.learnian.core.ui.component.toast.ClayToastType
import com.learnian.core.view.resources.Res
import com.learnian.core.view.resources.auth_sso_google
import com.learnian.core.view.resources.auth_success_welcome
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AuthViewModel(
    private val sendOtpUseCase: SendOtpUseCase,
    private val verifyOtpUseCase: VerifyOtpUseCase,
) : BaseViewModel<AuthState, AuthIntent, AuthEffect>(AuthState()) {

    private var countdownJob: Job? = null

    // One verify at a time: typing the last digit auto-submits, and a fast tap
    // on the button can race that auto-submit. The OTP is single-use, so the
    // duplicate would come back `401 code_invalid` and invalidate the session
    // the first request just created.
    private var verifyJob: Job? = null

    override fun onIntent(intent: AuthIntent) {
        when (intent) {
            is AuthIntent.UpdatePhoneNumber -> {
                val cleaned = intent.phone.filter { it.isDigit() || it == '+' }.take(11)
                updateState { copy(phoneNumber = cleaned, errorText = null, errorMessage = null) }
            }
            is AuthIntent.SubmitPhone -> submitPhoneNumber()
            is AuthIntent.UpdateOtp -> {
                val cleaned = intent.otp.filter { it.isDigit() }.take(5)
                updateState { copy(otpCode = cleaned, errorText = null, errorMessage = null) }
                if (cleaned.length == 5) {
                    submitOtpCode()
                }
            }
            is AuthIntent.SubmitOtp -> submitOtpCode()
            is AuthIntent.ResendOtp -> resendOtp()
            is AuthIntent.ChangePhoneNumber -> {
                countdownJob?.cancel()
                updateState { copy(currentStep = AuthStep.PhoneInput, otpCode = "", errorText = null, errorMessage = null) }
            }
            is AuthIntent.UpdatePassword -> updateState { copy(password = intent.password, errorText = null, errorMessage = null) }
            is AuthIntent.SubmitPassword -> submitPassword()
            is AuthIntent.UpdateEmail -> updateState { copy(email = intent.email, errorText = null, errorMessage = null) }
            is AuthIntent.SwitchToEmail -> updateState { copy(currentStep = AuthStep.EmailInput, errorText = null, errorMessage = null) }
            is AuthIntent.SwitchToPhone -> updateState { copy(currentStep = AuthStep.PhoneInput, errorText = null, errorMessage = null) }
            is AuthIntent.SignInWithGoogle -> startSso()
        }
    }

    private fun submitPhoneNumber() {
        if (currentState.isLoading) return
        viewModelScope.launch {
            updateState { copy(isLoading = true, errorText = null, errorMessage = null) }
            when (val result = sendOtpUseCase(currentState.phoneNumber)) {
                is SendOtpResult.Error -> {
                    Analytics.track(AnalyticsEvent.OtpRequestFailed(isResend = false))
                    updateState { copy(isLoading = false, errorText = result.error) }
                    sendEffect(AuthEffect.ShowToast(result.error, ClayToastType.Warning))
                }
                is SendOtpResult.Success -> {
                    Analytics.track(AnalyticsEvent.OtpRequested(isResend = false))
                    updateState {
                        copy(
                            isLoading = false,
                            phoneNumber = result.normalizedPhone,
                            currentStep = AuthStep.OtpVerification(result.normalizedPhone),
                            errorText = null,
                            errorMessage = null,
                        )
                    }
                    startCountdownTimer()
                }
            }
        }
    }

    private fun submitOtpCode() {
        if (currentState.isLoading || verifyJob?.isActive == true) return
        verifyJob = viewModelScope.launch {
            updateState { copy(isLoading = true, errorText = null, errorMessage = null) }
            val params = VerifyOtpParams(
                phoneNumber = currentState.phoneNumber,
                otpCode = currentState.otpCode,
            )
            when (val result = verifyOtpUseCase(params)) {
                is VerifyOtpResult.Error -> {
                    Analytics.track(AnalyticsEvent.AuthFailed(method = "phone_otp"))
                    updateState { copy(isLoading = false, errorText = result.error) }
                    sendEffect(AuthEffect.ShowToast(result.error, ClayToastType.Error))
                }
                is VerifyOtpResult.Success -> {
                    countdownJob?.cancel()
                    val identityHash = IdentityHasher.hashPhone(
                        result.session.phoneNumber.ifBlank { currentState.phoneNumber },
                    )
                    Analytics.setUserId(result.session.userId.ifBlank { identityHash })
                    if (identityHash != null) {
                        Analytics.setUserProperty(AnalyticsUserProperty.IDENTITY_HASH, identityHash)
                    }
                    Analytics.setUserProperty(
                        AnalyticsUserProperty.FIRST_LOGIN_TIME,
                        currentEpochMillis().toString(),
                    )
                    Analytics.track(
                        AnalyticsEvent.FirstLogin(
                            method = "phone_otp",
                            identityHash = identityHash,
                        ),
                    )
                    Analytics.track(AnalyticsEvent.AuthSucceeded(method = "phone_otp"))
                    updateState {
                        copy(
                            isLoading = false,
                            data = result.session,
                            errorText = null,
                            errorMessage = null,
                        )
                    }
                    sendEffect(AuthEffect.ShowToast(UiText.Resource(Res.string.auth_success_welcome), ClayToastType.Success))
                    sendEffect(AuthEffect.NavigateToHome)
                }
            }
        }
    }

    private fun resendOtp() {
        if (!currentState.canResendOtp) return
        if (currentState.isLoading) return
        viewModelScope.launch {
            updateState { copy(isLoading = true, errorText = null, errorMessage = null) }
            when (val result = sendOtpUseCase(currentState.phoneNumber)) {
                is SendOtpResult.Error -> {
                    Analytics.track(AnalyticsEvent.OtpRequestFailed(isResend = true))
                    updateState { copy(isLoading = false, errorText = result.error) }
                    sendEffect(AuthEffect.ShowToast(result.error, ClayToastType.Error))
                }
                is SendOtpResult.Success -> {
                    Analytics.track(AnalyticsEvent.OtpRequested(isResend = true))
                    updateState { copy(isLoading = false, errorText = null, errorMessage = null) }
                    startCountdownTimer()
                }
            }
        }
    }

    private fun submitPassword() {
        // Prepared for future password flow
    }

    private fun startCountdownTimer() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            for (sec in 60 downTo 0) {
                updateState { copy(resendSecondsRemaining = sec) }
                delay(1000)
            }
        }
    }

    // Single sign-on is wired in data/domain, but the UI has no browser surface
    // yet, so the button keeps explaining that instead of starting a dead flow.
    private fun startSso() {
        sendEffect(AuthEffect.ShowToast(UiText.Resource(Res.string.auth_sso_google), ClayToastType.Info))
    }

    override fun onCleared() {
        super.onCleared()
        countdownJob?.cancel()
    }
}
