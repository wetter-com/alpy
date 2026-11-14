package com.wetter.ski.feature.alpy.area

import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.core.host.ConsentPurpose
import com.wetter.ski.core.host.ConsentState
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.components.AlpyButton
import com.wetter.ski.feature.alpy.components.AlpyButtonSize
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.components.AreaTab
import com.wetter.ski.feature.alpy.components.HourStrip
import com.wetter.ski.feature.alpy.components.NAV_HEIGHT
import com.wetter.ski.feature.alpy.components.hourLabel
import com.wetter.ski.feature.alpy.data.SolarPosition
import com.wetter.ski.feature.alpy.data.liftsFrom
import com.wetter.ski.feature.alpy.data.liftsTo
import com.wetter.ski.feature.alpy.map.DayPill
import com.wetter.ski.feature.alpy.map.ForecastFreshness
import com.wetter.ski.feature.alpy.map.LayerPill
import com.wetter.ski.feature.alpy.map.MapDay
import com.wetter.ski.feature.alpy.map.MapLayer
import com.wetter.ski.feature.alpy.map.forecastAge
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.theme.alpyShadow
import com.wetter.ski.feature.planner.map.MapBridge
import com.wetter.ski.feature.planner.offline.MapTileCache
import kotlinx.coroutines.delay
import org.koin.compose.koinInject
import java.time.LocalDate
import java.time.ZoneId

/**
 * 3D map tab (part-2 `sun3d`): the area's 3D map with two modes, Sun and shade (default) or Day scores; the sheet
 * carries the key, the hour and the day's sun and shade strip with Play. [feature] selects a lift (by name) or a
 * piste (by id) on arrival.
 */
