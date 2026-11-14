@file:Suppress("TooManyFunctions") // the section cards of the ski area page

package com.wetter.ski.feature.alpy.area

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.components.DataState
import com.wetter.ski.feature.alpy.components.DataStateBanner
import com.wetter.ski.feature.alpy.components.Freshness
import com.wetter.ski.feature.alpy.components.FreshnessLine
import com.wetter.ski.feature.alpy.components.hourLabel
import com.wetter.ski.feature.alpy.data.AreaDay
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.theme.AlpyWeatherIcons
import com.wetter.ski.feature.alpy.theme.alpyShadow
import com.wetter.ski.feature.alpy.visual.CapTier
import com.wetter.ski.feature.alpy.visual.SnowCapped
import com.wetter.ski.feature.alpy.visual.TearShape
import com.wetter.ski.feature.alpy.visual.cardLight
import com.wetter.ski.feature.alpy.visual.tearDashes
import com.wetter.ski.feature.planner.conditions.MountainForecast
import com.wetter.ski.feature.planner.data.MapLivecamItem
import java.time.LocalDate
import kotlin.math.roundToInt
import com.wetter.ski.feature.planner.data.Freshness as ResortFreshness

/** Page card: white, no edge, Elevation/1, corner 16 (Alpy's own data: forecast, score). */
@Composable
fun PageCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: PaddingValues = PaddingValues(AlpyDimens.space16),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.fillMaxWidth().alpyShadow(AlpyTheme.elevation.level1, AlpyDimens.space16).clip(AlpyShapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(AlpyDimens.space12),
        content = content,
    )
}

/** Official card (the resort's data): white, 1 dp outline-variant, no shadow; the source line says whose. */
@Composable
fun OfficialCard(modifier: Modifier = Modifier, onClick: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().clip(AlpyShapes.large).background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(AlpyDimens.strokeHairline, MaterialTheme.colorScheme.outlineVariant, AlpyShapes.large)
            .clickable(onClick = onClick).padding(AlpyDimens.space16),
        verticalArrangement = Arrangement.spacedBy(AlpyDimens.space12),
        content = content,
    )
}

/** Section link card head: icon, title, noun hint and chevron (the whole card is the target). */
@Composable
fun LinkCardHead(@DrawableRes icon: Int, title: String, hint: String) {
    Row(Modifier.fillMaxWidth().heightIn(min = AlpyDimens.space24), verticalAlignment = Alignment.CenterVertically) {
        AlpyIcon(icon, tint = AlpyTheme.colors.title, size = AlpyDimens.sizeIconSm)
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = AlpyTheme.colors.title,
            modifier = Modifier.padding(start = AlpyDimens.space8).weight(1f),
        )
        Text(hint, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        AlpyIcon(
            R.drawable.ski_alpy_ic_chevron_right,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = AlpyDimens.space4)
        )
    }
}

/** The library Splash card surface: warm top left to blue bottom right, Elevation/1, corner 16, padding 16. */
@Composable
fun SplashSurface(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().alpyShadow(AlpyTheme.elevation.level1, AlpyDimens.space16).clip(AlpyShapes.large)
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.tertiaryContainer,
                        MaterialTheme.colorScheme.surfaceContainerLowest,
                        AlpyTheme.colors.ice
                    ),
                ),
            )
            .padding(AlpyDimens.space16),
        verticalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
        content = content,
    )
}

/**
 * Weather tomorrow (kit/weather-card.md in the r6 pass): head with the chevron, the big icon and one sentence, then
 * torn off the facts Sun / Feels like / Gusts. The snow load on top follows the day's new snow (kit/visual-cap.md).
 */
