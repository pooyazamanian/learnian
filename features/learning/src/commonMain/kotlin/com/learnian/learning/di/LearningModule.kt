package com.learnian.learning.di

import com.learnian.learning.data.remote.LearningApi
import com.learnian.learning.data.remote.LearningRemoteApi
import com.learnian.learning.data.repository.LearningRepositoryImpl
import com.learnian.learning.domain.repository.LearningRepository
import com.learnian.learning.domain.usecase.GetPackageDetailsUseCase
import com.learnian.learning.domain.usecase.RestorePackageDefaultPlanUseCase
import com.learnian.learning.domain.usecase.SavePackageStudyPlanUseCase
import com.learnian.learning.presentation.viewmodel.LearningViewModel
import com.learnian.learning.presentation.viewmodel.PackageDetailsViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val learningModule = module {
    single<LearningApi> { LearningRemoteApi(client = get()) }
    singleOf(::LearningRepositoryImpl) bind LearningRepository::class

    factoryOf(::GetPackageDetailsUseCase)
    factoryOf(::SavePackageStudyPlanUseCase)
    factoryOf(::RestorePackageDefaultPlanUseCase)

    viewModelOf(::LearningViewModel)
    viewModelOf(::PackageDetailsViewModel)
}
