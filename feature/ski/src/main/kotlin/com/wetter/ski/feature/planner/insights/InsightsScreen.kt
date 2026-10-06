package com.wetter.ski.feature.planner.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.designsystem.BackButton
import com.wetter.ski.feature.planner.designsystem.BarChart
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.FreshnessChip
import com.wetter.ski.feature.planner.designsystem.IllustratedBackground
import com.wetter.ski.feature.planner.designsystem.LineChart
import com.wetter.ski.feature.planner.designsystem.LineSeries
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerChip
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.RiskNote
import com.wetter.ski.feature.planner.designsystem.SunShadeBars
import com.wetter.ski.feature.planner.designsystem.WeatherGlyph

private enum class Topic(val label: String) { SNOW("Snow"), TEMPERATURE("Temperature"), WIND("Wind"), SUN("Sun") }

/** Insights (moodboard "Insights", journey O10): summit vs valley, sun and shade hour by hour. */
@Composable
fun InsightsScreen(viewModel: PlannerViewModel, resortId: String, onBack: () -> Unit) {
    val resort = viewModel.resort(resortId) ?: return
    val data = viewModel.repository.insights(resortId)
    var day by rememberSaveable { mutableStateOf(1) }
    var topics by rememberSaveable { mutableStateOf(Topic.entries.map { it.name }.toSet()) }
    val hourLabels = data.hours.map { "%02d".format(it) }

    IllustratedBackground {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                BackButton(onBack); Spacer(Modifier.weight(1f)); FreshnessChip(data.freshness)
            }
            Eyebrow("${data.days[2].label} · hour by hour")
            Text("Insights", style = MaterialTheme.typography.headlineMedium)
            Text("${resort.name} · summit and valley", style = MaterialTheme.typography.bodyMedium, color = PlannerColors.inkMuted)
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White).padding(4.dp)) {
                listOf("Today", data.days[2].label, data.days[3].label, "7 days").forEachIndexed { i, label ->
                    Box(
                        Modifier.weight(1f).clip(RoundedCornerShape(9.dp)).background(if (i == day) PlannerColors.primary else Color.Transparent)
                            .clickable { day = i }.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text(label, style = MaterialTheme.typography.labelMedium, color = if (i == day) Color.White else PlannerColors.ink) }
                }
            }
            Row(Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Topic.entries.forEach { t ->
                    PlannerChip(t.label, t.name in topics, { topics = if (t.name in topics) topics - t.name else topics + t.name },
                        leading = if (t.name in topics) ({ Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(14.dp)) }) else null)
                }
            }
            if (Topic.SNOW.name in topics) {
                PlannerCard(Modifier.fillMaxWidth()) {
                    Row { Text("Next 7 days", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f)); Text("New snow, cm", style = MaterialTheme.typography.bodySmall) }
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceAround) {
                        data.days.forEach { WeatherGlyph(it.state, Modifier.size(26.dp)) }
                    }
                    BarChart(data.days.map { it.newSnowCm }, data.days.map { it.label }, highlightIndex = 2, unit = " cm")
                }
                Spacer(Modifier.height(12.dp))
            }
            if (Topic.TEMPERATURE.name in topics) {
                PlannerCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Temperature", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Legend("Summit", PlannerColors.summit); Spacer(Modifier.width(10.dp)); Legend("Valley", PlannerColors.valley)
                    }
                    LineChart(
                        listOf(LineSeries("Summit", data.temperatureSummit, PlannerColors.summit), LineSeries("Valley", data.temperatureValley, PlannerColors.valley)),
                        hourLabels,
                    )
                    Text(
                        "Up to ${data.temperatureValley.max() - data.temperatureSummit.min()} °C between valley and summit",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
            if (Topic.WIND.name in topics) {
                PlannerCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Wind at summit", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Legend("km/h", PlannerColors.valley); Spacer(Modifier.width(10.dp)); Legend("Over limit", PlannerColors.warn)
                    }
                    BarChart(data.windSummit, hourLabels, limit = data.windLimit)
                    RiskNote(data.windNote)
                }
                Spacer(Modifier.height(12.dp))
            }
            if (Topic.SUN.name in topics) {
                PlannerCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Sun and shade by zone", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Legend("Sun", PlannerColors.sun); Spacer(Modifier.width(10.dp)); Legend("Shade", PlannerColors.valley)
                    }
                    Spacer(Modifier.height(10.dp))
                    SunShadeBars(data.sunAndShade.map { it.zone to it.sun }, data.hours)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Legend(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color)); Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}
