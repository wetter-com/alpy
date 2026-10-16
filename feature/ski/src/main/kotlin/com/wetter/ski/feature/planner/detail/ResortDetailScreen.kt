package com.wetter.ski.feature.planner.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Map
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.brief.LiftsNowCard
import com.wetter.ski.feature.planner.conditions.ResortConditionsSection
import com.wetter.ski.feature.planner.conditions.rememberResortConditions
import com.wetter.ski.feature.planner.data.BestMatch
import com.wetter.ski.feature.planner.data.Freshness
import com.wetter.ski.feature.planner.data.MockSkiData
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.designsystem.BackButton
import com.wetter.ski.feature.planner.designsystem.CircleIconButton
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.FreshnessChip
import com.wetter.ski.feature.planner.designsystem.PhotoHeaderScreen
import com.wetter.ski.feature.planner.designsystem.PisteIcon
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PlannerIcons
import com.wetter.ski.feature.planner.designsystem.PrimaryButton
import com.wetter.ski.feature.planner.designsystem.RiskNote
import com.wetter.ski.feature.planner.designsystem.SecondaryButton
import com.wetter.ski.feature.planner.designsystem.SectionHeader
import com.wetter.ski.feature.planner.designsystem.SnowDepthIcon
import com.wetter.ski.feature.planner.designsystem.StatCard
import com.wetter.ski.feature.planner.designsystem.WeatherGlyph
import com.wetter.ski.feature.planner.designsystem.selectionBounce
import com.wetter.ski.feature.planner.designsystem.staggeredAppear
import com.wetter.ski.feature.planner.dotted
import com.wetter.ski.feature.planner.formatDrive
import com.wetter.ski.feature.planner.formatDriveOrNull
import com.wetter.ski.feature.planner.formatMetres
import com.wetter.ski.feature.planner.preview.PlannerPreview
import com.wetter.ski.feature.planner.preview.PreviewLightDarkGermanLocale
import com.wetter.ski.feature.planner.preview.rememberPreviewViewModel
import com.wetter.ski.feature.planner.text

