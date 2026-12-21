package com.learnian.core.network.di

import com.learnian.core.network.HttpClientFactory
import com.learnian.core.network.auth.TokenStorage
import com.learnian.core.network.auth.TokenStorageImpl
import com.learnian.core.network.notification.PushDeviceApi
import com.learnian.core.network.notification.PushNotificationManager
import com.learnian.core.network.util.HttpCacheStore
import com.learnian.core.network.util.InMemoryHttpCacheStore
import com.learnian.core.network.util.KtorClientWrapper
import com.learnian.core.network.util.RequestLanguageProvider
import com.learnian.core.network.util.platformNetworkModule
import com.learnian.core.network.version.AppVersionApi
import kotlinx.serialization.json.Json
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** The client whose requests carry their own credential (today: auth/refresh). */
val UnauthenticatedClient = named("unauthenticated")

val coreNetworkModule = module {
    includes(platformNetworkModule)

    single {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
            prettyPrint = true
            encodeDefaults = true
        }
    }
    single<TokenStorage> { TokenStorageImpl(settingsRepository = get(), json = get()) }
    single<HttpCacheStore> { InMemoryHttpCacheStore() }
    single { RequestLanguageProvider(settings = get()) }

    single {
        HttpClientFactory(
            tokenStorage = get(),
            tokenRefresher = getOrNull(),
            buildInfo = getOrNull(),
            languageProvider = get(),
        ).create()
    }
    single(UnauthenticatedClient) {
        HttpClientFactory(
            tokenStorage = get(),
            buildInfo = getOrNull(),
            languageProvider = get(),
        ).createUnauthenticated()
    }

    single {
        KtorClientWrapper(
            client = get(),
            cacheStore = get(),
            languageProvider = get(),
        )
    }
    single(UnauthenticatedClient) {
        KtorClientWrapper(
            client = get(UnauthenticatedClient),
            languageProvider = get(),
        )
    }
    single { AppVersionApi(client = get(UnauthenticatedClient), buildInfo = get()) }
    single { PushDeviceApi(client = get()) }
    single {
        PushNotificationManager(
            api = get(),
            settings = get(),
            tokenStorage = get(),
        )
    }
}
