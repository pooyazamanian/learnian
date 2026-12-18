package com.learnian.app.di

import com.learnian.core.database.DatabaseDriverFactory
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModules: List<Module> = listOf(
    module { single { DatabaseDriverFactory() } },
)