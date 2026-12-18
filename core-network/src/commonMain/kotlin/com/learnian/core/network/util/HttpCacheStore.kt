package com.learnian.core.network.util

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class CachedResponse(
    val etag: String?,
    val body: String,
    val updatedAtMs: Long = 0L,
)

/**
 * Storage boundary for cached GET responses (`ETag` + JSON body) and the
 * last-online epoch timestamp used by the 30-day offline wipe rule.
 */
interface HttpCacheStore {
    suspend fun get(key: String): CachedResponse?
    suspend fun put(key: String, etag: String?, body: String, updatedAtMs: Long)
    suspend fun getLastOnlineMs(): Long?
    suspend fun setLastOnlineMs(epochMs: Long)
    suspend fun clear()
}

/** Fallback in-memory store when no SQLite store is bound (e.g. unit tests). */
class InMemoryHttpCacheStore : HttpCacheStore {
    private val mutex = Mutex()
    private val entries = mutableMapOf<String, CachedResponse>()
    private var lastOnlineMs: Long? = null

    override suspend fun get(key: String): CachedResponse? = mutex.withLock { entries[key] }

    override suspend fun put(key: String, etag: String?, body: String, updatedAtMs: Long) {
        mutex.withLock { entries[key] = CachedResponse(etag, body, updatedAtMs) }
    }

    override suspend fun getLastOnlineMs(): Long? = mutex.withLock { lastOnlineMs }

    override suspend fun setLastOnlineMs(epochMs: Long) {
        mutex.withLock { lastOnlineMs = epochMs }
    }

    override suspend fun clear() {
        mutex.withLock {
            entries.clear()
            lastOnlineMs = null
        }
    }
}