/** Resort detail (moodboard "Resort detail"). */
@Suppress("LongMethod", "LongParameterList")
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

    PhotoHeaderScreen(
        photo = R.drawable.ski_planner_bg_detail,
        topBar = {
            BackButton(onBack)
            Spacer(Modifier.weight(1f))
            CircleIconButton(
                if (favourite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                stringResource(
                    if (favourite) {
                        R.string.ski_planner_detail_remove_favourite
                    } else {
                        R.string.ski_planner_detail_add_favourite
                    },
                ),
                { viewModel.toggleFavourite(r.id) },
                Modifier.selectionBounce(favourite),
            )
            Spacer(Modifier.width(8.dp))
            FreshnessChip(r.freshness, glass = true)
        },
    ) {
        Eyebrow(dotted(r.countryName, r.region, formatDriveOrNull(r.driveMinutes)))
        Text(r.name, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 2.dp))
        Text(
            stringResource(R.string.ski_planner_detail_open_today, r.openFrom, r.openTo),
            style = MaterialTheme.typography.bodyLarge,
            color = PlannerColors.inkMuted
        )
        if (!r.isLive) {
            val liveCount = viewModel.repository.liveResortCount()
            RiskNote(
                pluralStringResource(R.plurals.ski_planner_detail_no_live_status, liveCount, r.name, liveCount),
                Modifier.padding(top = 12.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.staggeredAppear(index = 0), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                { Icon(PlannerIcons.Gondola, null, tint = PlannerColors.ink, modifier = Modifier.size(20.dp)) },
                stringResource(R.string.ski_planner_detail_lifts),
                if (r.isLive) "${r.liftsOpen}/${r.liftsTotal}" else "–",
                stringResource(R.string.ski_planner_detail_open_now),
                Modifier.weight(1f),
                progress = if (r.isLive) r.liftsOpen / r.liftsTotal.toFloat() else null
            )
            StatCard(
                { PisteIcon(tint = PlannerColors.ink, size = 20.sp) },
                stringResource(R.string.ski_planner_detail_pistes),
                if (r.isLive) "${r.pistesOpenKm} km" else "${r.pistesTotalKm} km",
                if (r.isLive) {
                    stringResource(R.string.ski_planner_detail_pistes_of_open, r.pistesTotalKm)
                } else {
                    stringResource(R.string.ski_planner_detail_in_total)
                },
                Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.staggeredAppear(index = 1), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                { SnowDepthIcon(tint = PlannerColors.ink, size = 20.sp) },
                stringResource(R.string.ski_planner_detail_snow),
                "${r.snowSummitCm} cm",
                stringResource(R.string.ski_planner_detail_snow_summit, r.snowValleyCm),
                Modifier.weight(1f)
            )
            StatCard(
                { WeatherGlyph(com.wetter.ski.feature.planner.data.WeatherState.LIGHT_SNOW, Modifier.size(20.dp)) },
                stringResource(R.string.ski_planner_detail_fresh),
                "${r.newSnowCm} cm",
                stringResource(R.string.ski_planner_detail_last_24_hours),
                Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(12.dp))
        PlannerCard(Modifier.staggeredAppear(index = 2).fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.ski_planner_detail_today_summit),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    formatMetres(r.topAltitude),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlannerColors.inkMuted
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                r.hourlySummit.forEach { h ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "%02d".format(h.hour),
                            style = MaterialTheme.typography.bodyMedium,
                            color = PlannerColors.inkMuted
                        )
                        WeatherGlyph(h.state, Modifier.size(38.dp).padding(vertical = 4.dp))
                        Text("${h.temperature}°", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
        if (r.lifts.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Box(Modifier.staggeredAppear(index = 3)) {
                LiftsNowCard(r, expanded = showAllLifts, onToggle = { showAllLifts = !showAllLifts })
            }
        }
        Spacer(Modifier.height(14.dp))
        SourceLine(
            com.wetter.ski.feature.planner.data.Freshness.Live(minutesAgo = 4),
            stringResource(R.string.ski_planner_detail_source_lifts)
        )
        SourceLine(
            com.wetter.ski.feature.planner.data.Freshness.Fallback("Snow report", "2 h old", "TouriSpo"),
            stringResource(R.string.ski_planner_detail_source_snow)
        )
        ResortConditionsSection(rememberResortConditions(r.id), r)
        SectionHeader(stringResource(R.string.ski_planner_detail_difficulty_mix))
        DifficultyBar(r)
        SimilarResorts(viewModel, r, onOpenResort)
        Spacer(Modifier.height(18.dp))
        if (r.mapArea != null) {
            PrimaryButton(
                stringResource(R.string.ski_planner_detail_open_3d_map),
                { onOpenMap(r.id) },
                leading = Icons.Outlined.Map
            )
        } else {
            Text(stringResource(R.string.ski_planner_detail_no_3d_map), style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton(
                stringResource(R.string.ski_planner_detail_insights),
                { onOpenInsights(r.id) },
                Modifier.weight(1f),
                leading = Icons.Outlined.Insights
            )
            if (settings.trip?.resortId != r.id) {
                SecondaryButton(
                    stringResource(R.string.ski_planner_detail_plan_trip),
                    { onPlanTrip(r.id) },
                    Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SourceLine(f: com.wetter.ski.feature.planner.data.Freshness, text: String) {
    val stale = f !is com.wetter.ski.feature.planner.data.Freshness.Live
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
        if (stale) {
            com.wetter.ski.feature.planner.designsystem.DataAgeIcon(size = 15.dp)
        } else {
            androidx.compose.material3.Icon(
                PlannerIcons.Updated,
                null,
                tint = PlannerColors.inkMuted,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (stale) FontWeight.Bold else FontWeight.Normal,
            color = if (stale) PlannerColors.warnInk else PlannerColors.inkMuted
        )
    }
}

@Composable
private fun DifficultyBar(r: Resort) {
    PlannerCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp))) {
            // weight(0f) throws, so a resort without e.g. black runs simply has no segment for them
            listOf(
                r.difficulty.easyPercent to PlannerColors.easy,
                r.difficulty.intermediatePercent to PlannerColors.intermediate,
                r.difficulty.difficultPercent to PlannerColors.difficult
            )
                .filter { it.first > 0 }
                .forEach { (percent, color) ->
                    Box(
                        Modifier.weight(percent.toFloat()).fillMaxHeight().background(color)
                    )
                }
        }
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                stringResource(R.string.ski_planner_detail_easy_percent, r.difficulty.easyPercent),
                style = MaterialTheme.typography.bodySmall,
                color = PlannerColors.easy
            )
            Text(
                stringResource(R.string.ski_planner_detail_intermediate_percent, r.difficulty.intermediatePercent),
                style = MaterialTheme.typography.bodySmall,
                color = PlannerColors.intermediate
            )
            Text(
                stringResource(R.string.ski_planner_detail_difficult_percent, r.difficulty.difficultPercent),
                style = MaterialTheme.typography.bodySmall,
                color = PlannerColors.difficult
            )
        }
        Text(
            "${formatMetres(r.baseAltitude).removeSuffix(" m")} – ${formatMetres(r.topAltitude)} · ${r.sunNote}",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

/** Two similar resorts next to this one, and why they could suit the group (journey O2). */
@Composable
private fun SimilarResorts(viewModel: PlannerViewModel, r: Resort, onOpenResort: (String) -> Unit) {
    val similar = r.similarResortIds.mapNotNull(viewModel::resort).take(2)
    if (similar.isEmpty()) return
    SectionHeader(stringResource(R.string.ski_planner_detail_similar))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        similar.forEach { s ->
            val reason = BestMatch.score(s, viewModel.settings.value.group).reasons.firstOrNull()?.text() ?: s.sunNote
            PlannerCard(Modifier.weight(1f), onClick = { onOpenResort(s.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WeatherGlyph(s.weather, Modifier.size(26.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "${s.newSnowCm} cm",
                        style = MaterialTheme.typography.titleSmall,
                        color = PlannerColors.primary
                    )
                }
                Text(s.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 6.dp))
                Text(formatDrive(s.driveMinutes), style = MaterialTheme.typography.bodySmall)
                Text(
                    reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = PlannerColors.primaryDark,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@PreviewLightDarkGermanLocale
@Composable
private fun ResortDetailScreenPreview() {
    PlannerPreview {
        ResortDetailScreen(
            rememberPreviewViewModel(),
            resortId = "hochzillertal",
            onBack = {},
            onOpenResort = {},
            onOpenMap = {},
            onOpenInsights = {},
            onPlanTrip = {},
        )
    }
}

@PreviewLightDarkGermanLocale
@Composable
private fun ResortDetailScreenNotLivePreview() {
    PlannerPreview {
        ResortDetailScreen(
            rememberPreviewViewModel(),
            resortId = "portes-du-soleil",
            onBack = {},
            onOpenResort = {},
            onOpenMap = {},
            onOpenInsights = {},
            onPlanTrip = {},
        )
    }
}

/** The lower part of the detail screen: data sources, difficulty mix and similar resorts. */
@PreviewLightDark
@Composable
private fun ResortDetailPartsPreview() {
    PlannerPreview {
        val resort = MockSkiData.resorts.first { it.id == "hochzillertal" }
        Column(Modifier.padding(16.dp)) {
            SourceLine(Freshness.Live(minutesAgo = 4), "Liftstatus live vom Skigebiet")
            SourceLine(Freshness.Fallback("Schneebericht", "2 h alt", "TouriSpo"), "Schneebericht von TouriSpo")
            DifficultyBar(resort)
            SimilarResorts(rememberPreviewViewModel(), resort, onOpenResort = {})
        }
    }
}
