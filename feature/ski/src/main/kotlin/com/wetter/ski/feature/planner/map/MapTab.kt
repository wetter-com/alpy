@file:Suppress("TooManyFunctions") // the map screen: one small composable per overlay or sheet, plus previews

package com.wetter.ski.feature.planner.map

import android.util.Base64
import android.view.ViewGroup
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.core.host.ConsentPurpose
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.METRES_PER_KM
import com.wetter.ski.feature.planner.PlannerEvents
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.consent.MapConsentPlaceholder
import com.wetter.ski.feature.planner.data.Freshness
import com.wetter.ski.feature.planner.data.LiftKind
import com.wetter.ski.feature.planner.data.LivecamRepository
import com.wetter.ski.feature.planner.data.MapStyle
import com.wetter.ski.feature.planner.data.MockSkiData
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.data.WeatherState
import com.wetter.ski.feature.planner.designsystem.CircleIconButton
import com.wetter.ski.feature.planner.designsystem.FreshnessChip
import com.wetter.ski.feature.planner.designsystem.GondolaLoader
import com.wetter.ski.feature.planner.designsystem.LiftIcon
import com.wetter.ski.feature.planner.designsystem.PlannerChip
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PlannerIcons
import com.wetter.ski.feature.planner.designsystem.PlannerType
import com.wetter.ski.feature.planner.designsystem.PrimaryButton
import com.wetter.ski.feature.planner.designsystem.RiskNote
import com.wetter.ski.feature.planner.designsystem.SecondaryButton
import com.wetter.ski.feature.planner.designsystem.WeatherGlyph
import com.wetter.ski.feature.planner.designsystem.glass
import com.wetter.ski.feature.planner.designsystem.plannerSwitchColors
import com.wetter.ski.feature.planner.designsystem.snowfall
import com.wetter.ski.feature.planner.offline.MapTileCache
import com.wetter.ski.feature.planner.offline.rememberOnline
import com.wetter.ski.feature.planner.preview.PlannerPreview
import com.wetter.ski.feature.planner.preview.PreviewLightDarkGermanLocale
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import org.koin.compose.koinInject

/**
 * 3D ski-area map (approved prototype): native Compose controls and sheets around the bundled
 * MapLibre GL JS map. [focusResortId] selects the resort to fly to.
 */