@Suppress("CyclomaticComplexMethod", "LongMethod")
@Composable
fun WeatherCard(day: AreaDay?, date: LocalDate, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val forecastDay = day?.forecast?.day(date)
    val liftHours = day?.forecast?.hours.orEmpty()
        .filter { it.start.toLocalDate() == date && it.start.hour in LIFT_HOURS }
    val newSnow = liftHours.sumOf { it.snowCm }.roundToInt().takeIf { forecastDay != null }
    SnowCapped(CapTier.of(newSnow), modifier) {
        var tearAt by remember { mutableStateOf(0.dp) }
        val density = LocalDensity.current
        val outline = MaterialTheme.colorScheme.outline
        Column(
            Modifier.fillMaxWidth().cardLight(AlpyDimens.space16).clip(TearShape(AlpyDimens.space16, tearAt))
                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                .clickable(onClick = onOpen, role = Role.Button)
                .then(if (forecastDay != null) Modifier.tearDashes(tearAt, outline) else Modifier),
        ) {
            Column(
                Modifier.fillMaxWidth().onSizeChanged { tearAt = with(density) { it.height.toDp() } }
                    .padding(AlpyDimens.space16),
                verticalArrangement = Arrangement.spacedBy(AlpyDimens.space12),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    AlpyIcon(R.drawable.ski_alpy_ic_cloud, tint = AlpyTheme.colors.title)
                    Text(
                        stringResource(R.string.ski_alpy_weather_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = AlpyTheme.colors.title,
                        modifier = Modifier.padding(start = AlpyDimens.space12).weight(1f),
                    )
                    Chevron()
                }
                if (day?.forecast == null || forecastDay == null) {
                    DataStateBanner(
                        DataState.BROKEN,
                        stringResource(R.string.ski_alpy_weather_broken, day?.resort?.name.orEmpty())
                    )
                    FreshnessLine(stringResource(R.string.ski_alpy_forecast_broken), status = Freshness.BROKEN)
                    return@Column
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space16)
                ) {
                    weatherIcon(forecastDay.iconCode)?.let { Image(painterResource(it), null, Modifier.size(WX_ICON)) }
                    Text(
                        weatherLine(day.forecast, date),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            if (day?.forecast != null && forecastDay != null) {
                val feels = liftHours.mapNotNull { it.windchill ?: it.temperature }.minOrNull()
                    ?: forecastDay.windchillMin
                val gusts = liftHours.mapNotNull { it.gustsKmh }.maxOrNull() ?: forecastDay.gustsKmh
                FactCells(
                    listOf(
                        Triple(
                            R.drawable.ski_alpy_ic_sun,
                            stringResource(R.string.ski_alpy_stat_sun),
                            stringResource(R.string.ski_alpy_value_hours, forecastDay.sunHours.toInt()),
                        ),
                        Triple(
                            R.drawable.ski_alpy_ic_temperature,
                            stringResource(R.string.ski_alpy_stat_feels),
                            feels?.let { stringResource(R.string.ski_alpy_value_degrees, it) } ?: "–",
                        ),
                        Triple(
                            R.drawable.ski_alpy_ic_wind_gust,
                            stringResource(R.string.ski_alpy_stat_gusts),
                            gusts?.let { stringResource(R.string.ski_alpy_value_kmh, it) } ?: "–",
                        ),
                    ),
                    Modifier.padding(vertical = AlpyDimens.space16),
                )
            }
        }
    }
}

/** "Sunny until 14:00, then clouds." from the hours of the lift day. */
@Composable
fun weatherLine(forecast: MountainForecast, date: LocalDate): String {
    val hours = forecast.hours.filter { it.start.toLocalDate() == date && it.start.hour in LIFT_HOURS }
    // snow that falls while the lifts run; overnight snow is in the fresh snow figure and Next snow
    val snow = hours.sumOf { it.snowCm }.roundToInt()
    val sunny = hours.map { (it.cloudsEighths ?: 0) <= SUNNY_EIGHTHS }
    val firstSnow = hours.firstOrNull { it.snowCm > 0 }?.start?.hour
    return when {
        firstSnow != null && sunny.firstOrNull() == true && firstSnow > hours.first().start.hour ->
            stringResource(R.string.ski_alpy_weather_sun_then_snow, hourLabel(firstSnow - 1), hourLabel(firstSnow))
        snow > 0 -> stringResource(R.string.ski_alpy_weather_snow, snow)
        hours.isEmpty() || sunny.all { !it } -> stringResource(R.string.ski_alpy_weather_cloudy)
        sunny.all { it } -> stringResource(R.string.ski_alpy_weather_sunny_all_day)
        sunny.first() -> stringResource(
            R.string.ski_alpy_weather_sunny_until,
            hourLabel(hours[sunny.indexOf(false)].start.hour)
        )
        else -> stringResource(R.string.ski_alpy_weather_sun_from, hourLabel(hours[sunny.indexOf(true)].start.hour))
    }
}

/** The flat weather icon for a wetter.com icon code ("d_110"); unknown codes fall back to the day's base icon. */
fun weatherIcon(
    code: String?
): Int? = code?.let { AlpyWeatherIcons[it] ?: AlpyWeatherIcons[it.take(ICON_BASE_LENGTH) + "0"] }

/** Live cams row: tiles 140 wide, 16:10 photo with the Live badge, the place caption; bleeds to the edges. */
@Composable
fun LiveCamsRow(cams: List<MapLivecamItem>, onOpen: (MapLivecamItem) -> Unit, modifier: Modifier = Modifier) {
    LazyRow(
        modifier,
        contentPadding = PaddingValues(horizontal = AlpyDimens.space16),
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
    ) {
        items(cams, key = { it.id }) { cam -> LiveCamTile(cam) { onOpen(cam) } }
    }
}

@Composable
private fun LiveCamTile(cam: MapLivecamItem, onClick: () -> Unit) {
    val description = stringResource(R.string.ski_alpy_live_cam_open, cam.title)
    Column(
        Modifier.width(CAM_WIDTH).padding(vertical = AlpyDimens.space4)
            .cardLight(AlpyDimens.space16).clip(AlpyShapes.large)
            .background(
                MaterialTheme.colorScheme.surfaceContainerLowest
            ).clickable(onClickLabel = description, onClick = onClick),
    ) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(CAM_ASPECT).background(MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            AsyncImage(
                model = cam.thumbnail.replace("<<WIDTH>>", "400").replace("<<HEIGHT>>", "250"),
                contentDescription = cam.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            Row(
                Modifier.padding(AlpyDimens.space8).height(AlpyDimens.space24).clip(AlpyShapes.full)
                    .background(
                        MaterialTheme.colorScheme.inverseSurface
                    ).padding(start = AlpyDimens.space4, end = AlpyDimens.space8),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AlpyIcon(
                    R.drawable.ski_alpy_ic_play_arrow,
                    tint = MaterialTheme.colorScheme.inverseOnSurface,
                    size = AlpyDimens.space16
                )
                Text(
                    stringResource(R.string.ski_alpy_live),
                    style = AlpyTheme.typography.labelSmallProminent,
                    color = MaterialTheme.colorScheme.inverseOnSurface
                )
            }
        }
        Text(
            // the cam's place ("Drehrestaurant Allalin" from "Saas-Fee - Drehrestaurant Allalin")
            cam.title.substringAfter(" - ").ifBlank { cam.title },
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            modifier = Modifier.padding(
                start = AlpyDimens.space12,
                end = AlpyDimens.space12,
                top = AlpyDimens.space8,
                bottom = AlpyDimens.space12
            ),
        )
    }
}

/**
 * The resort's source and age. Shown only when the data is not fresh (D256); healthy, the source and age are for
 * screen readers only.
 */
@Composable
fun OfficialSource(freshness: ResortFreshness) {
    when (freshness) {
        is ResortFreshness.Live -> HealthySource(stringResource(R.string.ski_alpy_source_live, freshness.minutesAgo))
        is ResortFreshness.Updated -> HealthySource(stringResource(R.string.ski_alpy_source_resort, freshness.time))
        is ResortFreshness.Fallback -> FreshnessLine(
            "${freshness.what} ${freshness.age} · ${freshness.source}",
            status = Freshness.DEGRADED
        )
        is ResortFreshness.NoLiveStatus -> FreshnessLine(
            stringResource(R.string.ski_alpy_source_tourispo),
            status = Freshness.FALLBACK
        )
        is ResortFreshness.Degraded -> FreshnessLine(
            "${freshness.reason} · ${freshness.age}",
            status = Freshness.DEGRADED
        )
        is ResortFreshness.CouldChange -> FreshnessLine(freshness.reason, status = Freshness.DEGRADED)
    }
}

private const val FIRST_LIFT_HOUR = 8
private const val LAST_LIFT_HOUR = 15
private val LIFT_HOURS = FIRST_LIFT_HOUR..LAST_LIFT_HOUR
private const val ICON_BASE_LENGTH = 3
private const val SUNNY_EIGHTHS = 3
private val WX_ICON = 56.dp
private val CAM_WIDTH = 140.dp
private const val CAM_ASPECT = 1.6f

/** A healthy source and age: not drawn, read by screen readers (kit-sr-only). */
@Composable
private fun HealthySource(text: String) {
    Box(Modifier.size(0.dp).semantics { contentDescription = text })
}

/** Lets a row reach past the page margin to the screen edges ([margin] on each side), as the live cams do. */
fun Modifier.bleed(margin: androidx.compose.ui.unit.Dp) = layout { measurable, constraints ->
    val extra = (margin * 2).roundToPx()
    val p = measurable.measure(
        constraints.copy(minWidth = constraints.maxWidth + extra, maxWidth = constraints.maxWidth + extra)
    )
    layout(constraints.maxWidth, p.height) { p.place(-margin.roundToPx(), 0) }
}
