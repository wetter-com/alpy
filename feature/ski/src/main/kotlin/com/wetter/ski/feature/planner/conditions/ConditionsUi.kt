@file:Suppress("TooManyFunctions") // one card per kind of condition, each small

package com.wetter.ski.feature.planner.conditions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Landslide
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.ShortDateFormat
import com.wetter.ski.feature.planner.data.LiftStatus
import com.wetter.ski.feature.planner.data.MapLivecamItem
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.SectionHeader
import com.wetter.ski.feature.planner.designsystem.staggeredAppear
import com.wetter.ski.feature.planner.dotted
import com.wetter.ski.feature.planner.formatMetres
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

// --- state from the ViewModel (sample data in previews, where there is no Koin graph with the API)

@Composable
fun rememberResortConditions(resortId: String): ConditionsUiState {
    if (LocalInspectionMode.current) return previewConditionsState(resortId)
    val viewModel: ConditionsViewModel = koinViewModel()
    val state by viewModel.conditions(resortId).collectAsStateWithLifecycle()
    return state
}

@Composable
fun rememberBestDay(): BestDayUiState? {
    if (LocalInspectionMode.current) return previewBestDay()
    val viewModel: ConditionsViewModel = koinViewModel()
    val state by viewModel.bestDay().collectAsStateWithLifecycle()
    return state
}

@Composable
fun rememberNearestLivecam(resortId: String): MapLivecamItem? {
    if (LocalInspectionMode.current) return null
    val viewModel: ConditionsViewModel = koinViewModel()
    val state by viewModel.livecam(resortId).collectAsStateWithLifecycle()
    return state
}

// --- sections

/**
 * The resort's conditions from wetter.com for [day] (today by default): safety, snow, wind, slopes, what to pack,
 * the written forecast and, with [withClimate], the typical weather by month.
 */
@Composable
fun ColumnScope.ResortConditionsSection(
    state: ConditionsUiState,
    resort: Resort,
    day: LocalDate? = null,
    withClimate: Boolean = true,
) {
    SectionHeader(stringResource(R.string.ski_planner_conditions_title))
    val ready = state as? ConditionsUiState.Ready ?: return
    val conditions = ready.conditions
    val date = day ?: ready.today
    val forecast = conditions.forecast
    var index = 0
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!conditions.safety.isEmpty) SafetyCard(conditions.safety, Modifier.staggeredAppear(index++))
        if (forecast == null) {
            Text(
                stringResource(R.string.ski_planner_conditions_unavailable),
                style = MaterialTheme.typography.bodyMedium,
                color = PlannerColors.inkMuted,
            )
        } else {
            SnowForecastCard(forecast, ready.today, Modifier.staggeredAppear(index++))
            WindCard(forecast, date, resort.lifts, Modifier.staggeredAppear(index++))
            forecast.snowConditions(date, resort.baseAltitude)?.let {
                SnowConditionsCard(it, Modifier.staggeredAppear(index++))
            }
            forecast.day(date)?.packingTips()?.takeIf { it.isNotEmpty() }?.let {
                PackingCard(date, it, Modifier.staggeredAppear(index++))
            }
        }
        conditions.forecastText?.let { ForecastTextCard(it, Modifier.staggeredAppear(index++)) }
        if (withClimate) conditions.climate?.let { ClimateCard(it, date.monthValue, Modifier.staggeredAppear(index)) }
    }
    Text(
        stringResource(R.string.ski_planner_conditions_source),
        style = MaterialTheme.typography.bodySmall,
        color = PlannerColors.inkFaint,
        modifier = Modifier.padding(top = 8.dp),
    )
}

// --- cards

