package com.learnian.core.network.version

import com.learnian.core.network.config.AppConfig
import com.learnian.core.network.util.BuildInfo
import com.learnian.core.network.util.KtorClientWrapper
import com.learnian.core.network.util.NetworkCallException
import com.learnian.core.network.util.currentPlatformName
import com.learnian.core.network.util.networkCall
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Duration.Companion.milliseconds

@Serializable
data class VersionCheckDto(
    @SerialName("status") val status: String = STATUS_UP_TO_DATE,
    @SerialName("latest_version_name") val latestVersionName: String? = null,
    @SerialName("latest_version_code") val latestVersionCode: Int? = null,
    @SerialName("release_notes") val releaseNotes: String? = null,
    @SerialName("download_url") val downloadUrl: String? = null,
) {
    val isUpdateRequired: Boolean get() = status == STATUS_UPDATE_REQUIRED
    val isUpdateAvailable: Boolean get() = status == STATUS_UPDATE_AVAILABLE
    val hasUpdate: Boolean get() = isUpdateRequired || isUpdateAvailable
}

private const val STATUS_UP_TO_DATE = "up_to_date"
private const val STATUS_UPDATE_AVAILABLE = "update_available"
private const val STATUS_UPDATE_REQUIRED = "update_required"

/**
 * Checks whether the running build is up to date, has an optional update,
 * or has been deprecated (`GET platform/version-check`).
 */
class AppVersionApi(
    private val client: KtorClientWrapper,
    private val buildInfo: BuildInfo,
) {
    suspend fun checkVersion(): kotlin.Result<VersionCheckDto> {
        return try {
            withTimeout(AppConfig.API_TIMEOUT_MS.milliseconds) {
                networkCall {
                    client.get<VersionCheckDto>(
                        urlString = VERSION_CHECK_PATH,
                        params = mapOf(
                            "platform" to currentPlatformName(),
                            "version_code" to buildInfo.versionCode,
                        ),
                    )
                }
            }
        } catch (timeout: TimeoutCancellationException) {
            kotlin.Result.failure(NetworkCallException("Request timed out", timeout))
        }
    }

    private companion object {
        const val VERSION_CHECK_PATH = "platform/version-check"
    }
}