@Suppress("LongMethod", "CyclomaticComplexMethod")
@Composable
fun Area3dScreen(areaId: String, sunMode: Boolean, feature: String?, actions: AreaActions, bridge: MapBridge) {
    val state by areaViewModel(areaId).ui.collectAsStateWithLifecycle()
    val resort = state.resort ?: return
    var layer by rememberSaveable { mutableStateOf(if (sunMode || feature == null) MapLayer.SUN else MapLayer.SCORES) }
    var day by rememberSaveable { mutableStateOf(MapDay.TOMORROW) }
    var hour by rememberSaveable { mutableIntStateOf(SUN_START) }
    var playing by remember { mutableStateOf(false) }
    AreaScaffold(resort.name, AreaTab.MAP_3D, actions) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerLowest)) {
            Row(
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLowest).statusBarsPadding()
                    .height(AlpyDimens.space64).padding(horizontal = AlpyDimens.space4),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BarIcon(
                    R.drawable.ski_alpy_ic_arrow_back,
                    stringResource(R.string.ski_alpy_back_to, resort.name),
                    actions.onBack
                )
                Text(
                    resort.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = AlpyTheme.colors.title,
                    modifier = Modifier.padding(start = AlpyDimens.space4)
                )
            }
            Box(
                Modifier.fillMaxWidth().height(
                    AlpyDimens.strokeHairline
                ).background(MaterialTheme.colorScheme.outlineVariant)
            )
            Box(Modifier.weight(1f).fillMaxWidth()) {
                val mapArea = resort.mapArea
                if (mapArea == null) {
                    Text(
                        stringResource(R.string.ski_alpy_no_3d_map),
                        style = MaterialTheme.typography.bodyLarge,
                        color = AlpyTheme.colors.onSurfaceSecondary,
                        modifier = Modifier.align(Alignment.Center).padding(AlpyDimens.space24),
                    )
                } else {
                    AreaMapView(bridge, mapArea, resort.longitude, resort.latitude, resort.mapZoom, resort.id)
                }
                Row(
                    Modifier.fillMaxWidth().padding(
                        start = AlpyDimens.space16,
                        end = AlpyDimens.space16,
                        top = AlpyDimens.space12
                    ),
                    verticalAlignment = Alignment.Top
                ) {
                    DayPill(day, { day = it })
                    Spacer(Modifier.weight(1f))
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(AlpyDimens.space12)
                    ) {
                        LayerPill(layer, { layer = it })
                        Box(
                            Modifier.size(
                                AlpyDimens.sizeContainerM
                            ).alpyShadow(AlpyTheme.elevation.level2, AlpyDimens.space24 + AlpyDimens.space4)
                                .clip(AlpyShapes.full).background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                .clickable { bridge.call("resetNorth()") },
                            contentAlignment = Alignment.Center,
                        ) {
                            AlpyIcon(
                                R.drawable.ski_alpy_ic_explore,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                contentDescription = stringResource(R.string.ski_alpy_compass)
                            )
                        }
                    }
                }
            }
            Box(
                Modifier.fillMaxWidth().padding(
                    bottom = NAV_HEIGHT + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                )
            ) {
                val date = LocalDate.now().plusDays(if (day == MapDay.TOMORROW) 1 else 0)
                val areaDay = if (day == MapDay.TOMORROW) state.tomorrow else state.today
                Column(
                    Modifier.fillMaxWidth().alpyShadow(AlpyTheme.elevation.level3, AlpyDimens.space24)
                        .clip(RoundedCornerShape(topStart = SHEET_CORNER, topEnd = SHEET_CORNER))
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                        .padding(start = AlpyDimens.space16, end = AlpyDimens.space16, bottom = AlpyDimens.space16),
                    verticalArrangement = Arrangement.spacedBy(AlpyDimens.space12),
                ) {
                    Box(Modifier.fillMaxWidth().height(AlpyDimens.space24), contentAlignment = Alignment.Center) {
                        Box(
                            Modifier.size(
                                width = AlpyDimens.space32,
                                height = AlpyDimens.space4
                            ).clip(AlpyShapes.full).background(MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                    if (layer == MapLayer.SUN) {
                        val sunny = (SUN_START..SUN_END).associateWith { h ->
                            val position = SolarPosition.at(
                                resort.latitude,
                                resort.longitude,
                                date.atTime(h, 0).atZone(ZoneId.systemDefault())
                            )
                            val clouds = areaDay?.forecast?.hours?.firstOrNull {
                                it.start.toLocalDate() == date && it.start.hour == h
                            }?.cloudsEighths ?: 0
                            position.altitude > 0 && clouds <= SUNNY_EIGHTHS
                        }
                        Row(
                            Modifier.semantics(mergeDescendants = true) {}.forecastAge(forecastAge(areaDay)),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8)
                        ) {
                            KeySwatch(true)
                            Text(stringResource(R.string.ski_alpy_key_sun), style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.width(AlpyDimens.space8))
                            KeySwatch(false)
                            Text(
                                stringResource(R.string.ski_alpy_key_shade),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.weight(1f))
                            areaDay?.let { ForecastFreshness(it) }
                        }
                        SunStrip(resort.name, hour, sunny, playing, onHour = {
                            hour = it
                            playing = false
                        }, onPlay = { playing = !playing })
                        LaunchedEffect(playing) {
                            while (playing) {
                                delay(PLAY_STEP_MILLIS)
                                hour = if (hour >= SUN_END) SUN_START else hour + 1
                            }
                        }
                        LaunchedEffect(bridge.ready, hour, day) {
                            if (!bridge.ready) return@LaunchedEffect
                            val sun = SolarPosition.at(
                                resort.latitude,
                                resort.longitude,
                                date.atTime(hour, 0).atZone(ZoneId.systemDefault())
                            )
                            bridge.call("setSun(${sun.azimuth}, ${sun.altitude})")
                        }
                    } else {
                        LaunchedEffect(bridge.ready) { if (bridge.ready) bridge.call("setSun(null, null)") }
                        Text(
                            stringResource(R.string.ski_alpy_scores_sheet, resort.name),
                            style = MaterialTheme.typography.titleMedium,
                            color = AlpyTheme.colors.title,
                        )
                        areaDay?.score?.let { HourStrip(it, resort.liftsFrom, resort.liftsTo) }
                    }
                }
            }
        }
    }
    // this map is tomorrow: webcams (today) off; the one selection the user came for
    LaunchedEffect(bridge.ready) {
        if (!bridge.ready) return@LaunchedEffect
        bridge.call("setLayer('livecams', false)")
        bridge.call("setLayer('clouds', false)")
        when {
            feature == null -> Unit
            feature.toLongOrNull() != null -> bridge.call("showFeature(${feature.toLong()})")
            else -> bridge.call("showLiftNamed('${feature.replace("'", "\\'")}')")
        }
    }
    DisposableEffect(Unit) { onDispose { bridge.call("setSun(null, null)") } }
}

