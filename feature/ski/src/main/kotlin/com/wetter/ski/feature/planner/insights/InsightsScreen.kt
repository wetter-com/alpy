package com.wetter.ski.feature.planner.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.DayNameFormat
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.designsystem.BackButton
import com.wetter.ski.feature.planner.designsystem.BarChart
import com.wetter.ski.feature.planner.designsystem.DataAgeIcon
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.FreshnessChip
import com.wetter.ski.feature.planner.designsystem.PhotoHeaderScreen
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerChip
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.SnowWeekChart
import com.wetter.ski.feature.planner.designsystem.SunShadeBars
import com.wetter.ski.feature.planner.designsystem.TemperatureBandChart
import com.wetter.ski.feature.planner.designsystem.staggeredAppear
import com.wetter.ski.feature.planner.preview.PlannerPreview
import com.wetter.ski.feature.planner.preview.PreviewLightDarkGermanLocale
import com.wetter.ski.feature.planner.preview.rememberPreviewViewModel

private enum class Topic(val label: Int) {
    SNOW(R.string.ski_planner_insights_topic_snow),
    TEMPERATURE(R.string.ski_planner_insights_topic_temperature),
    WIND(R.string.ski_planner_insights_topic_wind),
    SUN(R.string.ski_planner_insights_topic_sun),
}

