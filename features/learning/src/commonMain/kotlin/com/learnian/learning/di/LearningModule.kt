package com.learnian.learning.di

import com.learnian.learning.data.remote.LearningApi
import com.learnian.learning.data.remote.LearningRemoteApi
import com.learnian.learning.data.repository.LearningRepositoryImpl
import com.learnian.learning.data.sample.LearningSampleCatalog
import com.learnian.learning.domain.repository.LearningRepository
import com.learnian.learning.domain.usecase.SavePackageStudyPlanUseCase
import com.learnian.learning.presentation.viewmodel.LearningViewModel
import com.learnian.learning.presentation.viewmodel.PackageDetailsViewModel
import com.learnian.learning.presentation.viewmodel.PackageSettingsViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val learningModule = module {

    singleOf(::LearningSampleCatalog)

    // Real backend catalog/plan endpoints. The repository keeps the bundled
    // snapshot as the offline fallback, so the screens stay usable without a server.
    single<LearningApi> { LearningRemoteApi(client = get()) }

    singleOf(::LearningRepositoryImpl) bind LearningRepository::class

    factoryOf(::SavePackageStudyPlanUseCase)

    viewModelOf(::LearningViewModel)
    viewModelOf(::PackageDetailsViewModel)
    viewModelOf(::PackageSettingsViewModel)
}