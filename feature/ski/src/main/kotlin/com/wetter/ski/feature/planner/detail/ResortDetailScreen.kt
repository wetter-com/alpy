package com.wetter.ski.feature.planner.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.brief.LiftRow
import com.wetter.ski.feature.planner.data.BestMatch
import com.wetter.ski.feature.planner.data.Freshness
import com.wetter.ski.feature.planner.data.LiftState
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.designsystem.BackButton
import com.wetter.ski.feature.planner.designsystem.CircleIconButton
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.FreshnessChip
import com.wetter.ski.feature.planner.designsystem.IllustratedBackground
import com.wetter.ski.feature.planner.designsystem.LiftIcon
import com.wetter.ski.feature.planner.designsystem.PisteIcon
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PlannerIcons
import com.wetter.ski.feature.planner.designsystem.PrimaryButton
import com.wetter.ski.feature.planner.designsystem.RiskNote
import com.wetter.ski.feature.planner.designsystem.SecondaryButton
import com.wetter.ski.feature.planner.designsystem.SectionHeader
import com.wetter.ski.feature.planner.designsystem.SmallIcon
import com.wetter.ski.feature.planner.designsystem.SnowDepthIcon
import com.wetter.ski.feature.planner.designsystem.StatCard
import com.wetter.ski.feature.planner.designsystem.WeatherGlyph
import com.wetter.ski.feature.planner.onboarding.formatDrive

