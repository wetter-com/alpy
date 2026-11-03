@file:Suppress("TooManyFunctions") // the two list tabs and their rows, chips and quick facts

package com.wetter.ski.feature.alpy.area

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.components.AreaTab
import com.wetter.ski.feature.alpy.components.DayScoreSquare
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.planner.data.LiftKind
import com.wetter.ski.feature.planner.data.LiftState
import com.wetter.ski.feature.planner.data.LiftStatus
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.formatMetres
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.double
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlinx.serialization.json.longOrNull
import kotlin.math.abs
import kotlin.math.cos

/** Lifts tab (part-2 `lifts`): quick facts, one control row, lifts grouped (open first), closed last. */
@Suppress("LongMethod")
@Composable
fun AreaLiftsScreen(areaId: String, actions: AreaActions) {
    val state by areaViewModel(areaId).ui.collectAsStateWithLifecycle()
    val resort = state.resort ?: return
    var openFirst by rememberSaveable { mutableStateOf(true) }
    var kinds by rememberSaveable { mutableStateOf(emptySet<String>()) }
    AreaScaffold(resort.name, AreaTab.LIFTS, actions) {
        TabPage(resort.name, actions.onBack) {
            OfficialCard(onClick = {}) {
                FactLine(
                    R.drawable.ski_alpy_ic_gondola,
                    pluralStringResource(
                        R.plurals.ski_alpy_lifts_open_figure,
                        resort.liftsTotal,
                        resort.liftsOpen,
                        resort.liftsTotal
                    ),
                    stringResource(R.string.ski_alpy_lifts_open_suffix),
                    resort.isLive
                )
                FactLine(
                    R.drawable.ski_alpy_ic_schedule,
                    stringResource(R.string.ski_alpy_lifts_run),
                    stringResource(R.string.ski_alpy_hours_range, resort.openFrom, resort.openTo),
                    boldFirst = false
                )
                OfficialSource(resort.freshness)
            }
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8)
            ) {
                SortMenu(openFirst) { openFirst = it }
                TypeMenu(resort.lifts.map { it.kind.name }.distinct(), kinds) { kinds = it }
            }
            val shown = resort.lifts.filter { kinds.isEmpty() || it.kind.name in kinds }
            val open = shown.filter {
                it.state != LiftState.CLOSED
            }.let { list -> if (openFirst) list else list.sortedBy { it.name } }
            val closed = shown.filter { it.state == LiftState.CLOSED }
            if (open.isNotEmpty()) {
                SectionHead(
                    stringResource(R.string.ski_alpy_lifts_all),
                    pluralStringResource(R.plurals.ski_alpy_open_count, open.size, open.size)
                )
                ListCard { open.forEachIndexed { i, lift -> LiftRow(lift, i > 0) { actions.onShowOn3d(lift.name) } } }
            }
            if (closed.isNotEmpty()) {
                SectionHead(stringResource(R.string.ski_alpy_closed_today), "${closed.size}")
                ListCard { closed.forEachIndexed { i, lift -> LiftRow(lift, i > 0) { actions.onShowOn3d(lift.name) } } }
            }
        }
    }
}

