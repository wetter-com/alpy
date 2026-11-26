@file:Suppress("TooManyFunctions") // Home's modules, one file

package com.wetter.ski.feature.alpy.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.area.Avalanche
import com.wetter.ski.feature.alpy.area.AvalancheCard
import com.wetter.ski.feature.alpy.area.BriefGetCard
import com.wetter.ski.feature.alpy.area.PlaceSwitcher
import com.wetter.ski.feature.alpy.components.AlpyButton
import com.wetter.ski.feature.alpy.components.AlpyButtonStyle
import com.wetter.ski.feature.alpy.components.DayScorePill
import com.wetter.ski.feature.alpy.components.HourStrip
import com.wetter.ski.feature.alpy.components.NAV_HEIGHT
import com.wetter.ski.feature.alpy.components.ScoreMissing
import com.wetter.ski.feature.alpy.components.hourLabel
import com.wetter.ski.feature.alpy.data.AreaDay
import com.wetter.ski.feature.alpy.data.BriefReasons
import com.wetter.ski.feature.alpy.data.liftsFrom
import com.wetter.ski.feature.alpy.data.liftsTo
import com.wetter.ski.feature.alpy.map.DayPill
import com.wetter.ski.feature.alpy.map.MapDay
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyStatusBar
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.visual.CapTier
import com.wetter.ski.feature.alpy.visual.PageEnding
import com.wetter.ski.feature.alpy.visual.Peek
import com.wetter.ski.feature.alpy.visual.Peeking
import com.wetter.ski.feature.alpy.visual.SnowCapped
import com.wetter.ski.feature.alpy.visual.SnowPage
import com.wetter.ski.feature.alpy.visual.cardLight
import com.wetter.ski.feature.planner.ShortDateFormat
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate

/** Where Home and the brief lead: the navigation graph implements it. */
data class HomeActions(
    val onOpenArea: (String) -> Unit,
    val onOpenBrief: () -> Unit,
    /** The Map tab in Day scores mode. */
    val onScoreMap: () -> Unit,
    /** Sun and shade: the 3D map of an area (the top pick). */
    val onSunMap: (String) -> Unit,
    /** The avalanche detail on an area's Weather. */
    val onWeather: (String) -> Unit,
    val onLifts: (String) -> Unit,
)

/**
 * Home, the start tab (part-4 `hometom`, part-5 `hometoday` and `live`, part-6 `homeoff`, part-8 `offseason-home`):
 * one screen whose modules follow the day, the time and whether the brief is on (kit/home-today.md).
 */
@Composable
fun HomeScreen(actions: HomeActions, viewModel: HomeViewModel = koinViewModel()) {
    AlpyStatusBar()
    val state by viewModel.ui.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refreshIfStale() }
    var placeOpen by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val stayUpdated = stringResource(R.string.ski_alpy_stay_updated)
    Box(Modifier.fillMaxSize()) {
        HomeContent(state, actions, onDay = viewModel::setDay, onPlace = { placeOpen = true })
        SnackbarHost(
            snackbar,
            Modifier.align(Alignment.BottomCenter).padding(
                bottom = NAV_HEIGHT + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
            ),
        ) { data ->
            Snackbar(
                data,
                shape = AlpyShapes.extraSmall,
                containerColor = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            )
        }
    }
    val around = viewModel.stayArea()
    if (placeOpen && around != null) {
        PlaceSwitcher(
            resort = around,
            currentStay = state.stay,
            onSave = { place ->
                viewModel.setStay(place)
                placeOpen = false
                scope.launch { snackbar.showSnackbar(stayUpdated.format(place.name)) }
            },
            onDismiss = { placeOpen = false },
        )
    }
}

/** Home on the snow page: the band hero with the answer, the modules of the moment, the two map tiles, the ending. */
@Composable
fun HomeContent(state: HomeUiState, actions: HomeActions, onDay: (MapDay) -> Unit, onPlace: () -> Unit) {
    val bottom = NAV_HEIGHT + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val stay = state.stay
    SnowPage(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = bottom)) {
            BandHero(
                bar = {
                    PlaceChip(
                        text = stay ?: stringResource(R.string.ski_alpy_set_your_stay),
                        description = stay?.let { stringResource(R.string.ski_alpy_stay_change, it) }
                            ?: stringResource(R.string.ski_alpy_set_where_you_stay),
                        onClick = onPlace,
                    )
                },
            ) { HomeLead(state, actions, onDay) }
            Column(
                Modifier.padding(horizontal = AlpyDimens.space16).padding(top = AlpyDimens.space16),
                verticalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
            ) {
                HomeModules(state, actions)
                MapTiles(
                    onScores = actions.onScoreMap,
                    onSun = { state.topPick?.let { actions.onSunMap(it.resort.id) } ?: actions.onScoreMap() },
                )
            }
            PageEnding(Modifier.padding(top = AlpyDimens.space8))
        }
    }
}

