@file:Suppress("TooManyFunctions") // the Map tab's parts, one file

package com.wetter.ski.feature.alpy.map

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.components.AlpyButton
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.components.DayScorePill
import com.wetter.ski.feature.alpy.components.DayScoreSquare
import com.wetter.ski.feature.alpy.components.FactChip
import com.wetter.ski.feature.alpy.components.Freshness
import com.wetter.ski.feature.alpy.components.FreshnessLine
import com.wetter.ski.feature.alpy.components.HourStrip
import com.wetter.ski.feature.alpy.components.ScoreMissing
import com.wetter.ski.feature.alpy.components.word
import com.wetter.ski.feature.alpy.data.AreaDay
import com.wetter.ski.feature.alpy.data.ScoreBand
import com.wetter.ski.feature.alpy.data.SeasonState
import com.wetter.ski.feature.alpy.data.liftsFrom
import com.wetter.ski.feature.alpy.data.liftsTo
import com.wetter.ski.feature.alpy.data.seasonState
import com.wetter.ski.feature.alpy.home.OpeningDate
import com.wetter.ski.feature.alpy.home.RowDivider
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyStatusBar
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.planner.ShortDateFormat
import com.wetter.ski.feature.planner.data.Resort
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Map tab (part-1 `map`, `area`; onboarding `mapfirst`, `skipped`): the score map for tomorrow with the day and
 * layer pills, and the sheet with the top pick or the tapped area.
 */
