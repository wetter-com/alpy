package com.wetter.ski.feature.planner.map

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.webkit.WebViewAssetLoader
import com.wetter.ski.feature.planner.offline.MapTileCache
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Events from the web map (`assets/map/app.js`, embedded mode). */
/** A captured map view (`snapshot()` in the page). */
@Serializable
data class MapSnapshot(val image: String, val area: String? = null)

@Serializable
data class MapLivecam(
    val id: String,
    val title: String,
    val lat: Double,
    val lng: Double,
    val elevation: Int? = null,
    val image: String,
    val preview: String,
    val demo: Boolean = false,
    val imageFrom: String? = null,
)

@Serializable
data class MapFeature(
    val kind: String,
    val id: Long,
    val name: String? = null,
    val liftType: String? = null,
    val liftTypeLabel: String? = null,
    val difficulty: String? = null,
    val difficultyLabel: String? = null,
    val length: Int = 0,
    val drop: Int? = null,
    val top: Int? = null,
    val bottom: Int? = null,
    val capacity: Int? = null,
)

@Serializable
data class MapClouds(
    val hour: Int,
    val clock: String = "",
    val eighths: Int = 0,
    val windDir: String = "",
    val windSpeed: Int = 0,
    val windUnit: String = "km/h",
    val text: String? = null,
    val maxHour: Int = 12,
)

@Serializable
data class MapArea(val area: String, val name: String, val pistes: Int, val lifts: Int, val livecams: Int)

@Serializable
data class MapLift(
    val id: Long,
    val name: String? = null,
    val liftType: String? = null,
    val liftTypeLabel: String? = null,
    val length: Int = 0
)

/**
 * Two-way bridge to the bundled 3D map. Kotlin → JS via [WebView.evaluateJavascript] on `window.skiMap`;
 * JS → Kotlin via this [JavascriptInterface] (exposed as `window.SkiNative`).
 */
@Suppress("TooManyFunctions")
class MapBridge {
    private val main = Handler(Looper.getMainLooper())
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    var ready by mutableStateOf(false)
    var area by mutableStateOf<MapArea?>(null)
    var clouds by mutableStateOf<MapClouds?>(null)
    var livecam by mutableStateOf<MapLivecam?>(null)
    var feature by mutableStateOf<MapFeature?>(null)
    var riding by mutableStateOf(false)
    var webView: WebView? = null

    // View state lives here, with the WebView's lifetime: the switches then always match what the page shows,
    // also after tab switches (a remembered value in the tab would reset while the page keeps its state).
    /** Resort picked in the chips or requested by "Open 3D map"; null = the trip's resort. */
    var selectedId by mutableStateOf<String?>(null)

    /** Resort the camera was last sent to; coming back to the tab must not undo the user's pan and zoom. */
    var focusedId: String? = null
    var is3d by mutableStateOf(true)
    val layers = mutableStateMapOf(
        "pistes" to true,
        "lifts" to true,
        "peaks" to true,
        "livecams" to true,
        "clouds" to true,
    )

    /** Receives the JPEG (Base64) of `snapshot()`; set by the map widget set-up. */
    var onSnapshot: ((String) -> Unit)? = null

    /** Destroys the page (consent withdrawn, or the main screen is gone); the next visit loads it again. */
    /** Bumped when the page is dropped, so the map screen creates a new WebView. */
    var generation by mutableIntStateOf(0)
        private set

    fun release() {
        webView?.let { (it.parent as? ViewGroup)?.removeView(it) }
        webView?.destroy()
        if (webView != null) generation++
        webView = null
        ready = false
        area = null
        clouds = null
        livecam = null
        feature = null
        riding = false
        focusedId = null
    }

    /** "Open 3D map" for a resort: always re-centres, even on the resort already selected. */
    fun requestFocus(resortId: String) {
        selectedId = resortId
        focusedId = null
    }

    @JavascriptInterface fun onReady(ignored: String) = main.post { ready = true }

    @JavascriptInterface fun onSnapshot(payload: String) = main.post {
        decode<MapSnapshot>(payload)?.let { onSnapshot?.invoke(it.image) }
    }

    @JavascriptInterface fun onAreaChanged(payload: String) = main.post { decode<MapArea>(payload)?.let { area = it } }

