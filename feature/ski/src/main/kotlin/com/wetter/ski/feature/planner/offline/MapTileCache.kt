package com.wetter.ski.feature.planner.offline

import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import com.wetter.ski.core.host.NetworkStatus
import com.wetter.ski.core.network.CacheableResponseInterceptor
import com.wetter.ski.core.network.OfflineCacheInterceptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * The 3D map's tiles (imagery, terrain) and label fonts on the device. The map page loads them through this cache, so
 * the areas a user saved or looked at still show without a connection; livecam photos share the connections with a
 * short lifetime, as they change all the time.
 */
class MapTileCache(directory: File, network: NetworkStatus) {
    private val tiles: OkHttpClient = OkHttpClient.Builder()
        .cache(Cache(directory, MAX_BYTES))
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor(OfflineCacheInterceptor({ network.online.value }, MAX_STALE_DAYS))
        .addNetworkInterceptor(CacheableResponseInterceptor(TILE_MAX_AGE_SECONDS))
        .build()

    private val photos: OkHttpClient = tiles.newBuilder()
        .apply { networkInterceptors().clear() }
        .addNetworkInterceptor(CacheableResponseInterceptor(PHOTO_MAX_AGE_SECONDS))
        .build()

    /** The map's tile and font requests are answered from here; anything else is left to the WebView (null). */
    fun intercept(request: WebResourceRequest): WebResourceResponse? {
        val url = request.url.toString()
        if (request.method != "GET" || MAP_SERVICES.none(url::startsWith)) return null
        return load(tiles, url)
    }

    /** A livecam photo for the map page (same origin, so no CORS headers needed). */
    fun photo(url: String): WebResourceResponse = load(photos, url)

    /**
     * Stores [urls] on the device, a few at a time; ones already stored are not loaded again.
     * Returns how many are available offline afterwards.
     */
    suspend fun prefetch(urls: Collection<String>): Int = coroutineScope {
        val permits = Semaphore(PARALLEL_DOWNLOADS)
        urls.map { url ->
            async(Dispatchers.IO) {
                permits.withPermit {
                    runCatching {
                        tiles.newCall(Request.Builder().url(url).build()).execute().use { it.isSuccessful }
                    }.getOrDefault(false)
                }
            }
        }.awaitAll().count { it }
    }

    /** Failures are answered too, so the page gives up on a tile at once instead of trying the network itself. */
    private fun load(client: OkHttpClient, url: String): WebResourceResponse {
        val response = try {
            client.newCall(Request.Builder().url(url).build()).execute()
        } catch (_: IOException) {
            null
        }
        return when {
            response == null -> failure(HTTP_UNAVAILABLE)
            !response.isSuccessful -> failure(response.code).also { response.close() }
            else -> {
                val type = response.body.contentType()
                WebResourceResponse(
                    type?.let { "${it.type}/${it.subtype}" } ?: "application/octet-stream",
                    type?.charset()?.name(),
                    HTTP_OK,
                    "OK",
                    CORS,
                    response.body.byteStream(),
                )
            }
        }
    }

    private fun failure(code: Int) =
        WebResourceResponse("text/plain", "utf-8", code, "Unavailable", CORS, ByteArrayInputStream(ByteArray(0)))

    private companion object {
        /** The hosts behind the map's sources in assets/map/app.js (Esri imagery, AWS terrain, MapLibre fonts). */
        val MAP_SERVICES = listOf(
            "https://server.arcgisonline.com/",
            "https://s3.amazonaws.com/elevation-tiles-prod/terrarium/",
            "https://demotiles.maplibre.org/font/",
        )

        /** The page loads tiles with fetch() from its own origin. */
        val CORS = mapOf("Access-Control-Allow-Origin" to "*")
        const val MAX_BYTES = 200L * 1024 * 1024
        const val MAX_STALE_DAYS = 365
        const val TILE_MAX_AGE_SECONDS = 30 * 24 * 60 * 60
        const val PHOTO_MAX_AGE_SECONDS = 10 * 60
        const val TIMEOUT_SECONDS = 15L
        const val PARALLEL_DOWNLOADS = 4
        const val HTTP_OK = 200
        const val HTTP_UNAVAILABLE = 503
    }
}
