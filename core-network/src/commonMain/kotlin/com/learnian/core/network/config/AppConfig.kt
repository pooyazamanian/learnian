package com.learnian.core.network.config

enum class NetworkEnvironment {
    LOCAL,
    TEST,
    FINAL
}

object AppConfig {
    var environment: NetworkEnvironment = NetworkEnvironment.LOCAL

    /**
     * Per-request network budget (ms) applied by the feature data sources via
     * `withTimeout(API_TIMEOUT_MS)` and by the Ktor `HttpTimeout` backstop.
     *
     * 10s gives a slow-but-healthy backend room to answer; when a call truly
     * times out, the repository falls back to the bundled catalog (offline-first
     * by design). Servers should comfortably stay well under this budget
     * (ideally < 2s) so the skeleton loader stays snappy.
     */
    const val API_TIMEOUT_MS = 10_000L

    const val FINAL_URL_API = "https://api.learnian.com/api/"
    const val TEST_URL_API = "https://api-test.learnian.com/api/"

    /**
     * The Android emulator reaches the host machine's loopback at 10.0.2.2,
     * which is where the local Lurnian stack serves the API. A physical device
     * on the same Wi-Fi replaces this with the host's LAN address.
     */
    const val LOCAL_URL_API = "http://10.0.2.2:8000/api/"

    const val BASE_URL_ICON = "https://learnian.com/"
    const val BASE_URL = "https://learnian.com"

    val currentBaseUrl: String
        get() = when (environment) {
            NetworkEnvironment.LOCAL -> LOCAL_URL_API
            NetworkEnvironment.TEST -> TEST_URL_API
            NetworkEnvironment.FINAL -> FINAL_URL_API
        }
}