@Suppress("CyclomaticComplexMethod", "LongMethod")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapTab(viewModel: PlannerViewModel, bridge: MapBridge) {
    // nothing is loaded from Esri, AWS or MapLibre before the user allowed it
    val consent: ConsentProvider = koinInject()
    val consentState by consent.state.collectAsStateWithLifecycle()
    if (!consentState.allows(ConsentPurpose.MAP_SERVICES)) {
        MapConsentPlaceholder(consentState, consent)
        return
    }
    com.wetter.ski.feature.planner.designsystem.StatusBarIcons(dark = true) // misty winter sky behind the status bar
    val context = LocalContext.current
    val tiles: MapTileCache = koinInject()
    val mapped = remember { viewModel.repository.resorts().filter { it.mapArea != null } }
    val selected = mapped.firstOrNull {
        it.id == (bridge.selectedId ?: viewModel.settings.value.trip?.resortId)
    } ?: mapped.first()
    // the WebView is created on the first visit and then kept by the main screen across tab switches
    val webView = remember(bridge, bridge.generation) {
        (bridge.webView ?: MapBridge.createWebView(context, bridge, tiles)).also {
            if (it.url == null) {
                it.loadUrl(MapBridge.url(selected.mapArea!!, selected.longitude, selected.latitude, selected.mapZoom))
                bridge.focusedId = selected.id
            }
        }
    }
    // no map rendering while the tab is hidden or the app is in the background
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(webView, lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> webView.onResume()
                Lifecycle.Event.ON_STOP -> webView.onPause()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            webView.onPause()
        }
    }
    val bottomInset = com.wetter.ski.feature.planner.designsystem.LocalBottomBarInset.current

    var layersOpen by rememberSaveable { mutableStateOf(false) }
    var liftsOpen by rememberSaveable { mutableStateOf(false) }
    val layers = bridge.layers
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    // the wetter.com livecams near the resort (matlocq livecams/nearby); the page keeps its demo cams without them
    val livecams: LivecamRepository = koinInject()
    val online = rememberOnline()
    LaunchedEffect(bridge.ready, selected.id, online) {
        if (!bridge.ready || !online) return@LaunchedEffect
        val cams = livecams.nearby(selected.latitude, selected.longitude)
        if (cams.isNotEmpty()) {
            val json = LivecamJson.encodeToString(cams).toByteArray(Charsets.UTF_8)
            bridge.call("setLivecams('${Base64.encodeToString(json, Base64.NO_WRAP)}')")
        }
    }

    // a new page starts with its own defaults: give it the layers the switches show
    LaunchedEffect(bridge.ready) {
        if (bridge.ready) layers.forEach { (key, on) -> bridge.call("setLayer('$key', $on)") }
    }
    // without a connection: the relief look, which needs only the terrain stored for the saved areas, and no livecams
    // (live pictures)
    LaunchedEffect(bridge.ready, settings.mapStyle, online) {
        if (bridge.ready) bridge.call("setStyle('${(if (online) settings.mapStyle else MapStyle.RELIEF).key}')")
    }
    LaunchedEffect(bridge.ready, online) {
        if (bridge.ready) bridge.call("setLayer('livecams', ${online && layers["livecams"] == true})")
    }

    // the map's own light or dark look follows the app theme
    val darkTheme = PlannerColors.isDark
    LaunchedEffect(bridge.ready, darkTheme) {
        if (bridge.ready) bridge.call("setTheme($darkTheme)")
    }

    val openLivecam = bridge.livecam
    LaunchedEffect(openLivecam) {
        if (openLivecam != null) viewModel.track(PlannerEvents.livecamOpened(bridge.area?.area))
    }

    // move the camera only when another resort is picked or requested (switches area if needed)
    LaunchedEffect(selected.id, bridge.ready, bridge.focusedId) {
        if (!bridge.ready || bridge.focusedId == selected.id) return@LaunchedEffect
        if (bridge.area?.area != selected.mapArea) {
            bridge.call("setArea('${selected.mapArea}')")
            delay(AREA_SWITCH_MILLIS)
        }
        bridge.call("focus(${selected.longitude}, ${selected.latitude}, ${selected.mapZoom})")
        bridge.focusedId = selected.id
    }

    Box(Modifier.fillMaxSize().background(PlannerColors.skyTop)) {
        // keyed: after a renderer crash a new WebView replaces the old one
        key(webView) {
            AndroidView(factory = {
                (webView.parent as? ViewGroup)?.removeView(webView)
                webView
            }, modifier = Modifier.fillMaxSize())
        }
        // light snowfall over the terrain, as on the photo headers (optional); touches go through to the map
        if (settings.mapSnowfall) Box(Modifier.matchParentSize().snowfall(flakes = 42, maxRadius = 2.8.dp))
        // the gondola glides while the terrain loads
        AnimatedVisibility(!bridge.ready, Modifier.align(Alignment.Center), enter = fadeIn(), exit = fadeOut()) {
            GondolaLoader(color = Color.White)
        }

        MapHeader(selected, bridge.area, mapped, onSelect = { bridge.selectedId = it })

        MapControls(
            is3d = bridge.is3d,
            onToggle3d = {
                bridge.is3d = !bridge.is3d
                bridge.call("set3d(${bridge.is3d})")
            },
            onNorth = { bridge.call("resetNorth()") },
            onLayers = { layersOpen = true },
            onLifts = { liftsOpen = true },
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 16.dp),
        )

        if (bridge.riding) RidingBadge(Modifier.align(Alignment.TopCenter).padding(top = 150.dp))

        if (layers["clouds"] == true) {
            CloudPanel(
                bridge.clouds,
                onHour = { bridge.call("setCloudHour($it)") },
                modifier = Modifier.align(Alignment.BottomCenter).padding(
                    start = 16.dp,
                    end = 16.dp,
                    // above the offline badge of the main screen
                    bottom = bottomInset + 4.dp + if (online) 0.dp else OFFLINE_BADGE_SPACE,
                ),
            )
        }
    }

    if (layersOpen) {
        ModalBottomSheet(onDismissRequest = { layersOpen = false }, containerColor = PlannerColors.surface) {
            LayerSheetContent(
                layers = layers,
                look = MapLook(snowfall = settings.mapSnowfall, style = settings.mapStyle),
                onToggle = { key, on ->
                    layers[key] = on
                    bridge.call("setLayer('$key', $on)")
                    viewModel.track(PlannerEvents.mapLayerChanged(key, on))
                },
                onSnowfall = viewModel::setMapSnowfall,
                onStyle = viewModel::setMapStyle,
            )
        }
    }

    if (liftsOpen) {
        var lifts by remember { mutableStateOf<List<MapLift>>(emptyList()) }
        LaunchedEffect(Unit) { bridge.lifts { lifts = it } }
        ModalBottomSheet(onDismissRequest = { liftsOpen = false }, containerColor = PlannerColors.surface) {
            LiftListContent(lifts, bridge.area?.name.orEmpty()) { lift ->
                liftsOpen = false
                bridge.call("showFeature(${lift.id})")
            }
        }
    }

    bridge.livecam?.let { cam ->
        ModalBottomSheet(onDismissRequest = { bridge.livecam = null }, containerColor = PlannerColors.surface) {
            LivecamSheet(cam, onShowInMap = {
                bridge.livecam = null
                bridge.call("focus(${cam.lng}, ${cam.lat}, 14.5, 70)")
            })
        }
    }

    bridge.feature?.let { f ->
        ModalBottomSheet(onDismissRequest = {
            bridge.feature = null
            bridge.call("clearSelection()")
        }, containerColor = PlannerColors.surface) {
            FeatureSheet(f, selected, onRide = {
                bridge.feature = null
                bridge.call("ride(${f.id})")
                viewModel.track(PlannerEvents.rideStarted(f.kind))
            })
        }
    }
}

