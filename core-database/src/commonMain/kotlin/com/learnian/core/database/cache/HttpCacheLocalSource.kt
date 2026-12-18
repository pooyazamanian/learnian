package com.learnian.core.database.cache

import com.learnian.core.database.AppDatabase
import com.learnian.core.database.HttpCache
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * SQLite-backed store for HTTP GET responses (ETag + JSON body) and the
 * last-online epoch timestamp.
 */
class HttpCacheLocalSource(
    private val database: AppDatabase,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {
    suspend fun get(key: String): HttpCache? = withContext(dispatcher) {
        database.httpCacheQueries.selectByKey(key).executeAsOneOrNull()
    }

    suspend fun put(key: String, etag: String?, body: String, updatedAtMs: Long) =
        withContext(dispatcher) {
            database.httpCacheQueries.upsert(key, etag, body, updatedAtMs)
        }

    suspend fun clear() = withContext(dispatcher) {
        database.httpCacheQueries.deleteAll()
    }
}
