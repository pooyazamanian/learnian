package com.learnian.core.network.performance

import io.ktor.client.plugins.api.Send
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.http.contentLength
import io.ktor.http.contentType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * Provider-agnostic HTTP performance trace handle.
 *
 * Firebase Performance automatically instruments OkHttp (Android) and
 * URLSession (iOS) out of the box. This hook stays a zero-cost no-op unless
 * a custom/alternative telemetry provider (e.g. OpenTelemetry, Sentry, or a
 * self-hosted collector) is registered via [NetworkPerformance.addProvider].
 */
interface HttpTraceHandle {
    fun setResponseCode(code: Int)
    fun setRequestPayloadSize(bytes: Long)
    fun setResponsePayloadSize(bytes: Long)
    fun setResponseContentType(contentType: String?)
    fun stop()
}

interface NetworkPerformanceProvider {
    val id: String
    fun startHttpTrace(url: String, httpMethod: String): HttpTraceHandle?
}

object NetworkPerformance {
    private val providers = MutableStateFlow<List<NetworkPerformanceProvider>>(emptyList())

    fun addProvider(provider: NetworkPerformanceProvider) {
        providers.update { current -> current.filterNot { it.id == provider.id } + provider }
    }

    fun removeProvider(id: String) {
        providers.update { current -> current.filterNot { it.id == id } }
    }

    internal fun startTraces(url: String, httpMethod: String): List<HttpTraceHandle> {
        val active = providers.value
        if (active.isEmpty()) return emptyList()
        return active.mapNotNull { provider ->
            runCatching { provider.startHttpTrace(url, httpMethod) }.getOrNull()
        }
    }
}

/**
 * Ktor plugin measuring request-to-response latency and status codes for any
 * registered [NetworkPerformanceProvider]. Zero overhead when no manual
 * provider is attached (Firebase Performance auto-instruments the engines).
 */
val HttpPerformancePlugin = createClientPlugin("HttpPerformancePlugin") {
    on(Send) { request ->
        val rawUrl = request.url.buildString().substringBefore('?')
        val traces = NetworkPerformance.startTraces(
            url = rawUrl,
            httpMethod = request.method.value,
        )
        if (traces.isEmpty()) {
            return@on proceed(request)
        }

        val reqBytes = request.body.let { body ->
            (body as? io.ktor.http.content.OutgoingContent)?.contentLength
        }
        if (reqBytes != null && reqBytes >= 0L) {
            traces.forEach { runCatching { it.setRequestPayloadSize(reqBytes) } }
        }

        try {
            val call = proceed(request)
            val response = call.response
            val statusCode = response.status.value
            val respBytes = response.contentLength()
            val contentType = response.contentType()?.toString()
            traces.forEach { trace ->
                runCatching {
                    trace.setResponseCode(statusCode)
                    if (respBytes != null && respBytes >= 0L) {
                        trace.setResponsePayloadSize(respBytes)
                    }
                    trace.setResponseContentType(contentType)
                }
            }
            call
        } finally {
            traces.forEach { runCatching { it.stop() } }
        }
    }
}