/** What leads Home at this hour (kit/visual-answer.md 1b): a lift closure while skiing, else the top pick. */
@Composable
private fun ColumnScope.HomeLead(state: HomeUiState, actions: HomeActions, onDay: (MapDay) -> Unit) {
    val skiing = state.skiing
    val pick = state.topPick
    when {
        skiing != null && state.closures.isNotEmpty() ->
            ClosureLead(skiing, state.closures, state.day, onDay, onLifts = { actions.onLifts(skiing.id) })
        pick != null -> PickLead(state, pick, actions, onDay)
        else -> {
            LeadRow(context = "", day = state.day, onDay = onDay)
            if (!state.loading) {
                ScoreMissing(
                    icon = R.drawable.ski_alpy_ic_cloud_off,
                    title = stringResource(R.string.ski_alpy_cant_judge_now),
                    text = stringResource(R.string.ski_alpy_try_again_10),
                )
            }
        }
    }
}

/** The context of the answer and the day switch at its right (kv-answer row, 48 dp for the switch's target). */
@Composable
internal fun LeadRow(context: String, day: MapDay?, onDay: (MapDay) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = AlpyDimens.sizeTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
    ) {
        Text(
            context,
            style = AlpyTheme.typography.labelSmallProminent,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        if (day != null) DayPill(day, onDay, onPage = true)
    }
}

/**
 * The answer (kv-lead + kit-pick): "Top pick tomorrow", the name, the Day score pill, the 12 bars with the best window
 * and the one way in. [day] null: the brief, which has no day switch and no opener of its own.
 */
@Composable
internal fun ColumnScope.PickAnswer(pick: AreaDay, context: String, day: MapDay?, onDay: (MapDay) -> Unit) {
    LeadRow(context, day, onDay)
    Text(pick.resort.name, style = MaterialTheme.typography.headlineMedium, color = AlpyTheme.colors.title)
    DayScorePill(
        pick.score,
        stringResource(R.string.ski_alpy_no_day_score),
        Modifier.padding(top = AlpyDimens.space8),
    )
    pick.score?.let {
        HourStrip(it, pick.resort.liftsFrom, pick.resort.liftsTo, Modifier.padding(top = AlpyDimens.space16))
    }
}

@Composable
private fun ColumnScope.PickLead(state: HomeUiState, pick: AreaDay, actions: HomeActions, onDay: (MapDay) -> Unit) {
    val tomorrow = state.day == MapDay.TOMORROW
    PickAnswer(
        pick = pick,
        context = stringResource(
            if (tomorrow) R.string.ski_alpy_top_pick_tomorrow else R.string.ski_alpy_top_pick_today,
        ),
        day = state.day,
        onDay = onDay,
    )
    when {
        tomorrow && state.briefReady -> Opener(stringResource(R.string.ski_alpy_brief_open), actions.onOpenBrief)
        tomorrow && state.briefOn && !state.offSeason -> QuietLine(
            R.drawable.ski_alpy_ic_schedule,
            stringResource(R.string.ski_alpy_brief_comes),
            Modifier.padding(top = AlpyDimens.space16),
        )
        else -> AreaOpener(pick.resort.name) { actions.onOpenArea(pick.resort.id) }
    }
}

/** The answer's way in (kv-opener): the Outlined button, full width, 8 dp under the bars. */
@Composable
internal fun Opener(text: String, onClick: () -> Unit, description: String = text) {
    AlpyButton(
        text,
        onClick,
        style = AlpyButtonStyle.OUTLINED,
        modifier = Modifier.fillMaxWidth().padding(top = AlpyDimens.space20)
            .then(if (description != text) Modifier.semantics { contentDescription = description } else Modifier),
    )
}

