package com.learnian.core.network.util

/**
 * Bridges the [Result] returned by [KtorClientWrapper] onto kotlin's result
 * type, so a data source can either take the payload or hand the failure to
 * its repository.
 */
suspend inline fun <T> networkCall(crossinline block: suspend () -> Result<T>): kotlin.Result<T> =
    when (val outcome = block()) {
        is Result.Success -> kotlin.Result.success(outcome.data)
        is Result.Error -> kotlin.Result.failure(outcome.cause ?: NetworkCallException(outcome.message))
        Result.Loading -> kotlin.Result.failure(NetworkCallException("Request is still loading"))
    }

class NetworkCallException(message: String, cause: Throwable? = null) : Exception(message, cause)