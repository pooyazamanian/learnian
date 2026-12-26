import com.android.build.api.variant.FilterConfiguration
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.googleServices)
    alias(libs.plugins.firebaseCrashlytics)
    alias(libs.plugins.firebasePerf)
}

/**
 * Single logical release number shared across stores and ABIs.
 * Increment ONLY this value for a new release (e.g. 1 -> 2 -> 3).
 *
 * APK versionCode formula: baseVersionCode * 10 + abiOffset
 *   universal   = base * 10 + 0  (e.g. 10, 20, 30)
 *   armeabi-v7a = base * 10 + 1  (e.g. 11, 21, 31)
 *   arm64-v8a   = base * 10 + 2  (e.g. 12, 22, 32)
 *
 * Ordering guarantees 64-bit devices pick ARM64 over ARM32, 32-bit devices
 * stay on ARM32 without seeing a fake update for ARM64, and backend
 * `platform/version-check` always receives the logical `baseVersionCode`.
 */
val baseVersionCode = 1
val baseVersionName = "1.0.0"
val abiVersionOffsets = mapOf(
    "armeabi-v7a" to 1,
    "arm64-v8a" to 2,
)

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}
dependencies {
    implementation(project(":core-view"))
    implementation(project(":core-system"))
    implementation(project(":shared"))

    implementation(libs.koin.core)
    implementation(libs.koin.android)

    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.compose)

    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.perf)
}

android {
    namespace = "com.learnian.app"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.lurnian.app"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = baseVersionCode * 10
        versionName = baseVersionName
        buildConfigField("int", "BASE_VERSION_CODE", "$baseVersionCode")
        manifestPlaceholders["baseVersionCode"] = baseVersionCode.toString()
    }
    flavorDimensions += "store"
    productFlavors {
        create("bazaar") {
            dimension = "store"
            buildConfigField("String", "STORE_CHANNEL", "\"bazaar\"")
            manifestPlaceholders["storeChannel"] = "bazaar"
        }
        create("myket") {
            dimension = "store"
            buildConfigField("String", "STORE_CHANNEL", "\"myket\"")
            manifestPlaceholders["storeChannel"] = "myket"
        }
        create("play") {
            dimension = "store"
            buildConfigField("String", "STORE_CHANNEL", "\"play\"")
            manifestPlaceholders["storeChannel"] = "play"
        }
        create("direct") {
            dimension = "store"
            buildConfigField("String", "STORE_CHANNEL", "\"direct\"")
            manifestPlaceholders["storeChannel"] = "direct"
        }
    }
    splits {
        abi {
            isEnable = true
            reset()
            include("armeabi-v7a", "arm64-v8a")
            isUniversalApk = true
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
        jniLibs {
            // Keep universal APK strictly ARM32 + ARM64 (exclude Intel x86/x86_64).
            excludes += listOf("lib/x86/**", "lib/x86_64/**")
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            val abiName = output.filters
                .find { it.filterType == FilterConfiguration.FilterType.ABI }
                ?.identifier
            val offset = abiVersionOffsets[abiName] ?: 0
            output.versionCode.set(baseVersionCode * 10 + offset)
        }
    }
}
