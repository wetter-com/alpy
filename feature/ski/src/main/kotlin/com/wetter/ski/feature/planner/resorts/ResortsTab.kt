@file:Suppress("TooManyFunctions")

package com.wetter.ski.feature.planner.resorts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.UnfoldMore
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.MINUTES_PER_HOUR
import com.wetter.ski.feature.planner.PlannerEvents
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.brief.tomorrowLabel
import com.wetter.ski.feature.planner.conditions.BestDayCard
import com.wetter.ski.feature.planner.conditions.rememberBestDay
import com.wetter.ski.feature.planner.data.BestMatch
import com.wetter.ski.feature.planner.data.Freshness
import com.wetter.ski.feature.planner.data.Group
import com.wetter.ski.feature.planner.data.MockSkiData
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.data.ResortTag
import com.wetter.ski.feature.planner.data.SkillLevel
import com.wetter.ski.feature.planner.designsystem.CircleIconButton
import com.wetter.ski.feature.planner.designsystem.DataAgeIcon
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.PhotoHeaderScreen
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerChip
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PrimaryButton
import com.wetter.ski.feature.planner.designsystem.WeatherGlyph
import com.wetter.ski.feature.planner.designsystem.freshnessText
import com.wetter.ski.feature.planner.designsystem.glass
import com.wetter.ski.feature.planner.designsystem.growFromStart
import com.wetter.ski.feature.planner.designsystem.selectionBounce
import com.wetter.ski.feature.planner.designsystem.shimmerSweep
import com.wetter.ski.feature.planner.designsystem.staggeredAppear
import com.wetter.ski.feature.planner.dotted
import com.wetter.ski.feature.planner.formatDrive
import com.wetter.ski.feature.planner.formatDriveOrNull
import com.wetter.ski.feature.planner.preview.PlannerPreview
import com.wetter.ski.feature.planner.preview.PreviewLightDarkGermanLocale
import com.wetter.ski.feature.planner.preview.PreviewSettings
import com.wetter.ski.feature.planner.preview.rememberPreviewViewModel
import com.wetter.ski.feature.planner.text

private enum class Sort { BEST_MATCH, WEATHER, NEW, DEPTH, LIFTS, PISTES, DRIVE }

@Composable
private fun Sort.label(): String = stringResource(
    when (this) {
        Sort.BEST_MATCH -> R.string.ski_planner_resorts_sort_best_match
        Sort.WEATHER -> R.string.ski_planner_resorts_sort_temperature
        Sort.NEW -> R.string.ski_planner_resorts_sort_fresh_snow
        Sort.DEPTH -> R.string.ski_planner_resorts_sort_snow_depth
        Sort.LIFTS -> R.string.ski_planner_resorts_sort_lifts_open
        Sort.PISTES -> R.string.ski_planner_resorts_sort_pistes
        Sort.DRIVE -> R.string.ski_planner_resorts_sort_drive_time
    }
)

private val COLS: List<Pair<Sort, Dp>> =
    listOf(Sort.WEATHER to 68.dp, Sort.NEW to 54.dp, Sort.DEPTH to 70.dp, Sort.LIFTS to 62.dp, Sort.PISTES to 96.dp)
private val ColumnWidth: Map<Sort, Dp> = COLS.toMap()

@Composable
private fun Sort.header(): String = when (this) {
    Sort.WEATHER -> stringResource(R.string.ski_planner_resorts_col_weather)
    Sort.NEW -> stringResource(R.string.ski_planner_resorts_col_new)
    Sort.DEPTH -> stringResource(R.string.ski_planner_resorts_col_depth)
    Sort.LIFTS -> stringResource(R.string.ski_planner_resorts_col_lifts)
    Sort.PISTES -> stringResource(R.string.ski_planner_resorts_sort_pistes)
    else -> label()
}

