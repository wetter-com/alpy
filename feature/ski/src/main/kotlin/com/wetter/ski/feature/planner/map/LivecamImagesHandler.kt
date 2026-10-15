package com.wetter.ski.feature.planner.map

import android.webkit.WebResourceResponse
import androidx.webkit.WebViewAssetLoader
import com.wetter.ski.feature.planner.offline.MapTileCache

/**
 * Serves livecam thumbnails to the map page from its own origin (`/livecam/{id}/{width}_{height}.jpg`). The wetter.com
 * image CDN redirects to a resizer without CORS headers, so the page could not draw the photos into the map itself.
 * Only livecam thumbnails can be fetched this way: the path is checked, the host is fixed.
 */
internal class LivecamImagesHandler(private val cache: MapTileCache) : WebViewAssetLoader.PathHandler {
    override fun handle(path: String): WebResourceResponse? {
        val match = PATH.matchEntire(path) ?: return null
        val (id, width, height) = match.destructured
        return cache.photo("$THUMBNAILS/$id/${width}_$height.jpg")
    }

    private companion object {
        const val THUMBNAILS = "https://cs3.wettercomassets.com/thumbnails/variants"
        val PATH = Regex("""([A-Za-z0-9]{6,40})/(\d{2,4})_(\d{2,4})\.jpg""")
    }
}
