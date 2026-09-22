package com.wetter.ski.core.network

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds the headers the web app's axios instance sends on every request:
 * `token`, `X-Application-ID`, `Accept-Language` (from the current country) and gzip.
 */
class MatlocqHeadersInterceptor(
    private val config: MatlocqConfig,
    private val acceptLanguage: () -> String,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header("token", config.token)
            .header("X-Application-ID", config.applicationId)
            .header("Accept-Language", acceptLanguage())
            .header("Accept-Encoding", "gzip")
            .build()
        return chain.proceed(request)
    }
}