    @JavascriptInterface fun onCloudsChanged(payload: String) = main.post {
        decode<MapClouds>(payload)?.let { clouds = it }
    }

    @JavascriptInterface fun onLivecamSelected(payload: String) = main.post {
        decode<MapLivecam>(payload)?.let {
            feature = null
            livecam = it
        }
    }

    @JavascriptInterface fun onFeatureSelected(payload: String) = main.post {
        decode<MapFeature>(payload)?.let {
            livecam = null
            feature = it
        }
    }

    @JavascriptInterface fun onDismiss(ignored: String) = main.post {
        livecam = null
        feature = null
    }

    @JavascriptInterface fun onRideChanged(payload: String) = main.post { riding = payload.contains("\"riding\":true") }

    /** A malformed event from the page is logged and dropped instead of crashing the app. */
    private inline fun <reified T> decode(payload: String): T? =
        runCatching {
            json.decodeFromString<T>(payload)
        }.onFailure { Log.w("SkiMap", "Bad map event: $payload", it) }.getOrNull()

    fun call(js: String) { webView?.evaluateJavascript("window.skiMap && window.skiMap.$js", null) }

    fun lifts(onResult: (List<MapLift>) -> Unit) {
        webView?.evaluateJavascript("window.skiMap ? window.skiMap.lifts() : '[]'") { raw ->
            // evaluateJavascript returns a JSON-encoded string of the JSON string
            val inner = runCatching { json.decodeFromString<String>(raw) }.getOrDefault("[]")
            onResult(runCatching { json.decodeFromString<List<MapLift>>(inner) }.getOrDefault(emptyList()))
        }
    }

    companion object {
        const val ASSET_HOST = "appassets.androidplatform.net"

        /** [snapshot]: the page for the widget set-up, whose frames can be captured. */
        fun url(area: String, lng: Double?, lat: Double?, zoom: Double?, snapshot: Boolean = false) = buildString {
            append("https://$ASSET_HOST/assets/map/index.html?embedded=1&area=$area")
            if (lng != null && lat != null) append("&focus=$lng,$lat,${zoom ?: DEFAULT_FOCUS_ZOOM}")
            if (snapshot) append("&snapshot=1")
        }

        /** [tiles]: the map's tiles, fonts and livecam photos load through the offline cache. */
        @SuppressLint("SetJavaScriptEnabled")
        fun createWebView(context: Context, bridge: MapBridge, tiles: MapTileCache): WebView {
            val loader = WebViewAssetLoader.Builder().setDomain(ASSET_HOST)
                .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
                .addPathHandler("/livecam/", LivecamImagesHandler(tiles)).build()
            return WebView(context).apply {
                // MATCH_PARENT matters: with the default wrap_content height the page's viewport is 0 px high
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                setBackgroundColor(MAP_LOADING_BACKGROUND)
                addJavascriptInterface(bridge, "SkiNative")
                webChromeClient = object : android.webkit.WebChromeClient() {
                    override fun onConsoleMessage(message: android.webkit.ConsoleMessage): Boolean {
                        android.util.Log.d(
                            "SkiMap",
                            "${message.messageLevel()} ${message.message()} " +
                                "(${message.sourceId()}:${message.lineNumber()})",
                        )
                        return true
                    }
                }
                if (context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0) {
                    WebView.setWebContentsDebuggingEnabled(true)
                }
                webViewClient = MapWebViewClient(loader, tiles, bridge)
                bridge.webView = this
            }
        }
    }
}

private const val DEFAULT_FOCUS_ZOOM = 13.0

/** Light sky blue behind the map while its tiles load (#DDEBFA). */
private const val MAP_LOADING_BACKGROUND = 0xFFDDEBFA.toInt()

/**
 * Serves the bundled map from the assets and its tiles from the offline cache; a crashed or killed renderer drops the
 * page, which then loads again.
 */
// onRenderProcessGone is implemented below; the androidx.webkit check also reports the `: WebViewClient()` super call
@SuppressLint("MissingOnRenderProcessGone")
private class MapWebViewClient(
    private val loader: WebViewAssetLoader,
    private val tiles: MapTileCache,
    private val bridge: MapBridge,
) : WebViewClient() {
    override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
        loader.shouldInterceptRequest(request.url) ?: tiles.intercept(request)

    override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
        bridge.release()
        return true
    }
}
