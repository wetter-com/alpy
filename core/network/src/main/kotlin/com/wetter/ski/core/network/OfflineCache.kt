package com.wetter.ski.core.network

import okhttp3.CacheControl
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Disk cache for HTTP responses, so the places a user saved still have data on the mountain without a connection.
 * [maxAgeSeconds]: how long an answer is reused online when the server does not say; [maxStaleDays]: how old an
 * answer may be when there is no connection.
 */
data class HttpCacheConfig(
    val directory: File,
    val maxBytes: Long = DEFAULT_CACHE_BYTES,
    val maxAgeSeconds: Int = DEFAULT_MAX_AGE_SECONDS,
    val maxStaleDays: Int = DEFAULT_MAX_STALE_DAYS,
)

/**
 * Application interceptor for GET requests. Offline the cached answer comes first (the network is only tried when
 * nothing is cached, in case the connectivity report is wrong); online a request that fails on the way, as on a weak
 * signal in a ski area, falls back to the cached answer.
 */
class OfflineCacheInterceptor(
    private val isOnline: () -> Boolean,
    maxStaleDays: Int = DEFAULT_MAX_STALE_DAYS,
) : Interceptor {
    private val fromCache = CacheControl.Builder().onlyIfCached().maxStale(maxStaleDays, TimeUnit.DAYS).build()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        return when {
            request.method != "GET" -> chain.proceed(request)
            isOnline() -> networkOrCached(chain, request)
            else -> cached(chain, request) ?: chain.proceed(request)
        }
    }

    private fun networkOrCached(chain: Interceptor.Chain, request: Request): Response = try {
        chain.proceed(request)
    } catch (failure: IOException) {
        cached(chain, request) ?: throw failure
    }

    /** The stored answer, or null when there is none. */
    private fun cached(chain: Interceptor.Chain, request: Request): Response? {
        val response = chain.proceed(request.newBuilder().cacheControl(fromCache).build())
        return response.takeIf { it.isSuccessful } ?: run {
            response.close()
            null
        }
    }
}

/**
 * Network interceptor: successful GET answers the server marks as not storable, or without a lifetime, are stored for
 * [maxAgeSeconds]. Answers with their own lifetime keep it.
 */
class CacheableResponseInterceptor(private val maxAgeSeconds: Int = DEFAULT_MAX_AGE_SECONDS) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        val keep = chain.request().method != "GET" || !response.isSuccessful || response.cacheControl.hasLifetime()
        return if (keep) {
            response
        } else {
            response.newBuilder()
                .removeHeader("Pragma")
                .removeHeader("Expires")
                .header("Cache-Control", "public, max-age=$maxAgeSeconds")
                .build()
        }
    }
}

private fun CacheControl.hasLifetime() = !noStore && !noCache && maxAgeSeconds > 0

private const val DEFAULT_CACHE_BYTES = 20L * 1024 * 1024
private const val DEFAULT_MAX_AGE_SECONDS = 5 * 60
private const val DEFAULT_MAX_STALE_DAYS = 14
