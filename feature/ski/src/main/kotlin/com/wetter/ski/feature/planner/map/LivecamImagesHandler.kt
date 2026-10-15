package com.wetter.ski.feature.planner.map

import android.webkit.WebResourceResponse
import androidx.webkit.WebViewAssetLoader
import java.io.ByteArrayInputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Serves livecam thumbnails to the map page from its own origin (`/livecam/{id}/{width}_{height}.jpg`). The wetter.com
 * image CDN redirects to a resizer without CORS headers, so the page could not draw the photos into the map itself.
 * Only livecam thumbnails can be fetched this way: the path is checked, the host is fixed.
 */
internal class LivecamImagesHandler : WebViewAssetLoader.PathHandler {
    override fun handle(path: String): WebResourceResponse? {
        val match = PATH.matchEntire(path) ?: return null
        val (id, width, height) = match.destructured
        return runCatching {
            val connection = URL("$THUMBNAILS/$id/${width}_$height.jpg").openConnection() as HttpURLConnection
            connection.connectTimeout = TIMEOUT_MILLIS
            connection.readTimeout = TIMEOUT_MILLIS
            connection.instanceFollowRedirects = true
            val bytes = connection.inputStream.use { it.readBytes() }
            WebResourceResponse("image/jpeg", null, ByteArrayInputStream(bytes))
        }.getOrNull()
    }

    private companion object {
        const val THUMBNAILS = "https://cs3.wettercomassets.com/thumbnails/variants"
        const val TIMEOUT_MILLIS = 8_000
        val PATH = Regex("""([A-Za-z0-9]{6,40})/(\d{2,4})_(\d{2,4})\.jpg""")
    }
}