@Composable
fun AlpyMapTab(
    onOpenArea: (String) -> Unit,
    onSunMap: (String) -> Unit,
    viewModel: AlpyMapViewModel = koinViewModel(),
) {
    AlpyStatusBar()
    val state by viewModel.ui.collectAsStateWithLifecycle()
    AlpyMapContent(
        state = state,
        onDay = viewModel::setDay,
        onMarker = viewModel::select,
        onOpenArea = onOpenArea,
        onSunMap = onSunMap,
        onDismissCoach = viewModel::dismissCoach,
        onFavourite = viewModel::toggleFavourite,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("LongParameterList", "LongMethod")
@Composable
fun AlpyMapContent(
    state: MapUiState,
    onDay: (MapDay) -> Unit,
    onMarker: (String) -> Unit,
    onOpenArea: (String) -> Unit,
    onSunMap: (String) -> Unit,
    onDismissCoach: () -> Unit,
    onFavourite: (String) -> Unit,
) {
    val snackbar = remember { SnackbarHostState() }
    val sheet = rememberBottomSheetScaffoldState(snackbarHostState = snackbar)
    val shown = state.shown
    val scope = rememberCoroutineScope()
    val removed = stringResource(R.string.ski_alpy_favourite_removed)
    val undo = stringResource(R.string.ski_alpy_undo)
    fun toggle(day: AreaDay) {
        val id = day.resort.id
        val wasFavourite = id in state.favourites
        onFavourite(id)
        if (wasFavourite) {
            scope.launch {
                val result = snackbar.showSnackbar(
                    removed.format(day.resort.name),
                    undo,
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) onFavourite(id)
            }
        }
    }
    BottomSheetScaffold(
        scaffoldState = sheet,
        snackbarHost = { SnackbarHost(it) },
        sheetPeekHeight = SHEET_PEEK,
        sheetShape = RoundedCornerShape(topStart = AlpyDimens.space32 - 4.dp, topEnd = AlpyDimens.space32 - 4.dp),
        sheetContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        sheetShadowElevation = 6.dp,
        sheetTonalElevation = 0.dp,
        sheetDragHandle = { SheetHandle() },
        sheetContent = {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(start = AlpyDimens.space16, end = AlpyDimens.space16, bottom = AlpyDimens.space16),
                verticalArrangement = Arrangement.spacedBy(AlpyDimens.space12),
            ) {
                val closed = closedAreas(state)
                when {
                    // nothing tapped and every one of the user's areas closed: when they open, and what is open now
                    state.selectedId == null && closed.isNotEmpty() -> SeasonSheetContent(state, closed, onOpenArea)
                    shown != null -> MapSheetContent(state, shown, onOpenArea) { toggle(shown) }
                    !state.loading -> ScoreMissing(
                        R.drawable.ski_alpy_ic_cloud_off,
                        stringResource(R.string.ski_alpy_cant_judge_now),
                        stringResource(R.string.ski_alpy_try_again_10),
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
    ) { _ ->
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
            val top = state.topPick
            val opens = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
            // a closed area's marker carries a word, never a dash: "From 20 Nov"
            val words = state.areas.mapNotNull { day ->
                (day.resort.seasonState(state.date) as? SeasonState.Closed)?.let {
                    day.resort.id to stringResource(R.string.ski_alpy_marker_from, it.opens.format(opens))
                }
            }.toMap()
            ScoreMap(
                areas = state.areas,
                topPickId = state.topPick?.resort?.id,
                selectedId = state.selectedId,
                favourites = state.favourites,
                focusBottom = maxHeight - SHEET_PEEK,
                onMarker = onMarker,
                noScoreWords = words,
                modifier = Modifier.fillMaxSize(),
                belowTopPick = if (!state.coachSeen && top?.score != null) {
                    { modifier ->
                        CoachMark(
                            top.score.label,
                            onDismissCoach,
                            modifier.padding(horizontal = AlpyDimens.space16)
                        )
                    }
                } else {
                    null
                },
            )
            // the map controls, fixed at the top (kit/map-controls.md, D368): day pill, score / sun switch
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(
                    start = AlpyDimens.space16,
                    end = AlpyDimens.space16,
                    top = AlpyDimens.space8
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DayPill(state.day, onDay)
                Spacer(Modifier.weight(1f))
                LayerPill(MapLayer.SCORES, { layer ->
                    if (layer == MapLayer.SUN) (state.shown ?: state.topPick)?.let { onSunMap(it.resort.id) }
                })
            }
        }
    }
}

/**
 * The sheet's low detent (kit/map-sheet.md): the context and the 28 dp heart, the name, the Day score pill, the hour
 * strip and the full-width "Open <area>". The forecast's age shows only when it is not fresh.
 */
@Suppress("LongMethod")
@Composable
private fun MapSheetContent(
    state: MapUiState,
    shown: AreaDay,
    onOpenArea: (String) -> Unit,
    onFavourite: () -> Unit,
) {
    val tomorrow = state.day == MapDay.TOMORROW
    val favourite = shown.resort.id in state.favourites
    val context = when {
        shown.resort.id == state.topPick?.resort?.id && state.favourites.isNotEmpty() ->
            if (tomorrow) R.string.ski_alpy_top_pick_tomorrow else R.string.ski_alpy_top_pick_today
        shown.resort.id == state.topPick?.resort?.id -> R.string.ski_alpy_best_tomorrow
        favourite -> if (tomorrow) R.string.ski_alpy_your_area_tomorrow else R.string.ski_alpy_your_area_today
        else -> if (tomorrow) R.string.ski_alpy_area_tomorrow else R.string.ski_alpy_today
    }
    Box(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(end = AlpyDimens.space40),
            verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4)
        ) {
            Text(
                stringResource(context),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.forecastAge(forecastAge(shown)),
            )
            Text(shown.resort.name, style = MaterialTheme.typography.titleLarge, color = AlpyTheme.colors.title)
        }
        SheetHeart(shown.resort.name, favourite, onFavourite, Modifier.align(Alignment.TopEnd))
    }
    val score = shown.score
    val closed = shown.resort.seasonState(state.date) as? SeasonState.Closed
    when {
        score != null -> {
            DayScorePill(score, stringResource(R.string.ski_alpy_no_day_score))
            HourStrip(score, shown.resort.liftsFrom, shown.resort.liftsTo)
        }
        // no number and no bar, the reason in plain words; the ski area page still opens (part-8)
        closed != null -> ScoreMissing(
            R.drawable.ski_alpy_ic_calendar_today,
            stringResource(R.string.ski_alpy_opens_on, ShortDateFormat.format(closed.opens)),
            stringResource(R.string.ski_alpy_closed_until_then),
        )
        else -> ScoreMissing(
            R.drawable.ski_alpy_ic_cloud,
            stringResource(if (tomorrow) R.string.ski_alpy_cant_judge_tomorrow else R.string.ski_alpy_cant_judge_today),
            stringResource(R.string.ski_alpy_forecast_not_in, shown.resort.name),
        )
    }
    AlpyButton(
        stringResource(R.string.ski_alpy_open_area, shown.resort.name),
        { onOpenArea(shown.resort.id) },
        modifier = Modifier.fillMaxWidth().padding(top = AlpyDimens.space4),
    )
    ExpandedSheet(state, shown)
}

/** The user's areas with their first lift day, soonest first, when every one of them is closed for the season. */
private fun closedAreas(state: MapUiState): List<Pair<Resort, LocalDate>> {
    val yours = state.areas.filter { it.resort.id in state.favourites }
    val closed = yours.mapNotNull { day ->
        (day.resort.seasonState(state.date) as? SeasonState.Closed)?.let { day.resort to it.opens }
    }
    return if (closed.size == yours.size) closed.sortedBy { it.second } else emptyList()
}

/**
 * The off-season sheet (part-8 `offseason`): "Your areas" / "Season starts soon", when each opens, what is open now,
 * and one Filled action into the open top pick. No number for a closed area, ever.
 */
@Composable
private fun SeasonSheetContent(
    state: MapUiState,
    closed: List<Pair<Resort, LocalDate>>,
    onOpenArea: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4)) {
        Text(
            stringResource(R.string.ski_alpy_your_areas),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            stringResource(R.string.ski_alpy_season_soon),
            style = MaterialTheme.typography.titleLarge,
            color = AlpyTheme.colors.title,
        )
    }
    Column {
        closed.forEachIndexed { i, (resort, opens) ->
            if (i > 0) RowDivider(inset = AlpyDimens.space0)
            Row(
                Modifier.fillMaxWidth().heightIn(min = AlpyDimens.sizeTouchTarget)
                    .semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    resort.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                OpeningDate(opens)
            }
        }
    }
    val open = state.areas.filter { it.score != null }.sortedByDescending { it.score?.value }.map { it.resort.name }
    if (open.isNotEmpty()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
        ) {
            AlpyIcon(R.drawable.ski_alpy_ic_gondola, tint = AlpyTheme.colors.title)
            Text(
                if (open.size == 1) {
                    stringResource(R.string.ski_alpy_open_now_one, open[0])
                } else {
                    stringResource(R.string.ski_alpy_open_now_two, open[0], open[1])
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
    state.topPick?.let { pick ->
        AlpyButton(
            stringResource(R.string.ski_alpy_open_area, pick.resort.name),
            { onOpenArea(pick.resort.id) },
            modifier = Modifier.fillMaxWidth().padding(top = AlpyDimens.space4),
        )
    }
}

/** The sheet's favourite control (`kit-sheet-fav`): a 28 dp heart in a 48 dp target, no words. */
@Composable
private fun SheetHeart(name: String, favourite: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val label = if (favourite) {
        stringResource(R.string.ski_alpy_favourite_is_in, name)
    } else {
        stringResource(R.string.ski_alpy_favourite_add_named, name)
    }
    Box(
        modifier.offset(x = AlpyDimens.space12, y = -AlpyDimens.space12).size(AlpyDimens.sizeTouchTarget)
            .clip(AlpyShapes.full).clickable(onClick = onClick, role = Role.Button)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        AlpyIcon(
            if (favourite) R.drawable.ski_alpy_ic_favorite_filled else R.drawable.ski_alpy_ic_favorite,
            tint = if (favourite) AlpyTheme.colors.favourite else MaterialTheme.colorScheme.onSurfaceVariant,
            size = HEART,
        )
    }
}

/** Expanded detent: facts, the explainer, your areas compared, where not to ski. */
@Composable
private fun ExpandedSheet(state: MapUiState, shown: AreaDay) {
    val day = shown.forecast?.day(shown.score?.date ?: return)
    Row(
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
        modifier = Modifier.padding(top = AlpyDimens.space8)
    ) {
        day?.freshSnowCm?.takeIf {
            it > 0
        }?.let { FactChip(stringResource(R.string.ski_alpy_fact_fresh, it), R.drawable.ski_alpy_ic_fresh_snow) }
        day?.tempMax?.let {
            FactChip(
                stringResource(R.string.ski_alpy_fact_summit, it),
                R.drawable.ski_alpy_ic_temperature
            )
        }
        FactChip(
            stringResource(
                R.string.ski_alpy_fact_lifts,
                "%02d".format(shown.resort.liftsFrom.hour),
                "%02d".format(shown.resort.liftsTo.hour)
            ),
            R.drawable.ski_alpy_ic_gondola,
        )
    }
    var explainer by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().heightIn(min = AlpyDimens.sizeTouchTarget).clip(AlpyShapes.full).clickable {
            explainer = !explainer
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
    ) {
        AlpyIcon(R.drawable.ski_alpy_ic_help, size = AlpyDimens.sizeIconSm)
        Text(stringResource(R.string.ski_alpy_what_makes_great), style = MaterialTheme.typography.titleSmall)
        AlpyIcon(R.drawable.ski_alpy_ic_chevron_right, size = AlpyDimens.sizeIconSm)
    }
    if (explainer) ScoreExplainer { explainer = false }
    val favourites = state.areas.filter { it.resort.id in state.favourites }
        .sortedByDescending { it.score?.value ?: -1.0 }
    if (favourites.isNotEmpty()) {
        Text(
            stringResource(R.string.ski_alpy_your_areas_tomorrow),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        favourites.forEach { AreaRow(it) }
    }
    val poor = state.areas.filter { it.score?.band == ScoreBand.POOR }
    if (poor.isNotEmpty()) {
        Text(
            stringResource(R.string.ski_alpy_where_not_tomorrow),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        poor.forEach { AreaRow(it) }
    }
}

@Composable
private fun AreaRow(day: AreaDay) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = AlpyDimens.sizeTouchTarget),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DayScoreSquare(day.score?.value)
        Spacer(Modifier.width(AlpyDimens.space12))
        Column(Modifier.weight(1f)) {
            Text(day.resort.name, style = MaterialTheme.typography.titleMedium, color = AlpyTheme.colors.title)
            day.score?.let {
                Text(
                    stringResource(R.string.ski_alpy_band_with_score, it.band.word(), it.label),
                    style = MaterialTheme.typography.bodySmall,
                    color = AlpyTheme.colors.onSurfaceSecondary,
                )
            }
        }
    }
}

/** Inline explainer (surface-container, info icon, title and text, close). */
@Composable
fun ScoreExplainer(onClose: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(AlpyShapes.medium).background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(AlpyDimens.space12),
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
    ) {
        AlpyIcon(R.drawable.ski_alpy_ic_info, size = AlpyDimens.sizeIconSm)
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.ski_alpy_explainer_title), style = MaterialTheme.typography.titleSmall)
            Text(stringResource(R.string.ski_alpy_explainer_text), style = MaterialTheme.typography.bodySmall)
        }
        Box(
            Modifier.size(AlpyDimens.space24).clip(AlpyShapes.full).clickable(onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            AlpyIcon(
                R.drawable.ski_alpy_ic_close,
                size = AlpyDimens.sizeIconSm,
                contentDescription = stringResource(R.string.ski_alpy_close)
            )
        }
    }
}

