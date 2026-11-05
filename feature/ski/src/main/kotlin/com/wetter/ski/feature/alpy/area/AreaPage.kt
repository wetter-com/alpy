package com.wetter.ski.feature.alpy.area

import android.content.Intent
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.components.AreaTab
import com.wetter.ski.feature.alpy.components.DayScorePill
import com.wetter.ski.feature.alpy.components.HourStrip
import com.wetter.ski.feature.alpy.components.NAV_HEIGHT
import com.wetter.ski.feature.alpy.components.alpyLocale
import com.wetter.ski.feature.alpy.components.hourLabel
import com.wetter.ski.feature.alpy.components.verdict
import com.wetter.ski.feature.alpy.data.AreaDay
import com.wetter.ski.feature.alpy.data.liftsFrom
import com.wetter.ski.feature.alpy.data.liftsTo
import com.wetter.ski.feature.alpy.map.ForecastFreshness
import com.wetter.ski.feature.alpy.map.ScoreExplainer
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyTheme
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
            onShared = viewModel::shared,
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

@Suppress("LongMethod", "LongParameterList")
@Composable
fun AreaPageContent(
    state: AreaUiState,
    actions: AreaActions,
    onFavourite: () -> Unit,
    onStartBrief: () -> Unit,
    onOpenBrief: () -> Unit,
    onWebcam: () -> Unit,
    onShared: () -> Unit = {},
) {
    val resort = state.resort ?: return
    val scroll = rememberScrollState()
    val scrolled by remember { derivedStateOf { scroll.value > 0 } }
    val tomorrow = LocalDate.now().plusDays(1)
    val bottom = NAV_HEIGHT + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
        AlpyDimens.space32
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            AreaHero()
            Column(
                Modifier.padding(start = AlpyDimens.space16, end = AlpyDimens.space16, bottom = bottom),
                verticalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
            ) {
                Column(
                    Modifier.padding(horizontal = AlpyDimens.space4),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(resort.name, style = MaterialTheme.typography.headlineLarge, color = AlpyTheme.colors.title)
                    Text(
                        stringResource(R.string.ski_alpy_area_subtitle, resort.region, resort.countryName),
                        style = MaterialTheme.typography.bodyLarge,
                        color = AlpyTheme.colors.onSurfaceSecondary,
                    )
                }
                DayCard(state.tomorrow, tomorrow)
                if (state.briefStay != null && state.briefAreaId == resort.id) {
                    BriefOnCard(stay = state.briefStay, onOpenBrief = onOpenBrief)
                } else {
                    BriefCtaCard(onStartBrief)
                }
                Column(verticalArrangement = Arrangement.spacedBy(AlpyDimens.space12)) {
                    WeatherCard(state.tomorrow, tomorrow, onOpen = { actions.onTab(AreaTab.WEATHER) })
                    if (state.livecams.isNotEmpty()) {
                        Text(
                            stringResource(R.string.ski_alpy_live_cams),
                            style = MaterialTheme.typography.titleMedium,
                            color = AlpyTheme.colors.title,
                            modifier = Modifier.padding(start = AlpyDimens.space4, top = AlpyDimens.space4),
                        )
                        LiveCamsRow(
                            state.livecams,
                            onOpen = { onWebcam() },
                            modifier = Modifier.bleed(AlpyDimens.space16)
                        )
                    }
                }
                Spacer(Modifier.height(AlpyDimens.space8))
                LiftsCard(resort, onOpen = { actions.onTab(AreaTab.LIFTS) })
                PistesCard(resort, onOpen = { actions.onTab(AreaTab.PISTES) })
                val noSun = state.tomorrow?.forecast?.day(tomorrow)?.let { it.sunHours < 1 } == true
                SunMapCard(noSun, onOpen = { actions.onShowOn3d(null) })
            }
        }
        AreaTopBar(
            scrolled = scrolled,
            favourite = state.favourite,
            onBack = actions.onBack,
            onFavourite = onFavourite,
            share = state.tomorrow,
            onShared = onShared,
        )
    }
}

