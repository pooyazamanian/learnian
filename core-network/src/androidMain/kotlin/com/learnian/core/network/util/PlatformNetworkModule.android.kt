package com.learnian.core.network.util

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformNetworkModule: Module = module {
    single {
        val context: Context = get()
        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(0L),
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            packageInfo.versionCode.toLong()
        }
        BuildInfo(
            versionName = packageInfo.versionName ?: "",
            versionCode = versionCode,
        )
    }
}
