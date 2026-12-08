package com.learnian.auth.di

import com.learnian.auth.data.remote.AuthRemoteApi
import com.learnian.auth.data.repository.AuthRepositoryImpl
import com.learnian.auth.domain.repository.AuthRepository
import com.learnian.auth.domain.usecase.RestoreSessionUseCase
import com.learnian.auth.domain.usecase.SendOtpUseCase
import com.learnian.auth.domain.usecase.ValidatePhoneNumberUseCase
import com.learnian.auth.domain.usecase.VerifyOtpUseCase
import com.learnian.auth.presentation.viewmodel.AuthViewModel
import com.learnian.auth.session.SessionRefresher
import com.learnian.core.network.auth.TokenRefresher
import com.learnian.core.network.di.UnauthenticatedClient
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val authModule = module {
    single {
        AuthRemoteApi(
            client = get(),
            refreshClient = get(UnauthenticatedClient),
            tokenStorage = get(),
        )
    }
    singleOf(::AuthRepositoryImpl) bind AuthRepository::class
    singleOf(::ValidatePhoneNumberUseCase)
    singleOf(::SendOtpUseCase)
    singleOf(::VerifyOtpUseCase)
    singleOf(::RestoreSessionUseCase)

    // A 401 on any request asks this to rotate the session.
    single<TokenRefresher> { SessionRefresher(authRepository = { get() }, tokenStorage = get()) }

    viewModelOf(::AuthViewModel)
}