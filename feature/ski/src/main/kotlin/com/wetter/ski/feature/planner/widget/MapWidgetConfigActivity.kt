package com.wetter.ski.feature.planner.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.util.Base64
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.core.host.ConsentPurpose
import com.wetter.ski.core.host.SkiAnalytics
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.PlannerEvents
import com.wetter.ski.feature.planner.consent.MapConsentPlaceholder
import com.wetter.ski.feature.planner.data.PlannerRepository
import com.wetter.ski.feature.planner.data.PlannerStore
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.designsystem.GondolaLoader
import com.wetter.ski.feature.planner.designsystem.PlannerChip
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PlannerTheme
import com.wetter.ski.feature.planner.designsystem.PrimaryButton
import com.wetter.ski.feature.planner.map.MapBridge
import com.wetter.ski.feature.planner.offline.MapTileCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject

/**
 * Set-up of the 3D map widget (opened by the launcher when the widget is added, and from "Widget settings"): pick
 * the resort, frame the view on the live map, and the widget gets a snapshot of exactly that view.
 */
class MapWidgetConfigActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val invalid = AppWidgetManager.INVALID_APPWIDGET_ID
        val appWidgetId = intent?.extras?.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, invalid) ?: invalid
        // leaving without saving cancels adding the widget
        setResult(RESULT_CANCELED, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }
        enableEdgeToEdge()
        setContent {
            PlannerTheme {
                MapWidgetConfigScreen(appWidgetId) {
                    setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))
                    finish()
                }
            }
        }
    }
}

@Composable
private fun MapWidgetConfigScreen(appWidgetId: Int, onSaved: () -> Unit) {
    val consent: ConsentProvider = koinInject()
    val consentState by consent.state.collectAsStateWithLifecycle()
    if (!consentState.allows(ConsentPurpose.MAP_SERVICES)) {
        MapConsentPlaceholder(consentState, consent)
        return
    }
    val repository: PlannerRepository = koinInject()
    val store: PlannerStore = koinInject()
    val analytics: SkiAnalytics = koinInject()
    val tiles: MapTileCache = koinInject()
    val context = LocalContext.current
    val widgets = remember { MapWidgetStore(context) }
    val mapped = remember { repository.resorts().filter { it.mapArea != null } }
    var selected by remember {
        val wanted = widgets.resortId(appWidgetId) ?: store.settings.value.trip?.resortId
        mutableStateOf(mapped.firstOrNull { it.id == wanted } ?: mapped.first())
    }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val bridge = remember { MapBridge() }
    val webView = remember {
        MapBridge.createWebView(context, bridge, tiles).also {
            val first = selected
            val zoom = first.mapZoom - OVERVIEW_ZOOM_OUT
            it.loadUrl(MapBridge.url(first.mapArea!!, first.longitude, first.latitude, zoom, snapshot = true))
            bridge.focusedId = first.id
        }
    }
    DisposableEffect(Unit) { onDispose { bridge.release() } }
    // the user's map style applies here too, so the snapshot looks like their map
    LaunchedEffect(bridge.ready) {
        if (bridge.ready) bridge.call("setStyle('${store.settings.value.mapStyle.key}')")
    }
    LaunchedEffect(selected.id, bridge.ready) {
        if (!bridge.ready || bridge.focusedId == selected.id) return@LaunchedEffect
        if (bridge.area?.area != selected.mapArea) {
            bridge.call("setArea('${selected.mapArea}')")
            delay(AREA_SWITCH_MILLIS)
        }
        bridge.call("focus(${selected.longitude}, ${selected.latitude}, ${selected.mapZoom - OVERVIEW_ZOOM_OUT})")
        bridge.focusedId = selected.id
    }

    fun save() {
        saving = true
        bridge.onSnapshot = { image ->
            scope.launch {
                withContext(Dispatchers.IO) {
                    widgets.save(appWidgetId, selected.id, Base64.decode(image, Base64.DEFAULT))
                }
                PlannerWidgets.refresh(context)
                analytics.trackEvent(PlannerEvents.widgetAdded("map"))
                onSaved()
            }
        }
        bridge.call("snapshot($SNAPSHOT_WIDTH_PX)")
    }

    ConfigLayout(
        resorts = mapped,
        selected = selected,
        onSelect = { selected = it },
        saving = saving,
        onSave = ::save,
        ready = bridge.ready,
    ) {
        AndroidView(factory = {
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView
        }, modifier = Modifier.fillMaxSize())
    }
}

@Suppress("LongParameterList")
@Composable
private fun ConfigLayout(
    resorts: List<Resort>,
    selected: Resort,
    onSelect: (Resort) -> Unit,
    saving: Boolean,
    onSave: () -> Unit,
    ready: Boolean,
    map: @Composable () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().background(PlannerColors.page).statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
    ) {
        Text(
            stringResource(R.string.ski_planner_widget_map_config_title),
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            stringResource(R.string.ski_planner_widget_map_config_text),
            style = MaterialTheme.typography.bodyMedium,
            color = PlannerColors.inkMuted,
            modifier = Modifier.padding(top = 4.dp, bottom = 14.dp),
        )
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            resorts.forEach { resort -> PlannerChip(resort.name, resort.id == selected.id, { onSelect(resort) }) }
        }
        Spacer(Modifier.height(14.dp))
        // the map takes the free space; the widget shows the middle of it, cropped to its own size
        Box(
            Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(22.dp)).background(PlannerColors.skyTop),
        ) {
            map()
            if (!ready) GondolaLoader(Modifier.align(Alignment.Center), color = Color.White)
        }
        Text(
            stringResource(R.string.ski_planner_widget_map_config_hint),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp),
        )
        Spacer(Modifier.height(14.dp))
        PrimaryButton(
            stringResource(
                if (saving) {
                    R.string.ski_planner_widget_map_config_saving
                } else {
                    R.string.ski_planner_widget_map_config_save
                },
            ),
            { if (ready && !saving) onSave() },
            shimmer = ready && !saving,
        )
    }
}

private const val AREA_SWITCH_MILLIS = 400L
private const val SNAPSHOT_WIDTH_PX = 720

/** The widget shows the whole resort area, so the set-up opens a little further out than the map. */
private const val OVERVIEW_ZOOM_OUT = 0.6
