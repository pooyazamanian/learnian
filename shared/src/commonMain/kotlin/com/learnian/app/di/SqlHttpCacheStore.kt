package com.learnian.app.di

import com.learnian.core.database.cache.HttpCacheLocalSource
import com.learnian.core.network.util.CachedResponse
import com.learnian.core.network.util.HttpCacheStore

/**
 * Adapts SQLDelight [HttpCacheLocalSource] to the [HttpCacheStore] boundary
 * without creating a direct dependency from `:core-network` to `:core-database`.
 */
internal class SqlHttpCacheStore(
    private val localSource: HttpCacheLocalSource,
) : HttpCacheStore {

    override suspend fun get(key: String): CachedResponse? {
        val row = localSource.get(key) ?: return null
        return CachedResponse(etag = row.etag, body = row.body, updatedAtMs = row.updated_at)
    }

    override suspend fun put(key: String, etag: String?, body: String, updatedAtMs: Long) {
        localSource.put(key = key, etag = etag, body = body, updatedAtMs = updatedAtMs)
    }

    override suspend fun getLastOnlineMs(): Long? =
        localSource.get(LAST_ONLINE_KEY)?.updated_at

    override suspend fun setLastOnlineMs(epochMs: Long) {
        localSource.put(key = LAST_ONLINE_KEY, etag = null, body = "", updatedAtMs = epochMs)
    }

    override suspend fun clear() {
        localSource.clear()
    }

    private companion object {
        const val LAST_ONLINE_KEY = "__meta_last_online__"
    }
}
