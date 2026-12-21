package com.learnian.core.network.notification

import com.learnian.core.datastore.SettingsWrapper
import com.learnian.core.network.auth.TokenStorage
import com.learnian.core.network.util.currentEpochMillis
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.random.Random

data class PushNotificationState(
    val isActiveOnServer: Boolean = false,
    val isBusy: Boolean = false,
    val hasToken: Boolean = false,
    val lastSyncedAtMs: Long? = null,
)

/**
 * Standard FCM token & subscription lifecycle manager:
 *
 * 1. Persists a stable per-install `device_id` so FCM token rotations update
 *    the same server row in-place (never creating orphan tokens).
 * 2. Automatically pushes rotated tokens to the backend immediately on
 *    `onNewToken` (even in background) and re-checks freshness every 30 days.
 * 3. Verifies real server state (`GET /notifications/devices/status`) on app
 *    launch and when opening Settings so the UI switch never lies if FCM
 *    invalidated the token on the server.
 * 4. Only flips the Settings toggle to Active AFTER the backend confirms `200 OK`.
 */
class PushNotificationManager(
    private val api: PushDeviceApi,
    private val settings: SettingsWrapper,
    private val tokenStorage: TokenStorage,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val syncMutex = Mutex()

    private val _state = MutableStateFlow(
        PushNotificationState(
            isActiveOnServer = isUserEnabledLocally() && getLastSyncedToken() != null,
            hasToken = !PushTokenStore.token.value.isNullOrBlank(),
            lastSyncedAtMs = getLastSyncedAtMs(),
        ),
    )
    val state: StateFlow<PushNotificationState> = _state.asStateFlow()

    init {
        PushTokenStore.setTokenListener { newToken ->
            _state.update { it.copy(hasToken = true) }
            scope.launch {
                onTokenRotated(newToken)
            }
        }
    }

    fun getOrCreateDeviceId(): String {
        settings.getString(KEY_DEVICE_ID)?.takeIf { it.length >= 8 }?.let { return it }
        val hexChars = "0123456789abcdef"
        val generated = buildString(32) {
            repeat(32) { append(hexChars[Random.nextInt(hexChars.length)]) }
        }
        settings.saveString(KEY_DEVICE_ID, generated)
        return generated
    }

    /**
     * Called automatically whenever Firebase emits a new or rotated FCM token.
     * Syncs immediately if the user is signed in and notifications are enabled.
     */
    suspend fun onTokenRotated(token: String) {
        syncMutex.withLock {
            if (!isSignedIn()) return
            if (!isUserEnabledLocally()) return
            val lastSynced = getLastSyncedToken()
            val stale = isSyncStale()
            if (token == lastSynced && !stale) return

            val deviceId = getOrCreateDeviceId()
            api.registerDevice(token = token, deviceId = deviceId, isActive = true)
                .onSuccess { dto ->
                    val active = dto.isActive
                    if (active) {
                        saveSyncSuccess(token)
                        PushTokenStore.setBroadcastSubscribed(true)
                    }
                    _state.update {
                        it.copy(
                            isActiveOnServer = active,
                            hasToken = true,
                            lastSyncedAtMs = getLastSyncedAtMs(),
                        )
                    }
                }
        }
    }

    /**
     * Verifies server registration status on app launch or when opening Settings:
     * - If the user wants push enabled and the server is missing or behind the
     *   current FCM token (e.g. rotated offline or expired > 30 days), pushes
     *   the fresh token automatically.
     * - If the server deactivated the exact same token, reflects `isActiveOnServer = false`
     *   in the UI instead of showing a stale "Active" toggle.
     */
    suspend fun verifyAndSyncWithServer() {
        syncMutex.withLock {
            if (!isSignedIn()) return
            val token = PushTokenStore.token.value
            if (token.isNullOrBlank()) {
                PushTokenStore.requestTokenRefresh()
            }
            val activeToken = PushTokenStore.token.value
            val deviceId = getOrCreateDeviceId()
            val userWantsPush = isUserEnabledLocally()

            api.getDeviceStatus(deviceId = deviceId, currentToken = activeToken)
                .onSuccess { status ->
                    when {
                        // Case 1: Server is active, token matches, and within 30-day freshness window
                        status.registered && status.isActive && status.tokenMatches && !isSyncStale() -> {
                            if (activeToken != null) {
                                saveSyncSuccess(activeToken)
                            }
                            setUserEnabledLocally(true)
                            PushTokenStore.setBroadcastSubscribed(true)
                            _state.update {
                                it.copy(
                                    isActiveOnServer = true,
                                    hasToken = activeToken != null,
                                    lastSyncedAtMs = getLastSyncedAtMs(),
                                )
                            }
                        }

                        // Case 2: Server explicitly deactivated the exact current token
                        status.registered && !status.isActive && status.tokenMatches -> {
                            setUserEnabledLocally(false)
                            PushTokenStore.setBroadcastSubscribed(false)
                            _state.update {
                                it.copy(
                                    isActiveOnServer = false,
                                    hasToken = activeToken != null,
                                )
                            }
                        }

                        // Case 3: User wants push enabled, but server is unregistered,
                        // has an older rotated token, or is past the 30-day refresh window
                        userWantsPush && !activeToken.isNullOrBlank() -> {
                            api.registerDevice(
                                token = activeToken,
                                deviceId = deviceId,
                                isActive = true,
                            ).onSuccess { dto ->
                                val active = dto.isActive
                                if (active) {
                                    saveSyncSuccess(activeToken)
                                }
                                PushTokenStore.setBroadcastSubscribed(active)
                                _state.update {
                                    it.copy(
                                        isActiveOnServer = active,
                                        hasToken = true,
                                        lastSyncedAtMs = getLastSyncedAtMs(),
                                    )
                                }
                            }
                        }

                        // Case 4: User has push disabled locally and not active on server
                        else -> {
                            PushTokenStore.setBroadcastSubscribed(false)
                            _state.update {
                                it.copy(
                                    isActiveOnServer = status.registered && status.isActive,
                                    hasToken = activeToken != null,
                                )
                            }
                        }
                    }
                }
        }
    }

    /**
     * Explicit user toggle in Settings. Only updates the active state AFTER the
     * backend confirms the change with `200 OK`.
     */
    suspend fun setPushEnabled(enabled: Boolean): kotlin.Result<Boolean> {
        return syncMutex.withLock {
            _state.update { it.copy(isBusy = true) }
            try {
                if (!isSignedIn()) {
                    return@withLock kotlin.Result.failure(IllegalStateException("Not signed in"))
                }

                var token = PushTokenStore.token.value
                if (token.isNullOrBlank()) {
                    PushTokenStore.requestTokenRefresh()
                    token = withTimeoutOrNull(TOKEN_WAIT_TIMEOUT_MS) {
                        PushTokenStore.token.firstOrNull { !it.isNullOrBlank() }
                    }
                }

                val deviceId = getOrCreateDeviceId()
                if (token.isNullOrBlank()) {
                    if (!enabled) {
                        setUserEnabledLocally(false)
                        PushTokenStore.setBroadcastSubscribed(false)
                        _state.update { it.copy(isActiveOnServer = false, hasToken = false) }
                        return@withLock kotlin.Result.success(false)
                    }
                    return@withLock kotlin.Result.failure(
                        IllegalStateException("FCM token is not available yet"),
                    )
                }

                val result = api.registerDevice(
                    token = token,
                    deviceId = deviceId,
                    isActive = enabled,
                )
                result.fold(
                    onSuccess = { dto ->
                        val confirmedActive = dto.isActive
                        setUserEnabledLocally(confirmedActive)
                        if (confirmedActive) {
                            saveSyncSuccess(token)
                        }
                        PushTokenStore.setBroadcastSubscribed(confirmedActive)
                        _state.update {
                            it.copy(
                                isActiveOnServer = confirmedActive,
                                hasToken = true,
                                lastSyncedAtMs = getLastSyncedAtMs(),
                            )
                        }
                        kotlin.Result.success(confirmedActive)
                    },
                    onFailure = { error ->
                        kotlin.Result.failure(error)
                    },
                )
            } finally {
                _state.update { it.copy(isBusy = false) }
            }
        }
    }

    suspend fun onLogout() {
        syncMutex.withLock {
            val token = PushTokenStore.token.value ?: getLastSyncedToken()
            PushTokenStore.setBroadcastSubscribed(false)
            if (!token.isNullOrBlank()) {
                runCatching { api.unregisterDevice(token) }
            }
            settings.saveString(KEY_LAST_SYNCED_TOKEN, "")
            settings.saveString(KEY_LAST_SYNCED_AT_MS, "0")
            _state.update { it.copy(isActiveOnServer = false, lastSyncedAtMs = null) }
        }
    }

    private suspend fun isSignedIn(): Boolean = tokenStorage.getToken() != null

    private fun isUserEnabledLocally(): Boolean =
        settings.getBoolean(KEY_USER_ENABLED) ?: true

    private fun setUserEnabledLocally(enabled: Boolean) {
        settings.saveBoolean(KEY_USER_ENABLED, enabled)
    }

    private fun getLastSyncedToken(): String? =
        settings.getString(KEY_LAST_SYNCED_TOKEN)?.takeIf { it.length >= 10 }

    private fun getLastSyncedAtMs(): Long? =
        settings.getString(KEY_LAST_SYNCED_AT_MS)?.toLongOrNull()?.takeIf { it > 0L }

    private fun isSyncStale(): Boolean {
        val lastMs = getLastSyncedAtMs() ?: return true
        return (currentEpochMillis() - lastMs) >= TOKEN_REFRESH_INTERVAL_MS
    }

    private fun saveSyncSuccess(token: String) {
        settings.saveString(KEY_LAST_SYNCED_TOKEN, token)
        settings.saveString(KEY_LAST_SYNCED_AT_MS, currentEpochMillis().toString())
    }

    private companion object {
        const val KEY_DEVICE_ID = "push_device_id"
        const val KEY_USER_ENABLED = "push_user_enabled"
        const val KEY_LAST_SYNCED_TOKEN = "push_last_synced_token"
        const val KEY_LAST_SYNCED_AT_MS = "push_last_synced_at_ms"
        const val TOKEN_REFRESH_INTERVAL_MS = 30L * 24 * 60 * 60 * 1000
        const val TOKEN_WAIT_TIMEOUT_MS = 3_000L
    }
}
