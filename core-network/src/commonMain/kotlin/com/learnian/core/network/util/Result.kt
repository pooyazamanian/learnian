package com.learnian.core.network.util

sealed interface Result<out T> {
    data class Success<out T>(val data: T) : Result<T>
    data class Error(val message: String, val cause: Throwable? = null) : Result<Nothing>
    data object Loading : Result<Nothing>
}

/**
 * A non-2xx answer from the backend. The repository layer reads [statusCode] to
 * tell a rejected credential (`400`/`401`/`422`) apart from a server failure.
 */
class ApiHttpException(
    val statusCode: Int,
    val responseBody: String,
) : Exception("HTTP $statusCode: $responseBody")