/** Resort detail (moodboard "Resort detail"). */
@Composable
fun ResortDetailScreen(
    viewModel: PlannerViewModel,
    resortId: String,
    onBack: () -> Unit,
    onOpenResort: (String) -> Unit,
    onOpenMap: (String) -> Unit,
    onOpenInsights: (String) -> Unit,
    onPlanTrip: (String) -> Unit,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val r = viewModel.resort(resortId) ?: return
    var showAllLifts by rememberSaveable { mutableStateOf(false) }
    val favourite = r.id in settings.favourites

    IllustratedBackground {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BackButton(onBack)
                Spacer(Modifier.weight(1f))
                CircleIconButton(if (favourite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, "Favourite", { viewModel.toggleFavourite(r.id) }, tint = PlannerColors.primary)
                FreshnessChip(r.freshness)
            }
            Eyebrow("${r.countryName} · ${r.region} · ${formatDrive(r.driveMinutes)}")
            Text(r.name, style = MaterialTheme.typography.headlineMedium)
            Text("Open today, ${r.openFrom} to ${r.openTo}", style = MaterialTheme.typography.bodyMedium, color = PlannerColors.inkMuted)
            if (!r.isLive) RiskNote("${r.name} isn't one of our ${viewModel.repository.liveResortCount()} live resorts. We only have basic data, so there is no live lift status.", Modifier.padding(top = 10.dp))
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard({ LiftIcon() }, "Lifts", if (r.isLive) "${r.liftsOpen}/${r.liftsTotal}" else "–", "open now", Modifier.weight(1f),
                    progress = if (r.isLive) r.liftsOpen / r.liftsTotal.toFloat() else null)
                StatCard({ PisteIcon() }, "Pistes", if (r.isLive) "${r.pistesOpenKm} km" else "${r.pistesTotalKm} km", if (r.isLive) "of ${r.pistesTotalKm} km open" else "in total", Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard({ SnowDepthIcon() }, "Snow", "${r.snowSummitCm} cm", "summit · ${r.snowValleyCm} cm valley", Modifier.weight(1f))
                StatCard({ SmallIcon(PlannerIcons.Fresh) }, "Fresh", "${r.newSnowCm} cm", "last 24 hours", Modifier.weight(1f))
            }
            SectionHeader("Today at the summit · ${r.topAltitude} m")
            PlannerCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    r.hourlySummit.forEach { h ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("%02d".format(h.hour), style = MaterialTheme.typography.bodySmall)
                            WeatherGlyph(h.state, Modifier.size(34.dp).padding(vertical = 4.dp))
                            Text("${h.temperature}°", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                FreshnessChip(Freshness.Updated("18:40 · forecast"))
            }
            if (r.lifts.isNotEmpty()) {
                SectionHeader("Lifts right now", action = if (showAllLifts) "Show less" else "See all ${r.liftsTotal}", onAction = { showAllLifts = !showAllLifts })
                PlannerCard(Modifier.fillMaxWidth()) {
                    (if (showAllLifts) r.lifts else r.lifts.take(3)).forEachIndexed { i, l ->
                        if (i > 0) HorizontalDivider(color = PlannerColors.outline)
                        LiftRow(l)
                    }
                }
                r.lifts.firstOrNull { it.state == LiftState.COULD_CLOSE }?.let {
                    RiskNote("Could change: summit wind may close the ${it.name} after 14:00.", Modifier.padding(top = 10.dp))
                }
            }
            SectionHeader("Difficulty mix")
            DifficultyBar(r)
            SimilarResorts(viewModel, r, onOpenResort)
            Spacer(Modifier.height(14.dp))
            Text("Lifts from the resort website, 4 min ago · Snow report via TouriSpo, 2 h old", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(16.dp))
            if (r.mapArea != null) PrimaryButton("Open 3D map", { onOpenMap(r.id) }, leading = Icons.Outlined.Map)
            else Text("3D map not available for this resort yet.", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryButton("Insights", { onOpenInsights(r.id) }, Modifier.weight(1f), leading = Icons.Outlined.Insights)
                if (settings.trip?.resortId != r.id) SecondaryButton("Plan trip here", { onPlanTrip(r.id) }, Modifier.weight(1f))
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DifficultyBar(r: Resort) {
    PlannerCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp))) {
            Box(Modifier.weight(r.difficulty.easyPercent.toFloat()).fillMaxHeight().background(PlannerColors.easy))
            Box(Modifier.weight(r.difficulty.intermediatePercent.toFloat()).fillMaxHeight().background(PlannerColors.intermediate))
            Box(Modifier.weight(r.difficulty.difficultPercent.toFloat()).fillMaxHeight().background(PlannerColors.difficult))
        }
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${r.difficulty.easyPercent} % easy", style = MaterialTheme.typography.bodySmall, color = PlannerColors.easy)
            Text("${r.difficulty.intermediatePercent} % intermediate", style = MaterialTheme.typography.bodySmall, color = PlannerColors.intermediate)
            Text("${r.difficulty.difficultPercent} % difficult", style = MaterialTheme.typography.bodySmall, color = PlannerColors.difficult)
        }
        Text("${r.baseAltitude} – ${r.topAltitude} m · ${r.sunNote}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
    }
}

/** Two similar resorts next to this one, and why they could suit the group (journey O2). */
@Composable
private fun SimilarResorts(viewModel: PlannerViewModel, r: Resort, onOpenResort: (String) -> Unit) {
    val similar = r.similarResortIds.mapNotNull(viewModel::resort).take(2)
    if (similar.isEmpty()) return
    SectionHeader("Similar resorts nearby")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        similar.forEach { s ->
            val reason = BestMatch.score(s, viewModel.settings.value.group).reasons.firstOrNull() ?: s.sunNote
            PlannerCard(Modifier.weight(1f), onClick = { onOpenResort(s.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WeatherGlyph(s.weather, Modifier.size(26.dp)); Spacer(Modifier.width(6.dp))
                    Text("${s.newSnowCm} cm", style = MaterialTheme.typography.titleSmall, color = PlannerColors.primary)
                }
                Text(s.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 6.dp))
                Text(formatDrive(s.driveMinutes), style = MaterialTheme.typography.bodySmall)
                Text(reason, style = MaterialTheme.typography.bodySmall, color = PlannerColors.primaryDark, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

