@file:Suppress("TooManyFunctions") // the Ski areas tab and its card, one file

package com.wetter.ski.feature.alpy.areas

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.area.SearchBar
import com.wetter.ski.feature.alpy.area.weatherIcon
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.components.NAV_HEIGHT
import com.wetter.ski.feature.alpy.data.AreaDay
import com.wetter.ski.feature.alpy.data.SeasonState
import com.wetter.ski.feature.alpy.data.season
import com.wetter.ski.feature.alpy.data.seasonState
import com.wetter.ski.feature.alpy.home.OpeningDate
import com.wetter.ski.feature.alpy.home.RowDivider
import com.wetter.ski.feature.alpy.home.ScoreOrWords
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyStatusBar
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.theme.alpyShadow
import com.wetter.ski.feature.alpy.visual.PageEnding
import com.wetter.ski.feature.alpy.visual.SnowPage
import com.wetter.ski.feature.alpy.visual.cardLight
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.formatMetres
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.MonthDay
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/**
 * The Ski areas tab (part-7 `resorts`): the title over the short sky, the search and two sorts in place, "Your
 * favourites", then "All ski areas", every area as a photo card with tomorrow's day score. A card opens the area.
 */
@Composable
fun SkiAreasScreen(onOpenArea: (String) -> Unit, viewModel: SkiAreasViewModel = koinViewModel()) {
    AlpyStatusBar()
    val state by viewModel.ui.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val removed = stringResource(R.string.ski_alpy_favourite_removed)
    val added = stringResource(R.string.ski_alpy_favourite_added)
    val undo = stringResource(R.string.ski_alpy_undo)
    val bottom = NAV_HEIGHT + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    fun toggle(resort: Resort) {
        val wasFavourite = resort.id in state.favourites
        viewModel.toggleFavourite(resort.id)
        scope.launch {
            val message = (if (wasFavourite) removed else added).format(resort.name)
            val result = snackbar.showSnackbar(message, undo, duration = SnackbarDuration.Short)
            if (result == SnackbarResult.ActionPerformed) viewModel.toggleFavourite(resort.id)
        }
    }
    SnowPage(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottom),
            verticalArrangement = Arrangement.spacedBy(AlpyDimens.space12),
        ) {
            item(key = "head") { SearchHero(state, viewModel::query, viewModel::sort) }
            if (state.yours.isNotEmpty()) {
                item(key = "yours") { ListHead(stringResource(R.string.ski_alpy_your_favourites), heart = true) }
                items(state.yours, key = { "yours-${it.resort.id}" }) { day ->
                    AreaCard(day, state, onOpen = { onOpenArea(day.resort.id) }, onFavourite = { toggle(day.resort) })
                }
            }
            item(key = "all") { ListHead(stringResource(R.string.ski_alpy_all_ski_areas), heart = false) }
            items(state.shown, key = { it.resort.id }) { day ->
                AreaCard(day, state, onOpen = { onOpenArea(day.resort.id) }, onFavourite = { toggle(day.resort) })
            }
            if (state.shown.isEmpty() && !state.loading) {
                item(key = "none") {
                    Text(
                        stringResource(R.string.ski_alpy_areas_none, state.query.trim()),
                        style = MaterialTheme.typography.bodyLarge,
                        color = AlpyTheme.colors.onSurfaceSecondary,
                        modifier = Modifier.padding(horizontal = AlpyDimens.space24),
                    )
                }
            }
            item(key = "ending") { PageEnding() }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = bottom)) { data ->
            Snackbar(
                data,
                shape = AlpyShapes.extraSmall,
                containerColor = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                actionColor = MaterialTheme.colorScheme.inversePrimary,
            )
        }
    }
}