/** "Open Hintertux"; a name over 20 characters shows "Open ski area" and keeps the name for screen readers. */
@Composable
internal fun AreaOpener(name: String, onClick: () -> Unit) {
    val full = stringResource(R.string.ski_alpy_open_area, name)
    val short = stringResource(R.string.ski_alpy_open_ski_area)
    if (full.length > OPENER_MAX) Opener(short, onClick, description = "$short: $name") else Opener(full, onClick)
}

/** The modules under the hero, in the order of the moment (kit/home-today.md). */
@Composable
private fun HomeModules(state: HomeUiState, actions: HomeActions) {
    val pick = state.topPick
    if (state.day == MapDay.TODAY) {
        state.change?.let { change -> ChangeCard(change, state) }
        state.lastLift?.let { LastLiftCard(it, state.stay) }
    }
    when {
        // off-season no brief can come: nothing to sell, and with the brief on its pause is said once
        state.offSeason && state.briefOn -> state.closed.firstOrNull()?.let { SeasonCard(it.opens) }
        !state.offSeason && !state.briefOn && pick != null ->
            BriefGetCard(onStart = { actions.onOpenArea(pick.resort.id) })
    }
    WarningsSection(state, onWeather = actions.onWeather)
    AreasSection(state, onOpenArea = actions.onOpenArea)
    if (state.closed.isNotEmpty()) {
        HomeSection(stringResource(R.string.ski_alpy_your_areas)) {
            ListCard {
                state.closed.forEachIndexed { i, area ->
                    if (i > 0) RowDivider()
                    AreaRow(area.resort.name, onClick = { actions.onOpenArea(area.resort.id) }) {
                        OpeningDate(area.opens)
                    }
                }
            }
        }
    }
    if (state.day == MapDay.TOMORROW && pick != null) BeforeYouGo(pick, state.date)
}

/**
 * "Official warnings" for the area that leads the page: the avalanche danger first, then every weather warning of the
 * day. The worried character peeks beside the head whenever the section holds a warning; no warning, no section.
 */
@Composable
internal fun WarningsSection(state: HomeUiState, onWeather: (String) -> Unit) {
    val area = state.warningArea ?: return
    val avalanche = state.avalanche
    // a level or a bulletin that did not load; an area without a bulletin shows no card, except off-season
    val bulletin = avalanche?.takeIf { it != Avalanche.None }
    val cards = buildList<@Composable () -> Unit> {
        if (bulletin != null) {
            add { AvalancheCard(bulletin, area.name, onOpen = { onWeather(area.id) }, showArea = true) }
        } else if (avalanche != null && state.offSeason) {
            add {
                WarningCard(
                    R.drawable.ski_alpy_avalanches_no_level,
                    stringResource(R.string.ski_alpy_aval_off_season_title),
                    stringResource(R.string.ski_alpy_aval_off_season_text),
                )
            }
        }
        state.warnings.forEach { warning -> add { WeatherWarningCard(warning, area.name) } }
    }
    if (cards.isEmpty()) return
    val warned = avalanche is Avalanche.Level || state.warnings.isNotEmpty()
    val wind = state.warnings.any { WarningKind.of(it.group) == WarningKind.WIND }
    HomeSection(stringResource(R.string.ski_alpy_official_warnings)) {
        if (warned) {
            Peeking(if (wind) Peek.WORRIED_WIND else Peek.WORRIED, inset = AlpyDimens.space24, headroom = false) {
                cards.first()()
            }
        } else {
            cards.first()()
        }
        cards.drop(1).forEach { it() }
    }
}

/** "Tomorrow in your areas" as cards with their reason, "Today in your areas" as rows with the live lift count. */
@Composable
private fun AreasSection(state: HomeUiState, onOpenArea: (String) -> Unit) {
    val others = state.others
    if (others.isEmpty()) return
    if (state.day == MapDay.TOMORROW) {
        HomeSection(stringResource(R.string.ski_alpy_your_areas_tomorrow)) { AreaCards(others, state.date, onOpenArea) }
    } else {
        HomeSection(stringResource(R.string.ski_alpy_your_areas_today)) {
            SnowCapped(CapTier.SETTLED) {
                ListCard {
                    others.forEachIndexed { i, day ->
                        if (i > 0) RowDivider()
                        AreaRow(
                            day.resort.name,
                            onClick = { onOpenArea(day.resort.id) },
                            line = stringResource(
                                R.string.ski_alpy_open_today,
                                day.resort.liftsOpen,
                                day.resort.liftsTotal,
                            ),
                        ) { ScoreOrWords(day) }
                    }
                }
            }
        }
    }
}