@Composable
private fun SkillLevel.label(): String = stringResource(
    when (this) {
        SkillLevel.BEGINNER -> R.string.ski_planner_resorts_skill_beginner
        SkillLevel.INTERMEDIATE -> R.string.ski_planner_resorts_skill_intermediate
        SkillLevel.ADVANCED -> R.string.ski_planner_resorts_skill_advanced
        SkillLevel.EXPERT -> R.string.ski_planner_resorts_skill_expert
    }
)

@Composable
private fun ResortTag.label(): String = stringResource(
    when (this) {
        ResortTag.FAMILY -> R.string.ski_planner_resorts_tag_family
        ResortTag.SUNNY -> R.string.ski_planner_resorts_tag_sunny
        ResortTag.SNOW_SURE -> R.string.ski_planner_resorts_tag_snow_sure
        ResortTag.FREERIDE -> R.string.ski_planner_resorts_tag_freeride
        ResortTag.GLACIER -> R.string.ski_planner_resorts_tag_glacier
        ResortTag.NIGHT_SKIING -> R.string.ski_planner_resorts_tag_night_skiing
    }
)

/** Resorts (moodboard "Resorts", journey phase 1 · O1). */
@Suppress("CyclomaticComplexMethod", "LongMethod")
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ResortsTab(viewModel: PlannerViewModel, onOpenResort: (String) -> Unit, onOpenMap: () -> Unit) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var countries by rememberSaveable { mutableStateOf(setOf("AT")) }
    var tags by rememberSaveable { mutableStateOf(setOf(ResortTag.FAMILY.name)) }
    var maxDrive by rememberSaveable { mutableFloatStateOf(MAX_DRIVE_MINUTES) }
    var sort by rememberSaveable { mutableStateOf(Sort.BEST_MATCH) }
    var sortOpen by rememberSaveable { mutableStateOf(false) }
    var filtersOpen by rememberSaveable { mutableStateOf(false) }

    val all = remember { viewModel.repository.resorts() }
    // filtering and ranking only rerun when an input changes (not on every recomposition or slider frame)
    val ranked = remember(all, query, countries, tags, maxDrive, sort, settings.group) {
        val filtered = all.filter { r ->
            (query.isBlank() || r.name.contains(query, true) || r.region.contains(query, true)) &&
                (countries.isEmpty() || r.countryCode in countries) && tags.all {
                    ResortTag.valueOf(it) in r.tags
                } && r.driveMinutes <= maxDrive
        }
        BestMatch.rank(filtered, settings.group).let { list ->
            when (sort) {
                Sort.BEST_MATCH -> list
                Sort.WEATHER -> list.sortedByDescending { it.resort.temperatureSummit }
                Sort.NEW -> list.sortedByDescending { it.resort.newSnowCm }
                Sort.DEPTH -> list.sortedByDescending { it.resort.snowSummitCm }
                Sort.LIFTS -> list.sortedByDescending { it.resort.liftsOpen / it.resort.liftsTotal.toFloat() }
                Sort.PISTES -> list.sortedByDescending { it.resort.pistesOpenKm }
                Sort.DRIVE -> list.sortedBy { it.resort.driveMinutes }
            }
        }
    }
    val freshCount = remember(all) { all.count { it.newSnowCm >= FRESH_SNOW_CM && it.isLive } }
    val filterCount = countries.size + tags.size + (if (maxDrive < MAX_DRIVE_MINUTES) 1 else 0)

    PhotoHeaderScreen(
        photo = R.drawable.ski_planner_bg_resorts,
        topBar = {
            Row(
                Modifier.weight(1f).height(52.dp).glass(RoundedCornerShape(26.dp)).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Search, null, tint = PlannerColors.ink, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            stringResource(R.string.ski_planner_resorts_search_hint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = PlannerColors.inkMuted
                        )
                    }
                    BasicTextField(
                        query,
                        {
                            query = it
                        },
                        Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 16.sp,
                            color = PlannerColors.ink
                        ),
                        cursorBrush = SolidColor(PlannerColors.ink)
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            CircleIconButton(Icons.Outlined.Map, stringResource(R.string.ski_planner_resorts_map), onOpenMap)
        },
    ) {
        Eyebrow(
            pluralStringResource(R.plurals.ski_planner_resorts_fresh_count, freshCount, tomorrowLabel(), freshCount)
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                stringResource(R.string.ski_planner_resorts_title),
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.weight(1f)
            )
            Text(
                stringResource(R.string.ski_planner_resorts_within_hours, (maxDrive / MINUTES_PER_HOUR).toInt()),
                style = MaterialTheme.typography.bodyLarge,
                color = PlannerColors.inkMuted,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        Row(
            Modifier.padding(vertical = 14.dp).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PlannerChip(
                stringResource(R.string.ski_planner_resorts_filters),
                false,
                { filtersOpen = true },
                leading = {
                    Icon(
                        Icons.Outlined.FilterList,
                        null,
                        tint = PlannerColors.ink,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailing = if (filterCount > 0) ({ CountBadge(filterCount) }) else null
            )
            PlannerChip(
                stringResource(R.string.ski_planner_resorts_country_austria),
                "AT" in countries,
                { countries = countries.toggle("AT") },
                removable = true
            )
            PlannerChip(
                ResortTag.FAMILY.label(),
                ResortTag.FAMILY.name in tags,
                { tags = tags.toggle(ResortTag.FAMILY.name) },
                removable = true
            )
            PlannerChip(stringResource(R.string.ski_planner_resorts_tag_sunny_tomorrow), ResortTag.SUNNY.name in tags, {
                tags = tags.toggle(ResortTag.SUNNY.name)
            }, removable = true)
            PlannerChip(
                ResortTag.GLACIER.label(),
                ResortTag.GLACIER.name in tags,
                { tags = tags.toggle(ResortTag.GLACIER.name) },
                removable = true
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                pluralStringResource(
                    R.plurals.ski_planner_resorts_count,
                    ranked.size,
                    ranked.size,
                    viewModel.repository.liveResortCount()
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = PlannerColors.inkMuted,
                modifier = Modifier.weight(1f)
            )
            Box {
                Row(
                    Modifier.clickable { sortOpen = true }.padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.ski_planner_resorts_sort, sort.label()),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Icon(Icons.Outlined.ExpandMore, null, modifier = Modifier.size(18.dp), tint = PlannerColors.ink)
                }
                DropdownMenu(sortOpen, { sortOpen = false }) {
                    Sort.entries.forEach { s ->
                        DropdownMenuItem(text = { Text(s.label()) }, onClick = {
                            sort = s
                            sortOpen = false
                        })
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        // the week's best day among the favourites, from the wetter.com forecast
        rememberBestDay()?.let { bestDay ->
            BestDayCard(bestDay, onOpen = {
                viewModel.track(PlannerEvents.conditionsOpened("best_day", bestDay.resort.id))
                onOpenResort(bestDay.resort.id)
            })
            Spacer(Modifier.height(12.dp))
        }
        if (ranked.isEmpty()) {
            PlannerCard(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.ski_planner_resorts_empty), style = MaterialTheme.typography.bodyLarge)
            }
            return@PhotoHeaderScreen
        }
        val best = ranked.first()
        val rest = if (sort == Sort.BEST_MATCH) ranked.drop(1) else ranked
        if (sort == Sort.BEST_MATCH) {
            key(best.resort.id) {
                BestMatchCard(
                    best,
                    best.resort.id in settings.favourites,
                    { viewModel.toggleFavourite(best.resort.id) },
                    Modifier.staggeredAppear(index = 0),
                ) { onOpenResort(best.resort.id) }
            }
            Spacer(Modifier.height(12.dp))
        }
        if (rest.isNotEmpty()) {
            PlannerCard(Modifier.fillMaxWidth(), contentPadding = 0.dp) {
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 10.dp)) {
                    COLS.forEach { (s, w) ->
                        Row(
                            Modifier.width(w).clickable {
                                sort = if (sort == s) Sort.BEST_MATCH else s
                            },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                s.header(),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (sort == s) PlannerColors.ink else PlannerColors.inkMuted,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                Icons.Outlined.UnfoldMore,
                                null,
                                tint = PlannerColors.inkMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
                HorizontalDivider(color = PlannerColors.outline)
                rest.forEachIndexed { i, m ->
                    key(m.resort.id) {
                        ResortRow(
                            m.resort,
                            m.resort.id in settings.favourites,
                            { viewModel.toggleFavourite(m.resort.id) },
                            Modifier.staggeredAppear(index = i + 1),
                        ) { onOpenResort(m.resort.id) }
                    }
                    if (i < rest.lastIndex) HorizontalDivider(color = PlannerColors.outline)
                }
            }
        }
    }

    if (filtersOpen) {
        ModalBottomSheet(onDismissRequest = { filtersOpen = false }, containerColor = PlannerColors.surface) {
            Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
                Text(
                    stringResource(R.string.ski_planner_resorts_filters),
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    stringResource(R.string.ski_planner_resorts_group_skills),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
                val skills = settings.group?.skills.orEmpty()
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SkillLevel.entries.forEach { level ->
                        PlannerChip(level.label(), level in skills, {
                            viewModel.setGroup(
                                (settings.group ?: Group(2, emptySet())).copy(
                                    skills = if (level in skills) skills - level else skills + level
                                )
                            )
                        })
                    }
                }
                Text(
                    stringResource(R.string.ski_planner_resorts_country),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "AT" to R.string.ski_planner_resorts_country_austria,
                        "CH" to R.string.ski_planner_resorts_country_switzerland,
                        "FR" to R.string.ski_planner_resorts_country_france
                    ).forEach { (code, name) ->
                        PlannerChip(stringResource(name), code in countries, {
                            countries = countries.toggle(code)
                        })
                    }
                }
                Text(
                    stringResource(R.string.ski_planner_resorts_resort_type),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ResortTag.entries.forEach { t ->
                        PlannerChip(
                            t.label(),
                            t.name in tags,
                            { tags = tags.toggle(t.name) }
                        )
                    }
                }
                Text(
                    stringResource(R.string.ski_planner_resorts_max_drive, formatDrive(maxDrive.toInt())),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp)
                )
                Slider(
                    maxDrive,
                    { maxDrive = it },
                    valueRange = 30f..420f,
                    colors = SliderDefaults.colors(
                        thumbColor = PlannerColors.ink,
                        activeTrackColor = PlannerColors.ink,
                        inactiveTrackColor = PlannerColors.primaryContainer
                    )
                )
                Spacer(Modifier.height(8.dp))
                PrimaryButton(
                    pluralStringResource(R.plurals.ski_planner_resorts_show_count, ranked.size, ranked.size),
                    {
                        filtersOpen = false
                        viewModel.track(PlannerEvents.filtersApplied(filterCount, sort.name.lowercase()))
                    }
                )
            }
        }
    }
}

@Composable
private fun CountBadge(n: Int) {
    Box(Modifier.size(22.dp).clip(CircleShape).background(PlannerColors.ink), contentAlignment = Alignment.Center) {
        Text(
            "$n",
            style = MaterialTheme.typography.labelMedium,
            color = PlannerColors.onPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Highlighted top result with the reasons it fits the group. */
@Suppress("LongMethod") // one card: header, stats, reasons and actions
@Composable
private fun BestMatchCard(
    match: BestMatch.Match,
    favourite: Boolean,
    onFavourite: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val r = match.resort
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(listOf(PlannerColors.bestMatchGlow, PlannerColors.surface, PlannerColors.surface))
            )
            // the best match catches the light now and then
            .shimmerSweep()
            .clickable(onClick = onClick).padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.ski_planner_resorts_sort_best_match),
                    style = MaterialTheme.typography.titleSmall,
                    color = PlannerColors.eyebrow,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(r.name, style = MaterialTheme.typography.headlineSmall)
                Text(
                    dotted(r.countryCode, formatDriveOrNull(r.driveMinutes), updatedText(r.freshness)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlannerColors.inkMuted
                )
            }
            Heart(favourite, onFavourite)
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.width(72.dp)) {
                WeatherGlyph(r.weather, Modifier.size(30.dp))
                Text("${r.temperatureSummit}°", style = MaterialTheme.typography.titleMedium)
            }
            BigValue(stringResource(R.string.ski_planner_resorts_col_new), "${r.newSnowCm} cm", Modifier.weight(1f))
            BigValue(stringResource(R.string.ski_planner_resorts_col_depth), "${r.snowSummitCm}", Modifier.weight(1f))
            BigValue(
                stringResource(R.string.ski_planner_resorts_col_lifts),
                "${r.liftsOpen}/${r.liftsTotal}",
                Modifier.weight(1f)
            )
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.ski_planner_resorts_sort_pistes),
                    style = MaterialTheme.typography.bodySmall,
                    color = PlannerColors.inkMuted
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DifficultyRing(r)
                    Spacer(Modifier.width(5.dp))
                    Text("${r.pistesOpenKm}", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
        if (match.reasons.isNotEmpty()) {
            Text(
                match.reasons.map { it.text() }.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = PlannerColors.inkMuted,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}

@Composable
private fun BigValue(label: String, value: String, modifier: Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = PlannerColors.inkMuted)
        Text(value, style = MaterialTheme.typography.titleLarge)
    }
}

@Suppress("LongMethod")
@Composable
private fun ResortRow(
    r: Resort,
    favourite: Boolean,
    onFavourite: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val stale = r.freshness !is Freshness.Live
    Column(
        modifier.fillMaxWidth().clickable(
            onClick = onClick
        ).padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(r.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Heart(favourite, onFavourite)
        }
        if (stale) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DataAgeIcon()
                Spacer(Modifier.width(5.dp))
                Text(
                    freshnessText(r.freshness).first,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = PlannerColors.warnInk
                )
            }
        } else {
            Text(
                dotted(r.countryCode, formatDriveOrNull(r.driveMinutes)),
                style = MaterialTheme.typography.bodyMedium,
                color = PlannerColors.inkMuted
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.width(ColumnWidth.getValue(Sort.WEATHER)), verticalAlignment = Alignment.CenterVertically) {
                WeatherGlyph(r.weather, Modifier.size(26.dp))
                Spacer(Modifier.width(4.dp))
                Text("${r.temperatureSummit}°", style = MaterialTheme.typography.titleMedium)
            }
            UnitValue("${r.newSnowCm}", "cm", ColumnWidth.getValue(Sort.NEW))
            UnitValue("${r.snowSummitCm}", "cm", ColumnWidth.getValue(Sort.DEPTH))
            Column(Modifier.width(ColumnWidth.getValue(Sort.LIFTS))) {
                Text(
                    if (r.isLive) "${r.liftsOpen}/${r.liftsTotal}" else "–",
                    style = MaterialTheme.typography.titleMedium
                )
                if (r.isLive) {
                    Box(
                        Modifier.padding(
                            top = 4.dp,
                            end = 10.dp
                        ).fillMaxWidth().height(3.dp).clip(CircleShape).background(PlannerColors.primaryContainer)
                    ) {
                        Box(
                            Modifier.fillMaxWidth(r.liftsOpen / r.liftsTotal.toFloat()).height(3.dp).growFromStart()
                                .background(if (stale) PlannerColors.warn else PlannerColors.accent),
                        )
                    }
                }
            }
            Row(Modifier.width(ColumnWidth.getValue(Sort.PISTES)), verticalAlignment = Alignment.CenterVertically) {
                DifficultyRing(r)
                Spacer(Modifier.width(6.dp))
                Text("${r.pistesOpenKm} km", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun UnitValue(value: String, unit: String, width: Dp) {
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp)) { append(value) }
            withStyle(SpanStyle(fontSize = 12.sp, color = PlannerColors.inkMuted)) { append(" $unit") }
        },
        color = PlannerColors.ink,
        modifier = Modifier.width(width)
    )
}

/** Small donut: share of easy / intermediate / difficult pistes. */
@Composable
fun DifficultyRing(r: Resort, size: Dp = 20.dp) {
    val mix = r.difficulty
    Canvas(Modifier.size(size)) {
        val stroke = 3.5.dp.toPx()
        val total = (mix.easyPercent + mix.intermediatePercent + mix.difficultPercent).toFloat()
        var start = RING_START_ANGLE
        listOf(
            mix.easyPercent to PlannerColors.easy,
            mix.intermediatePercent to PlannerColors.intermediate,
            mix.difficultPercent to PlannerColors.difficult
        ).forEach { (p, c) ->
            val sweep = FULL_CIRCLE * p / total
            drawArc(
                color = c,
                startAngle = start + RING_SEGMENT_GAP / 2,
                sweepAngle = sweep - RING_SEGMENT_GAP,
                useCenter = false,
                style = Stroke(stroke, cap = StrokeCap.Butt),
                topLeft = androidx.compose.ui.geometry.Offset(stroke / 2, stroke / 2),
                size = androidx.compose.ui.geometry.Size(this.size.width - stroke, this.size.height - stroke)
            )
            start += sweep
        }
    }
}

@Composable
private fun Heart(on: Boolean, onClick: () -> Unit) {
    // 44 dp touch area around the 24 dp heart; read out as a checkbox "Favourite, checked"
    val label = stringResource(R.string.ski_planner_resorts_favourite)
    Box(
        Modifier.size(44.dp).offset(x = 10.dp).clip(CircleShape)
            .semantics { contentDescription = label }
            .toggleable(value = on, role = Role.Checkbox, onValueChange = { onClick() }),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            if (on) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            null,
            tint = PlannerColors.ink,
            modifier = Modifier.size(24.dp).selectionBounce(on)
        )
    }
}