/** The short sky behind the tab title (kv-hero --short --search): the search bar and the two sort chips on it. */
@Composable
private fun SearchHero(state: SkiAreasUiState, onQuery: (String) -> Unit, onSort: (AreaSort) -> Unit) {
    val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Box(
        Modifier.fillMaxWidth().cardLight(FOOT).clip(RoundedCornerShape(bottomStart = FOOT, bottomEnd = FOOT))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest),
    ) {
        Image(
            painterResource(R.drawable.ski_alpy_head_clouds),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxWidth().height(statusBar + SKY),
        )
        Column(
            Modifier.padding(
                start = AlpyDimens.space16,
                end = AlpyDimens.space16,
                top = statusBar,
                bottom = AlpyDimens.space20,
            ),
            verticalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
        ) {
            Box(Modifier.height(AlpyDimens.sizeTopAppBar), contentAlignment = Alignment.CenterStart) {
                Text(
                    stringResource(R.string.ski_alpy_nav_ski_areas),
                    style = MaterialTheme.typography.headlineSmall,
                    color = AlpyTheme.colors.title,
                    modifier = Modifier.padding(start = AlpyDimens.space4).semantics { heading() },
                )
            }
            SearchBar(state.query, stringResource(R.string.ski_alpy_areas_search), onQuery)
            Row(
                Modifier.selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
            ) {
                SortChip(
                    state.stay?.let { stringResource(R.string.ski_alpy_sort_nearest_to, it.name) }
                        ?: stringResource(R.string.ski_alpy_sort_nearest),
                    R.drawable.ski_alpy_ic_location_on,
                    state.sort == AreaSort.NEAREST,
                ) { onSort(AreaSort.NEAREST) }
                SortChip(
                    stringResource(R.string.ski_alpy_sort_snow),
                    R.drawable.ski_alpy_ic_snow_depth,
                    state.sort == AreaSort.SNOW,
                ) { onSort(AreaSort.SNOW) }
            }
        }
    }
}

/** A library Filter chip as a sort: selected `secondary-container` with the check, else white with a hairline. */
@Composable
private fun SortChip(label: String, @DrawableRes icon: Int, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.height(AlpyDimens.sizeContainerXs).clip(AlpyShapes.small)
            .background(if (selected) colors.secondaryContainer else colors.surfaceContainerLowest)
            .then(
                if (selected) {
                    Modifier
                } else {
                    Modifier.border(AlpyDimens.strokeHairline, colors.outline, AlpyShapes.small)
                },
            )
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = AlpyDimens.space12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
    ) {
        AlpyIcon(
            if (selected) R.drawable.ski_alpy_ic_check else icon,
            tint = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
            size = AlpyDimens.sizeIconXs,
        )
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) colors.onSecondaryContainer else colors.onSurface,
            maxLines = 1,
        )
    }
}

/** A list's head: its title (the favourites with the heart) and, at the pills' end, the day the scores are for. */
@Composable
private fun ListHead(title: String, heart: Boolean) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = AlpyDimens.space20).padding(top = AlpyDimens.space12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
    ) {
        if (heart) {
            AlpyIcon(
                R.drawable.ski_alpy_ic_favorite_filled,
                tint = AlpyTheme.colors.favourite,
                size = AlpyDimens.sizeIconSm,
            )
        }
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            color = AlpyTheme.colors.title,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        Text(
            stringResource(R.string.ski_alpy_day_score_tomorrow),
            style = MaterialTheme.typography.labelMedium,
            color = AlpyTheme.colors.onSurfaceSecondary,
            modifier = Modifier.padding(end = AlpyDimens.space12),
        )
    }
}

/**
 * One ski area (kv-rc, "Postcard, revised"): the photo with the status badge, the heart and the name; three facts,
 * value over meaning; the piste km with one difficulty bar; under a hairline the season and tomorrow's day score.
 */
@Composable
private fun AreaCard(day: AreaDay, state: SkiAreasUiState, onOpen: () -> Unit, onFavourite: () -> Unit) {
    val resort = day.resort
    val closed = resort.seasonState(state.tomorrow) as? SeasonState.Closed
    Column(
        Modifier.padding(horizontal = AlpyDimens.space16).fillMaxWidth().cardLight(AlpyDimens.space16)
            .clip(AlpyShapes.large).background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .clickable(onClickLabel = stringResource(R.string.ski_alpy_open_area, resort.name), onClick = onOpen),
    ) {
        CardPhoto(resort, closed != null, resort.id in state.favourites, onFavourite)
        Column(
            Modifier.padding(horizontal = AlpyDimens.space16, vertical = AlpyDimens.space12),
            verticalArrangement = Arrangement.spacedBy(AlpyDimens.space12),
        ) {
            CardFacts(day)
            PisteLine(resort)
        }
        RowDivider(Modifier.padding(end = AlpyDimens.space16))
        Row(
            Modifier.fillMaxWidth().padding(horizontal = AlpyDimens.space16, vertical = AlpyDimens.space12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space12),
        ) {
            SeasonDates(resort, Modifier.weight(1f))
            if (closed != null) OpeningDate(closed.opens) else ScoreOrWords(day)
        }
    }
}

