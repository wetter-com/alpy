package com.wetter.ski.feature.alpy.area

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.components.AreaTab
import com.wetter.ski.feature.alpy.components.DayScorePill
import com.wetter.ski.feature.alpy.components.HourStrip
import com.wetter.ski.feature.alpy.components.NAV_HEIGHT
import com.wetter.ski.feature.alpy.components.ScoreMissing
import com.wetter.ski.feature.alpy.components.alpyLocale
import com.wetter.ski.feature.alpy.data.SeasonState
import com.wetter.ski.feature.alpy.data.liftsFrom
import com.wetter.ski.feature.alpy.data.liftsTo
import com.wetter.ski.feature.alpy.data.seasonState
import com.wetter.ski.feature.alpy.map.ForecastFreshness
import com.wetter.ski.feature.alpy.map.ScoreExplainer
import com.wetter.ski.feature.alpy.map.forecastAge
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyStatusBar
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.theme.alpyShadow
import com.wetter.ski.feature.alpy.visual.PageEnding
import com.wetter.ski.feature.alpy.visual.Peek
import com.wetter.ski.feature.alpy.visual.Peeking
import com.wetter.ski.feature.alpy.visual.SnowPage
import com.wetter.ski.feature.alpy.visual.cardLight
import com.wetter.ski.feature.planner.ShortDateFormat
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle

/** The area's ViewModel, shared by its page and tabs within a navigation entry. */
@Composable
fun areaViewModel(areaId: String): AreaViewModel = koinViewModel(key = "area-$areaId") { parametersOf(areaId) }

/**
 * Ski area page (part-1 `page`, part-3 `pageon`): should I go here tomorrow, and when; the brief entry; then the
 * sections in the order of the in-area bar. [onWebcam] opens a live cam (the viewer is planned).
 */
@Composable
fun AreaPageScreen(areaId: String, actions: AreaActions) {
    val viewModel = areaViewModel(areaId)
    val state by viewModel.ui.collectAsStateWithLifecycle()
    val resort = state.resort ?: return
    var briefFlow by remember { mutableStateOf<BriefStep?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val first = stringResource(R.string.ski_alpy_snackbar_first_tonight)
    val ready = stringResource(R.string.ski_alpy_snackbar_ready)
    var activated by remember { mutableStateOf(false) }
    LaunchedEffect(activated) {
        if (activated) snackbar.showSnackbar(if (LocalTime.now().isBefore(BRIEF_TIME)) first else ready)
    }
    AreaScaffold(resort.name, selected = null, actions = actions) {
        AreaPageContent(
            state = state,
            actions = actions,
            onFavourite = viewModel::toggleFavourite,
            onStartBrief = { briefFlow = BriefStep.STAY },
            onOpenBrief = actions.onOpenBrief,
            onWebcam = actions.onWebcam,
        )
        SnackbarHost(
            snackbar,
            Modifier.fillMaxSize().padding(
                bottom = NAV_HEIGHT + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                    AlpyDimens.space12,
                start = AlpyDimens.space16,
                end = AlpyDimens.space16,
            ),
        ) { data ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                Snackbar(
                    data,
                    shape = AlpyShapes.extraSmall,
                    containerColor = MaterialTheme.colorScheme.inverseSurface,
                    contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                )
            }
        }
    }
    BriefActivation(
        step = briefFlow,
        resort = resort,
        onStep = { briefFlow = it },
        onTurnOn = { stay ->
            viewModel.turnOnBrief(stay)
            activated = true
        },
    )
}

/**
 * The page (part-1 `page`, part-3 `pageon`) on the snow page: the photo hero with the answer sheet (Back and the heart
 * scroll away with it), the brief card with the character, the avalanche danger, Weather tomorrow, live cams, today
 * on the mountain, Follow the sun and the ending.
 */
