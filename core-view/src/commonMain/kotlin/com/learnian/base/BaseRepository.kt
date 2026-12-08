package com.learnian.base

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Generic BaseRepository infrastructure abstraction for data resources.
 *
 * Designed as a foundation for future data synchronization capabilities
 * (Memory Registry, Database persistence, Last-Modified DataStore, HTTP 304).
 *
 * @param T The domain/data payload type managed by this repository.
 */
interface BaseRepository<T> {

    /**
     * The unique [ResourceKey] identifying the domain resource owned by this repository
     * (e.g. [ResourceKey]("services"), [ResourceKey]("news")).
     */
    val resourceKey: ResourceKey

    /**
     * Reads a resource through its local cache.
     *
     * Emits what is already stored first, then the server answer only when
     * [save] reports that it actually changed something, and completes either
     * way. The caller never learns where a value came from: a value that is
     * already stored, a server answer that matches it, and a dead network after
     * data has been shown are all silent. A failure only surfaces when there was
     * nothing to emit at all.
     *
     * @param cached Reads the locally stored value, or `null` when nothing is stored.
     * @param fetch Calls the backend.
     * @param save Stores the payload and answers whether the consumer needs it.
     * @param map Maps a payload onto the resource type.
     */
    fun <D> cachedFirst(
        cached: suspend () -> T?,
        fetch: suspend () -> kotlin.Result<D>,
        save: suspend (D) -> Boolean,
        map: (D) -> T,
    ): Flow<T> = flow {
        var emitted = false
        cached()?.let { stored ->
            emitted = true
            emit(stored)
        }

        fetch().fold(
            onSuccess = { payload -> if (save(payload)) emit(map(payload)) },
            onFailure = { error -> if (!emitted) throw error },
        )
    }

    /**
     * Optional extension hook to process, map, or normalize API data before database persistence.
     *
     * Default behavior is identity: value -> value.
     *
     * @param data The raw or incoming data payload.
     * @return The processed data ready for persistence.
     */
    suspend fun processBeforeDatabaseSave(data: T): T = data

    /**
     * Optional extension hook to process or format Last-Modified metadata string before DataStore persistence.
     *
     * Default behavior is identity: value -> value.
     *
     * @param lastModified The raw Last-Modified header or timestamp.
     * @return The processed Last-Modified string ready for persistence.
     */
    suspend fun processBeforeLastModifiedSave(lastModified: String): String = lastModified
}