package com.wetter.ski.feature.game

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.webkit.WebViewAssetLoader
import com.wetter.ski.core.host.GameLeaderboard
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.theme.AlpyCorners
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyStatusBar
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.theme.alpyShadow
import org.json.JSONObject

/**
 * Snow Rush over the app: a half-height sheet above the navigation bar (the game's home screen; a tap anywhere opens
 * it full screen) or full screen over everything. One WebView for both, so the game keeps running when it grows.
 * [leaderboard] is passed only when the user allowed the online leaderboard; otherwise the game stays offline.
 */
@Suppress("LongParameterList")
@Composable
fun SnowRushOverlay(
    mode: GameMode,
    leaderboard: GameLeaderboard?,
    sheetVisible: Boolean,
    bottomInset: Dp,
    onExpand: () -> Unit,
    onBack: () -> Unit,
    onClose: () -> Unit,
    onRunEnd: (score: Int, distance: Int, animal: String) -> Unit = { _, _, _ -> },
) {
    if (mode == GameMode.HIDDEN) return
    val full = mode == GameMode.FULL
    if (!full && !sheetVisible) return
    BackHandler(onBack = onBack)
    val lang = if (LocalConfiguration.current.locales[0].language == "de") "de" else "en"
    val view = rememberGameView(lang, leaderboard, onClose, onRunEnd)
    PauseInSheet(view, full)
    val frame = if (full) {
        Modifier.fillMaxSize().background(GAME_BACKGROUND).systemBarsPadding()
    } else {
        Modifier.fillMaxSize().padding(bottom = bottomInset)
    }
    Box(frame) {
        if (full) AlpyStatusBar()
        val sheet = if (full) {
            Modifier.fillMaxSize()
        } else {
            val shape = RoundedCornerShape(topStart = AlpyCorners.extraLarge, topEnd = AlpyCorners.extraLarge)
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(SHEET_FRACTION)
                .alpyShadow(AlpyTheme.elevation.level3, AlpyCorners.extraLarge)
                .clip(shape).background(MaterialTheme.colorScheme.surfaceContainerLowest)
        }
        Column(sheet) {
            if (!full) SheetHead(onClose)
            Box(
                Modifier.fillMaxWidth().weight(1f).then(
                    if (full) {
                        Modifier
                    } else {
                        Modifier.padding(horizontal = AlpyDimens.space16).padding(bottom = AlpyDimens.space16)
                            .clip(AlpyShapes.large)
                    },
                ),
            ) {
                AndroidView(factory = { view.detached() }, modifier = Modifier.fillMaxSize())
                if (!full) {
                    // the preview is not playable: any tap opens the game full screen
                    Box(
                        Modifier.fillMaxSize().clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClickLabel = stringResource(R.string.ski_game_play_full_screen),
                            onClick = onExpand,
                        ),
                    )
                }
            }
        }
    }
}

/** A run cannot be played in the small sheet: back from full screen pauses it, the next tap resumes it. */
@Composable
private fun PauseInSheet(view: WebView, full: Boolean) {
    val run = remember(view) { SheetPause() }
    LaunchedEffect(view, full) {
        if (full) {
            if (run.paused) view.evaluateJavascript("window.snowRush && window.snowRush.resume()", null)
            run.paused = false
            run.wasFull = true
        } else if (run.wasFull) {
            view.evaluateJavascript("window.snowRush && window.snowRush.pause()", null)
            run.paused = true
        }
    }
}

/** Whether the game was full screen before, and paused by going back to the sheet. */
private class SheetPause(var wasFull: Boolean = false, var paused: Boolean = false)

