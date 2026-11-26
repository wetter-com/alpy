package com.wetter.ski.feature.planner.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.wetter.ski.core.host.ConsentProvider
import com.wetter.ski.core.host.ConsentPurpose
import com.wetter.ski.core.host.GameLeaderboard
import com.wetter.ski.core.host.SkiAnalytics
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.area.Area3dScreen
import com.wetter.ski.feature.alpy.area.AreaActions
import com.wetter.ski.feature.alpy.area.AreaLiftsScreen
import com.wetter.ski.feature.alpy.area.AreaPageScreen
import com.wetter.ski.feature.alpy.area.AreaPistesScreen
import com.wetter.ski.feature.alpy.area.AreaWeatherScreen
import com.wetter.ski.feature.alpy.area.PistePlanScreen
import com.wetter.ski.feature.alpy.areas.SkiAreasScreen
import com.wetter.ski.feature.alpy.components.AlpyNavigationBar
import com.wetter.ski.feature.alpy.components.AlpyTab
import com.wetter.ski.feature.alpy.components.AreaTab
import com.wetter.ski.feature.alpy.components.NAV_HEIGHT
import com.wetter.ski.feature.alpy.components.ToBeContinued
import com.wetter.ski.feature.alpy.home.BriefScreen
import com.wetter.ski.feature.alpy.home.HomeActions
import com.wetter.ski.feature.alpy.home.HomeScreen
import com.wetter.ski.feature.alpy.map.AlpyMapTab
import com.wetter.ski.feature.alpy.onboarding.AlpyOnboarding
import com.wetter.ski.feature.alpy.profile.ProfileActions
import com.wetter.ski.feature.alpy.profile.ProfileScreen
import com.wetter.ski.feature.alpy.profile.SettingsScreen
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.game.GameMode
import com.wetter.ski.feature.game.SnowRushOverlay
import com.wetter.ski.feature.planner.PlannerEvents
import com.wetter.ski.feature.planner.data.PlannerRepository
import com.wetter.ski.feature.planner.data.PlannerStore
import com.wetter.ski.feature.planner.map.MapBridge
import org.koin.compose.getKoin
import org.koin.compose.koinInject

/**
 * The app: the Alpy onboarding on the first start, then the main screen with every screen of the design handoff
 * (design/alpy, 31 screens); pages the design has not delivered are "To be continued…" placeholders. [deepLink] is an
 * alpy:// link (Braze push or in-app message); [onDeepLinkHandled] clears it so it is applied once.
 */
@Composable
fun PlannerApp(
    navController: NavHostController,
    deepLink: String?,
    onDeepLinkHandled: () -> Unit = {},
) {
    val store: PlannerStore = koinInject()
    val settings by store.settings.collectAsStateWithLifecycle()
    // decided once: later changes ("Add favourites") navigate explicitly
    val start: PlannerRoute = remember {
        if (settings.alpyOnboardingDone) PlannerRoute.Main else PlannerRoute.AlpyOnboarding
    }
    AlpyTheme(darkTheme = false) {
        NavHost(navController, startDestination = start) {
            composable<PlannerRoute.AlpyOnboarding> {
                AlpyOnboarding(onFinished = {
                    navController.navigate(PlannerRoute.Main) { popUpTo(0) { inclusive = true } }
                })
            }
            composable<PlannerRoute.Main> {
                // the onboarding ends on the Map tab; every later start opens Home, the start tab
                MainScreen(deepLink, onDeepLinkHandled, startOnMap = start == PlannerRoute.AlpyOnboarding)
            }
        }
    }
}

