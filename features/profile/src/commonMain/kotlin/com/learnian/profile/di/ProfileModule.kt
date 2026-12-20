package com.learnian.profile.di

import com.learnian.profile.data.remote.ProfileRemoteApi
import com.learnian.profile.data.repository.ProfileRepositoryImpl
import com.learnian.profile.domain.repository.ProfileRepository
import com.learnian.profile.domain.usecase.SubmitPromoCodeUseCase
import com.learnian.profile.domain.usecase.UpdateProfileUseCase
import com.learnian.profile.domain.usecase.UpdateStudyReminderUseCase
import com.learnian.profile.presentation.viewmodel.SettingsViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val profileModule = module {
    singleOf(::ProfileRemoteApi)
    singleOf(::ProfileRepositoryImpl) bind ProfileRepository::class

    factoryOf(::UpdateProfileUseCase)
    factoryOf(::SubmitPromoCodeUseCase)
    factoryOf(::UpdateStudyReminderUseCase)

    viewModelOf(::SettingsViewModel)
}
