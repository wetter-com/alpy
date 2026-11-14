@file:Suppress("TooManyFunctions") // the Weather tab's parts, one file

package com.wetter.ski.feature.alpy.area

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.components.AreaTab
import com.wetter.ski.feature.alpy.components.NAV_HEIGHT
import com.wetter.ski.feature.alpy.components.alpyLocale
import com.wetter.ski.feature.alpy.components.hourLabel
import com.wetter.ski.feature.alpy.data.DayScoreCalculator
import com.wetter.ski.feature.alpy.data.SolarPosition
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyStatusBar
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.visual.PageEnding
import com.wetter.ski.feature.alpy.visual.Peek
import com.wetter.ski.feature.alpy.visual.Peeking
import com.wetter.ski.feature.alpy.visual.SnowPage
import com.wetter.ski.feature.alpy.visual.TearShape
import com.wetter.ski.feature.alpy.visual.cardLight
import com.wetter.ski.feature.alpy.visual.tearDashes
import com.wetter.ski.feature.planner.conditions.MountainDay
import com.wetter.ski.feature.planner.conditions.MountainForecast
import com.wetter.ski.feature.planner.conditions.MountainHour
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.roundToInt
import java.time.format.TextStyle as DayStyle

/**
 * Weather (part-2 `forecast`, `forecast-day6`): the sky header with the area name and up to 16 day tiles, the
 * selected day's summary torn off its facts; for Today and Tomorrow the avalanche danger and hour by hour, from day 3
 * the average temperature; the next snow; the ending.
 */
@Composable
fun AreaWeatherScreen(areaId: String, actions: AreaActions) {
    val viewModel = areaViewModel(areaId)
    val state by viewModel.ui.collectAsStateWithLifecycle()
    val resort = state.resort ?: return
    val today = LocalDate.now()
    // Tomorrow from 17:00, before that Today (D368 (8))
    val first = if (LocalTime.now().isBefore(TOMORROW_FROM)) today else today.plusDays(1)
    var selected by rememberSaveable { mutableLongStateOf(first.toEpochDay()) }
    // a day saved before midnight may be past now: show today instead
    val date = maxOf(LocalDate.ofEpochDay(selected), today)
    AlpyStatusBar()
    AreaScaffold(resort.name, AreaTab.WEATHER, actions) {
        val day = if (date == today) state.today else state.tomorrow
        val forecast = (state.tomorrow ?: state.today)?.forecast
        val bottom = NAV_HEIGHT + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        SnowPage(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = bottom)) {
                if (forecast == null) {
                    WeatherTopBar(resort.name, actions.onBack, Modifier.statusBarsPadding())
                    if (!state.loading) ForecastBroken(onRetry = viewModel::load)
                    return@Column
                }
                WeatherHero(resort.name, resort.latitude, resort.longitude, forecast, date, today, actions.onBack) {
                    selected = it.toEpochDay()
                }
                Column(
                    Modifier.padding(horizontal = AlpyDimens.space16),
                    verticalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
                ) {
                    val hourly = !date.isAfter(today.plusDays(1))
                    if (hourly) {
                        state.avalanche?.let { AvalancheSection(it, Modifier.padding(top = AlpyDimens.space24)) }
                        day?.let { HourByHour(it, date) }
                    } else {
                        DayAverageCard(forecast.day(date), Modifier.padding(top = AlpyDimens.space24))
                    }
                    MoreSnowCard(forecast, date) { selected = it.toEpochDay() }
                }
                PageEnding(Modifier.padding(top = AlpyDimens.space8))
            }
        }
    }
}

/** The page's own top: Back and the area name (Headline/Small), scrolling away with the page. */
@Composable
private fun WeatherTopBar(name: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().height(AlpyDimens.space64).padding(horizontal = AlpyDimens.space4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BarIcon(R.drawable.ski_alpy_ic_arrow_back, stringResource(R.string.ski_alpy_back_to, name), onBack)
        Text(
            name,
            style = MaterialTheme.typography.headlineSmall,
            color = AlpyTheme.colors.title,
            modifier = Modifier.padding(start = AlpyDimens.space8),
        )
    }
}

/**
 * The hero (kv-hero --weather): the day's sky behind the top bar and the day tiles, the white sheet with the summary,
 * the tear and the facts, its foot curved (28).
 */
