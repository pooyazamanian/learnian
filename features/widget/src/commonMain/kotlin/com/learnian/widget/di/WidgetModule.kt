package com.learnian.widget.di

import com.learnian.core.system.widget.WidgetSnapshotUpdater
import com.learnian.widget.data.MultiplatformWidgetSnapshotUpdater
import com.learnian.widget.data.repository.WidgetRepositoryImpl
import com.learnian.widget.domain.repository.WidgetRepository
import com.learnian.widget.domain.usecase.ResolveWidgetDisplayUseCase
import com.learnian.widget.presentation.viewmodel.WidgetViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val widgetModule: Module = module {
    singleOf(::WidgetRepositoryImpl) bind WidgetRepository::class
    singleOf(::MultiplatformWidgetSnapshotUpdater) bind WidgetSnapshotUpdater::class
    factoryOf(::ResolveWidgetDisplayUseCase)
    viewModelOf(::WidgetViewModel)
}
