package com.learnian.core.network.notification

import com.learnian.core.network.config.AppConfig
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
private data class RegisterPushDeviceRequest(
    @SerialName("token") val token: String,
    @SerialName("platform") val platform: String,
    @SerialName("device_id") val deviceId: String,
    @SerialName("is_active") val isActive: Boolean,
)

@Serializable
data class PushDeviceDto(
    @SerialName("id") val id: String = "",
    @SerialName("device_id") val deviceId: String? = null,
    @SerialName("platform") val platform: String = "",
    @SerialName("is_active") val isActive: Boolean = false,
    @SerialName("last_seen_at") val lastSeenAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class PushDeviceStatusDto(
    @SerialName("registered") val registered: Boolean = false,
    @SerialName("is_active") val isActive: Boolean = false,
    @SerialName("token_matches") val tokenMatches: Boolean = false,
    @SerialName("last_seen_at") val lastSeenAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
)

/**
 * Backend HTTP contract for device push tokens (`PUT /notifications/devices`,
 * `GET /notifications/devices/status`, and `DELETE /notifications/devices`).
 */
class PushDeviceApi(
    private val client: KtorClientWrapper,
) {
    suspend fun registerDevice(
        token: String,
        deviceId: String,
        isActive: Boolean = true,
    ): kotlin.Result<PushDeviceDto> {
        val clean = token.trim()
        if (clean.length < 10) {
            return kotlin.Result.failure(IllegalArgumentException("Invalid FCM token"))
        }
        return try {
            withTimeout(AppConfig.API_TIMEOUT_MS.milliseconds) {
                networkCall {
                    client.put<PushDeviceDto>(
                        urlString = DEVICES_PATH,
                        body = RegisterPushDeviceRequest(
                            token = clean,
                            platform = currentPlatformName(),
                            deviceId = deviceId,
                            isActive = isActive,
                        ),
                    )
                }
            }
        } catch (timeout: TimeoutCancellationException) {
            kotlin.Result.failure(NetworkCallException("Request timed out", timeout))
        }
    }

    suspend fun getDeviceStatus(
        deviceId: String,
        currentToken: String? = null,
    ): kotlin.Result<PushDeviceStatusDto> {
        return try {
            withTimeout(AppConfig.API_TIMEOUT_MS.milliseconds) {
                networkCall {
                    client.get<PushDeviceStatusDto>(
                        urlString = DEVICE_STATUS_PATH,
                        params = buildMap {
                            put("device_id", deviceId)
                            currentToken?.trim()?.takeIf { it.length >= 10 }?.let {
                                put("token", it)
                            }
                        },
                    )
                }
            }
        } catch (timeout: TimeoutCancellationException) {
            kotlin.Result.failure(NetworkCallException("Request timed out", timeout))
        }
    }

    suspend fun unregisterDevice(token: String): kotlin.Result<Unit> {
        val clean = token.trim()
        if (clean.length < 10) return kotlin.Result.success(Unit)
        return try {
            withTimeout(AppConfig.API_TIMEOUT_MS.milliseconds) {
                networkCall {
                    client.deleteUnit(
                        urlString = DEVICES_PATH,
                        params = mapOf("token" to clean),
                    )
                }
            }
        } catch (timeout: TimeoutCancellationException) {
            kotlin.Result.failure(NetworkCallException("Request timed out", timeout))
        }
    }

    private companion object {
        const val DEVICES_PATH = "notifications/devices"
        const val DEVICE_STATUS_PATH = "notifications/devices/status"
    }
}
