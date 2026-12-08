package com.learnian.core.network.di

import com.learnian.core.network.HttpClientFactory
import com.learnian.core.network.auth.TokenRefresher
import com.learnian.core.network.auth.TokenStorage
import com.learnian.core.network.auth.TokenStorageImpl
import com.learnian.core.network.util.KtorClientWrapper
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** The client whose requests carry their own credential (today: auth/refresh). */
val UnauthenticatedClient = named("unauthenticated")

val coreNetworkModule = module {
    single {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
            prettyPrint = true
            encodeDefaults = true
        }
    }
    single<TokenStorage> { TokenStorageImpl(settingsRepository = get(), json = get()) }

    // The refresher is declared in :features:auth, because refreshing the session
    // is an auth repository call - this module only hands it to the client.
    single { HttpClientFactory(tokenStorage = get(), tokenRefresher = getOrNull()).create() }
    single(UnauthenticatedClient) { HttpClientFactory(tokenStorage = get()).createUnauthenticated() }

    singleOf(::KtorClientWrapper)
    single(UnauthenticatedClient) { KtorClientWrapper(get(UnauthenticatedClient)) }
}