package com.mns.shelf.data.remote

import android.content.res.AssetManager
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.IOException

class LocalApiInterceptor(
    private val assets: AssetManager,
    private val simulator: NetworkSimulator,
    private val latencyMillis: Long = 700L,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        Thread.sleep(latencyMillis)
        if (simulator.isOffline) throw IOException("Simulated network failure")

        val path = request.url.encodedPath.trim('/')
        val body = runCatching {
            assets.open("api/$path.json").bufferedReader().use { it.readText() }
        }.getOrNull()

        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(if (body != null) HTTP_OK else HTTP_NOT_FOUND)
            .message(if (body != null) "OK" else "Not Found")
            .body((body ?: NOT_FOUND_BODY).toResponseBody(JSON))
            .build()
    }

    private companion object {
        const val HTTP_OK = 200
        const val HTTP_NOT_FOUND = 404
        const val NOT_FOUND_BODY = """{"error":"not_found"}"""
        val JSON = "application/json".toMediaType()
    }
}
