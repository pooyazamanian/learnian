package com.learnian.core.network.util

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess

class KtorClientWrapper(val client: HttpClient) {

    suspend inline fun <reified T> get(
        urlString: String,
        params: Map<String, Any?> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): Result<T> = safeApiCall {
        client.get(urlString) {
            headers {
                headers.forEach { (key, value) -> append(key, value) }
            }
            params.forEach { (key, value) ->
                value?.let { parameter(key, it) }
            }
        }.answeredBody()
    }

    suspend inline fun <reified T> post(
        urlString: String,
        body: Any? = null,
        params: Map<String, Any?> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): Result<T> = safeApiCall {
        client.post(urlString) {
            contentType(ContentType.Application.Json)
            headers {
                headers.forEach { (key, value) -> append(key, value) }
            }
            params.forEach { (key, value) ->
                value?.let { parameter(key, it) }
            }
            body?.let { setBody(it) }
        }.answeredBody()
    }

    suspend inline fun <reified T> put(
        urlString: String,
        body: Any? = null,
        params: Map<String, Any?> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): Result<T> = safeApiCall {
        client.put(urlString) {
            contentType(ContentType.Application.Json)
            headers {
                headers.forEach { (key, value) -> append(key, value) }
            }
            params.forEach { (key, value) ->
                value?.let { parameter(key, it) }
            }
            body?.let { setBody(it) }
        }.answeredBody()
    }

    suspend inline fun <reified T> patch(
        urlString: String,
        body: Any? = null,
        params: Map<String, Any?> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): Result<T> = safeApiCall {
        client.patch(urlString) {
            contentType(ContentType.Application.Json)
            headers {
                headers.forEach { (key, value) -> append(key, value) }
            }
            params.forEach { (key, value) ->
                value?.let { parameter(key, it) }
            }
            body?.let { setBody(it) }
        }.answeredBody()
    }

    suspend inline fun <reified T> delete(
        urlString: String,
        params: Map<String, Any?> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): Result<T> = safeApiCall {
        client.delete(urlString) {
            headers {
                headers.forEach { (key, value) -> append(key, value) }
            }
            params.forEach { (key, value) ->
                value?.let { parameter(key, it) }
            }
        }.answeredBody()
    }

    /**
     * Body-less write variants: any `2xx` — including `204 No Content` — is a
     * success. The body is never read, so an empty write response can never
     * fail with a deserialization error and surface a false "save failed".
     *
     * Write endpoints (FSRS rating, bookmark, study plan, quiz answers) must
     * use these instead of the typed variants. Only reads may use typed calls.
     */
    suspend fun postUnit(
        urlString: String,
        body: Any? = null,
        params: Map<String, Any?> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): Result<Unit> = safeApiCall {
        val response = client.post(urlString) {
            contentType(ContentType.Application.Json)
            headers {
                headers.forEach { (key, value) -> append(key, value) }
            }
            params.forEach { (key, value) ->
                value?.let { parameter(key, it) }
            }
            body?.let { setBody(it) }
        }
        response.require2xx()
        Unit
    }

    suspend fun putUnit(
        urlString: String,
        body: Any? = null,
        params: Map<String, Any?> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): Result<Unit> = safeApiCall {
        val response = client.put(urlString) {
            contentType(ContentType.Application.Json)
            headers {
                headers.forEach { (key, value) -> append(key, value) }
            }
            params.forEach { (key, value) ->
                value?.let { parameter(key, it) }
            }
            body?.let { setBody(it) }
        }
        response.require2xx()
        Unit
    }

    suspend fun deleteUnit(
        urlString: String,
        params: Map<String, Any?> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): Result<Unit> = safeApiCall {
        val response = client.delete(urlString) {
            headers {
                headers.forEach { (key, value) -> append(key, value) }
            }
            params.forEach { (key, value) ->
                value?.let { parameter(key, it) }
            }
        }
        response.require2xx()
        Unit
    }

    /**
     * Reads the body only after the status is known to be `2xx`, so a rejected
     * call reports [ApiHttpException] (status and body) instead of a parse error.
     */
    @PublishedApi
    internal suspend inline fun <reified T> HttpResponse.answeredBody(): T {
        require2xx()
        return body()
    }

    @PublishedApi
    internal suspend fun HttpResponse.require2xx() {
        if (!status.isSuccess()) {
            throw ApiHttpException(statusCode = status.value, responseBody = bodyAsText())
        }
    }

    suspend inline fun <T> safeApiCall(block: () -> T): Result<T> {
        return try {
            Result.Success(block())
        } catch (e: Exception) {
            Result.Error(e.message ?: "An unexpected error occurred", e)
        }
    }
}