/** Drag handle look, the game's name, "Tap to play" and the close button (48 dp). */
@Composable
private fun SheetHead(onClose: () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(AlpyDimens.space16), contentAlignment = Alignment.Center) {
            Box(
                Modifier.size(width = AlpyDimens.space32, height = AlpyDimens.space4).clip(AlpyShapes.full)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant),
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(start = AlpyDimens.space16, end = AlpyDimens.space4),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.ski_game_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = AlpyTheme.colors.title,
                )
                Text(
                    stringResource(R.string.ski_game_tap_to_play),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onClose) {
                AlpyIcon(
                    R.drawable.ski_alpy_ic_close,
                    contentDescription = stringResource(R.string.ski_game_close),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * The game's WebView for this overlay: created when the game opens, paused with the app, destroyed when it closes.
 * A new consent or language starts a new page, so the leaderboard never runs without consent.
 */
@Composable
private fun rememberGameView(
    lang: String,
    leaderboard: GameLeaderboard?,
    onClose: () -> Unit,
    onRunEnd: (score: Int, distance: Int, animal: String) -> Unit,
): WebView {
    val context = LocalContext.current
    val close by rememberUpdatedState(onClose)
    val runEnd by rememberUpdatedState(onRunEnd)
    val view = remember(lang, leaderboard) {
        createGameView(
            context,
            gameConfig(lang, leaderboard),
            onExit = { close() },
            onRunEnd = { s, d, a -> runEnd(s, d, a) }
        )
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(view, lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    view.evaluateJavascript("window.snowRush && window.snowRush.pause()", null)
                    view.onPause()
                }
                Lifecycle.Event.ON_RESUME -> {
                    view.onResume()
                    view.evaluateJavascript("window.snowRush && window.snowRush.resume()", null)
                }
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            view.evaluateJavascript("window.snowRush && window.snowRush.destroy()", null)
            (view.parent as? ViewGroup)?.removeView(view)
            view.destroy()
        }
    }
    return view
}

/** The page's options: language, and the leaderboard only with consent (else null = offline). */
private fun gameConfig(lang: String, leaderboard: GameLeaderboard?): String = JSONObject()
    .put("lang", lang)
    .put("online", leaderboard?.let { JSONObject().put("url", it.url).put("key", it.key) } ?: JSONObject.NULL)
    .toString()

/** The same WebView moves between sheet and full screen: take it out of its old parent first. */
private fun WebView.detached(): WebView = apply { (parent as? ViewGroup)?.removeView(this) }

@SuppressLint("SetJavaScriptEnabled") // the bundled game is JavaScript
private fun createGameView(
    context: Context,
    config: String,
    onExit: () -> Unit,
    onRunEnd: (score: Int, distance: Int, animal: String) -> Unit,
): WebView {
    val loader = WebViewAssetLoader.Builder().setDomain(GAME_HOST)
        .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context)).build()
    return WebView(context).apply {
        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true // the game's progress, medals and player name (localStorage)
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        setBackgroundColor(GAME_BACKGROUND_ARGB.toInt())
        addJavascriptInterface(GameHost(config, onExit, onRunEnd), "SnowRushHost")
        webViewClient = GameWebViewClient(loader, onExit)
        loadUrl("https://$GAME_HOST/assets/snowrush/index.html")
    }
}

/** What the page may ask the app: its options, "close" from the game's own close button, and each run's result. */
private class GameHost(
    private val config: String,
    private val onExit: () -> Unit,
    private val onRunEnd: (score: Int, distance: Int, animal: String) -> Unit,
) {
    private val main = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun config(): String = config

    @JavascriptInterface
    fun exit() {
        main.post(onExit)
    }

    /** `{score, distance, animal, flakes}` from the game's onRunEnd. */
    @JavascriptInterface
    fun runEnd(result: String) {
        val run = runCatching { JSONObject(result) }.getOrNull() ?: return
        main.post { onRunEnd(run.optInt("score"), run.optInt("distance"), run.optString("animal")) }
    }
}

/** Serves the game from the assets and keeps the page there; a crashed renderer closes the game. */
// onRenderProcessGone is implemented below; the androidx.webkit check also reports the `: WebViewClient()` super call
@SuppressLint("MissingOnRenderProcessGone")
private class GameWebViewClient(private val loader: WebViewAssetLoader, private val onGone: () -> Unit) :
    WebViewClient() {
    override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
        loader.shouldInterceptRequest(request.url)

    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean = true

    override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
        onGone()
        return true
    }
}

/** Own origin for the game's localStorage, apart from the 3D map's. */
private const val GAME_HOST = "snowrush.appassets.androidplatform.net"

/** The game's page colour (#F1F5F8) behind the status and navigation bars in full screen. */
private const val GAME_BACKGROUND_ARGB = 0xFFF1F5F8
private val GAME_BACKGROUND = Color(GAME_BACKGROUND_ARGB)

/** The sheet takes the lower half of the screen. */
private const val SHEET_FRACTION = 0.5f