/** The photo 136 dp high (a PLACEHOLDER until the area previews are sourced), the badge, the heart, the name. */
@Composable
private fun CardPhoto(resort: Resort, closed: Boolean, favourite: Boolean, onFavourite: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(AlpyDimens.sizeContainerXl)) {
        Image(
            painterResource(R.drawable.ski_alpy_area_photo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(VEIL)
                .background(Brush.verticalGradient(listOf(Color.Transparent, NightVeil))),
        )
        Text(
            resort.name,
            style = MaterialTheme.typography.titleLarge,
            color = AlpyTheme.colors.onImage,
            modifier = Modifier.align(Alignment.BottomStart)
                .padding(start = AlpyDimens.space16, end = AlpyDimens.space16, bottom = AlpyDimens.space12),
        )
        StatusBadge(resort, closed, Modifier.align(Alignment.TopStart).padding(AlpyDimens.space8))
        val label = stringResource(
            if (favourite) R.string.ski_alpy_favourite_is_in else R.string.ski_alpy_favourite_add_named,
            resort.name,
        )
        Box(
            Modifier.align(Alignment.TopEnd).size(AlpyDimens.sizeTouchTarget).clip(AlpyShapes.full)
                .clickable(role = Role.Button, onClick = onFavourite).semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.size(AlpyDimens.sizeContainerXs).alpyShadow(AlpyTheme.elevation.level1, AlpyDimens.space16)
                    .clip(AlpyShapes.full).background(MaterialTheme.colorScheme.surfaceContainerLowest),
                contentAlignment = Alignment.Center,
            ) {
                AlpyIcon(
                    if (favourite) R.drawable.ski_alpy_ic_favorite_filled else R.drawable.ski_alpy_ic_favorite,
                    tint = if (favourite) AlpyTheme.colors.favourite else MaterialTheme.colorScheme.onSurfaceVariant,
                    size = AlpyDimens.sizeIconSm,
                )
            }
        }
    }
}

/** Open, Closed or No live status on the photo (the library Info chip on white): icon plus word, never colour alone. */
@Composable
private fun StatusBadge(resort: Resort, closed: Boolean, modifier: Modifier = Modifier) {
    val (icon, word, ink) = when {
        !resort.isLive -> Triple(
            R.drawable.ski_alpy_ic_info,
            R.string.ski_alpy_no_live_status,
            MaterialTheme.colorScheme.onSurface,
        )
        closed || resort.liftsOpen == 0 -> Triple(
            R.drawable.ski_alpy_ic_do_not_disturb_on,
            R.string.ski_alpy_status_closed,
            AlpyTheme.colors.errorText,
        )
        else -> Triple(R.drawable.ski_alpy_ic_check_circle, R.string.ski_alpy_status_open, AlpyTheme.colors.success)
    }
    Row(
        modifier.heightIn(min = AlpyDimens.sizeContainerXs).alpyShadow(AlpyTheme.elevation.level2, AlpyDimens.space8)
            .clip(AlpyShapes.small).background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .padding(horizontal = AlpyDimens.space8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space6),
    ) {
        AlpyIcon(icon, tint = ink, size = AlpyDimens.sizeIconXs)
        Text(stringResource(word), style = MaterialTheme.typography.labelMedium, color = ink)
    }
}