/** Main screen: the four tabs with the Alpy navigation bar, the ski areas with their in-area bar, the 3D map. */
@Suppress("CyclomaticComplexMethod", "LongMethod")
@Composable
private fun MainScreen(deepLink: String?, onDeepLinkHandled: () -> Unit, startOnMap: Boolean) {
    val nav = rememberNavController()
    val analytics: SkiAnalytics = koinInject()
    val repository: PlannerRepository = koinInject()
    val store: PlannerStore = koinInject()
    val settings by store.settings.collectAsStateWithLifecycle()
    // the 3D map's WebView is created on first use and then kept across the area's tabs
    val mapBridge = remember { MapBridge() }
    DisposableEffect(Unit) { onDispose { mapBridge.release() } }
    // withdrawing the map consent also drops the loaded map, so no more tiles are fetched from the third parties
    val consent: ConsentProvider = koinInject()
    val consentState by consent.state.collectAsStateWithLifecycle()
    val mapAllowed = consentState.allows(ConsentPurpose.MAP_SERVICES)
    LaunchedEffect(mapAllowed) { if (!mapAllowed) mapBridge.release() }
    // Snow Rush full screen from an alpy://game link (the onboarding has its own game step)
    var gameOpen by rememberSaveable { mutableStateOf(false) }
    val koin = getKoin()
    // online only when the host configured the leaderboard and the user allowed it
    val leaderboard = remember { koin.getOrNull<GameLeaderboard>() }
        ?.takeIf { it.configured && consentState.allows(ConsentPurpose.GAME_LEADERBOARD) }
    LaunchedEffect(gameOpen) { if (gameOpen) analytics.trackScreen("game") }

    // decided when the main screen first opens, and kept across restores
    val startedOnMap = rememberSaveable { startOnMap }
    val startTab: TabRoute = if (startedOnMap) TabRoute.Map else TabRoute.Home
    var selectedTab by rememberSaveable { mutableStateOf(if (startedOnMap) AlpyTab.MAP else AlpyTab.HOME) }
    val currentEntry by nav.currentBackStackEntryAsState()
    LaunchedEffect(currentEntry) {
        val d = currentEntry?.destination ?: return@LaunchedEffect
        tabOf(d)?.let { selectedTab = it }
        screenName(d)?.let(analytics::trackScreen)
    }

    fun selectTab(tab: AlpyTab) {
        selectedTab = tab
        val route: TabRoute = when (tab) {
            AlpyTab.HOME -> TabRoute.Home
            AlpyTab.MAP -> TabRoute.Map
            AlpyTab.SKI_AREAS -> TabRoute.SkiAreas
            AlpyTab.PROFILE -> TabRoute.Profile
        }
        nav.navigate(route) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    fun openArea(areaId: String, source: String) {
        analytics.trackEvent(PlannerEvents.resortOpened(areaId, repository.resort(areaId)?.isLive == true, source))
        nav.navigate(TabRoute.AreaPage(areaId))
    }
    fun openGame(source: String) {
        analytics.trackEvent(PlannerEvents.gameOpened(source))
        gameOpen = true
    }
    fun openLink(link: AlpyLink) {
        analytics.trackEvent(PlannerEvents.linkOpened(link::class.simpleName.orEmpty().lowercase()))
        when (link) {
            AlpyLink.Home -> selectTab(AlpyTab.HOME)
            AlpyLink.Brief -> {
                selectTab(AlpyTab.HOME)
                nav.navigate(TabRoute.Brief) { launchSingleTop = true }
            }
            AlpyLink.Map -> selectTab(AlpyTab.MAP)
            AlpyLink.Resorts -> selectTab(AlpyTab.SKI_AREAS)
            AlpyLink.Profile -> selectTab(AlpyTab.PROFILE)
            AlpyLink.Game -> openGame("link")
            is AlpyLink.Area -> {
                if (repository.resort(link.areaId) == null) return selectTab(AlpyTab.MAP)
                openArea(link.areaId, source = "link")
                when (link.tab) {
                    "weather" -> nav.navigate(TabRoute.AreaWeather(link.areaId))
                    "lifts" -> nav.navigate(TabRoute.AreaLifts(link.areaId))
                    "pistes" -> nav.navigate(TabRoute.AreaPistes(link.areaId))
                    "3d" -> nav.navigate(TabRoute.Area3d(link.areaId, sun = true))
                }
            }
        }
    }
    val webcamTitle = stringResource(R.string.ski_alpy_webcam_viewer)
    fun openPlanned(title: String) = nav.navigate(TabRoute.Planned(title))
    val homeActions = HomeActions(
        onOpenArea = { openArea(it, source = "home") },
        onOpenBrief = { nav.navigate(TabRoute.Brief) },
        onScoreMap = { selectTab(AlpyTab.MAP) },
        onSunMap = { nav.navigate(TabRoute.Area3d(it, sun = true)) },
        onWeather = {
            openArea(it, source = "home")
            nav.navigate(TabRoute.AreaWeather(it))
        },
        onLifts = {
            openArea(it, source = "home")
            nav.navigate(TabRoute.AreaLifts(it))
        },
    )
    fun areaActions(areaId: String) = AreaActions(
        onBack = { nav.popBackStack() },
        onHome = { selectTab(AlpyTab.HOME) },
        onTab = { tab ->
            val route: TabRoute = when (tab) {
                AreaTab.WEATHER -> TabRoute.AreaWeather(areaId)
                AreaTab.LIFTS -> TabRoute.AreaLifts(areaId)
                AreaTab.PISTES -> TabRoute.AreaPistes(areaId)
                AreaTab.MAP_3D -> TabRoute.Area3d(areaId)
            }
            analytics.trackEvent(PlannerEvents.areaTab(areaId, tab.name.lowercase()))
            // the area's tabs replace each other above the area page
            nav.navigate(route) { popUpTo<TabRoute.AreaPage> { inclusive = false } }
        },
        onShowOn3d = { feature ->
            analytics.trackEvent(PlannerEvents.mapOpened(repository.resort(areaId)?.mapArea, areaId))
            nav.navigate(TabRoute.Area3d(areaId, sun = feature == null, feature = feature)) {
                popUpTo<TabRoute.AreaPage> { inclusive = false }
            }
        },
        onOpenBrief = { nav.navigate(TabRoute.Brief) },
        onPisteMap = {
            analytics.trackEvent(PlannerEvents.pisteMap(areaId, "open"))
            nav.navigate(TabRoute.PistePlan(areaId))
        },
        onWebcam = { openPlanned(webcamTitle) },
    )

    LaunchedEffect(deepLink) {
        AlpyLink.parse(deepLink ?: return@LaunchedEffect)?.let(::openLink)
        onDeepLinkHandled()
    }

    // who uses the app how: the language as a user property
    val language = LocalConfiguration.current.locales[0].language
    LaunchedEffect(language) { analytics.setUserProperty(PlannerEvents.PROPERTY_LANGUAGE, language) }

    val navInset = NAV_HEIGHT + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(Modifier.fillMaxSize()) {
        NavHost(
            nav,
            startDestination = startTab,
            modifier = Modifier.fillMaxSize(),
            // tabs cross-fade; screens opened from a tab slide in from the side (see pushEnter)
            enterTransition = { fadeIn(tween(TAB_FADE_MILLIS)) },
            exitTransition = { fadeOut(tween(TAB_FADE_MILLIS)) },
        ) {
            composable<TabRoute.Home> { HomeScreen(homeActions) }
            composable<TabRoute.Map> {
                // the map sheet rests on the navigation bar
                Box(Modifier.padding(bottom = navInset)) {
                    AlpyMapTab(
                        onOpenArea = { openArea(it, source = "map") },
                        onSunMap = { nav.navigate(TabRoute.Area3d(it, sun = true)) },
                    )
                }
            }
            composable<TabRoute.SkiAreas> { SkiAreasScreen(onOpenArea = { openArea(it, source = "ski_areas") }) }
            composable<TabRoute.Profile> {
                ProfileScreen(
                    ProfileActions(
                        onSettings = { nav.navigate(TabRoute.Settings) },
                        onPlay = { openGame("profile") },
                        onPlanned = ::openPlanned,
                    ),
                )
            }
            composable<TabRoute.Brief>(enterTransition = pushEnter, popExitTransition = pushPopExit) {
                BriefScreen(onBack = nav::popBackStack, actions = homeActions)
            }
            composable<TabRoute.Settings>(enterTransition = pushEnter, popExitTransition = pushPopExit) {
                SettingsScreen(onBack = nav::popBackStack, onPlanned = ::openPlanned)
            }
            composable<TabRoute.PistePlan>(enterTransition = pushEnter, popExitTransition = pushPopExit) { entry ->
                val id = entry.toRoute<TabRoute.PistePlan>().areaId
                PistePlanScreen(
                    id,
                    onBack = nav::popBackStack,
                    onAction = { analytics.trackEvent(PlannerEvents.pisteMap(id, it)) },
                )
            }
            composable<TabRoute.AreaPage>(enterTransition = pushEnter, popExitTransition = pushPopExit) { entry ->
                val id = entry.toRoute<TabRoute.AreaPage>().areaId
                AreaPageScreen(id, areaActions(id))
            }
            composable<TabRoute.Planned>(enterTransition = pushEnter, popExitTransition = pushPopExit) { entry ->
                ToBeContinued(
                    entry.toRoute<TabRoute.Planned>().title,
                    Modifier.fillMaxSize(),
                    onBack = nav::popBackStack
                )
            }
            composable<TabRoute.AreaWeather> { entry ->
                val id = entry.toRoute<TabRoute.AreaWeather>().areaId
                AreaWeatherScreen(id, areaActions(id))
            }
            composable<TabRoute.AreaLifts> { entry ->
                val id = entry.toRoute<TabRoute.AreaLifts>().areaId
                AreaLiftsScreen(id, areaActions(id))
            }
            composable<TabRoute.AreaPistes> { entry ->
                val id = entry.toRoute<TabRoute.AreaPistes>().areaId
                AreaPistesScreen(id, areaActions(id))
            }
            composable<TabRoute.Area3d> { entry ->
                val route = entry.toRoute<TabRoute.Area3d>()
                Area3dScreen(route.areaId, route.sun, route.feature, areaActions(route.areaId), mapBridge)
            }
        }
        if (currentEntry?.destination?.let(::tabOf) != null) {
            AlpyNavigationBar(
                selected = selectedTab,
                onSelect = ::selectTab,
                gamePlayed = settings.gamePlayed,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
        SnowRushOverlay(
            mode = if (gameOpen) GameMode.FULL else GameMode.HIDDEN,
            leaderboard = leaderboard,
            sheetVisible = false,
            bottomInset = navInset,
            onExpand = {},
            onBack = { gameOpen = false },
            onClose = { gameOpen = false },
            onRunEnd = { run ->
                store.gamePlayed(run.score, run.flakes)
                analytics.trackEvent(PlannerEvents.gameRunEnded(run.score, run.distance, run.animal))
            },
        )
    }
}

/** The global tab a destination belongs to; null inside a ski area and on placeholders (no global bar there). */
private fun tabOf(destination: NavDestination): AlpyTab? = when {
    destination.hasRoute<TabRoute.Home>() -> AlpyTab.HOME
    destination.hasRoute<TabRoute.Map>() -> AlpyTab.MAP
    destination.hasRoute<TabRoute.SkiAreas>() -> AlpyTab.SKI_AREAS
    destination.hasRoute<TabRoute.Profile>() -> AlpyTab.PROFILE
    else -> null
}

/** Screen names for analytics ("screen_view"): one branch per route. */
@Suppress("CyclomaticComplexMethod")
private fun screenName(destination: NavDestination): String? = when {
    destination.hasRoute<TabRoute.Home>() -> "home"
    destination.hasRoute<TabRoute.Map>() -> "map"
    destination.hasRoute<TabRoute.SkiAreas>() -> "ski_areas"
    destination.hasRoute<TabRoute.Profile>() -> "profile"
    destination.hasRoute<TabRoute.AreaPage>() -> "area_page"
    destination.hasRoute<TabRoute.AreaWeather>() -> "area_weather"
    destination.hasRoute<TabRoute.AreaLifts>() -> "area_lifts"
    destination.hasRoute<TabRoute.AreaPistes>() -> "area_pistes"
    destination.hasRoute<TabRoute.Area3d>() -> "area_3d"
    destination.hasRoute<TabRoute.Brief>() -> "brief"
    destination.hasRoute<TabRoute.Settings>() -> "settings"
    destination.hasRoute<TabRoute.PistePlan>() -> "piste_map"
    destination.hasRoute<TabRoute.Planned>() -> "planned"
    else -> null
}

private const val TAB_FADE_MILLIS = 220
private const val PUSH_MILLIS = 340
private const val PUSH_OFFSET_DIVISOR = 3

/** A screen opened from a tab glides in from the right over a third of the width and fades in. */
private val pushEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    slideInHorizontally(tween(PUSH_MILLIS, easing = FastOutSlowInEasing)) { it / PUSH_OFFSET_DIVISOR } +
        fadeIn(tween(PUSH_MILLIS))
}

/** Going back, it glides out to the right. */
private val pushPopExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    slideOutHorizontally(tween(PUSH_MILLIS, easing = FastOutSlowInEasing)) { it / PUSH_OFFSET_DIVISOR } +
        fadeOut(tween(PUSH_MILLIS))
}