/**
 * The forecast's Freshness: only when it is not fresh (D256): broken without a forecast. Healthy, the source and age
 * are for screen readers only: [forecastAge] on a neighbour's [Modifier.forecastAge].
 */
@Composable
fun ForecastFreshness(day: AreaDay, modifier: Modifier = Modifier) {
    if (day.score == null) {
        FreshnessLine(stringResource(R.string.ski_alpy_forecast_broken), modifier, Freshness.BROKEN)
    }
}

/** The healthy forecast's source and age ("Forecast · 17:00"), null when it is not fresh or has no time. */
@Composable
fun forecastAge(day: AreaDay?): String? {
    val at = day?.takeIf { it.score != null }?.fetchedAt?.format(TIME) ?: return null
    return stringResource(R.string.ski_alpy_forecast_at, at)
}

/** Reads the healthy forecast's [age] after this element's own words (TalkBack), nothing on screen. */
fun Modifier.forecastAge(age: String?): Modifier = if (age == null) this else semantics { stateDescription = age }

@Composable
private fun SheetHandle() {
    Box(Modifier.fillMaxWidth().height(AlpyDimens.space24), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(width = AlpyDimens.space32, height = AlpyDimens.space4).clip(AlpyShapes.full)
                .background(MaterialTheme.colorScheme.onSurfaceVariant),
        )
    }
}

