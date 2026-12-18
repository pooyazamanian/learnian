package com.learnian.core.network.util

import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSBundle

actual val platformNetworkModule: Module = module {
    single {
        val info = NSBundle.mainBundle.infoDictionary
        val versionName = (info?.get("CFBundleShortVersionString") as? String).orEmpty()
        val versionCode = (info?.get("CFBundleVersion") as? String)?.toLongOrNull() ?: 0L
        BuildInfo(
            versionName = versionName,
            versionCode = versionCode,
        )
    }
}
