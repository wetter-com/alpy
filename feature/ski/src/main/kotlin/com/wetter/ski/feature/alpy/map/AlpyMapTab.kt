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
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.components.AlpyButton
import com.wetter.ski.feature.alpy.components.AlpyButtonStyle
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.components.DayScorePill
import com.wetter.ski.feature.alpy.components.DayScoreSquare
import com.wetter.ski.feature.alpy.components.FactChip
import com.wetter.ski.feature.alpy.components.Freshness
import com.wetter.ski.feature.alpy.components.FreshnessLine
import com.wetter.ski.feature.alpy.components.HourStrip
import com.wetter.ski.feature.alpy.components.word
import com.wetter.ski.feature.alpy.data.AreaDay
import com.wetter.ski.feature.alpy.data.ScoreBand
import com.wetter.ski.feature.alpy.data.liftsFrom
import com.wetter.ski.feature.alpy.data.liftsTo
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyStatusBar
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import org.koin.androidx.compose.koinViewModel
import java.time.format.DateTimeFormatter

/**
 * Map tab (part-1 `map`, `area`; onboarding `mapfirst`, `skipped`): the score map for tomorrow with the day and
 * layer pills, and the sheet with the top pick or the tapped area.
 */
@Composable
fun AlpyMapTab(
    onOpenArea: (String) -> Unit,
    onSunMap: (String) -> Unit,
    onAddFavourites: (() -> Unit)? = null,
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
        onAddFavourites = onAddFavourites,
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
    onAddFavourites: (() -> Unit)?,
) {
    val sheet = rememberBottomSheetScaffoldState()
    val shown = state.shown
    BottomSheetScaffold(
        scaffoldState = sheet,
        sheetPeekHeight = if (onAddFavourites != null) SHEET_PEEK + AlpyDimens.space8 else SHEET_PEEK,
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
                if (shown != null) {
                    MapSheetContent(state, shown, onOpenArea, onAddFavourites)
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
    ) { _ ->
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
            val top = state.topPick
            ScoreMap(
                areas = state.areas,
                topPickId = state.topPick?.resort?.id,
                selectedId = state.selectedId,
                favourites = state.favourites,
                focusBottom = maxHeight - SHEET_PEEK,
                onMarker = onMarker,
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
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(
                    start = AlpyDimens.space16,
                    end = AlpyDimens.space16,
                    top = AlpyDimens.space8
                ),
                verticalAlignment = Alignment.Top,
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

@Suppress("LongMethod")
@Composable
private fun MapSheetContent(
    state: MapUiState,
    shown: AreaDay,
    onOpenArea: (String) -> Unit,
    onAddFavourites: (() -> Unit)?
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
    Column(verticalArrangement = Arrangement.spacedBy(AlpyDimens.space8)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(context),
                style = AlpyTheme.typography.labelSmallProminent,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            ForecastFreshness(shown)
        }
        Text(shown.resort.name, style = MaterialTheme.typography.titleLarge, color = AlpyTheme.colors.title)
        DayScorePill(
            shown.score,
            stringResource(
                if (tomorrow) R.string.ski_alpy_no_forecast_tomorrow else R.string.ski_alpy_no_forecast_today
            ),
        )
    }
    shown.score?.let { HourStrip(it, shown.resort.liftsFrom, shown.resort.liftsTo) }
    Spacer(Modifier.height(AlpyDimens.space4))
    if (onAddFavourites != null) {
        Row(horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8)) {
            AlpyButton(
                stringResource(R.string.ski_alpy_add_favourites),
                onAddFavourites,
                style = AlpyButtonStyle.TEXT,
                icon = R.drawable.ski_alpy_ic_favorite,
            )
            AlpyButton(
                stringResource(R.string.ski_alpy_open_area, shown.resort.name),
                { onOpenArea(shown.resort.id) },
                modifier = Modifier.weight(1f),
            )
        }
    } else {
        AlpyButton(
            stringResource(R.string.ski_alpy_open_area, shown.resort.name),
            { onOpenArea(shown.resort.id) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
    ExpandedSheet(state, shown)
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

/** "Forecast · 17:00": Alpy's forecast and its time (never "Live"); broken without a forecast. */
@Composable
fun ForecastFreshness(day: AreaDay, modifier: Modifier = Modifier) {
    val at = day.fetchedAt?.format(TIME)
    when {
        day.score == null -> FreshnessLine(
            stringResource(R.string.ski_alpy_forecast_broken),
            modifier,
            Freshness.BROKEN
        )
        at != null -> FreshnessLine(stringResource(R.string.ski_alpy_forecast_at, at), modifier)
    }
}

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

/** The low detent: header, strip and the action (kit/map-sheet.md: about 326 dp + the lifts bracket). */
private val SHEET_PEEK = 356.dp
