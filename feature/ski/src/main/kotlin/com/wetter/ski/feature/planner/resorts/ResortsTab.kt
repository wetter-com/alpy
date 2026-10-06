package com.wetter.ski.feature.planner.resorts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.brief.tomorrowLabel
import com.wetter.ski.feature.planner.data.BestMatch
import com.wetter.ski.feature.planner.data.Freshness
import com.wetter.ski.feature.planner.data.ResortTag
import com.wetter.ski.feature.planner.data.SkillLevel
import com.wetter.ski.feature.planner.designsystem.CircleIconButton
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.FreshnessChip
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerChip
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PrimaryButton
import com.wetter.ski.feature.planner.designsystem.WeatherGlyph
import com.wetter.ski.feature.planner.onboarding.formatDrive

private enum class Sort(val label: String) { BEST_MATCH("Best match"), FRESH_SNOW("Fresh snow"), DRIVE("Drive time") }

/** Resorts (moodboard "Resorts", journey phase 1 · O1). */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ResortsTab(viewModel: PlannerViewModel, onOpenResort: (String) -> Unit, onOpenMap: () -> Unit) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var countries by rememberSaveable { mutableStateOf(setOf("AT")) }
    var tags by rememberSaveable { mutableStateOf(setOf(ResortTag.FAMILY.name)) }
    var maxDrive by rememberSaveable { mutableFloatStateOf(120f) }
    var sort by rememberSaveable { mutableStateOf(Sort.BEST_MATCH) }
    var sortOpen by rememberSaveable { mutableStateOf(false) }
    var filtersOpen by rememberSaveable { mutableStateOf(false) }

    val all = viewModel.repository.resorts()
    val filtered = all.filter { r ->
        (query.isBlank() || r.name.contains(query, true) || r.region.contains(query, true)) &&
            (countries.isEmpty() || r.countryCode in countries) &&
            tags.all { t -> ResortTag.valueOf(t) in r.tags } &&
            r.driveMinutes <= maxDrive
    }
    val ranked = BestMatch.rank(filtered, settings.group).let { list ->
        when (sort) {
            Sort.BEST_MATCH -> list
            Sort.FRESH_SNOW -> list.sortedByDescending { it.resort.newSnowCm }
            Sort.DRIVE -> list.sortedBy { it.resort.driveMinutes }
        }
    }
    val freshCount = all.count { it.newSnowCm >= 5 && it.isLive }
    val filterCount = countries.size + tags.size + (if (maxDrive < 120f) 1 else 0)

    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Column(Modifier.statusBarsPadding().padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(22.dp)).background(Color.White)
                            .border(1.dp, PlannerColors.outline, RoundedCornerShape(22.dp)).padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.Search, null, tint = PlannerColors.inkMuted, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.weight(1f)) {
                            if (query.isEmpty()) Text("Search resorts or towns", style = MaterialTheme.typography.bodyMedium, color = PlannerColors.inkFaint)
                            BasicTextField(query, { query = it }, singleLine = true, textStyle = TextStyle(fontSize = 14.sp, color = PlannerColors.ink), cursorBrush = SolidColor(PlannerColors.primary))
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    CircleIconButton(Icons.Outlined.Map, "Map", onOpenMap)
                }
                Spacer(Modifier.height(16.dp))
                Eyebrow("${tomorrowLabel()} · $freshCount with fresh snow")
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("Resorts", style = MaterialTheme.typography.displaySmall, modifier = Modifier.weight(1f))
                    Text("within ${(maxDrive / 60).toInt()} h", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 6.dp))
                }
            }
        }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    PlannerChip("Filters${if (filterCount > 0) " $filterCount" else ""}", false, { filtersOpen = true },
                        leading = { Icon(Icons.Outlined.Tune, null, tint = PlannerColors.ink, modifier = Modifier.size(15.dp)) })
                }
                item { PlannerChip("Austria", "AT" in countries, { countries = countries.toggle("AT") }, removable = true) }
                item { PlannerChip("Family", ResortTag.FAMILY.name in tags, { tags = tags.toggle(ResortTag.FAMILY.name) }, removable = true) }
                item {
                    PlannerChip("Sunny tomorrow", ResortTag.SUNNY.name in tags, { tags = tags.toggle(ResortTag.SUNNY.name) }, removable = true,
                        leading = { WeatherGlyph(com.wetter.ski.feature.planner.data.WeatherState.SUNNY, Modifier.size(14.dp)) })
                }
                item { PlannerChip("Glacier", ResortTag.GLACIER.name in tags, { tags = tags.toggle(ResortTag.GLACIER.name) }, removable = true) }
            }
        }
        item {
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${ranked.size} of ${viewModel.repository.liveResortCount()} resorts", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                Box {
                    Row(Modifier.clickable { sortOpen = true }.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Sort: ${sort.label}", style = MaterialTheme.typography.labelMedium, color = PlannerColors.ink)
                        Icon(Icons.Outlined.ExpandMore, null, modifier = Modifier.size(16.dp))
                    }
                    DropdownMenu(sortOpen, { sortOpen = false }) {
                        Sort.entries.forEach { s -> DropdownMenuItem(text = { Text(s.label) }, onClick = { sort = s; sortOpen = false }) }
                    }
                }
            }
        }
        item {
            PlannerCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), contentPadding = 0.dp) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Spacer(Modifier.weight(1f))
                    COLUMNS.forEach { (label, width) ->
                        Text(label, style = MaterialTheme.typography.bodySmall, fontSize = 11.sp, modifier = Modifier.width(width), textAlign = TextAlign.End)
                    }
                }
                HorizontalDivider(color = PlannerColors.outline)
                if (ranked.isEmpty()) {
                    Text("No resort matches these filters.", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp))
                }
                ranked.forEachIndexed { index, match ->
                    ResortRow(
                        match = match, isBest = index == 0 && sort == Sort.BEST_MATCH, isFavourite = match.resort.id in settings.favourites,
                        onToggleFavourite = { viewModel.toggleFavourite(match.resort.id) }, onClick = { onOpenResort(match.resort.id) },
                    )
                    if (index < ranked.lastIndex) HorizontalDivider(color = PlannerColors.outline)
                }
            }
        }
    }

    if (filtersOpen) {
        ModalBottomSheet(onDismissRequest = { filtersOpen = false }, containerColor = Color.White) {
            Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
                Text("Filters", style = MaterialTheme.typography.headlineSmall)
                Text("Group skills", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
                val skills = settings.group?.skills.orEmpty()
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkillLevel.entries.forEach { level ->
                        PlannerChip(level.name.lowercase().replaceFirstChar { it.uppercase() }, level in skills, {
                            val next = if (level in skills) skills - level else skills + level
                            viewModel.setGroup((settings.group ?: com.wetter.ski.feature.planner.data.Group(2, emptySet())).copy(skills = next))
                        })
                    }
                }
                Text("Country", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("AT" to "Austria", "CH" to "Switzerland", "FR" to "France").forEach { (code, name) ->
                        PlannerChip(name, code in countries, { countries = countries.toggle(code) })
                    }
                }
                Text("Resort type", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ResortTag.entries.forEach { t ->
                        PlannerChip(t.name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }, t.name in tags, { tags = tags.toggle(t.name) })
                    }
                }
                Text("Max. drive: ${formatDrive(maxDrive.toInt())}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 16.dp))
                Slider(maxDrive, { maxDrive = it }, valueRange = 30f..420f, colors = SliderDefaults.colors(thumbColor = PlannerColors.primary, activeTrackColor = PlannerColors.primary))
                Spacer(Modifier.height(8.dp))
                PrimaryButton("Show ${ranked.size} resorts", { filtersOpen = false })
            }
        }
    }
}

