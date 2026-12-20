package com.learnian.app.di

import android.content.Context
import com.learnian.core.database.DatabaseDriverFactory
import com.learnian.widget.platform.WidgetPlatformBridge
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModules: List<Module> = listOf(
    module {
        // `androidContext(...)` in `MainApplication` registers this Context.
        single { DatabaseDriverFactory(context = get<Context>()) }
        single { WidgetPlatformBridge(context = get<Context>()) }
    },
)