/** The user's areas in rank order, one card each (kv-arearows); the first carries the snow that is forecast for it. */
@Composable
internal fun AreaCards(areas: List<AreaDay>, date: LocalDate, onOpenArea: (String) -> Unit) {
    areas.forEachIndexed { i, day ->
        if (i == 0) {
            SnowCapped(CapTier.of(day.forecast?.day(date)?.freshSnowCm)) { AreaReasonCard(day, date, onOpenArea) }
        } else {
            AreaReasonCard(day, date, onOpenArea)
        }
    }
}

/** One area (kv-arearow): row 1 the answer (name, best window, row pill), a hairline, row 2 the reason. */
@Composable
private fun AreaReasonCard(day: AreaDay, date: LocalDate, onOpenArea: (String) -> Unit) {
    val score = day.score
    val best = if (score?.bestFrom != null && score.bestTo != null) {
        stringResource(R.string.ski_alpy_best_skiing, hourLabel(score.bestFrom), hourLabel(score.bestTo))
    } else {
        null
    }
    val reason = day.forecast?.takeIf { score != null }
        ?.let { BriefReasons.main(it, date, day.resort.liftsFrom, day.resort.liftsTo) }
    Column(
        Modifier.fillMaxWidth().cardLight(AlpyDimens.space16).clip(AlpyShapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .clickable(role = Role.Button) { onOpenArea(day.resort.id) }
            .semantics(mergeDescendants = true) {},
    ) {
        AreaRow(day.resort.name, onClick = null, line = best) { ScoreOrWords(day) }
        reason?.let {
            RowDivider(Modifier.padding(end = AlpyDimens.space16))
            ReasonRow(it.text(), Modifier.padding(horizontal = AlpyDimens.space16))
        }
    }
}

/** "Before you go": what to bring for the top pick's day, with the reason in numbers or plain words. */
@Composable
internal fun BeforeYouGo(pick: AreaDay, date: LocalDate) {
    val forecast = pick.forecast ?: return
    val items = BriefReasons.pack(forecast, date, pick.resort.liftsFrom, pick.resort.liftsTo)
    if (items.isEmpty()) return
    val rows = items.map { it.text(pick.resort.name) }
    HomeSection(stringResource(R.string.ski_alpy_before_you_go)) {
        ListCard { ReasonRows(rows, Modifier.padding(horizontal = AlpyDimens.space16)) }
    }
}

/**
 * The season card (the rest-day card without its link, part-8): the brief pauses until the user's areas open, said
 * once, with the character asleep in the spot's place. Not a warning.
 */
@Composable
private fun SeasonCard(opens: LocalDate) {
    val back = ShortDateFormat.format(opens.minusDays(1))
    val text = stringResource(R.string.ski_alpy_season_brief_back, back)
    Box(
        Modifier.fillMaxWidth().cardLight(AlpyDimens.space16).clip(AlpyShapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest),
    ) {
        Row(Modifier.padding(AlpyDimens.space16), horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space12)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4)) {
                Text(
                    stringResource(R.string.ski_alpy_season_soon),
                    style = MaterialTheme.typography.titleLarge,
                    color = AlpyTheme.colors.title,
                )
                Text(
                    buildAnnotatedString {
                        append(text)
                        val at = text.indexOf(back)
                        if (at >= 0) {
                            addStyle(
                                SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface),
                                at,
                                at + back.length,
                            )
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = AlpyTheme.colors.onSurfaceSecondary,
                )
            }
            Image(
                painterResource(R.drawable.ski_alpy_peek_asleep_nussi),
                contentDescription = null,
                modifier = Modifier.align(Alignment.Bottom).offset(y = ASLEEP_SINKS).size(ASLEEP_W, ASLEEP_H),
            )
        }
    }
}

private const val OPENER_MAX = 20
private val ASLEEP_W = 88.dp
private val ASLEEP_H = 79.dp

/** The sleeping character sits 9 dp into the card's foot (`kv-asleep`: 16 + height − edge). */
private val ASLEEP_SINKS = 25.dp