@Suppress("LongMethod", "LongParameterList")
@Composable
fun AreaPageContent(
    state: AreaUiState,
    actions: AreaActions,
    onFavourite: () -> Unit,
    onStartBrief: () -> Unit,
    onOpenBrief: () -> Unit,
    onWebcam: () -> Unit,
) {
    val resort = state.resort ?: return
    val tomorrow = LocalDate.now().plusDays(1)
    val bottom = NAV_HEIGHT + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val briefOn = state.briefStay != null && state.briefAreaId == resort.id
    val notifications = notificationsAllowed()
    val scroll = rememberScrollState()
    // light icons on the photo, dark once the photo has scrolled away from under the status bar
    val density = LocalDensity.current
    val statusBar = WindowInsets.statusBars.getTop(density)
    val onPhoto by remember(density, statusBar) {
        derivedStateOf { scroll.value < with(density) { PHOTO.roundToPx() } - statusBar }
    }
    AlpyStatusBar(darkIcons = !onPhoto)
    SnowPage(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(bottom = bottom)) {
            PhotoHero(
                state,
                tomorrow,
                onBack = actions.onBack,
                onFavourite = onFavourite,
            )
            Column(
                Modifier.padding(horizontal = AlpyDimens.space16),
                verticalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
            ) {
                when {
                    briefOn && !notifications -> BriefOnCard(
                        onOpenBrief,
                        notifications = false,
                        Modifier.padding(top = 8.dp)
                    )
                    briefOn -> Peeking(Peek.BRIEF, inset = AlpyDimens.space8, air = BRIEF_AIR) {
                        BriefOnCard(onOpenBrief, notifications = true)
                    }
                    else -> Peeking(
                        Peek.BRIEF,
                        inset = AlpyDimens.space8,
                        air = BRIEF_AIR
                    ) { BriefGetCard(onStartBrief) }
                }
                state.avalanche?.let { AvalancheCard(it, resort.name, onOpen = { actions.onTab(AreaTab.WEATHER) }) }
                WeatherCard(state.tomorrow, tomorrow, onOpen = { actions.onTab(AreaTab.WEATHER) })
                if (state.livecams.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4)) {
                        SectionHeading(stringResource(R.string.ski_alpy_live_cams))
                        LiveCamsRow(
                            state.livecams,
                            onOpen = { onWebcam() },
                            modifier = Modifier.bleed(AlpyDimens.space16)
                        )
                    }
                }
                TodayOnMountainCard(
                    resort,
                    onLifts = { actions.onTab(AreaTab.LIFTS) },
                    onPistes = { actions.onTab(AreaTab.PISTES) },
                )
                // the resort's official piste map; no map from the resort, no card at all (D381)
                if (resort.pisteMapUrl != null) {
                    FeatureRowCard(
                        R.drawable.ski_alpy_glyph_pistemap,
                        stringResource(R.string.ski_alpy_piste_map),
                        stringResource(R.string.ski_alpy_piste_map_text),
                        onClick = actions.onPisteMap,
                    )
                }
                val sunHours = state.tomorrow?.forecast?.day(tomorrow)?.sunHours ?: 0.0
                val followTheSun = @Composable {
                    FeatureRowCard(
                        R.drawable.ski_alpy_glyph_sun_high,
                        stringResource(R.string.ski_alpy_sun_card_title),
                        stringResource(R.string.ski_alpy_sun_card_text),
                        onClick = { actions.onShowOn3d(null) },
                        splash = true,
                    )
                }
                // the character in sunglasses only when tomorrow brings 3 h of sun or more (kit/visual-peek.md)
                if (sunHours >= SUNGLASSES_HOURS) Peeking(Peek.SUN) { followTheSun() } else followTheSun()
            }
            PageEnding(Modifier.padding(top = AlpyDimens.space8))
        }
    }
}

/** A section heading on the page (kit/visual-list.md D354): Title/Small 14/700 navy, 4 dp over its card. */
@Composable
fun SectionHeading(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = AlpyTheme.colors.title,
        modifier = modifier.padding(start = AlpyDimens.space8),
    )
}

/**
 * The photo hero (kv-hero --photo --solo): the area photo 232 dp, a night scrim under the status bar, still snowfall;
 * the white sheet with the curved foot holds the name, the region and the answer from 214 dp. Back and the heart are
 * on-photo buttons that scroll away with it.
 */
