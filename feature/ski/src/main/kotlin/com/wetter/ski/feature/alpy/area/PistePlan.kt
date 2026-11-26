package com.wetter.ski.feature.alpy.area

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.components.AlpyButton
import com.wetter.ski.feature.alpy.components.AlpyButtonSize
import com.wetter.ski.feature.alpy.components.AlpyButtonStyle
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyStatusBar
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.theme.alpyShadow
import kotlinx.coroutines.launch

/**
 * The official piste map viewer (part-1 `pisteplan`): full screen, no navigation bar. The resort's own map fitted to
 * the width, pinch to zoom and pan, two zoom buttons (gloves, screen readers), Download (the one Filled action) and
 * Share. [onAction] reports "download" and "share" for analytics.
 */
@Suppress("LongMethod")
@Composable
fun PistePlanScreen(areaId: String, onBack: () -> Unit, onAction: (String) -> Unit = {}) {
    AlpyStatusBar()
    val state by areaViewModel(areaId).ui.collectAsStateWithLifecycle()
    val resort = state.resort ?: return
    val url = resort.pisteMapUrl ?: return
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val saved = stringResource(R.string.ski_alpy_piste_map_saved)
    val notSaved = stringResource(R.string.ski_alpy_piste_map_not_saved)
    val title = stringResource(R.string.ski_alpy_piste_map_of, resort.name)
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainer)) {
        Row(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLowest).statusBarsPadding()
                .height(AlpyDimens.sizeTopAppBar).padding(horizontal = AlpyDimens.space4),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
        ) {
            BarIcon(R.drawable.ski_alpy_ic_arrow_back, stringResource(R.string.ski_alpy_back), onBack)
            Column {
                Text(resort.name, style = MaterialTheme.typography.titleLarge, color = AlpyTheme.colors.title)
                Text(
                    stringResource(R.string.ski_alpy_piste_map_official),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AlpyTheme.colors.onSurfaceSecondary,
                )
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            ZoomableMap(url, title)
            SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter)) { data ->
                Snackbar(
                    data,
                    shape = AlpyShapes.extraSmall,
                    containerColor = MaterialTheme.colorScheme.inverseSurface,
                    contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLowest)
                .navigationBarsPadding()
                .padding(horizontal = AlpyDimens.space16, vertical = AlpyDimens.space12),
            horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space12),
        ) {
            AlpyButton(
                stringResource(R.string.ski_alpy_download),
                {
                    onAction("download")
                    val ok = downloadMap(context, url, title)
                    scope.launch { snackbar.showSnackbar(if (ok) saved else notSaved) }
                },
                size = AlpyButtonSize.M,
                icon = R.drawable.ski_alpy_ic_download,
                modifier = Modifier.weight(1f),
            )
            AlpyButton(
                stringResource(R.string.ski_alpy_share),
                {
                    onAction("share")
                    shareMap(context, url, title)
                },
                style = AlpyButtonStyle.OUTLINED,
                size = AlpyButtonSize.M,
                icon = R.drawable.ski_alpy_ic_share,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * The map on the canvas, fitted to the width: pinch to zoom (1 to 4) and drag to pan inside its edges; the hint shows
 * until the first zoom, the two zoom buttons stand at the bottom right (kv-zoom).
 */
@Suppress("LongMethod")
@Composable
private fun ZoomableMap(url: String, description: String) {
    var zoom by rememberSaveable { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    var zoomed by rememberSaveable { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    Box(
        Modifier.fillMaxSize().clipToBounds().pointerInput(Unit) {
            detectTransformGestures { _, drag, gestureZoom, _ ->
                zoom = (zoom * gestureZoom).coerceIn(1f, MAX_ZOOM)
                if (gestureZoom != 1f) zoomed = true
                // the map never leaves the canvas: at zoom z it can move by half of what it grew
                val reach = Offset(size.width * (zoom - 1f) / 2, size.height * (zoom - 1f) / 2)
                pan = Offset(
                    (pan.x + drag.x).coerceIn(-reach.x, reach.x),
                    (pan.y + drag.y).coerceIn(-reach.y, reach.y),
                )
            }
        },
        contentAlignment = Alignment.Center,
    ) {
        if (failed) {
            Text(
                stringResource(R.string.ski_alpy_piste_map_not_loading),
                style = MaterialTheme.typography.bodyLarge,
                color = AlpyTheme.colors.onSurfaceSecondary,
                modifier = Modifier.padding(AlpyDimens.space24),
            )
        } else {
            AsyncImage(
                model = url,
                contentDescription = description,
                contentScale = ContentScale.FillWidth,
                onError = { failed = true },
                modifier = Modifier.fillMaxWidth().graphicsLayer {
                    scaleX = zoom
                    scaleY = zoom
                    translationX = pan.x
                    translationY = pan.y
                },
            )
        }
        if (!zoomed && !failed) {
            Row(
                Modifier.align(Alignment.BottomCenter).padding(bottom = HINT_BOTTOM)
                    .alpyShadow(AlpyTheme.elevation.level1, AlpyDimens.space8).clip(AlpyShapes.small)
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .padding(horizontal = AlpyDimens.space8, vertical = AlpyDimens.space6),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space6),
            ) {
                AlpyIcon(R.drawable.ski_alpy_ic_zoom_in, size = AlpyDimens.sizeIconXs)
                Text(
                    stringResource(R.string.ski_alpy_pinch_to_zoom),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Column(
            Modifier.align(Alignment.BottomEnd).padding(AlpyDimens.space16)
                .alpyShadow(AlpyTheme.elevation.level2, AlpyDimens.space24).clip(AlpyShapes.full)
                .background(MaterialTheme.colorScheme.surfaceContainerLowest),
        ) {
            ZoomButton(R.drawable.ski_alpy_ic_zoom_in, stringResource(R.string.ski_alpy_zoom_in), zoom < MAX_ZOOM) {
                zoom = (zoom * ZOOM_STEP).coerceAtMost(MAX_ZOOM)
                zoomed = true
            }
            Box(
                Modifier.size(width = AlpyDimens.sizeTouchTarget, height = AlpyDimens.strokeHairline)
                    .background(MaterialTheme.colorScheme.outlineVariant),
            )
            ZoomButton(R.drawable.ski_alpy_ic_zoom_out, stringResource(R.string.ski_alpy_zoom_out), zoom > 1f) {
                zoom = (zoom / ZOOM_STEP).coerceAtLeast(1f)
                if (zoom == 1f) pan = Offset.Zero
            }
        }
    }
}

/** A 48 dp zoom button on the white pill; disabled at the end of its range. */
@Composable
private fun ZoomButton(@DrawableRes icon: Int, description: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(AlpyDimens.sizeTouchTarget)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        AlpyIcon(
            icon,
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else DISABLED),
        )
    }
}

/** Saves the map with Android's download manager into Downloads, where it stays for offline; false when it cannot. */
private fun downloadMap(context: Context, url: String, title: String): Boolean = runCatching {
    val name = "$title.${url.substringAfterLast('.', "jpg").substringBefore('?').take(EXTENSION_MAX)}"
    val request = DownloadManager.Request(url.toUri())
        .setTitle(title)
        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name)
    } else {
        // before Android 10 the shared folder needs the storage permission: the app's own Downloads folder instead
        request.setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, name)
    }
    (context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
}.isSuccess

/** Android's share menu with the link to the resort's map. */
private fun shareMap(context: Context, url: String, title: String) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain")
        .putExtra(Intent.EXTRA_SUBJECT, title).putExtra(Intent.EXTRA_TEXT, url)
    runCatching { context.startActivity(Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

private const val MAX_ZOOM = 4f
private const val ZOOM_STEP = 1.5f
private const val EXTENSION_MAX = 4
private const val DISABLED = 0.38f
private val HINT_BOTTOM = 24.dp
