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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.components.AlpyButton
import com.wetter.ski.feature.alpy.components.AlpyButtonSize
import com.wetter.ski.feature.alpy.components.AlpyButtonStyle
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.components.DataState
import com.wetter.ski.feature.alpy.components.DataStateBanner
import com.wetter.ski.feature.alpy.components.Freshness
import com.wetter.ski.feature.alpy.components.FreshnessLine
import com.wetter.ski.feature.alpy.components.alpyLocale
import com.wetter.ski.feature.alpy.data.AreaDay
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.theme.AlpyWeatherIcons
import com.wetter.ski.feature.alpy.theme.alpyShadow
import com.wetter.ski.feature.planner.conditions.MountainForecast
import com.wetter.ski.feature.planner.data.MapLivecamItem
import com.wetter.ski.feature.planner.data.Resort
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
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

/** The brief activation card (Splash card): title, line, the evening spot, the screen's one Filled action. */
@Composable
fun BriefCtaCard(onStart: () -> Unit, modifier: Modifier = Modifier) {
    SplashCard(
        title = stringResource(R.string.ski_alpy_brief_cta_title),
        text = stringResource(R.string.ski_alpy_brief_cta_text),
        spot = R.drawable.ski_alpy_spot_evening_brief,
        modifier = modifier,
    ) {
        AlpyButton(
            stringResource(R.string.ski_alpy_brief_cta_button),
            onStart,
            size = AlpyButtonSize.M,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** The 3D map card: same splash card, Outlined M (the Filled action is the brief's). */
@Composable
fun SunMapCard(noSun: Boolean, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    SplashCard(
        title = stringResource(if (noSun) R.string.ski_alpy_sun_card_none_title else R.string.ski_alpy_sun_card_title),
        text = stringResource(if (noSun) R.string.ski_alpy_sun_card_none_text else R.string.ski_alpy_sun_card_text),
        spot = R.drawable.ski_alpy_spot_sun_shade,
        modifier = modifier,
    ) {
        AlpyButton(
            stringResource(R.string.ski_alpy_sun_card_button),
            onOpen,
            style = AlpyButtonStyle.OUTLINED,
            size = AlpyButtonSize.M,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Library Splash card: warm top left to blue bottom right, title Title/Large, one line, spot 88 on the right. */
@Composable
private fun SplashCard(
    title: String,
    text: String,
    @DrawableRes spot: Int,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit,
) {
    SplashSurface(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4)) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = AlpyTheme.colors.title)
                Text(text, style = MaterialTheme.typography.bodyMedium, color = AlpyTheme.colors.onSurfaceSecondary)
            }
            Image(painterResource(spot), null, Modifier.width(SPOT).padding(start = AlpyDimens.space8))
        }
        action()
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

/** Weather card: summary line with the weather icon, Sun / Feels like / Gusts, Freshness; opens the forecast. */
@Suppress("LongMethod")
@Composable
fun WeatherCard(day: AreaDay?, date: LocalDate, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val forecastDay = day?.forecast?.day(date)
    PageCard(modifier, onClick = onOpen) {
        LinkCardHead(
            R.drawable.ski_alpy_ic_cloud,
            stringResource(R.string.ski_alpy_weather_title),
            stringResource(R.string.ski_alpy_weather_hint)
        )
        if (day?.forecast == null || forecastDay == null) {
            DataStateBanner(
                DataState.BROKEN,
                stringResource(R.string.ski_alpy_weather_broken, day?.resort?.name.orEmpty())
            )
            FreshnessLine(stringResource(R.string.ski_alpy_forecast_broken), status = Freshness.BROKEN)
            return@PageCard
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space12)
        ) {
            weatherIcon(
                forecastDay.iconCode
            )?.let { Image(painterResource(it), null, Modifier.size(AlpyDimens.space48)) }
            Column {
                Text(
                    date.dayOfWeek.getDisplayName(TextStyle.FULL, alpyLocale()),
                    style = AlpyTheme.typography.labelSmallProminent,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    weatherLine(day.forecast, date),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        val liftHours = day.forecast.hours.filter { it.start.toLocalDate() == date && it.start.hour in LIFT_HOURS }
        Row(horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8)) {
            StatCell(
                R.drawable.ski_alpy_ic_sun,
                stringResource(R.string.ski_alpy_stat_sun),
                stringResource(R.string.ski_alpy_value_hours, forecastDay.sunHours.toInt()),
                Modifier.weight(1f)
            )
            val feels = liftHours.mapNotNull { it.windchill ?: it.temperature }.minOrNull() ?: forecastDay.windchillMin
            StatCell(
                R.drawable.ski_alpy_ic_temperature,
                stringResource(R.string.ski_alpy_stat_feels),
                feels?.let {
                    stringResource(R.string.ski_alpy_value_degrees, it)
                } ?: "–",
                Modifier.weight(1f)
            )
            val gusts = liftHours.mapNotNull { it.gustsKmh }.maxOrNull() ?: forecastDay.gustsKmh
            StatCell(
                R.drawable.ski_alpy_ic_wind_gust,
                stringResource(R.string.ski_alpy_stat_gusts),
                gusts?.let {
                    stringResource(R.string.ski_alpy_value_kmh, it)
                } ?: "–",
                Modifier.weight(1f)
            )
        }
        day.fetchedAt?.let { FreshnessLine(stringResource(R.string.ski_alpy_forecast_at, it.format(TIME))) }
    }
}

@Composable
private fun StatCell(@DrawableRes icon: Int, label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(AlpyShapes.medium).background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(
                start = AlpyDimens.space12,
                end = AlpyDimens.space8,
                top = AlpyDimens.space8,
                bottom = AlpyDimens.space8
            ),
        verticalArrangement = Arrangement.spacedBy(AlpyDimens.space2),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space4)
        ) {
            AlpyIcon(icon, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = AlpyDimens.space16)
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        Text(value, style = AlpyTheme.typography.dataSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
    }
}

/** "Sunny until 14:00, then clouds." from the hours of the lift day. */
@Composable
fun weatherLine(forecast: MountainForecast, date: LocalDate): String {
    val hours = forecast.hours.filter { it.start.toLocalDate() == date && it.start.hour in LIFT_HOURS }
    // snow that falls while the lifts run; overnight snow is in the fresh snow figure and Next snow
    val snow = hours.sumOf { it.snowCm }.roundToInt()
    val sunny = hours.map { (it.cloudsEighths ?: 0) <= SUNNY_EIGHTHS }
    return when {
        snow > 0 -> stringResource(R.string.ski_alpy_weather_snow, snow)
        hours.isEmpty() || sunny.all { !it } -> stringResource(R.string.ski_alpy_weather_cloudy)
        sunny.all { it } -> stringResource(R.string.ski_alpy_weather_sunny_all_day)
        sunny.first() -> stringResource(
            R.string.ski_alpy_weather_sunny_until,
            hourTime(hours[sunny.indexOf(false)].start.hour)
        )
        else -> stringResource(R.string.ski_alpy_weather_sun_from, hourTime(hours[sunny.indexOf(true)].start.hour))
    }
}

private fun hourTime(hour: Int) = "%02d:00".format(hour)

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
            .alpyShadow(AlpyTheme.elevation.level1, AlpyDimens.space16).clip(AlpyShapes.large)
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
            color = AlpyTheme.colors.title,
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

/** Lifts card: "18 of 21 open today", the closed lifts, the resort's source line. */
@Composable
fun LiftsCard(resort: Resort, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    OfficialCard(modifier, onOpen) {
        LinkCardHead(
            R.drawable.ski_alpy_ic_gondola,
            stringResource(R.string.ski_alpy_lifts_title),
            stringResource(R.string.ski_alpy_lifts_hint)
        )
        if (resort.isLive) {
            OfficialFigure(
                "${resort.liftsOpen}",
                pluralStringResource(R.plurals.ski_alpy_lifts_open_today, resort.liftsTotal, resort.liftsTotal)
            )
            val closed = resort.lifts
                .filter { it.state == com.wetter.ski.feature.planner.data.LiftState.CLOSED }
                .map { it.name }
            OfficialLine(
                if (closed.isEmpty()) {
                    stringResource(
                        R.string.ski_alpy_lifts_all_open
                    )
                } else {
                    stringResource(R.string.ski_alpy_lifts_closed_list, closed.joinToString())
                },
            )
        } else {
            OfficialFigure(
                "",
                pluralStringResource(R.plurals.ski_alpy_lifts_count, resort.liftsTotal, resort.liftsTotal)
            )
            OfficialLine(stringResource(R.string.ski_alpy_lifts_no_live))
        }
        OfficialSource(resort.freshness)
    }
}

/** Pistes card: "52 of 60 km open today", snow on the pistes, the resort's source line. */
@Composable
fun PistesCard(resort: Resort, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    OfficialCard(modifier, onOpen) {
        LinkCardHead(
            R.drawable.ski_alpy_ic_piste,
            stringResource(R.string.ski_alpy_pistes_title),
            stringResource(R.string.ski_alpy_pistes_hint)
        )
        if (resort.isLive) {
            OfficialFigure(
                "${resort.pistesOpenKm}",
                stringResource(R.string.ski_alpy_pistes_open_today, resort.pistesTotalKm)
            )
        } else {
            OfficialFigure("", stringResource(R.string.ski_alpy_pistes_km, resort.pistesTotalKm))
        }
        OfficialLine(
            if (resort.snowSummitCm > 0) {
                stringResource(R.string.ski_alpy_pistes_snow, resort.snowValleyCm, resort.snowSummitCm)
            } else {
                stringResource(R.string.ski_alpy_pistes_no_snow)
            },
        )
        OfficialSource(resort.freshness)
    }
}

@Composable
private fun OfficialFigure(value: String, unit: String) {
    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space4)) {
        if (value.isNotEmpty()) {
            Text(
                value,
                style = AlpyTheme.typography.dataMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            unit,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = AlpyDimens.space4)
        )
    }
}

@Composable
private fun OfficialLine(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = AlpyTheme.colors.onSurfaceSecondary,
        maxLines = 2,
        modifier = Modifier.offset(y = -AlpyDimens.space4)
    )
}

/** The resort's source and age: the official signal (D174). */
@Composable
fun OfficialSource(freshness: ResortFreshness) {
    when (freshness) {
        is ResortFreshness.Live -> FreshnessLine(
            stringResource(R.string.ski_alpy_source_live, freshness.minutesAgo),
            status = Freshness.LIVE
        )
        is ResortFreshness.Updated -> FreshnessLine(stringResource(R.string.ski_alpy_source_resort, freshness.time))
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

private val TIME = DateTimeFormatter.ofPattern("HH:mm")
private const val FIRST_LIFT_HOUR = 8
private const val LAST_LIFT_HOUR = 15
private val LIFT_HOURS = FIRST_LIFT_HOUR..LAST_LIFT_HOUR
private const val ICON_BASE_LENGTH = 3
private const val SUNNY_EIGHTHS = 3
private val SPOT = 88.dp
private val CAM_WIDTH = 140.dp
private const val CAM_ASPECT = 1.6f

/** Lets a row reach past the page margin to the screen edges ([margin] on each side), as the live cams do. */
fun Modifier.bleed(margin: androidx.compose.ui.unit.Dp) = layout { measurable, constraints ->
    val extra = (margin * 2).roundToPx()
    val p = measurable.measure(
        constraints.copy(minWidth = constraints.maxWidth + extra, maxWidth = constraints.maxWidth + extra)
    )
    layout(constraints.maxWidth, p.height) { p.place(-margin.roundToPx(), 0) }
}