/** The resort and its area summary in a glass card, with a chip per resort on the map. */
@Composable
private fun MapHeader(selected: Resort, area: MapArea?, resorts: List<Resort>, onSelect: (String) -> Unit) {
    Column(Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                Modifier.weight(1f).glass(
                    RoundedCornerShape(22.dp),
                    tint = PlannerColors.glass.copy(alpha = 0.86f)
                ).padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(selected.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    area?.let {
                        stringResource(
                            R.string.ski_planner_map_area_summary,
                            pluralStringResource(R.plurals.ski_planner_map_pistes_count, it.pistes, it.pistes),
                            pluralStringResource(R.plurals.ski_planner_map_lifts_count, it.lifts, it.lifts),
                            pluralStringResource(
                                R.plurals.ski_planner_map_livecams_count,
                                it.livecams,
                                it.livecams,
                            ),
                            it.name,
                        )
                    } ?: stringResource(R.string.ski_planner_map_loading_terrain),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        LazyRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(
                resorts,
                key = { it.id }
            ) { r -> PlannerChip(r.name, r.id == selected.id, { onSelect(r.id) }) }
        }
    }
}

/** The buttons on the right edge: 3D/2D, north up, layers and the lift list. */
@Suppress("LongParameterList") // one action per button
@Composable
private fun MapControls(
    is3d: Boolean,
    onToggle3d: () -> Unit,
    onNorth: () -> Unit,
    onLayers: () -> Unit,
    onLifts: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MapFab(if (is3d) "3D" else "2D", active = is3d, onClick = onToggle3d)
        CircleIconButton(
            Icons.Outlined.Explore,
            stringResource(R.string.ski_planner_map_north),
            onNorth,
            tint = PlannerColors.bad
        )
        CircleIconButton(
            Icons.Outlined.Layers,
            stringResource(R.string.ski_planner_map_layers),
            onLayers
        )
        CircleIconButton(
            PlannerIcons.Gondola,
            stringResource(R.string.ski_planner_map_lift_list),
            onLifts
        )
    }
}

@Composable
private fun RidingBadge(modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(14.dp)).background(PlannerColors.primary)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.ski_planner_map_riding_along),
            color = PlannerColors.onPrimary,
            style = MaterialTheme.typography.labelMedium
        )
        Spacer(Modifier.width(8.dp))
        Icon(
            Icons.Outlined.Stop,
            stringResource(R.string.ski_planner_map_stop),
            tint = PlannerColors.onPrimary,
            modifier = Modifier.size(18.dp)
        )
    }
}