/** One quick fact: icon 24 and a plain sentence with its value bold. */
@Composable
private fun FactLine(@DrawableRes icon: Int, first: String, second: String, boldFirst: Boolean = true) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space12)
    ) {
        AlpyIcon(icon, tint = AlpyTheme.colors.title)
        Text(
            buildAnnotatedString {
                if (boldFirst) {
                    withStyle(
                        SpanStyle(fontWeight = AlpyTheme.typography.dataSmall.fontWeight)
                    ) { append(first) }
                } else {
                    append(first)
                }
                append(" ")
                if (!boldFirst) {
                    withStyle(
                        SpanStyle(fontWeight = AlpyTheme.typography.dataSmall.fontWeight)
                    ) { append(second) }
                } else {
                    append(second)
                }
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Library Filter chip: 32 high, outline when off, secondary container when on. */
@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    @DrawableRes leading: Int? = null,
    trailing: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        Modifier.height(AlpyDimens.sizeContainerXs).clip(AlpyShapes.small)
            .background(
                if (selected) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLowest
                }
            )
            .then(
                if (selected) {
                    Modifier
                } else {
                    Modifier.border(
                        AlpyDimens.strokeHairline,
                        MaterialTheme.colorScheme.outline,
                        AlpyShapes.small
                    )
                }
            )
            .clickable(onClick = onClick).padding(horizontal = AlpyDimens.space8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
    ) {
        leading?.let { AlpyIcon(it, tint = MaterialTheme.colorScheme.onSecondaryContainer, size = 18.dp) }
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        if (trailing) AlpyIcon(R.drawable.ski_alpy_ic_arrow_drop_down, size = 18.dp)
    }
}

/** Sort chip (selected look, as in the render) with its menu: Open first or A to Z. */
@Composable
private fun SortMenu(openFirst: Boolean, onPicked: (Boolean) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    Box {
        FilterChip(
            stringResource(if (openFirst) R.string.ski_alpy_sort_open_first else R.string.ski_alpy_sort_a_to_z),
            selected = true,
            leading = R.drawable.ski_alpy_ic_sort,
            trailing = true,
        ) { open = true }
        DropdownMenu(open, { open = false }, containerColor = MaterialTheme.colorScheme.surfaceContainerLowest) {
            listOf(
                true to R.string.ski_alpy_sort_open_first,
                false to R.string.ski_alpy_sort_a_to_z
            ).forEach { (value, label) ->
                DropdownMenuItem(
                    text = { Text(stringResource(label)) },
                    leadingIcon = {
                        if (value == openFirst) {
                            AlpyIcon(
                                R.drawable.ski_alpy_ic_check,
                                size = 18.dp
                            )
                        } else {
                            Spacer(Modifier.size(18.dp))
                        }
                    },
                    onClick = {
                        onPicked(value)
                        open = false
                    },
                )
            }
        }
    }
}

@Composable
private fun TypeMenu(kinds: List<String>, picked: Set<String>, onPicked: (Set<String>) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    Box {
        FilterChip(
            stringResource(R.string.ski_alpy_filter_type),
            selected = picked.isNotEmpty(),
            trailing = true
        ) { open = true }
        DropdownMenu(open, { open = false }, containerColor = MaterialTheme.colorScheme.surfaceContainerLowest) {
            kinds.forEach { kind ->
                val on = kind in picked
                DropdownMenuItem(
                    text = { Text(stringResource(liftKindLabel(LiftKind.valueOf(kind)))) },
                    leadingIcon = {
                        if (on) {
                            AlpyIcon(
                                R.drawable.ski_alpy_ic_check,
                                size = 18.dp
                            )
                        } else {
                            Spacer(Modifier.size(18.dp))
                        }
                    },
                    onClick = { onPicked(if (on) picked - kind else picked + kind) },
                )
            }
        }
    }
}

@Composable
private fun SectionHead(title: String, note: String) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = AlpyDimens.space4, vertical = 0.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = AlpyTheme.colors.title,
            modifier = Modifier.weight(1f)
        )
        Text(note, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** List card: white, Elevation/1 rows inside; official lists use the outlined card. */
@Composable
private fun ListCard(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(AlpyShapes.large).background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(AlpyDimens.strokeHairline, MaterialTheme.colorScheme.outlineVariant, AlpyShapes.large),
    ) { content() }
}