/**
 * Without the map services consent the 3D map cannot load (Esri, AWS and MapLibre get the IP address): what loads
 * from whom, and one Filled action to allow it. Not in the design yet (design/alpy/QUESTIONS.md).
 */
@Composable
private fun MapConsentNeeded(state: ConsentState, consent: ConsentProvider) {
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).padding(AlpyDimens.space24),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            stringResource(R.string.ski_alpy_map_consent_title),
            style = MaterialTheme.typography.headlineSmall,
            color = AlpyTheme.colors.title,
        )
        Text(
            stringResource(R.string.ski_alpy_map_consent_text),
            style = MaterialTheme.typography.bodyLarge,
            color = AlpyTheme.colors.onSurfaceSecondary,
            modifier = Modifier.padding(top = AlpyDimens.space8, bottom = AlpyDimens.space24),
        )
        if (state.status == ConsentState.Status.DECIDED) {
            AlpyButton(
                stringResource(R.string.ski_alpy_map_consent_allow),
                { consent.save(state.granted + ConsentPurpose.MAP_SERVICES) },
                size = AlpyButtonSize.M,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            Text(
                stringResource(R.string.ski_alpy_map_consent_choose_first),
                style = MaterialTheme.typography.bodyMedium,
                color = AlpyTheme.colors.onSurfaceSecondary,
            )
        }
    }
}