@Composable
fun SafetyCard(safety: Safety, modifier: Modifier = Modifier) {
    PlannerCard(modifier.fillMaxWidth()) {
        safety.avalancheLevel?.let { level ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(avalancheColor(level)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "$level",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (level >= AVALANCHE_DARK_FROM) Color.White else AVALANCHE_INK,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.ski_planner_avalanche_title, level, avalancheLevelName(level)),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        stringResource(
                            if (level >= AVALANCHE_CAUTION_FROM) {
                                R.string.ski_planner_avalanche_advice_high
                            } else {
                                R.string.ski_planner_avalanche_advice_low
                            },
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = PlannerColors.inkMuted,
                    )
                }
                Icon(Icons.Rounded.Landslide, null, tint = PlannerColors.inkMuted, modifier = Modifier.size(20.dp))
            }
        }
        safety.warnings.forEachIndexed { i, warning ->
            if (i > 0 || safety.avalancheLevel != null) Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    Icons.Rounded.WarningAmber,
                    null,
                    tint = if (warning.severity >= SEVERE_WARNING) PlannerColors.bad else PlannerColors.warn,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(warning.headline, style = MaterialTheme.typography.titleSmall)
                    warning.until?.let {
                        Text(
                            stringResource(R.string.ski_planner_warning_until, it.format(DAY_TIME)),
                            style = MaterialTheme.typography.bodySmall,
                            color = PlannerColors.inkMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SnowForecastCard(forecast: MountainForecast, today: LocalDate, modifier: Modifier = Modifier) {
    val powder = forecast.powder(today)
    PlannerCard(
        modifier.fillMaxWidth(),
        background = if (powder != null) PlannerColors.primary else PlannerColors.surface,
    ) {
        val ink = if (powder != null) PlannerColors.onPrimary else PlannerColors.ink
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.AcUnit, null, tint = ink, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                when {
                    powder != null -> stringResource(R.string.ski_planner_powder_title, powder.totalCm)
                    else -> forecast.nextSnow(today)?.let {
                        stringResource(R.string.ski_planner_next_snow, it.date.format(ShortDateFormat), it.cm)
                    } ?: stringResource(R.string.ski_planner_no_snow_week)
                },
                style = MaterialTheme.typography.titleMedium,
                color = ink,
            )
        }
        powder?.let {
            Text(
                stringResource(R.string.ski_planner_powder_text, it.peakDate.format(ShortDateFormat), it.peakCm),
                style = MaterialTheme.typography.bodyMedium,
                color = ink.copy(alpha = 0.85f),
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

@Composable
fun WindCard(forecast: MountainForecast, date: LocalDate, lifts: List<LiftStatus>, modifier: Modifier = Modifier) {
    val holds = forecast.windHolds(date, lifts)
    val skiHours = forecast.hours.filter { it.time.toLocalDate() == date && it.time.hour in BAR_HOURS }
    if (skiHours.isEmpty() && holds.isEmpty()) return
    PlannerCard(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Air, null, tint = PlannerColors.ink, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                stringResource(R.string.ski_planner_wind_title, date.format(ShortDateFormat)),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        if (skiHours.isNotEmpty()) GustBars(skiHours, Modifier.padding(top = 12.dp))
        Spacer(Modifier.height(8.dp))
        if (holds.isEmpty()) {
            Text(
                stringResource(R.string.ski_planner_wind_calm, skiHours.maxOfOrNull { it.gustsKmh ?: 0 } ?: 0),
                style = MaterialTheme.typography.bodyMedium,
                color = PlannerColors.inkMuted,
            )
        }
        holds.forEach { hold ->
            Text(
                stringResource(
                    if (hold.risk == WindRisk.MOST_LIFTS) {
                        R.string.ski_planner_wind_most_lifts
                    } else {
                        R.string.ski_planner_wind_some_lifts
                    },
                ),
                style = MaterialTheme.typography.titleSmall,
                color = if (hold.risk == WindRisk.MOST_LIFTS) PlannerColors.errorText else PlannerColors.warnInk,
                modifier = Modifier.padding(top = 4.dp),
            )
            Text(
                dotted(
                    stringResource(
                        R.string.ski_planner_wind_period,
                        hold.from.format(TIME),
                        hold.until.format(TIME),
                        hold.maxGustKmh,
                    ),
                    hold.liftsAtRisk?.takeIf { it > 0 }?.let {
                        pluralStringResource(R.plurals.ski_planner_lifts_at_risk, it, it)
                    },
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = PlannerColors.inkMuted,
            )
        }
    }
}

/** Gusts per ski hour as bars, amber from the wind-hold level, red from the level where most lifts close. */
@Composable
private fun GustBars(hours: List<MountainHour>, modifier: Modifier = Modifier) {
    val top = maxOf(MOST_LIFTS_GUSTS_KMH + BAR_HEADROOM_KMH, hours.maxOf { it.gustsKmh ?: 0 })
    Row(modifier.fillMaxWidth().height(64.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        hours.forEach { hour ->
            val gusts = hour.gustsKmh ?: 0
            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                    Box(
                        Modifier.fillMaxWidth().fillMaxHeight((gusts / top.toFloat()).coerceIn(MIN_BAR, 1f))
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(
                                when {
                                    gusts >= MOST_LIFTS_GUSTS_KMH -> PlannerColors.bad
                                    gusts >= LIFT_HOLD_GUSTS_KMH -> PlannerColors.warn
                                    else -> PlannerColors.primaryContainer
                                },
                            ),
                    )
                }
                Text(
                    "%02d".format(hour.time.hour),
                    style = MaterialTheme.typography.labelSmall,
                    color = PlannerColors.inkFaint,
                )
            }
        }
    }
}

@Composable
fun SnowConditionsCard(snow: SnowConditions, modifier: Modifier = Modifier) {
    PlannerCard(modifier.fillMaxWidth()) {
        IconTitle(Icons.Rounded.Terrain, stringResource(R.string.ski_planner_snow_title))
        snow.snowLineM?.let { Line(stringResource(R.string.ski_planner_snow_line, formatMetres(it))) }
        snow.rainBelowM?.let { Line(stringResource(R.string.ski_planner_rain_below, formatMetres(it))) }
        Line(
            snow.softSnowFrom?.let { stringResource(R.string.ski_planner_soft_snow, it.format(TIME)) }
                ?: stringResource(R.string.ski_planner_firm_snow),
        )
    }
}

@Composable
fun PackingCard(date: LocalDate, tips: List<PackingTip>, modifier: Modifier = Modifier) {
    PlannerCard(modifier.fillMaxWidth()) {
        IconTitle(
            Icons.Rounded.Backpack,
            stringResource(R.string.ski_planner_packing_title, date.format(ShortDateFormat))
        )
        tips.forEach { Line("• " + stringResource(it.label)) }
    }
}

@Composable
fun ForecastTextCard(text: String, modifier: Modifier = Modifier) {
    PlannerCard(modifier.fillMaxWidth()) {
        IconTitle(Icons.AutoMirrored.Rounded.Notes, stringResource(R.string.ski_planner_forecast_text_title))
        Line(text)
    }
}

/** Sun hours per day by month as bars with the average high below; the [highlightMonth] stands out. */
@Composable
fun ClimateCard(climate: ResortClimate, highlightMonth: Int, modifier: Modifier = Modifier) {
    val maxSun = climate.months.maxOf { it.sunHoursPerDay ?: 0.0 }.coerceAtLeast(1.0)
    val sunniestWinter = climate.months.filter { it.month in WINTER_MONTHS }.maxByOrNull { it.sunHoursPerDay ?: 0.0 }
    val locale = LocalConfiguration.current.locales[0]
    PlannerCard(modifier.fillMaxWidth()) {
        IconTitle(Icons.Rounded.CalendarMonth, stringResource(R.string.ski_planner_climate_title))
        Text(
            stringResource(R.string.ski_planner_climate_subtitle, climate.station.orEmpty()),
            style = MaterialTheme.typography.bodySmall,
            color = PlannerColors.inkMuted,
        )
        Row(
            Modifier.fillMaxWidth().height(110.dp).padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            climate.months.forEach { m ->
                val highlighted = m.month == highlightMonth
                Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                        Box(
                            Modifier.fillMaxWidth()
                                .fillMaxHeight(((m.sunHoursPerDay ?: 0.0) / maxSun).toFloat().coerceIn(MIN_BAR, 1f))
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(if (highlighted) PlannerColors.sun else PlannerColors.sunSoft),
                        )
                    }
                    Text(
                        java.time.Month.of(m.month).getDisplayName(TextStyle.NARROW, locale),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Normal,
                    )
                    Text(
                        m.tempMax?.let { "$it°" }.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = PlannerColors.inkMuted,
                    )
                }
            }
        }
        sunniestWinter?.let {
            Line(
                stringResource(
                    R.string.ski_planner_climate_sunniest_winter,
                    java.time.Month.of(it.month).getDisplayName(TextStyle.FULL_STANDALONE, locale),
                ),
            )
        }
    }
}

/** The best ski day of the week among the favourites, with what makes it good. */
@Composable
fun BestDayCard(state: BestDayUiState, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val day = state.day
    PlannerCard(modifier.fillMaxWidth(), onClick = onOpen) {
        Eyebrow(stringResource(R.string.ski_planner_best_day_title))
        Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.WbSunny, null, tint = PlannerColors.sun, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                dotted(day.date.format(ShortDateFormat), state.resort.name),
                style = MaterialTheme.typography.titleLarge,
            )
        }
        Text(
            dotted(
                day.freshSnowCm.takeIf { it > 0 }?.let { stringResource(R.string.ski_planner_best_day_snow, it) },
                day.sunHours.takeIf { it >= 1 }?.let {
                    stringResource(R.string.ski_planner_best_day_sun, "%.0f".format(it))
                },
                day.gustsKmh?.takeIf { it < LIFT_HOLD_GUSTS_KMH / 2 }?.let {
                    stringResource(R.string.ski_planner_best_day_calm)
                },
            ),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            stringResource(R.string.ski_planner_best_day_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = PlannerColors.inkMuted,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/** The livecam nearest to the resort: a look at the mountain before leaving. */
@Composable
fun LivecamLookCard(cam: MapLivecamItem, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    PlannerCard(modifier.fillMaxWidth(), onClick = onOpen, contentPadding = 0.dp) {
        AsyncImage(
            model = cam.thumbnail.replace("<<WIDTH>>", LIVECAM_WIDTH).replace("<<HEIGHT>>", LIVECAM_HEIGHT),
            contentDescription = cam.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(LIVECAM_ASPECT).background(PlannerColors.surfaceSoft),
        )
        Column(Modifier.padding(16.dp)) {
            Eyebrow(stringResource(R.string.ski_planner_livecam_eyebrow))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(PlannerColors.bad))
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Rounded.Videocam, null, tint = PlannerColors.ink, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    stringResource(R.string.ski_planner_livecam_title, cam.title),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

// --- small parts

@Composable
private fun IconTitle(icon: ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 6.dp)) {
        Icon(icon, null, tint = PlannerColors.ink, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun Line(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
}

@Composable
private fun avalancheLevelName(level: Int): String =
    stringResource(AVALANCHE_LEVEL_NAMES.getOrElse(level - 1) { AVALANCHE_LEVEL_NAMES.last() })

/** Danger levels 1 to 5. */
private val AVALANCHE_LEVEL_NAMES = listOf(
    R.string.ski_planner_avalanche_level_1,
    R.string.ski_planner_avalanche_level_2,
    R.string.ski_planner_avalanche_level_3,
    R.string.ski_planner_avalanche_level_4,
    R.string.ski_planner_avalanche_level_5,
)

private val PackingTip.label: Int
    get() = when (this) {
        PackingTip.SUNSCREEN -> R.string.ski_planner_tip_sunscreen
        PackingTip.LOW_LIGHT_GOGGLES -> R.string.ski_planner_tip_goggles
        PackingTip.FACE_MASK -> R.string.ski_planner_tip_face_mask
        PackingTip.WARM_LAYERS -> R.string.ski_planner_tip_warm_layers
        PackingTip.SHELL -> R.string.ski_planner_tip_shell
    }

/** The colours of the European avalanche danger scale. */
@Suppress("MagicNumber")
private fun avalancheColor(level: Int): Color = when (level) {
    1 -> Color(0xFFCCFF66)
    2 -> Color(0xFFFFFF00)
    3 -> Color(0xFFFF9900)
    4 -> Color(0xFFFF0000)
    else -> Color(0xFF8B0000)
}

/** Dark text on the bright scale colours, in light and dark mode alike. */
@Suppress("MagicNumber")
private val AVALANCHE_INK = Color(0xFF1B2440)
private const val AVALANCHE_DARK_FROM = 4
private const val AVALANCHE_CAUTION_FROM = 3
private const val SEVERE_WARNING = 3
private const val BAR_HEADROOM_KMH = 10
private const val MIN_BAR = 0.04f

@Suppress("MagicNumber") // the ski hours
private val BAR_HOURS = 8..16

@Suppress("MagicNumber") // December to April
private val WINTER_MONTHS = setOf(12, 1, 2, 3, 4)
private const val LIVECAM_WIDTH = "640"
private const val LIVECAM_HEIGHT = "360"
private const val LIVECAM_ASPECT = 16f / 9f
private val TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val DAY_TIME: DateTimeFormatter get() = DateTimeFormatter.ofPattern("EEE HH:mm", Locale.getDefault())
