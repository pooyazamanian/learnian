# ==============================================================================
# R8 / ProGuard Rules — Learnian (Release)
# ==============================================================================
# Built on `proguard-android-optimize.txt` with R8 full mode enabled.
# All libraries (Compose, Firebase, Ktor, OkHttp, SQLDelight, Koin, AndroidX,
# Glance, Play Services) ship their own consumer R8 rules automatically.
# Only add rules here that are strictly required to prevent runtime crashes,
# preserve Crashlytics de-obfuscation, or keep reflection-free names intact.

# ------------------------------------------------------------------------------
# 1. Crashlytics Stack Traces & Generic Metadata
# ------------------------------------------------------------------------------
-keepattributes SourceFile,LineNumberTable
-keepattributes Signature,InnerClasses,EnclosingMethod
-keepattributes *Annotation*
-renamesourcefileattribute SourceFile

# ------------------------------------------------------------------------------
# 2. Screen Analytics Names (`AppRoute::class.simpleName`)
# ------------------------------------------------------------------------------
# Without this, R8 obfuscates route class names to "a", "b", "c" in Firebase
# Analytics & BigQuery screen_view events.
-keepnames class com.learnian.core.ui.navigation.AppRoute
-keepnames class com.learnian.core.ui.navigation.AppRoute$**

# ------------------------------------------------------------------------------
# 3. Kotlinx Serialization (Exact Official Minimal Rules)
# ------------------------------------------------------------------------------
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault

# Keep serializer companion & generated $$serializer only for @Serializable types
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}
-if @kotlinx.serialization.Serializable class ** {
    static **$* *;
}
-keepclassmembers class <2>$<3> {
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1>$$serializer {
    *** INSTANCE;
}
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}

# Preserve enum values() / valueOf() for @Serializable enums
-if @kotlinx.serialization.Serializable enum **
-keepclassmembers class <1> {
    public static <1>[] values();
    public static <1> valueOf(java.lang.String);
}

# ------------------------------------------------------------------------------
# 4. Kotlin Coroutines & KMP Metadata
# ------------------------------------------------------------------------------
-dontwarn kotlin.jvm.internal.**
-dontwarn kotlinx.coroutines.**

# ------------------------------------------------------------------------------
# 5. Ktor / OkHttp Optional JVM-only References
# ------------------------------------------------------------------------------
-dontwarn io.netty.**
-dontwarn org.slf4j.**
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement

# ------------------------------------------------------------------------------
# 6. WorkManager & Room (pulled in transitively by Glance AppWidget)
# ------------------------------------------------------------------------------
# Room instantiates `*_Impl` classes (such as WorkDatabase_Impl) via reflection.
-keep class * extends androidx.room.RoomDatabase {
    public <init>();
}
-keep class androidx.work.impl.WorkDatabase
-keep class androidx.work.impl.WorkDatabase_Impl {
    public <init>();
}
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class * extends androidx.work.InputMerger {
    public <init>();
}
-keep class * extends androidx.startup.Initializer {
    public <init>();
}

# ------------------------------------------------------------------------------
# 7. AndroidX Security Crypto & Optional Vendor SDK Warnings
# ------------------------------------------------------------------------------
-dontwarn androidx.security.crypto.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**

# ------------------------------------------------------------------------------
# 8. Strip Verbose Debug Logging in Release Builds
# ------------------------------------------------------------------------------
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
}