/** The area's MapLibre page (the WebView kept by the main screen), gated by the map services consent. */
@Suppress("LongParameterList")
@Composable
private fun AreaMapView(bridge: MapBridge, area: String, lng: Double, lat: Double, zoom: Double, resortId: String) {
    val consent: ConsentProvider = koinInject()
    val consentState by consent.state.collectAsStateWithLifecycle()
    if (!consentState.allows(ConsentPurpose.MAP_SERVICES)) {
        MapConsentNeeded(consentState, consent)
        return
    }
    val context = LocalContext.current
    val tiles: MapTileCache = koinInject()
    val webView = remember(bridge, bridge.generation) {
        (bridge.webView ?: MapBridge.createWebView(context, bridge, tiles)).also {
            if (it.url == null) {
                it.loadUrl(MapBridge.url(area, lng, lat, zoom))
                bridge.focusedId = resortId
            }
        }
    }
    LaunchedEffect(bridge.ready, resortId) {
        if (!bridge.ready || bridge.focusedId == resortId) return@LaunchedEffect
        if (bridge.area?.area != area) {
            bridge.call("setArea('$area')")
            delay(AREA_SWITCH_MILLIS)
        }
        bridge.call("focus($lng, $lat, $zoom)")
        bridge.focusedId = resortId
    }
    LaunchedEffect(bridge.ready) {
        if (bridge.ready) {
            bridge.call("setStyle('winter')")
            bridge.call("setTheme(false)")
        }
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, webView) {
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
    key(webView) {
        AndroidView(factory = {
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView.also { it.onResume() }
        }, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun KeySwatch(sun: Boolean) {
    Box(
        Modifier.size(AlpyDimens.space24).clip(AlpyShapes.extraSmall).background(if (sun) SUN else SHADE),
        contentAlignment = Alignment.Center,
    ) {
        AlpyIcon(
            if (sun) R.drawable.ski_alpy_ic_sun else R.drawable.ski_alpy_ic_shade,
            tint = if (sun) ON_SUN else Color.White,
            size = AlpyDimens.space16,
        )
    }
}

/** The hour and the day's sun and shade strip (08 to 16); tap an hour, or Play through the day. */
@Suppress("LongMethod", "LongParameterList")
@Composable
private fun SunStrip(
    name: String,
    hour: Int,
    sunny: Map<Int, Boolean>,
    playing: Boolean,
    onHour: (Int) -> Unit,
    onPlay: () -> Unit
) {
    val sunHours = sunny.filterValues { it }.keys
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space12)
    ) {
        Column(horizontalAlignment = Alignment.Start) {
            Text("%02d:00".format(hour), style = AlpyTheme.typography.dataMedium, color = AlpyTheme.colors.title)
            val now = sunny[hour] == true
            Row(
                Modifier.clip(
                    AlpyShapes.full
                ).background(
                    if (now) SUN else SHADE
                ).padding(horizontal = AlpyDimens.space8, vertical = AlpyDimens.space2),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space4),
            ) {
                AlpyIcon(
                    if (now) R.drawable.ski_alpy_ic_sun else R.drawable.ski_alpy_ic_shade,
                    tint = if (now) ON_SUN else Color.White,
                    size = AlpyDimens.space16
                )
                Text(
                    stringResource(if (now) R.string.ski_alpy_key_sun else R.string.ski_alpy_key_shade),
                    style = AlpyTheme.typography.labelSmallProminent,
                    color = if (now) ON_SUN else Color.White,
                )
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4)) {
            Text(
                stringResource(
                    R.string.ski_alpy_sun_hours_area,
                    name,
                    if (sunHours.isEmpty()) {
                        stringResource(R.string.ski_alpy_no_sun_hours)
                    } else {
                        stringResource(
                            R.string.ski_alpy_hours_range,
                            hourLabel(sunHours.min()),
                            hourLabel(sunHours.max() + 1)
                        )
                    },
                ),
                style = MaterialTheme.typography.titleSmall,
                color = AlpyTheme.colors.title,
                maxLines = 1,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                sunny.forEach { (h, sun) ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.fillMaxWidth().height(
                                AlpyDimens.space24
                            ).clip(AlpyShapes.extraSmall).background(if (sun) SUN else SHADE)
                                .then(
                                    if (h == hour) {
                                        Modifier.border(
                                            AlpyDimens.strokeControl,
                                            MaterialTheme.colorScheme.secondary,
                                            AlpyShapes.extraSmall
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { onHour(h) },
                        )
                        Text(
                            hourLabel(h),
                            style = if (h == hour) {
                                AlpyTheme.typography.labelSmallProminent
                            } else {
                                MaterialTheme.typography.labelSmall
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        Box(
            Modifier.size(AlpyDimens.sizeContainerM).clip(AlpyShapes.full)
                .border(
                    AlpyDimens.strokeHairline,
                    MaterialTheme.colorScheme.outlineVariant,
                    AlpyShapes.full
                ).clickable(onClick = onPlay),
            contentAlignment = Alignment.Center,
        ) {
            AlpyIcon(
                if (playing) R.drawable.ski_alpy_ic_pause else R.drawable.ski_alpy_ic_play_arrow,
                contentDescription = stringResource(if (playing) R.string.ski_alpy_pause else R.string.ski_alpy_play),
            )
        }
    }
}

/** Kit tokens of the 3D map (kit map3d): the key colours at full strength on the sheet. */
private val SUN = Color(SUN_300)
private val ON_SUN = Color(SUN_900)
private val SHADE = Color(ICE_900)

private const val SUN_300 = 0xFFF5D25B
private const val SUN_900 = 0xFF3A3214
private const val ICE_900 = 0xFF163A50
private const val SUN_START = 8
private const val SUN_END = 16
private const val SUNNY_EIGHTHS = 4
private const val PLAY_STEP_MILLIS = 900L
private const val AREA_SWITCH_MILLIS = 400L
private val SHEET_CORNER = 28.dp