/** Lift row: type icon, name and type, status with icon and word, chevron to the 3D map. */
@Composable
private fun LiftRow(lift: LiftStatus, divider: Boolean, onClick: () -> Unit) {
    if (divider) {
        Box(
            Modifier.padding(
                horizontal = AlpyDimens.space16
            ).fillMaxWidth().height(AlpyDimens.strokeHairline).background(MaterialTheme.colorScheme.outlineVariant)
        )
    }
    Row(
        Modifier.fillMaxWidth().heightIn(
            min = 64.dp
        ).clickable(
            onClick = onClick
        ).padding(
            start = AlpyDimens.space16,
            end = AlpyDimens.space8,
            top = AlpyDimens.space8,
            bottom = AlpyDimens.space8
        ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
    ) {
        AlpyIcon(liftKindIcon(lift.kind), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(Modifier.weight(1f)) {
            Text(
                lift.name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                stringResource(liftKindLabel(lift.kind)),
                style = MaterialTheme.typography.bodyMedium,
                color = AlpyTheme.colors.onSurfaceSecondary
            )
        }
        LiftStatusWord(lift.state)
        AlpyIcon(R.drawable.ski_alpy_ic_chevron_right, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Status never by colour alone: icon plus word; red words in errorText. */
@Composable
private fun LiftStatusWord(state: LiftState) {
    val look = when (state) {
        LiftState.OPEN -> StatusLook(
            R.drawable.ski_alpy_ic_check_circle,
            AlpyTheme.colors.success,
            R.string.ski_alpy_status_open,
            AlpyTheme.colors.success
        )
        LiftState.CLOSED -> StatusLook(
            R.drawable.ski_alpy_ic_do_not_disturb_on,
            MaterialTheme.colorScheme.error,
            R.string.ski_alpy_status_closed,
            AlpyTheme.colors.errorText
        )
        LiftState.OPENS_LATER -> StatusLook(
            R.drawable.ski_alpy_ic_schedule,
            AlpyTheme.colors.caution,
            R.string.ski_alpy_status_later,
            AlpyTheme.colors.caution
        )
        LiftState.COULD_CLOSE -> StatusLook(
            R.drawable.ski_alpy_ic_warning,
            AlpyTheme.colors.caution,
            R.string.ski_alpy_status_could_close,
            AlpyTheme.colors.caution
        )
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space6)
    ) {
        AlpyIcon(look.icon, tint = look.tint, size = AlpyDimens.sizeIconSm)
        Text(stringResource(look.word), style = MaterialTheme.typography.titleSmall, color = look.text)
    }
}

private data class StatusLook(val icon: Int, val tint: Color, val word: Int, val text: Color)

private fun liftKindIcon(kind: LiftKind) = when (kind) {
    LiftKind.GONDOLA -> R.drawable.ski_alpy_ic_gondola
    LiftKind.CABLE_CAR -> R.drawable.ski_alpy_ic_cable_car
    LiftKind.CHAIR -> R.drawable.ski_alpy_ic_chairlift
    LiftKind.DRAG -> R.drawable.ski_alpy_ic_drag_lift
    LiftKind.CARPET -> R.drawable.ski_alpy_ic_magic_carpet
}

private fun liftKindLabel(kind: LiftKind) = when (kind) {
    LiftKind.GONDOLA -> R.string.ski_alpy_lift_gondola
    LiftKind.CABLE_CAR -> R.string.ski_alpy_lift_cable_car
    LiftKind.CHAIR -> R.string.ski_alpy_lift_chair
    LiftKind.DRAG -> R.string.ski_alpy_lift_drag
    LiftKind.CARPET -> R.string.ski_alpy_lift_carpet
}

enum class Difficulty { EASY, INTERMEDIATE, DIFFICULT }

/** A piste of the area's map: name, difficulty, length in m (segments with the same name joined). */
data class Piste(val id: Long, val name: String, val difficulty: Difficulty, val lengthM: Int)

/** Pistes tab (part-2 `pistemap`): quick facts, difficulty filter, the pistes; rows open the 3D map. */
@Suppress("LongMethod")
@Composable
fun AreaPistesScreen(areaId: String, actions: AreaActions) {
    val state by areaViewModel(areaId).ui.collectAsStateWithLifecycle()
    val resort = state.resort ?: return
    val context = LocalContext.current
    val pistes by produceState(
        emptyList<Piste>(),
        resort.id
    ) { value = withContext(Dispatchers.IO) { loadPistes(context, resort) } }
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    AreaScaffold(resort.name, AreaTab.PISTES, actions) {
        TabPage(resort.name, actions.onBack) {
            OfficialCard(onClick = {}) {
                if (resort.isLive) {
                    FactLine(
                        R.drawable.ski_alpy_ic_piste,
                        stringResource(R.string.ski_alpy_pistes_open_figure, resort.pistesOpenKm, resort.pistesTotalKm),
                        stringResource(R.string.ski_alpy_lifts_open_suffix)
                    )
                } else {
                    FactLine(
                        R.drawable.ski_alpy_ic_piste,
                        stringResource(R.string.ski_alpy_pistes_km, resort.pistesTotalKm),
                        "",
                        boldFirst = true
                    )
                }
                if (resort.snowSummitCm > 0) {
                    FactLine(
                        R.drawable.ski_alpy_ic_snow_depth,
                        stringResource(R.string.ski_alpy_pistes_snow_valley, resort.snowValleyCm),
                        stringResource(R.string.ski_alpy_pistes_snow_top, resort.snowSummitCm),
                        boldFirst = false,
                    )
                }
                OfficialSource(resort.freshness)
            }
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8)
            ) {
                FilterChip(
                    stringResource(R.string.ski_alpy_filter_all),
                    selected = filter == null,
                    leading = if (filter == null) R.drawable.ski_alpy_ic_check else null
                ) { filter = null }
                Difficulty.entries.forEach { d ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            Modifier.height(AlpyDimens.sizeContainerXs).clip(AlpyShapes.small)
                                .background(
                                    if (filter == d.name) {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLowest
                                    }
                                )
                                .border(AlpyDimens.strokeHairline, MaterialTheme.colorScheme.outline, AlpyShapes.small)
                                .clickable { filter = if (filter == d.name) null else d.name }.padding(
                                    horizontal = AlpyDimens.space12
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
                        ) {
                            DifficultyMark(d)
                            Text(
                                stringResource(difficultyColour(d)),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            stringResource(difficultyWord(d)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            SectionHead(stringResource(R.string.ski_alpy_pistes_list_title), "${pistes.size}")
            Text(
                stringResource(R.string.ski_alpy_pistes_help),
                style = MaterialTheme.typography.bodySmall,
                color = AlpyTheme.colors.onSurfaceSecondary,
                modifier = Modifier.padding(start = AlpyDimens.space4).padding(top = 0.dp),
            )
            val shown = pistes.filter { filter == null || it.difficulty.name == filter }
            if (pistes.isEmpty()) {
                Text(
                    stringResource(R.string.ski_alpy_pistes_none),
                    style = MaterialTheme.typography.bodyLarge,
                    color = AlpyTheme.colors.onSurfaceSecondary
                )
            } else {
                ListCard {
                    shown.forEachIndexed { i, piste ->
                        PisteRow(
                            piste,
                            i > 0
                        ) { actions.onShowOn3d(piste.id.toString()) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PisteRow(piste: Piste, divider: Boolean, onClick: () -> Unit) {
    if (divider) {
        Box(
            Modifier.padding(
                horizontal = AlpyDimens.space16
            ).fillMaxWidth().height(AlpyDimens.strokeHairline).background(MaterialTheme.colorScheme.outlineVariant)
        )
    }
    Row(
        Modifier.fillMaxWidth().heightIn(
            min = 64.dp
        ).clickable(
            onClick = onClick
        ).padding(
            start = AlpyDimens.space16,
            end = AlpyDimens.space8,
            top = AlpyDimens.space8,
            bottom = AlpyDimens.space8
        ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
    ) {
        DifficultyMark(piste.difficulty)
        Column(Modifier.weight(1f)) {
            Text(
                piste.name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                stringResource(
                    R.string.ski_alpy_piste_length,
                    stringResource(difficultyWord(piste.difficulty)),
                    formatMetres(piste.lengthM)
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = AlpyTheme.colors.onSurfaceSecondary,
            )
        }
        // no day score per piste yet: no number, no bar (D137)
        DayScoreSquare(null)
        AlpyIcon(R.drawable.ski_alpy_ic_chevron_right, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** DACH signage shapes: blue circle, red square, black diamond (Bergfex shapes, kit/piste-map.md). */
@Composable
private fun DifficultyMark(d: Difficulty) {
    val (color, shape, turn) = when (d) {
        Difficulty.EASY -> Triple(AlpyTheme.colors.pisteBlue, AlpyShapes.full, 0f)
        Difficulty.INTERMEDIATE -> Triple(AlpyTheme.colors.pisteRed, RectangleShape, 0f)
        Difficulty.DIFFICULT -> Triple(AlpyTheme.colors.pisteBlack, RoundedCornerShape(1.dp), DIAMOND)
    }
    Box(Modifier.size(if (d == Difficulty.DIFFICULT) 12.dp else 14.dp).rotate(turn).clip(shape).background(color))
}

private fun difficultyColour(d: Difficulty) = when (d) {
    Difficulty.EASY -> R.string.ski_alpy_piste_blue
    Difficulty.INTERMEDIATE -> R.string.ski_alpy_piste_red
    Difficulty.DIFFICULT -> R.string.ski_alpy_piste_black
}

private fun difficultyWord(d: Difficulty) = when (d) {
    Difficulty.EASY -> R.string.ski_alpy_piste_easy
    Difficulty.INTERMEDIATE -> R.string.ski_alpy_piste_intermediate
    Difficulty.DIFFICULT -> R.string.ski_alpy_piste_difficult
}

/** The named pistes of the area's 3D map data within reach of the resort, longest first. */
private fun loadPistes(context: Context, resort: Resort): List<Piste> {
    val features = resort.mapArea?.let { mapFeatures(context, it) } ?: return emptyList()
    val kmPerLng = KM_PER_DEGREE * cos(Math.toRadians(resort.latitude))
    return features.mapNotNull { f ->
        val p = f.jsonObject["properties"]?.jsonObject ?: return@mapNotNull null
        if (p.string("kind") != "piste") return@mapNotNull null
        val name = p.string("name") ?: return@mapNotNull null
        val difficulty = difficultyOf(p.string("difficulty")) ?: return@mapNotNull null
        val first = (f.jsonObject["geometry"]?.jsonObject?.get("coordinates") as? JsonArray)?.firstOrNull()?.jsonArray
            ?: return@mapNotNull null
        val dx = abs(first[0].jsonPrimitive.double - resort.longitude) * kmPerLng
        val dy = abs(first[1].jsonPrimitive.double - resort.latitude) * KM_PER_DEGREE
        if (dx * dx + dy * dy > REACH_KM * REACH_KM) return@mapNotNull null
        Piste(
            p["id"]?.jsonPrimitive?.longOrNull ?: 0L,
            name,
            difficulty,
            p["length"]?.jsonPrimitive?.long?.toInt() ?: 0
        )
    }.groupBy { it.name }.map { (_, parts) -> parts.first().copy(lengthM = parts.sumOf { it.lengthM }) }
        .sortedByDescending { it.lengthM }
}

/** The features of the area's bundled 3D map data, null when it cannot be read. */
private fun mapFeatures(context: Context, area: String): JsonArray? = runCatching {
    context.assets.open("map/data/$area.geojson").bufferedReader().use { Json.parseToJsonElement(it.readText()) }
}.getOrNull()?.jsonObject?.get("features") as? JsonArray

/** OpenStreetMap `piste:difficulty` to the three difficulties of the design; null for the rest. */
private fun difficultyOf(value: String?) = when (value) {
    "novice", "easy" -> Difficulty.EASY
    "intermediate" -> Difficulty.INTERMEDIATE
    "advanced", "expert", "freeride" -> Difficulty.DIFFICULT
    else -> null
}

private fun JsonObject.string(key: String) = this[key]?.jsonPrimitive?.takeIf { it.isString }?.content

private const val KM_PER_DEGREE = 111.0
private const val REACH_KM = 6.0
private const val DIAMOND = 45f
