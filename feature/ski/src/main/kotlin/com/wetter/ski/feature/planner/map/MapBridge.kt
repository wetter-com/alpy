package com.wetter.ski.feature.planner.map

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.util.Log
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.webkit.WebViewAssetLoader
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Events from the web map (`assets/map/app.js`, embedded mode). */
@Serializable
data class MapLivecam(
    val id: String, val title: String, val lat: Double, val lng: Double, val elevation: Int? = null,
    val image: String, val preview: String, val demo: Boolean = false, val imageFrom: String? = null,
)

@Serializable
data class MapFeature(
    val kind: String, val id: Long, val name: String? = null, val liftType: String? = null, val liftTypeLabel: String? = null,
    val difficulty: String? = null, val difficultyLabel: String? = null, val length: Int = 0,
    val drop: Int? = null, val top: Int? = null, val bottom: Int? = null, val capacity: Int? = null,
)

@Serializable
data class MapClouds(
    val hour: Int, val clock: String = "", val eighths: Int = 0, val windDir: String = "", val windSpeed: Int = 0,
    val windUnit: String = "km/h", val text: String? = null, val maxHour: Int = 12,
)

@Serializable
data class MapArea(val area: String, val name: String, val pistes: Int, val lifts: Int, val livecams: Int)

@Serializable
data class MapLift(val id: Long, val name: String? = null, val liftType: String? = null, val liftTypeLabel: String? = null, val length: Int = 0)

/**
 * Two-way bridge to the bundled 3D map. Kotlin → JS via [WebView.evaluateJavascript] on `window.skiMap`;
 * JS → Kotlin via this [JavascriptInterface] (exposed as `window.SkiNative`).
 */
class MapBridge {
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
    val layers = mutableStateMapOf("pistes" to true, "lifts" to true, "peaks" to true, "livecams" to true, "clouds" to true, "winter" to false)

    /** Destroys the page (consent withdrawn, or the main screen is gone); the next visit loads it again. */
    fun release() {
        webView?.destroy()
        webView = null
        ready = false; area = null; clouds = null; livecam = null; feature = null; riding = false; focusedId = null
    }

    /** "Open 3D map" for a resort: always re-centres, even on the resort already selected. */
    fun requestFocus(resortId: String) { selectedId = resortId; focusedId = null }

    private val main = Handler(Looper.getMainLooper())
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }

    @JavascriptInterface fun onReady(payload: String) = main.post { ready = true }
    @JavascriptInterface fun onAreaChanged(payload: String) = main.post { decode<MapArea>(payload)?.let { area = it } }
    @JavascriptInterface fun onCloudsChanged(payload: String) = main.post { decode<MapClouds>(payload)?.let { clouds = it } }
    @JavascriptInterface fun onLivecamSelected(payload: String) = main.post { decode<MapLivecam>(payload)?.let { feature = null; livecam = it } }
    @JavascriptInterface fun onFeatureSelected(payload: String) = main.post { decode<MapFeature>(payload)?.let { livecam = null; feature = it } }
    @JavascriptInterface fun onDismiss(payload: String) = main.post { livecam = null; feature = null }
    @JavascriptInterface fun onRideChanged(payload: String) = main.post { riding = payload.contains("\"riding\":true") }

    /** A malformed event from the page is logged and dropped instead of crashing the app. */
    private inline fun <reified T> decode(payload: String): T? =
        runCatching { json.decodeFromString<T>(payload) }.onFailure { Log.w("SkiMap", "Bad map event: $payload", it) }.getOrNull()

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

        fun url(area: String, lng: Double?, lat: Double?, zoom: Double?) = buildString {
            append("https://$ASSET_HOST/assets/map/index.html?embedded=1&area=$area")
            if (lng != null && lat != null) append("&focus=$lng,$lat,${zoom ?: 13.0}")
        }

        @SuppressLint("SetJavaScriptEnabled")
        fun createWebView(context: Context, bridge: MapBridge): WebView {
            val loader = WebViewAssetLoader.Builder().setDomain(ASSET_HOST)
                .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context)).build()
            return WebView(context).apply {
                // MATCH_PARENT matters: with the default wrap_content height the page's viewport is 0 px high
                layoutParams = android.view.ViewGroup.LayoutParams(android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.MATCH_PARENT)
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                setBackgroundColor(android.graphics.Color.rgb(221, 235, 250))
                addJavascriptInterface(bridge, "SkiNative")
                webChromeClient = object : android.webkit.WebChromeClient() {
                    override fun onConsoleMessage(message: android.webkit.ConsoleMessage): Boolean {
                        android.util.Log.d("SkiMap", "${message.messageLevel()} ${message.message()} (${message.sourceId()}:${message.lineNumber()})")
                        return true
                    }
                }
                if (context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0) WebView.setWebContentsDebuggingEnabled(true)
                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
                        loader.shouldInterceptRequest(request.url)
                }
                bridge.webView = this
            }
        }
    }
}