@Suppress("LongMethod", "LongParameterList")
@Composable
private fun WeatherHero(
    name: String,
    latitude: Double,
    longitude: Double,
    forecast: MountainForecast,
    date: LocalDate,
    today: LocalDate,
    onBack: () -> Unit,
    onDay: (LocalDate) -> Unit,
) {
    val day = forecast.day(date)
    val hours = forecast.hours.filter {
        it.start.toLocalDate() == date && it.start.hour in DayScoreCalculator.STRIP_HOURS
    }
    val snowy = (day?.freshSnowCm ?: 0) > 0 || hours.any { it.snowCm > 0 }
    var tearAt by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current
    val outline = MaterialTheme.colorScheme.outline
    Column(
        Modifier.fillMaxWidth().cardLight(FOOT)
            .clip(TearShape(0.dp, tearAt, bottomCorner = FOOT))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .tearDashes(tearAt, outline),
    ) {
        Box(Modifier.fillMaxWidth().onSizeChanged { tearAt = with(density) { it.height.toDp() } }) {
            Image(
                painterResource(if (snowy) R.drawable.ski_alpy_head_snow else R.drawable.ski_alpy_head_clear),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.matchParentSizeTop(SKY),
            )
            if (snowy) {
                Image(
                    painterResource(R.drawable.ski_alpy_forecast_snowfall),
                    contentDescription = null,
                    contentScale = ContentScale.FillWidth,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.matchParentSizeTop(SKY),
                )
            }
            Column(Modifier.statusBarsPadding()) {
                WeatherTopBar(name, onBack)
                DayTiles(forecast, date, today, onDay)
                DaySummary(forecast, day, hours, date, today, Modifier.padding(AlpyDimens.space16))
            }
        }
        DayFacts(day, hours, date, today, latitude, longitude)
    }
}

/** Sizes an image to the parent's width and [height] at the top, without taking part in its height. */
private fun Modifier.matchParentSizeTop(height: androidx.compose.ui.unit.Dp) = this.then(
    Modifier.layout { measurable, constraints ->
        val h = height.roundToPx()
        val p = measurable.measure(constraints.copy(minWidth = constraints.maxWidth, minHeight = h, maxHeight = h))
        layout(0, 0) { p.place(0, 0) }
    },
)