/** Cloud shadows layer: the forecast hour on a slider, with cloud cover and wind for that hour. */
@Suppress("LongMethod") // one glass panel: header, slider and the hour's cloud and wind line
@Composable
private fun CloudPanel(clouds: MapClouds?, onHour: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth()
            .glass(
                RoundedCornerShape(24.dp),
                tint = PlannerColors.glass.copy(alpha = 0.86f)
            ).padding(horizontal = 18.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            WeatherGlyph(WeatherState.CLOUDY, Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                stringResource(R.string.ski_planner_map_cloud_shadows),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )
            Text(
                clouds?.let {
                    if (it.hour == 0) {
                        stringResource(R.string.ski_planner_map_cloud_now, it.clock)
                    } else {
                        "+${it.hour} h · ${it.clock}"
                    }
                } ?: "",
                style = MaterialTheme.typography.labelMedium,
                color = PlannerColors.primary
            )
        }
        Slider(
            value = (clouds?.hour ?: 0).toFloat(),
            onValueChange = { onHour(it.toInt()) },
            valueRange = 0f..(clouds?.maxHour ?: 12).toFloat(),
            steps = ((clouds?.maxHour ?: 12) - 1).coerceAtLeast(0),
            colors = SliderDefaults.colors(
                thumbColor = PlannerColors.primary,
                activeTrackColor = PlannerColors.primary,
                inactiveTrackColor = PlannerColors.primaryContainer,
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent,
            ),
        )
        Text(
            clouds?.let {
                val dir = windDirection(it.windDir)
                if (it.text == null) {
                    stringResource(
                        R.string.ski_planner_map_cloud_meta,
                        it.eighths,
                        dir,
                        it.windSpeed,
                        it.windUnit,
                    )
                } else {
                    stringResource(
                        R.string.ski_planner_map_cloud_meta_text,
                        it.eighths,
                        dir,
                        it.windSpeed,
                        it.windUnit,
                        it.text,
                    )
                }
            } ?: "",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

/**
 * Content of the layers sheet: a switch per map layer (keys as in the page's `setLayer`), then the look of the map
 * (map style, snowfall).
 */
@Composable
private fun LayerSheetContent(
    layers: Map<String, Boolean>,
    look: MapLook,
    onToggle: (key: String, on: Boolean) -> Unit,
    onSnowfall: (Boolean) -> Unit,
    onStyle: (MapStyle) -> Unit,
) {
    Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
        Text(
            stringResource(R.string.ski_planner_map_layers),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        listOf(
            "pistes" to stringResource(R.string.ski_planner_map_layer_pistes),
            "lifts" to stringResource(R.string.ski_planner_map_layer_lifts),
            "peaks" to stringResource(R.string.ski_planner_map_layer_peaks),
            "livecams" to stringResource(R.string.ski_planner_map_layer_livecams),
            "clouds" to stringResource(R.string.ski_planner_map_cloud_shadows),
        ).forEach { (key, label) -> SwitchRow(label, layers[key] == true) { on -> onToggle(key, on) } }
        Text(
            stringResource(R.string.ski_planner_map_look),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
        )
        MapStylePicker(look.style, onStyle, Modifier.padding(vertical = 6.dp))
        SwitchRow(stringResource(R.string.ski_planner_map_layer_snowfall), look.snowfall, onSnowfall)
        Text(
            stringResource(R.string.ski_planner_map_attribution),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked, onChange, colors = plannerSwitchColors())
    }
}

/** Content of the lift list sheet: the named lifts of [areaName], grouped by lift type. */
@Composable
private fun LiftListContent(lifts: List<MapLift>, areaName: String, onPick: (MapLift) -> Unit) {
    Column {
        Text(
            stringResource(R.string.ski_planner_map_lifts_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Text(
            pluralStringResource(
                R.plurals.ski_planner_map_lifts_in_area,
                lifts.size,
                lifts.size,
                areaName
            ),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        LazyColumn(Modifier.padding(horizontal = 12.dp).height(460.dp)) {
            val grouped = lifts.filter { it.name != null }
                .sortedBy { it.name }
                .groupBy { it.liftType.orEmpty() }
            grouped.forEach { (type, list) ->
                item(key = "h-$type") {
                    Text(
                        liftTypeName(type, list.first().liftTypeLabel).uppercase(),
                        style = PlannerType.eyebrow,
                        color = PlannerColors.inkMuted,
                        modifier = Modifier.padding(start = 8.dp, top = 14.dp, bottom = 4.dp)
                    )
                }
                items(list, key = { it.id }) { lift ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { onPick(lift) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LiftIcon(liftKind(lift.liftType))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            lift.name.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(km(lift.length), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun LivecamSheet(cam: MapLivecam, onShowInMap: () -> Unit) {
    var refreshKey by remember { mutableLongStateOf(System.currentTimeMillis() / LIVECAM_REFRESH_MILLIS) }
    LaunchedEffect(cam.id) {
        while (true) {
            delay(LIVECAM_REFRESH_MILLIS)
            refreshKey = System.currentTimeMillis() / LIVECAM_REFRESH_MILLIS
        }
    }
    Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(
                LIVECAM_ASPECT
            ).clip(RoundedCornerShape(14.dp)).background(PlannerColors.livecamBackdrop)
        ) {
            AsyncImage(
                model = cam.preview,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            AsyncImage(
                model = "${cam.image}?t=$refreshKey",
                contentDescription = cam.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Text(
                stringResource(R.string.ski_planner_map_live_badge),
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(10.dp).clip(
                    RoundedCornerShape(6.dp)
                ).background(PlannerColors.liveBadge).padding(horizontal = 7.dp, vertical = 3.dp)
            )
        }
        Text(cam.title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 12.dp))
        Row(Modifier.padding(top = 4.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                cam.elevation?.let { stringResource(R.string.ski_planner_map_livecam_elevation, it) }
                    ?: stringResource(R.string.ski_planner_map_livecam),
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.width(8.dp))
            FreshnessChip(Freshness.Live(1))
        }
        SecondaryButton(stringResource(R.string.ski_planner_map_show_camera), onShowInMap)
        if (cam.demo) {
            RiskNote(
                stringResource(R.string.ski_planner_map_livecam_demo, cam.imageFrom.orEmpty()),
                Modifier.padding(top = 10.dp)
            )
        }
    }
}

@Suppress("CyclomaticComplexMethod", "LongMethod")
@Composable
private fun FeatureSheet(f: MapFeature, resort: Resort, onRide: () -> Unit) {
    val liveLift = resort.lifts.firstOrNull { it.name.equals(f.name, ignoreCase = true) }
    Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
        Text(
            f.name ?: stringResource(
                if (f.kind == "lift") R.string.ski_planner_map_unnamed_lift else R.string.ski_planner_map_piste
            ),
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            when {
                f.kind == "lift" -> f.liftType?.let { liftTypeName(it, f.liftTypeLabel) }.orEmpty()
                f.difficulty != null -> stringResource(difficultyName(f.difficulty))
                else -> ""
            },
            style = MaterialTheme.typography.bodyMedium,
            color = PlannerColors.inkMuted
        )
        liveLift?.let {
            Row(Modifier.padding(top = 8.dp)) { com.wetter.ski.feature.planner.brief.LiftRow(it) }
        }
        Spacer(Modifier.height(10.dp))
        val length = stringResource(R.string.ski_planner_map_fact_length) to km(f.length)
        val vertical = stringResource(R.string.ski_planner_map_fact_vertical) to (f.drop?.let { "$it m" } ?: "–")
        val facts = if (f.kind == "lift") {
            val capacity = f.capacity?.let { stringResource(R.string.ski_planner_map_fact_capacity_value, it) } ?: "–"
            listOf(
                length,
                vertical,
                stringResource(R.string.ski_planner_map_fact_top_station) to (f.top?.let { "$it m" } ?: "–"),
                stringResource(R.string.ski_planner_map_fact_capacity) to capacity,
            )
        } else {
            listOf(
                length,
                vertical,
                stringResource(R.string.ski_planner_map_fact_start) to (f.top?.let { "$it m" } ?: "–"),
                stringResource(R.string.ski_planner_map_fact_finish) to (f.bottom?.let { "$it m" } ?: "–"),
            )
        }
        facts.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                row.forEach { (k, v) ->
                    Column(
                        Modifier.weight(
                            1f
                        ).clip(RoundedCornerShape(10.dp)).background(PlannerColors.surfaceSoft).padding(10.dp)
                    ) {
                        Text(k, style = MaterialTheme.typography.bodySmall)
                        Text(v, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
        if (f.kind == "lift" && liveLift == null) {
            HorizontalDivider(color = PlannerColors.outline)
            Text(
                stringResource(R.string.ski_planner_map_no_live_status),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        PrimaryButton(
            stringResource(
                if (f.kind == "lift") R.string.ski_planner_map_ride_along else R.string.ski_planner_map_ski_it
            ),
            onRide,
            leading = Icons.Outlined.PlayArrow
        )
    }
}

@Composable
private fun MapFab(text: String, active: Boolean, onClick: () -> Unit) =
    MapFabContent(onClick, background = if (active) PlannerColors.primary else PlannerColors.mapButton) {
        Text(
            text,
            color = if (active) PlannerColors.onPrimary else PlannerColors.primary,
            style = MaterialTheme.typography.labelLarge
        )
    }

@Composable
private fun MapFabContent(
    onClick: () -> Unit,
    background: Color = PlannerColors.mapButton,
    content: @Composable () -> Unit
) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        shape = androidx.compose.foundation.shape.CircleShape,
        color = background,
        border = androidx.compose.foundation.BorderStroke(1.dp, PlannerColors.outline),
        modifier = Modifier.size(46.dp),
        shadowElevation = 4.dp
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

private fun km(m: Int) = if (m >= METRES_PER_KM) {
    "%.1f km".format(m / METRES_PER_KM.toDouble()).replace('.', ',')
} else {
    "$m m"
}

/** Lift type from the map's raw OSM key; unknown keys fall back to the page's label, then to "Lift". */
@Composable
private fun liftTypeName(type: String, fallback: String?): String =
    LiftTypeNames[type]?.let { stringResource(it) } ?: fallback ?: stringResource(R.string.ski_planner_map_lift_generic)

/** Lift type keys of the map data (OpenStreetMap `aerialway`) to their names. */
private val LiftTypeNames = mapOf(
    "cable_car" to R.string.ski_planner_map_lift_cable_car,
    "gondola" to R.string.ski_planner_map_lift_gondola,
    "mixed_lift" to R.string.ski_planner_map_lift_mixed,
    "chair_lift" to R.string.ski_planner_map_lift_chair,
    "drag_lift" to R.string.ski_planner_map_lift_drag,
    "t-bar" to R.string.ski_planner_map_lift_t_bar,
    "j-bar" to R.string.ski_planner_map_lift_j_bar,
    "platter" to R.string.ski_planner_map_lift_platter,
    "rope_tow" to R.string.ski_planner_map_lift_rope_tow,
    "magic_carpet" to R.string.ski_planner_map_lift_magic_carpet,
    "funicular" to R.string.ski_planner_map_lift_funicular,
)

private fun difficultyName(difficulty: String) = when (difficulty) {
    "novice" -> R.string.ski_planner_map_difficulty_novice
    "easy" -> R.string.ski_planner_map_difficulty_easy
    "intermediate" -> R.string.ski_planner_map_difficulty_intermediate
    "advanced" -> R.string.ski_planner_map_difficulty_advanced
    "expert" -> R.string.ski_planner_map_difficulty_expert
    "freeride" -> R.string.ski_planner_map_difficulty_freeride
    "extreme" -> R.string.ski_planner_map_difficulty_extreme
    else -> R.string.ski_planner_map_difficulty_unknown
}

/** The page sends German compass points (N, NO, O, SO, S, SW, W, NW). */
@Composable
private fun windDirection(raw: String): String {
    val res = when (raw) {
        "N" -> R.string.ski_planner_map_wind_n
        "NO" -> R.string.ski_planner_map_wind_ne
        "O" -> R.string.ski_planner_map_wind_e
        "SO" -> R.string.ski_planner_map_wind_se
        "S" -> R.string.ski_planner_map_wind_s
        "SW" -> R.string.ski_planner_map_wind_sw
        "W" -> R.string.ski_planner_map_wind_w
        "NW" -> R.string.ski_planner_map_wind_nw
        else -> null
    }
    return res?.let { stringResource(it) } ?: raw
}

private fun liftKind(type: String?) = when (type) {
    "gondola", "mixed_lift" -> LiftKind.GONDOLA
    "cable_car", "funicular" -> LiftKind.CABLE_CAR
    "chair_lift" -> LiftKind.CHAIR
    "magic_carpet" -> LiftKind.CARPET
    else -> LiftKind.DRAG
}

private const val LIVECAM_ASPECT = 16f / 9f

/** Livecam stills are reloaded once a minute. */
private const val LIVECAM_REFRESH_MILLIS = 60_000L

/** Time the page needs to load another area before the camera can move there. */
private const val AREA_SWITCH_MILLIS = 400L

/** Height of the main screen's offline badge plus its gap. */
private val OFFLINE_BADGE_SPACE = 44.dp

private val PreviewMapArea = MapArea(area = "zillertal", name = "Hochzillertal", pistes = 42, lifts = 21, livecams = 6)

private val PreviewLifts = listOf(
    MapLift(id = 1L, name = "Hochzillertal I", liftType = "gondola", length = 2_350),
    MapLift(id = 2L, name = "Hochzillertal II", liftType = "gondola", length = 1_870),
    MapLift(id = 3L, name = "8er Kristall-Express", liftType = "chair_lift", length = 1_620),
    MapLift(id = 4L, name = "Pfaffenbühel II", liftType = "chair_lift", length = 980),
    MapLift(id = 5L, name = "Kinderland", liftType = "magic_carpet", length = 120),
)

private val PreviewMapLayers = mapOf(
    "pistes" to true,
    "lifts" to true,
    "peaks" to false,
    "livecams" to true,
    "clouds" to false,
)

@PreviewLightDarkGermanLocale
@Composable
private fun MapOverlaysPreview() {
    val resorts = MockSkiData.resorts.filter { it.mapArea != null }
    PlannerPreview {
        Box(Modifier.fillMaxSize().background(PlannerColors.skyTop)) {
            MapHeader(resorts.first(), PreviewMapArea, resorts, onSelect = {})
            MapControls(
                is3d = true,
                onToggle3d = {},
                onNorth = {},
                onLayers = {},
                onLifts = {},
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 16.dp),
            )
            RidingBadge(Modifier.align(Alignment.TopCenter).padding(top = 150.dp))
            CloudPanel(
                MapClouds(hour = 3, clock = "13:00", eighths = 5, windDir = "SW", windSpeed = 25),
                onHour = {},
                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun MapSheetsPreview() {
    PlannerPreview {
        Column(Modifier.background(PlannerColors.surface).padding(top = 16.dp)) {
            LayerSheetContent(
                layers = PreviewMapLayers,
                look = MapLook(snowfall = true, style = MapStyle.NATURAL),
                onToggle = { _, _ -> },
                onSnowfall = {},
                onStyle = {},
            )
            HorizontalDivider(color = PlannerColors.outline)
            LiftListContent(PreviewLifts, PreviewMapArea.name, onPick = {})
        }
    }
}

@PreviewLightDark
@Composable
private fun FeatureSheetPreview() {
    val resort = MockSkiData.resorts.first()
    PlannerPreview {
        Column(Modifier.background(PlannerColors.surface).padding(top = 16.dp)) {
            FeatureSheet(
                MapFeature(
                    kind = "lift",
                    id = 1L,
                    name = resort.lifts.first().name,
                    liftType = "gondola",
                    length = 2_350,
                    drop = 780,
                    top = 1_870,
                    capacity = 2_400,
                ),
                resort,
                onRide = {},
            )
            FeatureSheet(
                MapFeature(
                    kind = "piste",
                    id = 2L,
                    name = "Talabfahrt",
                    difficulty = "intermediate",
                    length = 5_400,
                    drop = 1_050,
                    top = 2_380,
                    bottom = 1_330,
                ),
                resort,
                onRide = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun LivecamSheetPreview() {
    PlannerPreview {
        Column(Modifier.background(PlannerColors.surface).padding(top = 16.dp)) {
            LivecamSheet(
                MapLivecam(
                    id = "kristallhuette",
                    title = "Kristallhütte",
                    lat = 47.27,
                    lng = 11.92,
                    elevation = 2_147,
                    image = "https://example.com/livecam.jpg",
                    preview = "https://example.com/livecam-preview.jpg",
                    demo = true,
                    imageFrom = "Hintertux",
                ),
                onShowInMap = {},
            )
        }
    }
}

private val LivecamJson = Json { encodeDefaults = true }