@Composable
private fun ResortRow(match: BestMatch.Match, isBest: Boolean, isFavourite: Boolean, onToggleFavourite: () -> Unit, onClick: () -> Unit) {
    val r = match.resort
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(r.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            if (isBest) {
                Text("Best match", style = MaterialTheme.typography.labelMedium, color = PlannerColors.sunInk, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(PlannerColors.sunSoft).padding(horizontal = 8.dp, vertical = 2.dp))
                Spacer(Modifier.width(8.dp))
            }
            Icon(
                if (isFavourite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, "Favourite",
                tint = PlannerColors.primary, modifier = Modifier.size(20.dp).clickable(onClick = onToggleFavourite),
            )
        }
        Text("${r.countryCode} · ${formatDrive(r.driveMinutes)}", style = MaterialTheme.typography.bodySmall)
        if (r.freshness !is Freshness.Live) FreshnessChip(r.freshness, Modifier.padding(top = 4.dp))
        Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.weight(1f))
            Row(Modifier.width(COLUMNS[0].second), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                WeatherGlyph(r.weather, Modifier.size(22.dp)); Text("${r.temperatureSummit}°", style = MaterialTheme.typography.bodySmall, color = PlannerColors.ink)
            }
            Cell("${r.newSnowCm} cm", COLUMNS[1].second, bold = r.newSnowCm >= 10)
            Cell("${r.snowSummitCm} cm", COLUMNS[2].second)
            Cell(if (r.isLive) "${r.liftsOpen}/${r.liftsTotal}" else "–", COLUMNS[3].second)
            Cell(if (r.isLive) "${r.pistesOpenKm} km" else "–", COLUMNS[4].second)
        }
        if (isBest && match.reasons.isNotEmpty()) {
            Text("Why: " + match.reasons.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = PlannerColors.primaryDark, modifier = Modifier.padding(top = 6.dp))
        }
    }
}

@Composable
private fun Cell(text: String, width: androidx.compose.ui.unit.Dp, bold: Boolean = false) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = if (bold) PlannerColors.primary else PlannerColors.ink,
        fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal, modifier = Modifier.width(width), maxLines = 1, textAlign = TextAlign.End)
}

private val COLUMNS = listOf("Weather" to 58.dp, "New" to 50.dp, "Depth" to 58.dp, "Lifts" to 50.dp, "Pistes" to 58.dp)

private fun Set<String>.toggle(value: String) = if (value in this) this - value else this + value