/** One-time explainer over the map, in the inverse colours, pointing at the top pick (first map visit). */
@Composable
private fun CoachMark(score: String, onClose: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().clip(AlpyShapes.medium).background(MaterialTheme.colorScheme.inverseSurface)
            .padding(
                start = AlpyDimens.space16,
                top = AlpyDimens.space12,
                bottom = AlpyDimens.space12,
                end = AlpyDimens.space4
            ),
        verticalAlignment = Alignment.Top,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.ski_alpy_coach_title, score),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.inverseOnSurface
            )
            Text(
                stringResource(R.string.ski_alpy_coach_text),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.inverseOnSurface
            )
        }
        Box(
            Modifier.size(AlpyDimens.sizeTouchTarget).clip(AlpyShapes.full).clickable(onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            AlpyIcon(
                R.drawable.ski_alpy_ic_close,
                tint = MaterialTheme.colorScheme.inverseOnSurface,
                size = AlpyDimens.sizeIconSm,
                contentDescription = stringResource(R.string.ski_alpy_coach_close),
            )
        }
    }
}

private val TIME = DateTimeFormatter.ofPattern("HH:mm")

/** The low detent: head, pill, strip and the action, 16 dp under it (kit/map-sheet.md). */
private val SHEET_PEEK = 296.dp

private val HEART = 28.dp
