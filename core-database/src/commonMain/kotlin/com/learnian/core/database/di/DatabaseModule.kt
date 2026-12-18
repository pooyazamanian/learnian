package com.learnian.core.database.di

import com.learnian.core.database.AppDatabase
import com.learnian.core.database.DatabaseDriverFactory
import com.learnian.core.database.cache.HttpCacheLocalSource
import com.learnian.core.database.me.MeLocalSource
import org.koin.dsl.module

val coreDatabaseModule = module {
    single { AppDatabase(get<DatabaseDriverFactory>().createDriver()) }
    single { MeLocalSource(get()) }
    single { HttpCacheLocalSource(get()) }
}