@Composable
private fun updatedText(f: Freshness): String = when (f) {
    is Freshness.Live -> stringResource(R.string.ski_planner_resorts_updated_min_ago, f.minutesAgo)
    else -> freshnessText(f).first
}

private fun Set<String>.toggle(value: String) = if (value in this) this - value else this + value

/** "within 2 h": the drive time filter's upper end, in minutes. */
private const val MAX_DRIVE_MINUTES = 120f

/** Counts as "fresh snow" in the header. */
private const val FRESH_SNOW_CM = 5

/** The difficulty ring starts at twelve o'clock, with a small gap between the segments. */
private const val RING_START_ANGLE = -90f
private const val FULL_CIRCLE = 360f
private const val RING_SEGMENT_GAP = 4f

@PreviewLightDarkGermanLocale
@Composable
private fun ResortsTabPreview() {
    PlannerPreview {
        ResortsTab(rememberPreviewViewModel(), onOpenResort = {}, onOpenMap = {})
    }
}

@PreviewLightDark
@Composable
private fun BestMatchCardPreview() {
    PlannerPreview {
        BestMatchCard(
            BestMatch.score(previewResort("hochzillertal"), PreviewSettings.group),
            favourite = true,
            onFavourite = {},
            modifier = Modifier.padding(16.dp),
            onClick = {},
        )
    }
}

/** A live resort, one with fallback data and one without live status. */
@PreviewLightDark
@Composable
private fun ResortRowPreview() {
    PlannerPreview {
        PlannerCard(Modifier.padding(16.dp), contentPadding = 0.dp) {
            listOf("arena", "hintertux", "portes-du-soleil").forEachIndexed { i, id ->
                if (i > 0) HorizontalDivider(color = PlannerColors.outline)
                ResortRow(previewResort(id), favourite = i == 0, onFavourite = {}, onClick = {})
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ResortsSmallPartsPreview() {
    PlannerPreview {
        Row(
            Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CountBadge(n = 3)
            DifficultyRing(previewResort("hochzillertal"))
            DifficultyRing(previewResort("zermatt"), size = 32.dp)
            Heart(on = true, onClick = {})
            Heart(on = false, onClick = {})
        }
    }
}

private fun previewResort(id: String): Resort = MockSkiData.resorts.first { it.id == id }