@Suppress("LongMethod")
@Composable
private fun PhotoHero(state: AreaUiState, date: LocalDate, onBack: () -> Unit, onFavourite: () -> Unit) {
    val resort = state.resort ?: return
    val day = state.tomorrow
    var explainer by remember { mutableStateOf(false) }
    Box(
        Modifier.fillMaxWidth().cardLight(FOOT)
            .clip(RoundedCornerShape(bottomStart = FOOT, bottomEnd = FOOT))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest),
    ) {
        Box(Modifier.fillMaxWidth().height(PHOTO).photoMask()) {
            Image(
                painterResource(R.drawable.ski_alpy_area_photo),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = BiasAlignment(0f, PHOTO_FOCUS),
                modifier = Modifier.fillMaxSize(),
            )
            Image(
                painterResource(R.drawable.ski_alpy_page_snowfall),
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                Modifier.fillMaxWidth().height(SCRIM)
                    .background(Brush.verticalGradient(listOf(NightScrim, Color.Transparent))),
            )
        }
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(
                horizontal = AlpyDimens.space12,
                vertical = AlpyDimens.space4
            ),
        ) {
            PhotoButton(R.drawable.ski_alpy_ic_arrow_back, stringResource(R.string.ski_alpy_back), onBack)
            Spacer(Modifier.weight(1f))
            PhotoButton(
                if (state.favourite) R.drawable.ski_alpy_ic_favorite_filled else R.drawable.ski_alpy_ic_favorite,
                stringResource(
                    if (state.favourite) R.string.ski_alpy_favourite_remove else R.string.ski_alpy_favourite_add
                ),
                onFavourite,
                tint = if (state.favourite) AlpyTheme.colors.favourite else MaterialTheme.colorScheme.onSurface,
            )
        }
        Column(
            Modifier.padding(
                start = AlpyDimens.space24,
                end = AlpyDimens.space24,
                top = CONTENT_TOP,
                bottom = AlpyDimens.space24
            ),
            verticalArrangement = Arrangement.spacedBy(AlpyDimens.space12),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4)) {
                Text(resort.name, style = MaterialTheme.typography.headlineLarge, color = AlpyTheme.colors.title)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space6),
                ) {
                    AlpyIcon(
                        R.drawable.ski_alpy_ic_location_on,
                        tint = AlpyTheme.colors.onSurfaceSecondary,
                        size = 20.dp
                    )
                    Text(
                        stringResource(R.string.ski_alpy_area_subtitle, resort.region, resort.countryName),
                        style = MaterialTheme.typography.bodyLarge,
                        color = AlpyTheme.colors.onSurfaceSecondary,
                    )
                }
            }
            Row(Modifier.padding(top = AlpyDimens.space8), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(
                        R.string.ski_alpy_context_day,
                        stringResource(R.string.ski_alpy_tomorrow),
                        date.dayOfWeek.getDisplayName(TextStyle.FULL, alpyLocale()),
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f).forecastAge(forecastAge(day)),
                )
                // "Forecast not loading" only when the forecast is missing, not for an area closed for the season
                day?.takeIf { it.forecast == null }?.let { ForecastFreshness(it) }
            }
            val closed = resort.seasonState(date) as? SeasonState.Closed
            if (closed != null) {
                // closed for the season: no pill, no bars; when it opens, in the same words as the map (part-8)
                ScoreMissing(
                    R.drawable.ski_alpy_ic_calendar_today,
                    stringResource(R.string.ski_alpy_opens_on, ShortDateFormat.format(closed.opens)),
                    stringResource(R.string.ski_alpy_closed_until_then),
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8)
                ) {
                    DayScorePill(day?.score, stringResource(R.string.ski_alpy_no_forecast_tomorrow))
                    Box(
                        Modifier.size(AlpyDimens.sizeTouchTarget).clip(AlpyShapes.full)
                            .clickable(
                                onClickLabel = stringResource(R.string.ski_alpy_what_makes_great)
                            ) { explainer = !explainer },
                        contentAlignment = Alignment.Center,
                    ) {
                        AlpyIcon(
                            R.drawable.ski_alpy_ic_help,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            contentDescription = stringResource(R.string.ski_alpy_what_makes_great),
                        )
                    }
                }
                if (explainer) ScoreExplainer { explainer = false }
                day?.score?.let { HourStrip(it, day.resort.liftsFrom, day.resort.liftsTo) }
            }
        }
    }
}

/** The photo's fade into the white sheet: solid to 48 %, transparent at 92 % (kv-hero --photo mask). */
private fun Modifier.photoMask(): Modifier = graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        drawRect(
            Brush.verticalGradient(MASK_SOLID to Color.Black, MASK_CLEAR to Color.Transparent),
            blendMode = BlendMode.DstIn,
        )
    }

/** An icon button on the photo: a white 40 dp disc with Elevation/1 in a 48 dp target. */
@Composable
private fun PhotoButton(
    icon: Int,
    description: String,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    Box(
        Modifier.size(AlpyDimens.sizeTouchTarget).clip(AlpyShapes.full)
            .clickable(onClickLabel = description, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(AlpyDimens.sizeContainerS).alpyShadow(AlpyTheme.elevation.level1, AlpyDimens.space24)
                .clip(AlpyShapes.full).background(MaterialTheme.colorScheme.surfaceContainerLowest),
            contentAlignment = Alignment.Center,
        ) {
            AlpyIcon(icon, tint = tint, contentDescription = description)
        }
    }
}

@Composable
internal fun BarIcon(
    icon: Int,
    description: String,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    size: Dp = AlpyDimens.sizeTouchTarget
) {
    Box(
        Modifier.size(size).clip(AlpyShapes.full).clickable(onClickLabel = description, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        AlpyIcon(icon, tint = tint, contentDescription = description)
    }
}

private val PHOTO = 232.dp
private val CONTENT_TOP = 214.dp
private val SCRIM = 64.dp
private val FOOT = 28.dp
private val BRIEF_AIR = 16.dp
private const val PHOTO_FOCUS = -0.2f
private const val MASK_SOLID = 0.48f
private const val MASK_CLEAR = 0.92f
private const val SUNGLASSES_HOURS = 3.0

/** night-950 at 50 % under the status bar, so its icons read on any photo. */
private val NightScrim = Color(NIGHT_SCRIM)
private const val NIGHT_SCRIM = 0x800A1626