/** Insights (moodboard "Insights", journey O10): summit vs valley, sun and shade hour by hour. */
@Suppress("CyclomaticComplexMethod", "LongMethod")
@Composable
fun InsightsScreen(viewModel: PlannerViewModel, resortId: String, onBack: () -> Unit) {
    val resort = viewModel.resort(resortId) ?: return
    val data = viewModel.repository.insights(resortId)
    var day by rememberSaveable { mutableIntStateOf(1) }
    var topics by rememberSaveable { mutableStateOf(Topic.entries.map { it.name }.toSet()) }
    val hourLabels = data.hours.map { "%02d".format(it) }

    PhotoHeaderScreen(
        photo = R.drawable.ski_planner_bg_insights,
        topBar = {
            BackButton(onBack)
            Spacer(Modifier.weight(1f))
            FreshnessChip(data.freshness, glass = true)
        },
    ) {
        // tabs: today, the next two days, the whole week (index into data.days, where 1 is today)
        val dayIndex = TabDayIndex.getOrNull(day)
        Eyebrow(
            if (dayIndex != null) {
                stringResource(
                    R.string.ski_planner_insights_hour_by_hour,
                    data.days[dayIndex].date.format(DayNameFormat)
                )
            } else {
                stringResource(R.string.ski_planner_insights_day_by_day)
            }
        )
        Text(
            stringResource(R.string.ski_planner_insights_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 2.dp)
        )
        Text(
            stringResource(R.string.ski_planner_insights_subtitle, resort.name),
            style = MaterialTheme.typography.bodyLarge,
            color = PlannerColors.inkMuted
        )
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(PlannerColors.surface).padding(5.dp)) {
            val (tomorrow, dayAfter) = TabDayIndex.drop(1)
            listOf(
                stringResource(R.string.ski_planner_insights_tab_today),
                data.days[tomorrow].label,
                data.days[dayAfter].label,
                stringResource(R.string.ski_planner_insights_tab_week)
            ).forEachIndexed { i, label ->
                Box(
                    Modifier.weight(1f).clip(
                        RoundedCornerShape(21.dp)
                    ).background(if (i == day) PlannerColors.primary else Color.Transparent)
                        .selectable(i == day, role = Role.Tab) { day = i }.padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (i == day) PlannerColors.onPrimary else PlannerColors.ink
                    )
                }
            }
        }
        Row(
            Modifier.padding(vertical = 12.dp).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Topic.entries.forEach { t ->
                val on = t.name in topics
                PlannerChip(
                    stringResource(t.label),
                    on,
                    { topics = if (on) topics - t.name else topics + t.name },
                    leading = if (on) {
                        (
                            {
                                Icon(
                                    Icons.Filled.Check,
                                    null,
                                    tint = PlannerColors.onPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            )
                    } else {
                        null
                    }
                )
            }
        }
        if (Topic.SNOW.name in topics) {
            PlannerCard(Modifier.staggeredAppear(index = 0).fillMaxWidth()) {
                Row {
                    Text(
                        stringResource(R.string.ski_planner_insights_next_7_days),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        stringResource(R.string.ski_planner_insights_new_snow_unit),
                        style = MaterialTheme.typography.bodyMedium,
                        color = PlannerColors.inkMuted
                    )
                }
                Spacer(Modifier.height(8.dp))
                val snowDescription = stringResource(
                    R.string.ski_planner_insights_new_snow_description,
                    data.days.joinToString { "${it.label} ${it.newSnowCm} cm" }
                )
                SnowWeekChart(
                    data.days,
                    selected = dayIndex ?: -1,
                    Modifier.semantics {
                        contentDescription = snowDescription
                    },
                )
            }
            Spacer(Modifier.height(12.dp))
        }
        if (Topic.TEMPERATURE.name in topics) {
            PlannerCard(Modifier.staggeredAppear(index = 1).fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.ski_planner_insights_topic_temperature),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Legend(
                        stringResource(R.string.ski_planner_insights_summit),
                        PlannerColors.summit
                    )
                    Spacer(Modifier.width(10.dp))
                    Legend(stringResource(R.string.ski_planner_insights_valley), PlannerColors.valley)
                }
                Spacer(Modifier.height(10.dp))
                val summitMax = data.temperatureSummit.max()
                val valleyMax = data.temperatureValley.max()
                val temperatureDescription = pluralStringResource(
                    R.plurals.ski_planner_insights_summit_range,
                    summitMax,
                    data.temperatureSummit.min(),
                    summitMax
                ) + ", " + pluralStringResource(
                    R.plurals.ski_planner_insights_valley_range,
                    valleyMax,
                    data.temperatureValley.min(),
                    valleyMax
                )
                TemperatureBandChart(
                    data.temperatureSummit,
                    data.temperatureValley,
                    data.hours,
                    Modifier.semantics {
                        contentDescription = temperatureDescription
                    },
                )
            }
            Spacer(Modifier.height(12.dp))
        }
        if (Topic.WIND.name in topics) {
            PlannerCard(Modifier.staggeredAppear(index = 2).fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.ski_planner_insights_wind_at_summit),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Legend(
                        "km/h",
                        PlannerColors.accent,
                        square = true
                    )
                    Spacer(Modifier.width(10.dp))
                    Legend(
                        stringResource(R.string.ski_planner_insights_over_limit),
                        PlannerColors.overLimit,
                        square = true
                    )
                }
                Spacer(Modifier.height(10.dp))
                val windDescription = stringResource(
                    R.string.ski_planner_insights_wind_description,
                    data.windSummit.max(),
                    data.windLimit
                )
                BarChart(
                    data.windSummit,
                    hourLabels,
                    limit = data.windLimit,
                    modifier = Modifier.semantics {
                        contentDescription = windDescription
                    },
                )
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    DataAgeIcon()
                    Spacer(Modifier.width(6.dp))
                    Text(
                        data.windNote,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = PlannerColors.warnInk
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        if (Topic.SUN.name in topics) {
            PlannerCard(Modifier.staggeredAppear(index = 3).fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.ski_planner_insights_sun_and_shade),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Legend(
                        stringResource(R.string.ski_planner_insights_topic_sun),
                        PlannerColors.sun,
                        square = true
                    )
                    Spacer(Modifier.width(10.dp))
                    Legend(stringResource(R.string.ski_planner_insights_shade), PlannerColors.valley, square = true)
                }
                Spacer(Modifier.height(12.dp))
                val sunDescription = data.sunAndShade.map { z ->
                    val sunny = data.hours.filterIndexed { i, _ -> z.sun.getOrElse(i) { false } }
                    if (sunny.isEmpty()) {
                        stringResource(R.string.ski_planner_insights_zone_shade, z.zone)
                    } else {
                        stringResource(
                            R.string.ski_planner_insights_zone_sunny,
                            z.zone,
                            sunny.first(),
                            sunny.last() + 1
                        )
                    }
                }.joinToString()
                SunShadeBars(
                    data.sunAndShade.map { it.zone to it.sun },
                    data.hours,
                    Modifier.semantics {
                        contentDescription = sunDescription
                    },
                )
            }
        }
    }
}

@Composable
private fun Legend(label: String, color: Color, square: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(10.dp).clip(if (square) RoundedCornerShape(2.dp) else CircleShape).background(color)
        )
        Spacer(Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = PlannerColors.inkMuted)
    }
}

/** Day tabs → index into the forecast days (index 0 is yesterday): today, tomorrow, the day after; then the week. */
private const val TODAY_INDEX = 1
private const val DAY_TABS = 3
private val TabDayIndex = List(DAY_TABS) { TODAY_INDEX + it }

@PreviewLightDarkGermanLocale
@Composable
private fun InsightsScreenPreview() {
    PlannerPreview {
        InsightsScreen(rememberPreviewViewModel(), resortId = "hochzillertal", onBack = {})
    }
}

@PreviewLightDark
@Composable
private fun LegendPreview() {
    PlannerPreview {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Legend("Gipfel", PlannerColors.summit)
            Legend("Tal", PlannerColors.valley)
            Legend("km/h", PlannerColors.accent, square = true)
            Legend("Über Limit", PlannerColors.overLimit, square = true)
        }
    }
}