/** Three facts, value over meaning: the weather now with one range, the snow height, the mountain height. */
@Composable
private fun CardFacts(day: AreaDay) {
    val resort = day.resort
    val now = LocalDateTime.now()
    val icon = day.forecast?.hours?.firstOrNull { !it.time.isBefore(now) }?.iconCode?.let(::weatherIcon)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space4),
        ) {
            icon?.let { Image(painterResource(it), null, Modifier.size(AlpyDimens.sizeIconLg)) }
            Fact(
                stringResource(
                    R.string.ski_alpy_hours_range,
                    degrees(minOf(resort.temperatureSummit, resort.temperatureValley)),
                    degrees(maxOf(resort.temperatureSummit, resort.temperatureValley)),
                ),
                stringResource(R.string.ski_alpy_fact_now),
            )
        }
        Fact(
            if (resort.snowSummitCm > 0) {
                stringResource(R.string.ski_alpy_snow_cm, resort.snowSummitCm)
            } else {
                stringResource(R.string.ski_alpy_no_report)
            },
            stringResource(R.string.ski_alpy_fact_snow_height),
            quiet = resort.snowSummitCm <= 0,
        )
        Fact(formatMetres(resort.topAltitude), stringResource(R.string.ski_alpy_fact_mountain_height))
    }
}

@Composable
private fun Fact(value: String, meaning: String, quiet: Boolean = false) {
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Text(
            value,
            style = MaterialTheme.typography.titleSmall,
            color = if (quiet) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
        Text(
            meaning,
            style = MaterialTheme.typography.bodySmall,
            color = AlpyTheme.colors.onSurfaceSecondary,
            maxLines = 1,
        )
    }
}

/** "60 km pistes" and ONE continuous difficulty bar: easy, intermediate, difficult in km (number and colour only). */
@Composable
private fun PisteLine(resort: Resort) {
    val km = resort.pistesTotalKm
    val mix = resort.difficulty
    val parts = listOf(
        mix.easyPercent to AlpyTheme.colors.pisteBlue,
        mix.intermediatePercent to AlpyTheme.colors.pisteRed,
        mix.difficultPercent to AlpyTheme.colors.pisteBlack,
    ).filter { it.first > 0 }
    val description = stringResource(
        R.string.ski_alpy_pistes_description,
        km,
        km * mix.easyPercent / PERCENT,
        km * mix.intermediatePercent / PERCENT,
        km * mix.difficultPercent / PERCENT,
    )
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
    ) {
        Text(
            buildAnnotatedString {
                withStyle(
                    SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface),
                ) { append(stringResource(R.string.ski_alpy_value_km, km)) }
                append(" ")
                append(stringResource(R.string.ski_alpy_pistes_word))
            },
            style = MaterialTheme.typography.bodySmall,
            color = AlpyTheme.colors.onSurfaceSecondary,
            maxLines = 1,
        )
        if (parts.isNotEmpty()) {
            Row(Modifier.weight(1f).height(AlpyDimens.space16).clip(AlpyShapes.full)) {
                parts.forEach { (percent, colour) -> PisteShare(km, percent, colour) }
            }
        }
    }
}

@Composable
private fun RowScope.PisteShare(km: Int, percent: Int, colour: Color) {
    Box(
        Modifier.weight(percent.toFloat()).defaultMinSize(minWidth = AlpyDimens.space20).fillMaxHeight()
            .background(colour),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            (km * percent / PERCENT.toFloat()).roundToInt().toString(),
            style = AlpyTheme.typography.labelSmallProminent,
            color = AlpyTheme.colors.onPiste,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

/** "Season **5 Dec to 12 Apr**": the resort's season dates; nothing for an area that gives none. */
@Composable
private fun SeasonDates(resort: Resort, modifier: Modifier = Modifier) {
    val season = resort.season
    val year = LocalDate.now().year
    val dates = season?.let {
        stringResource(R.string.ski_alpy_hours_range, monthDay(it.from, year), monthDay(it.to, year))
    }
    Text(
        buildAnnotatedString {
            if (dates != null) {
                append(stringResource(R.string.ski_alpy_season))
                append(" ")
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(dates) }
            }
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        modifier = modifier,
    )
}

/** "5 Dec" in the app's language. */
private fun monthDay(day: MonthDay, year: Int): String =
    day.atYear(year).format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))

private fun degrees(value: Int) = "$value°".replace('-', '−')

private val FOOT = 28.dp
private val SKY = 132.dp
private val VEIL = 88.dp
private const val PERCENT = 100

/** night-950 at 80 % under the name, so it reads on any photo (kv-rc__title veil). */
private val NightVeil = Color(NIGHT_VEIL)
private const val NIGHT_VEIL = 0xCC0A1626