/** The day card: "Tomorrow, Saturday" + Freshness, Day score pill L, hour strip, "What makes a great ski day ›". */
@Composable
private fun DayCard(day: AreaDay?, date: LocalDate) {
    var explainer by remember { mutableStateOf(false) }
    PageCard(
        padding = androidx.compose.foundation.layout.PaddingValues(
            start = AlpyDimens.space16,
            end = AlpyDimens.space16,
            top = AlpyDimens.space16,
            bottom = AlpyDimens.space8
        )
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(
                    R.string.ski_alpy_context_day,
                    stringResource(R.string.ski_alpy_tomorrow),
                    date.dayOfWeek.getDisplayName(TextStyle.FULL, alpyLocale()),
                ),
                style = AlpyTheme.typography.labelSmallProminent,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            day?.let { ForecastFreshness(it) }
        }
        DayScorePill(day?.score, stringResource(R.string.ski_alpy_no_forecast_tomorrow), large = true)
        day?.score?.let { HourStrip(it, day.resort.liftsFrom, day.resort.liftsTo) }
        Row(
            Modifier.heightIn(
                min = AlpyDimens.sizeTouchTarget
            ).clip(AlpyShapes.full).clickable { explainer = !explainer },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
        ) {
            AlpyIcon(R.drawable.ski_alpy_ic_help, size = AlpyDimens.sizeIconSm)
            Text(stringResource(R.string.ski_alpy_what_makes_great), style = MaterialTheme.typography.titleSmall)
            AlpyIcon(R.drawable.ski_alpy_ic_chevron_right, size = AlpyDimens.sizeIconSm)
        }
        if (explainer) {
            ScoreExplainer { explainer = false }
            Spacer(Modifier.height(AlpyDimens.space8))
        }
    }
}

/** Hero art across the top 160, a light veil under the status bar and a fade into the page. */
@Composable
private fun AreaHero() {
    val page = MaterialTheme.colorScheme.background
    Box(Modifier.fillMaxWidth().height(HERO)) {
        Image(
            painterResource(R.drawable.ski_alpy_area_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            Modifier.fillMaxWidth().height(
                AlpyDimens.space64
            ).background(Brush.verticalGradient(listOf(page.copy(alpha = VEIL), Color.Transparent)))
        )
        Box(
            Modifier.fillMaxWidth().height(AlpyDimens.space64).align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, page))),
        )
    }
}

/** Pinned small top app bar: Back, favourite, Share; transparent at rest, white once scrolled. */
@Suppress("LongParameterList")
@Composable
private fun AreaTopBar(
    scrolled: Boolean,
    favourite: Boolean,
    onBack: () -> Unit,
    onFavourite: () -> Unit,
    share: AreaDay?,
    onShared: () -> Unit = {},
) {
    val context = LocalContext.current
    val shareText = share?.score?.let { s ->
        stringResource(
            R.string.ski_alpy_share_text,
            share.resort.name,
            s.band.verdict().lowercase(alpyLocale()),
            s.label,
            s.bestFrom?.let(::hourLabel).orEmpty(),
            s.bestTo?.let(::hourLabel).orEmpty(),
        )
    }
    Row(
        Modifier.fillMaxWidth()
            .background(if (scrolled) MaterialTheme.colorScheme.surfaceContainerLowest else Color.Transparent)
            .statusBarsPadding().height(TOP_BAR).padding(horizontal = AlpyDimens.space4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BarIcon(R.drawable.ski_alpy_ic_arrow_back, stringResource(R.string.ski_alpy_back), onBack)
        Spacer(Modifier.weight(1f))
        BarIcon(
            if (favourite) R.drawable.ski_alpy_ic_favorite_filled else R.drawable.ski_alpy_ic_favorite,
            stringResource(if (favourite) R.string.ski_alpy_favourite_remove else R.string.ski_alpy_favourite_add),
            onFavourite,
            tint = if (favourite) AlpyTheme.colors.favourite else MaterialTheme.colorScheme.onSurface,
        )
        if (shareText != null) {
            BarIcon(R.drawable.ski_alpy_ic_share, stringResource(R.string.ski_alpy_share), {
                onShared()
                context.startActivity(
                    Intent.createChooser(
                        Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, shareText),
                        null
                    ),
                )
            })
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

private val HERO = 160.dp
private val TOP_BAR = 64.dp
private const val VEIL = 0.7f