/** The 16-day strip (kv-days): Today, Tomorrow, then "Sun 15"; icon and the top's day average; selected = ring. */
@Composable
private fun DayTiles(forecast: MountainForecast, date: LocalDate, today: LocalDate, onDay: (LocalDate) -> Unit) {
    val days = forecast.days.filter { !it.date.isBefore(today) }.take(DAYS)
    LazyRow(
        contentPadding = PaddingValues(horizontal = AlpyDimens.space16, vertical = AlpyDimens.space8),
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        itemsIndexed(days, key = { _, d -> d.date.toEpochDay() }) { i, d ->
            if (i == 2) {
                // hour by hour ends after Tomorrow
                Box(
                    Modifier.padding(end = AlpyDimens.space8).width(AlpyDimens.strokeHairline).height(DIVIDER)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
            }
            DayTile(d, today, selected = d.date == date) { onDay(d.date) }
        }
    }
}

@Composable
private fun DayTile(day: MountainDay, today: LocalDate, selected: Boolean, onClick: () -> Unit) {
    val label = when (day.date) {
        today -> stringResource(R.string.ski_alpy_today)
        today.plusDays(1) -> stringResource(R.string.ski_alpy_tomorrow)
        else -> stringResource(
            R.string.ski_alpy_day_short,
            day.date.dayOfWeek.getDisplayName(DayStyle.SHORT, alpyLocale()).trimEnd('.'),
            day.date.dayOfMonth,
        )
    }
    val shape = AlpyShapes.large
    Column(
        Modifier.width(TILE_W)
            .then(if (selected) Modifier.cardLight(AlpyDimens.space16) else Modifier)
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.surfaceContainerLowest else TileFill)
            .then(
                if (selected) Modifier.border(SELECTED_RING, MaterialTheme.colorScheme.secondary, shape) else Modifier
            )
            .selectable(selected, onClick = onClick, role = Role.Tab)
            .padding(vertical = AlpyDimens.space12),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
    ) {
        Text(
            label,
            style = if (selected) AlpyTheme.typography.labelSmallProminent else MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
        weatherIcon(day.iconCode)?.let { Image(painterResource(it), null, Modifier.size(AlpyDimens.space32)) }
        Text(
            dayAverage(day)?.let(::degrees).orEmpty(),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** The day's answer: the big icon, one sentence, and the average with the coldest feel (Today and Tomorrow). */
@Suppress("LongParameterList")
@Composable
private fun DaySummary(
    forecast: MountainForecast,
    day: MountainDay?,
    hours: List<MountainHour>,
    date: LocalDate,
    today: LocalDate,
    modifier: Modifier = Modifier,
) {
    val hourly = !date.isAfter(today.plusDays(1))
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space16)
    ) {
        weatherIcon(day?.iconCode)?.let { Image(painterResource(it), null, Modifier.size(SUMMARY_ICON)) }
        Column(verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4)) {
            Text(
                if (hourly || day?.weatherText == null) weatherLine(forecast, date) else day.weatherText,
                style = MaterialTheme.typography.titleLarge,
                color = AlpyTheme.colors.title,
            )
            if (hourly) {
                val average = day?.let(::dayAverage)
                val feels = hours.mapNotNull { it.windchill ?: it.temperature }.minOrNull()
                if (average != null && feels != null) {
                    Text(
                        stringResource(R.string.ski_alpy_average_feels, degrees(average), degrees(feels)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
                ) {
                    AlpyIcon(
                        R.drawable.ski_alpy_ic_help,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        size = 20.dp
                    )
                    Text(
                        stringResource(
                            R.string.ski_alpy_can_still_change,
                            date.dayOfWeek.getDisplayName(DayStyle.FULL, alpyLocale())
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

/** Sun, Snow and Gusts of the day under the tear; for Today and Tomorrow with their hours. */
@Suppress("LongParameterList", "CyclomaticComplexMethod")
@Composable
private fun DayFacts(
    day: MountainDay?,
    hours: List<MountainHour>,
    date: LocalDate,
    today: LocalDate,
    latitude: Double,
    longitude: Double,
) {
    val hourly = !date.isAfter(today.plusDays(1))
    // clear hours with the sun above the horizon (mid-hour), as on the 3D map's sun strip
    val sunny = if (hourly) {
        hours.filter { h ->
            val sun = SolarPosition.at(
                latitude,
                longitude,
                h.start.plusMinutes(HALF_HOUR).atZone(ZoneId.systemDefault())
            )
            sun.altitude > 0 && (h.cloudsEighths ?: 0) <= SUNNY_EIGHTHS
        }
    } else {
        emptyList()
    }
    val snowHours = hours.filter { it.snowCm > 0 }
    val snow = if (hourly) snowHours.sumOf { it.snowCm }.roundToInt() else day?.freshSnowCm ?: 0
    val gusts = if (hourly) hours.maxOfOrNull { it.gustsKmh ?: 0 } else day?.gustsKmh
    val strong = hours.filter { (it.gustsKmh ?: 0) >= STRONG_GUSTS }
    val sunHours = if (hourly) sunny.size else day?.sunHours?.roundToInt() ?: 0
    FactCells(
        listOf(
            Fact(
                R.drawable.ski_alpy_ic_sun,
                stringResource(R.string.ski_alpy_stat_sun),
                stringResource(R.string.ski_alpy_value_hours, sunHours),
                if (hourly) hourRange(sunny) else null,
            ),
            Fact(
                R.drawable.ski_alpy_ic_fresh_snow,
                stringResource(R.string.ski_alpy_stat_snow),
                stringResource(R.string.ski_alpy_snow_cm, snow),
                snowHours.firstOrNull()?.takeIf { hourly }
                    ?.let { stringResource(R.string.ski_alpy_from_hour, hourLabel(it.start.hour)) },
            ),
            Fact(
                R.drawable.ski_alpy_ic_wind_gust,
                stringResource(R.string.ski_alpy_stat_gusts),
                gusts?.let { stringResource(R.string.ski_alpy_value_kmh, it) } ?: "–",
                if (hourly) hourRange(strong) else null,
            ),
        ),
        Modifier.padding(vertical = AlpyDimens.space16),
    )
}

/** "09 to 13": the first run of back-to-back [hours] (a gap ends it, so "09 to 16" never spans a cloudy 12). */
@Composable
private fun hourRange(hours: List<MountainHour>): String? {
    val first = hours.firstOrNull() ?: return null
    var last = first
    for (h in hours.drop(1)) {
        if (h.start != last.start.plusHours(1)) break
        last = h
    }
    return stringResource(R.string.ski_alpy_hours_range, hourLabel(first.start.hour), hourLabel(last.start.hour + 1))
}

/**
 * The avalanche danger (kv-aval-split, Today and Tomorrow only): the official word with the library icon. The bulletin
 * gives no elevation bands here, so one row.
 */
@Composable
private fun AvalancheSection(avalanche: Avalanche, modifier: Modifier = Modifier) {
    val level = (avalanche as? Avalanche.Level)?.level
    Column(modifier, verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4)) {
        SectionHeading(stringResource(R.string.ski_alpy_aval_section))
        val shape = AlpyShapes.large
        Row(
            Modifier.fillMaxWidth().clip(shape).background(MaterialTheme.colorScheme.surfaceContainerLowest)
                .border(AlpyDimens.strokeHairline, MaterialTheme.colorScheme.outlineVariant, shape)
                .padding(AlpyDimens.space16),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
        ) {
            Image(painterResource(avalancheIcon(level)), null, Modifier.size(AlpyDimens.space32))
            Text(
                stringResource(
                    when {
                        level != null -> avalancheWord(level, short = true)
                        avalanche == Avalanche.Broken -> R.string.ski_alpy_aval_broken
                        else -> R.string.ski_alpy_aval_none_title
                    },
                ),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** From day 3: the day's average temperature at the top over the mountain picture (kv-dayfc). */
@Composable
private fun DayAverageCard(day: MountainDay?, modifier: Modifier = Modifier) {
    val average = day?.let(::dayAverage) ?: return
    WhiteCard(modifier) {
        Text(
            stringResource(R.string.ski_alpy_average_temperature),
            style = MaterialTheme.typography.titleLarge,
            color = AlpyTheme.colors.title,
        )
        Box(Modifier.fillMaxWidth().aspectRatio(DAYFC_RATIO)) {
            Image(
                painterResource(R.drawable.ski_alpy_dayfc_temp),
                null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )
            Column(
                Modifier.align(Alignment.TopEnd).padding(end = AlpyDimens.space24),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    degrees(average),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    stringResource(R.string.ski_alpy_at_the_top),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AlpyTheme.colors.onSurfaceSecondary,
                )
            }
        }
    }
}

/** "More snow": the next day with new snow after the shown one, its amount; opens that day. */
@Composable
private fun MoreSnowCard(forecast: MountainForecast, date: LocalDate, onDay: (LocalDate) -> Unit) {
    val next = forecast.days.firstOrNull { it.date.isAfter(date) && it.freshSnowCm > 0 } ?: return
    val card = @Composable {
        WhiteCard(onClick = { onDay(next.date) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4)) {
                    Text(
                        stringResource(R.string.ski_alpy_more_snow),
                        style = AlpyTheme.typography.labelSmallProminent,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        next.date.dayOfWeek.getDisplayName(DayStyle.FULL, alpyLocale()),
                        style = MaterialTheme.typography.headlineSmall,
                        color = AlpyTheme.colors.title,
                    )
                    Text(
                        stringResource(R.string.ski_alpy_snow_cm, next.freshSnowCm),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Chevron()
            }
        }
    }
    // the character with snow on its head from 10 cm (kit/visual-peek.md)
    if (next.freshSnowCm >= MORE_SNOW_PEEK_CM) Peeking(Peek.MORE_SNOW) { card() } else card()
}

/** The top's day average, from the day's lowest and highest. */
internal fun dayAverage(day: MountainDay): Int? =
    day.tempMin?.let { min -> day.tempMax?.let { max -> (min + max) / 2 } }

/** "−8°" with the true minus sign. */
internal fun degrees(t: Int) = "$t°".replace('-', '−')

private val TOMORROW_FROM: LocalTime = LocalTime.parse("17:00")
private const val DAYS = 16
private const val HALF_HOUR = 30L
private const val SUNNY_EIGHTHS = 3
private const val STRONG_GUSTS = 50
private const val MORE_SNOW_PEEK_CM = 10
private const val DAYFC_RATIO = 328f / 160f
private val FOOT = 28.dp
private val SKY = 240.dp
private val TILE_W = 64.dp
private val DIVIDER = 72.dp
private val SUMMARY_ICON = 64.dp
private val SELECTED_RING = 2.dp

/** The day tiles' soft fill on the sky. */
private val TileFill = Color(TILE_FILL)
private const val TILE_FILL = 0x99FFFFFF
