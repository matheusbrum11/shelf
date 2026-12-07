package com.mns.shelf.core.observability

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

class ObservabilityInterceptor(private val logger: Logger) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val endpoint = "${request.method} ${request.url.encodedPath}"
        val startedAt = System.nanoTime()
        return try {
            chain.proceed(request).also { response ->
                val elapsed = elapsedMillis(startedAt)
                val level = if (response.isSuccessful) LogLevel.INFO else LogLevel.WARN
                logger.log(level, TAG, "$endpoint -> ${response.code} in ${elapsed}ms")
                logger.event(
                    name = "http_request",
                    attributes = mapOf("endpoint" to endpoint, "status" to response.code, "duration_ms" to elapsed),
                )
            }
        } catch (exception: IOException) {
            logger.warn(TAG, "$endpoint failed after ${elapsedMillis(startedAt)}ms", exception)
            throw exception
        }
    }

    private fun elapsedMillis(startedAt: Long): Long = (System.nanoTime() - startedAt) / NANOS_IN_MILLI

    private companion object {
        const val TAG = "Http"
        const val NANOS_IN_MILLI = 1_000_000L
    }
}
