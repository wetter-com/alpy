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
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.unit.dp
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
import com.wetter.ski.core.host.ConsentPurpose.GAME_LEADERBOARD
import com.wetter.ski.core.host.ConsentState
import com.wetter.ski.core.host.GameLeaderboard
import com.wetter.ski.core.host.SkiAnalytics
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.area.Area3dScreen
import com.wetter.ski.feature.alpy.area.AreaActions
import com.wetter.ski.feature.alpy.area.AreaLiftsScreen
import com.wetter.ski.feature.alpy.area.AreaPageScreen
import com.wetter.ski.feature.alpy.area.AreaPistesScreen
import com.wetter.ski.feature.alpy.area.AreaWeatherScreen
import com.wetter.ski.feature.alpy.components.AlpyNavigationBar
import com.wetter.ski.feature.alpy.components.AlpyTab
import com.wetter.ski.feature.alpy.components.AreaTab
import com.wetter.ski.feature.alpy.components.DesignComesLater
import com.wetter.ski.feature.alpy.components.NAV_HEIGHT
import com.wetter.ski.feature.alpy.map.AlpyMapTab
import com.wetter.ski.feature.alpy.onboarding.AlpyOnboarding
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.game.GameMode
import com.wetter.ski.feature.game.SnowRushOverlay
import com.wetter.ski.feature.planner.BriefPhase
import com.wetter.ski.feature.planner.PlannerEvents
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.brief.BriefTab
import com.wetter.ski.feature.planner.brief.DayPlanScreen
import com.wetter.ski.feature.planner.consent.ConsentLoading
import com.wetter.ski.feature.planner.consent.ConsentScreen
import com.wetter.ski.feature.planner.consent.PremiumOptInScreen
import com.wetter.ski.feature.planner.data.Trip
import com.wetter.ski.feature.planner.designsystem.LocalBottomBarInset
import com.wetter.ski.feature.planner.designsystem.LocalHazeState
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PlannerTheme
import com.wetter.ski.feature.planner.detail.ResortDetailScreen
import com.wetter.ski.feature.planner.insights.InsightsScreen
import com.wetter.ski.feature.planner.map.MapBridge
import com.wetter.ski.feature.planner.notify.BriefNotifications
import com.wetter.ski.feature.planner.offline.OfflineBadge
import com.wetter.ski.feature.planner.offline.rememberOnline
import com.wetter.ski.feature.planner.onboarding.OnboardingScreen
import com.wetter.ski.feature.planner.preview.PlannerPreview
import com.wetter.ski.feature.planner.preview.PreviewLightDarkGermanLocale
import com.wetter.ski.feature.planner.preview.rememberPreviewViewModel
import com.wetter.ski.feature.planner.profile.ProfileTab
import com.wetter.ski.feature.planner.resorts.ResortsTab
import com.wetter.ski.feature.planner.widget.PlannerWidgets
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.getKoin
import org.koin.compose.koinInject
import java.time.LocalDate

/**
 * Entry point of the ski planner. [deepLink] is [BriefNotifications.EXTRA_DESTINATION] from a tapped
 * notification; [onDeepLinkHandled] clears it so it is applied once.
 */
@Suppress("LongMethod")
@Composable
fun PlannerApp(
    navController: NavHostController,
    deepLink: String?,
    onDeepLinkHandled: () -> Unit = {},
    viewModel: PlannerViewModel = koinViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    // decided once: later changes (e.g. "Restart set-up") navigate explicitly
    val start: PlannerRoute = remember {
        if (settings.alpyOnboardingDone) PlannerRoute.Main else PlannerRoute.AlpyOnboarding
    }

    LaunchedEffect(settings.alpyOnboardingDone) {
        val onOnboarding = navController.currentDestination?.hasRoute<PlannerRoute.AlpyOnboarding>() == true
        if (!settings.alpyOnboardingDone && !onOnboarding && navController.currentDestination != null) {
            navController.navigate(PlannerRoute.AlpyOnboarding) { popUpTo(0) { inclusive = true } }
        }
    }

    val consent: ConsentProvider = koinInject()
    val consentState by consent.state.collectAsStateWithLifecycle()
    var mapAfterOnboarding by rememberSaveable { mutableStateOf(MapEntry.RETURNING) }
    PlannerTheme {
        // as in the wetter.com app: welcome and set-up first, then the PUR screen, then the app
        // the privacy choice is part of the Alpy onboarding; afterwards the wetter.com rules apply (pay or okay)
        if (settings.alpyOnboardingDone) {
            when (consentState.status) {
                ConsentState.Status.LOADING -> {
                    ConsentLoading()
                    return@PlannerTheme
                }
                ConsentState.Status.REQUIRED, ConsentState.Status.UNAVAILABLE -> {
                    ConsentScreen(consentState, consent)
                    return@PlannerTheme
                }
                ConsentState.Status.PREMIUM_OPT_IN -> {
                    PremiumOptInScreen(consent)
                    return@PlannerTheme
                }
                ConsentState.Status.DECIDED -> Unit
            }
        }
        NavHost(navController, startDestination = start) {
            composable<PlannerRoute.Onboarding> {
                OnboardingScreen(viewModel, onFinished = {
                    // opened from Main ("Change trip"): go back to it, keeping its tabs and the map
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    } else {
                        navController.navigate(PlannerRoute.Main) { popUpTo(0) { inclusive = true } }
                    }
                })
            }
            composable<PlannerRoute.AlpyOnboarding> {
                AlpyTheme(darkTheme = false) {
                    AlpyOnboarding(onFinished = { skipped ->
                        navController.navigate(PlannerRoute.Main) { popUpTo(0) { inclusive = true } }
                        mapAfterOnboarding = if (skipped) MapEntry.SKIPPED else MapEntry.FIRST
                    })
                }
            }
            composable<PlannerRoute.Main> {
                MainScreen(
                    viewModel,
                    deepLink,
                    onDeepLinkHandled,
                    onEditTrip = { navController.navigate(PlannerRoute.Onboarding) },
                    mapEntry = mapAfterOnboarding,
                    onAddFavourites = { navController.navigate(PlannerRoute.AlpyOnboarding) },
                )
            }
        }
    }
}

/** Main screen: one back stack per tab, the floating glass tab bar, and the shared 3D map. */
@Suppress("CyclomaticComplexMethod", "LongMethod", "LongParameterList")
@Composable
private fun MainScreen(
    viewModel: PlannerViewModel,
    deepLink: String?,
    onDeepLinkHandled: () -> Unit,
    onEditTrip: () -> Unit,
    mapEntry: MapEntry,
    onAddFavourites: () -> Unit,
) {
    val nav = rememberNavController()
    // the map's WebView is created on first use of the Map tab and then kept across tab switches
    val mapBridge = remember { MapBridge() }
    DisposableEffect(Unit) { onDispose { mapBridge.release() } }
    // withdrawing the map consent also drops the loaded map, so no more tiles are fetched from the third parties
    val consent: ConsentProvider = koinInject()
    val mapAllowed = consent.state.collectAsStateWithLifecycle().value.allows(ConsentPurpose.MAP_SERVICES)
    LaunchedEffect(mapAllowed) { if (!mapAllowed) mapBridge.release() }
    // Snow Rush full screen from Profile or a link (the onboarding has its own game step)
    var gameOpen by rememberSaveable { mutableStateOf(false) }
    val koin = getKoin()
    // online only when the host configured the leaderboard and the user allowed it
    val leaderboardAllowed = consent.state.collectAsStateWithLifecycle().value.allows(GAME_LEADERBOARD)
    val leaderboard = remember { koin.getOrNull<GameLeaderboard>() }?.takeIf { it.configured && leaderboardAllowed }

    var briefOverride by rememberSaveable { mutableStateOf<BriefPhase?>(null) }
    // the selected tab follows the tab roots; screens pushed inside a tab (detail, insights) keep it
    var selectedTab by rememberSaveable { mutableStateOf(PlannerTab.MAP) }
    val currentEntry by nav.currentBackStackEntryAsState()
    val analytics: SkiAnalytics = koinInject()
    LaunchedEffect(gameOpen) { if (gameOpen) analytics.trackScreen("game") }
    LaunchedEffect(currentEntry) {
        val d = currentEntry?.destination ?: return@LaunchedEffect
        when {
            d.hasRoute<TabRoute.Brief>() -> selectedTab = PlannerTab.BRIEF
            d.hasRoute<TabRoute.Resorts>() -> selectedTab = PlannerTab.RESORTS
            d.hasRoute<TabRoute.Map>() -> selectedTab = PlannerTab.MAP
            d.hasRoute<TabRoute.Profile>() -> selectedTab = PlannerTab.PROFILE
        }
        screenName(d)?.let(analytics::trackScreen)
    }

    fun selectTab(tab: PlannerTab) {
        selectedTab = tab
        val route: TabRoute = when (tab) {
            PlannerTab.BRIEF -> TabRoute.Brief
            PlannerTab.RESORTS -> TabRoute.Resorts
            PlannerTab.MAP -> TabRoute.Map
            PlannerTab.PROFILE -> TabRoute.Profile
        }
        nav.navigate(route) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    fun openResort(resortId: String, source: String) {
        viewModel.track(PlannerEvents.resortOpened(resortId, viewModel.resort(resortId)?.isLive == true, source))
        nav.navigate(TabRoute.ResortDetail(resortId))
    }
    fun openMap(resortId: String) {
        viewModel.track(PlannerEvents.mapOpened(viewModel.resort(resortId)?.mapArea, resortId))
        nav.navigate(TabRoute.Area3d(resortId, sun = true))
    }
    fun openArea(areaId: String) {
        viewModel.track(PlannerEvents.resortOpened(areaId, viewModel.resort(areaId)?.isLive == true, "map"))
        nav.navigate(TabRoute.AreaPage(areaId))
    }
    fun openLink(link: AlpyLink) {
        viewModel.track(PlannerEvents.linkOpened(link::class.simpleName.orEmpty().lowercase()))
        when (link) {
            AlpyLink.Home -> selectTab(PlannerTab.BRIEF)
            AlpyLink.Map -> selectTab(PlannerTab.MAP)
            AlpyLink.Resorts -> selectTab(PlannerTab.RESORTS)
            AlpyLink.Profile -> selectTab(PlannerTab.PROFILE)
            AlpyLink.Game -> {
                viewModel.track(PlannerEvents.gameOpened("link"))
                gameOpen = true
            }
            is AlpyLink.Area -> {
                if (viewModel.resort(link.areaId) == null) return selectTab(PlannerTab.MAP)
                openArea(link.areaId)
                when (link.tab) {
                    "weather" -> nav.navigate(TabRoute.AreaWeather(link.areaId))
                    "lifts" -> nav.navigate(TabRoute.AreaLifts(link.areaId))
                    "pistes" -> nav.navigate(TabRoute.AreaPistes(link.areaId))
                    "3d" -> nav.navigate(TabRoute.Area3d(link.areaId, sun = true))
                }
            }
        }
    }
    val briefTitle = stringResource(R.string.ski_alpy_brief_title)
    val webcamTitle = stringResource(R.string.ski_alpy_webcam_viewer)
    fun areaActions(areaId: String) = AreaActions(
        onBack = { nav.popBackStack() },
        onHome = { selectTab(PlannerTab.BRIEF) },
        onTab = { tab ->
            val route: TabRoute = when (tab) {
                AreaTab.WEATHER -> TabRoute.AreaWeather(areaId)
                AreaTab.LIFTS -> TabRoute.AreaLifts(areaId)
                AreaTab.PISTES -> TabRoute.AreaPistes(areaId)
                AreaTab.MAP_3D -> TabRoute.Area3d(areaId)
            }
            viewModel.track(PlannerEvents.areaTab(areaId, tab.name.lowercase()))
            // the area's tabs replace each other above the area page
            nav.navigate(route) { popUpTo<TabRoute.AreaPage> { inclusive = false } }
        },
        onShowOn3d = { feature ->
            viewModel.track(PlannerEvents.mapOpened(viewModel.resort(areaId)?.mapArea, areaId))
            nav.navigate(TabRoute.Area3d(areaId, sun = feature == null, feature = feature)) {
                popUpTo<TabRoute.AreaPage> { inclusive = false }
            }
        },
        onOpenBrief = { nav.navigate(TabRoute.Planned(briefTitle)) },
        onWebcam = { nav.navigate(TabRoute.Planned(webcamTitle)) },
    )

    LaunchedEffect(deepLink) {
        val link = deepLink ?: return@LaunchedEffect
        val widgetResort = PlannerWidgets.resortId(link)
        val widgetMap = PlannerWidgets.mapResortId(link)
        val alpyLink = AlpyLink.parse(link)
        when {
            alpyLink != null -> openLink(alpyLink)
            link == BriefNotifications.DESTINATION_EVENING || link == BriefNotifications.DESTINATION_MORNING -> {
                val evening = link == BriefNotifications.DESTINATION_EVENING
                briefOverride = if (evening) BriefPhase.EVENING else BriefPhase.MORNING
                selectTab(PlannerTab.BRIEF)
                viewModel.track(
                    PlannerEvents.briefOpened(if (evening) "evening" else "morning", fromNotification = true)
                )
            }
            link == PlannerWidgets.DESTINATION_BRIEF -> selectTab(PlannerTab.BRIEF)
            widgetMap != null -> openMap(widgetMap)
            widgetResort != null -> {
                selectTab(PlannerTab.RESORTS)
                openResort(widgetResort, source = "widget")
            }
            else -> return@LaunchedEffect
        }
        onDeepLinkHandled()
    }

    // who uses the app how: theme and language as user properties
    val darkTheme = PlannerColors.isDark
    val language = LocalConfiguration.current.locales[0].language
    LaunchedEffect(darkTheme, language) {
        analytics.setUserProperty(PlannerEvents.PROPERTY_THEME, if (darkTheme) "dark" else "light")
        analytics.setUserProperty(PlannerEvents.PROPERTY_LANGUAGE, language)
    }

    val mainHaze = rememberHazeState()
    val navInset = NAV_HEIGHT + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    CompositionLocalProvider(LocalBottomBarInset provides navInset) {
        Box(Modifier.fillMaxSize()) {
            NavHost(
                nav,
                startDestination = TabRoute.Map,
                modifier = Modifier.fillMaxSize().hazeSource(mainHaze),
                // tabs cross-fade; screens opened from a tab slide in from the side (see pushEnter)
                enterTransition = { fadeIn(tween(TAB_FADE_MILLIS)) },
                exitTransition = { fadeOut(tween(TAB_FADE_MILLIS)) },
            ) {
                composable<TabRoute.Brief> {
                    BriefTab(
                        viewModel,
                        phaseOverride = briefOverride,
                        onOpenResort = { openResort(it, source = "brief") },
                        onOpenDayPlan = {
                            viewModel.track(PlannerEvents.dayPlanOpened(it))
                            nav.navigate(TabRoute.DayPlan(it))
                        },
                        onOpenInsights = { nav.navigate(TabRoute.Insights(it)) },
                        onOpenMap = ::openMap,
                        onSetUpTrip = onEditTrip,
                        onClearOverride = { briefOverride = null },
                    )
                }
                composable<TabRoute.Resorts> {
                    ResortsTab(
                        viewModel,
                        onOpenResort = { openResort(it, source = "resorts") },
                        onOpenMap = { selectTab(PlannerTab.MAP) },
                    )
                }
                composable<TabRoute.Map> {
                    AlpyTheme(darkTheme = false) {
                        // the map sheet rests on the navigation bar
                        Box(Modifier.padding(bottom = navInset)) {
                            AlpyMapTab(
                                onOpenArea = ::openArea,
                                onSunMap = { nav.navigate(TabRoute.Area3d(it, sun = true)) },
                                onAddFavourites = if (mapEntry == MapEntry.SKIPPED) onAddFavourites else null,
                            )
                        }
                    }
                }
                composable<TabRoute.AreaPage>(enterTransition = pushEnter, popExitTransition = pushPopExit) { entry ->
                    val id = entry.toRoute<TabRoute.AreaPage>().areaId
                    AlpyTheme(darkTheme = false) { AreaPageScreen(id, areaActions(id)) }
                }
                composable<TabRoute.Planned>(enterTransition = pushEnter, popExitTransition = pushPopExit) { entry ->
                    AlpyTheme(darkTheme = false) {
                        Box(Modifier.fillMaxSize()) {
                            DesignComesLater(entry.toRoute<TabRoute.Planned>().title, Modifier.fillMaxSize())
                        }
                    }
                }
                composable<TabRoute.AreaWeather> { entry ->
                    val id = entry.toRoute<TabRoute.AreaWeather>().areaId
                    AlpyTheme(darkTheme = false) { AreaWeatherScreen(id, areaActions(id)) }
                }
                composable<TabRoute.AreaLifts> { entry ->
                    val id = entry.toRoute<TabRoute.AreaLifts>().areaId
                    AlpyTheme(darkTheme = false) { AreaLiftsScreen(id, areaActions(id)) }
                }
                composable<TabRoute.AreaPistes> { entry ->
                    val id = entry.toRoute<TabRoute.AreaPistes>().areaId
                    AlpyTheme(darkTheme = false) { AreaPistesScreen(id, areaActions(id)) }
                }
                composable<TabRoute.Area3d> { entry ->
                    val route = entry.toRoute<TabRoute.Area3d>()
                    AlpyTheme(darkTheme = false) {
                        Area3dScreen(route.areaId, route.sun, route.feature, areaActions(route.areaId), mapBridge)
                    }
                }
                composable<TabRoute.Profile> {
                    ProfileTab(
                        viewModel,
                        onEditTrip = onEditTrip,
                        onOpenResort = { openResort(it, source = "profile") },
                        onPlayGame = {
                            viewModel.track(PlannerEvents.gameOpened("profile"))
                            gameOpen = true
                        },
                    )
                }
                composable<TabRoute.ResortDetail>(
                    enterTransition = pushEnter,
                    popExitTransition = pushPopExit
                ) { entry ->
                    ResortDetailScreen(
                        viewModel,
                        entry.toRoute<TabRoute.ResortDetail>().resortId,
                        onBack = { nav.popBackStack() },
                        onOpenResort = { openResort(it, source = "similar") },
                        onOpenMap = ::openMap,
                        onOpenInsights = { nav.navigate(TabRoute.Insights(it)) },
                        onPlanTrip = {
                            viewModel.setTrip(Trip(it, LocalDate.now().plusDays(1), 1), source = "resort_detail")
                            selectTab(PlannerTab.BRIEF)
                        },
                    )
                }
                composable<TabRoute.Insights>(enterTransition = pushEnter, popExitTransition = pushPopExit) { entry ->
                    InsightsScreen(
                        viewModel,
                        entry.toRoute<TabRoute.Insights>().resortId,
                        onBack = { nav.popBackStack() }
                    )
                }
                composable<TabRoute.DayPlan>(enterTransition = pushEnter, popExitTransition = pushPopExit) { entry ->
                    val id = entry.toRoute<TabRoute.DayPlan>().resortId
                    DayPlanScreen(viewModel, id, onBack = { nav.popBackStack() }, onOpenMap = { openMap(id) })
                }
            }
            CompositionLocalProvider(LocalHazeState provides mainHaze) {
                val savedAt by viewModel.offlineSavedAt.collectAsStateWithLifecycle()
                OfflineBadge(
                    visible = !rememberOnline(),
                    savedAt = savedAt,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = navInset + 8.dp),
                )
                val inArea = currentEntry?.destination?.let { d ->
                    d.hasRoute<TabRoute.AreaPage>() || d.hasRoute<TabRoute.Planned>() ||
                        d.hasRoute<TabRoute.AreaWeather>() || d.hasRoute<TabRoute.AreaLifts>() ||
                        d.hasRoute<TabRoute.AreaPistes>() || d.hasRoute<TabRoute.Area3d>()
                } == true
                if (!inArea) {
                    AlpyTheme(darkTheme = false) {
                        AlpyNavigationBar(
                            selected = selectedTab.alpyTab,
                            onSelect = { selectTab(it.plannerTab) },
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }
                AlpyTheme(darkTheme = false) {
                    SnowRushOverlay(
                        mode = if (gameOpen) GameMode.FULL else GameMode.HIDDEN,
                        leaderboard = leaderboard,
                        sheetVisible = false,
                        bottomInset = navInset,
                        onExpand = {},
                        onBack = { gameOpen = false },
                        onClose = { gameOpen = false },
                        onRunEnd = { score, distance, animal ->
                            viewModel.track(PlannerEvents.gameRunEnded(score, distance, animal))
                        },
                    )
                }
            }
        }
    }
}

/** Screen names for analytics ("screen_view"): one branch per route. */
@Suppress("CyclomaticComplexMethod")
private fun screenName(destination: NavDestination): String? = when {
    destination.hasRoute<TabRoute.Brief>() -> "brief"
    destination.hasRoute<TabRoute.Resorts>() -> "resorts"
    destination.hasRoute<TabRoute.Map>() -> "map"
    destination.hasRoute<TabRoute.Profile>() -> "profile"
    destination.hasRoute<TabRoute.ResortDetail>() -> "resort_detail"
    destination.hasRoute<TabRoute.Insights>() -> "insights"
    destination.hasRoute<TabRoute.DayPlan>() -> "day_plan"
    destination.hasRoute<TabRoute.AreaPage>() -> "area_page"
    destination.hasRoute<TabRoute.AreaWeather>() -> "area_weather"
    destination.hasRoute<TabRoute.AreaLifts>() -> "area_lifts"
    destination.hasRoute<TabRoute.AreaPistes>() -> "area_pistes"
    destination.hasRoute<TabRoute.Area3d>() -> "area_3d"
    destination.hasRoute<TabRoute.Planned>() -> "planned"
    else -> null
}

/** How the Map tab opens: after the onboarding (first visit, or areas skipped) or as usual. */
enum class MapEntry { FIRST, SKIPPED, RETURNING }

private val PlannerTab.alpyTab: AlpyTab
    get() = when (this) {
        PlannerTab.BRIEF -> AlpyTab.HOME
        PlannerTab.MAP -> AlpyTab.MAP
        PlannerTab.RESORTS -> AlpyTab.RESORT
        PlannerTab.PROFILE -> AlpyTab.PROFILE
    }

private val AlpyTab.plannerTab: PlannerTab
    get() = when (this) {
        AlpyTab.HOME -> PlannerTab.BRIEF
        AlpyTab.MAP -> PlannerTab.MAP
        AlpyTab.RESORT -> PlannerTab.RESORTS
        AlpyTab.PROFILE -> PlannerTab.PROFILE
    }

private const val TAB_FADE_MILLIS = 220
private const val PUSH_MILLIS = 340
private const val PUSH_OFFSET_DIVISOR = 3

/** A detail screen glides in from the right over a third of the width and fades in. */
private val pushEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    slideInHorizontally(tween(PUSH_MILLIS, easing = FastOutSlowInEasing)) { it / PUSH_OFFSET_DIVISOR } +
        fadeIn(tween(PUSH_MILLIS))
}

/** Going back, it glides out to the right. */
private val pushPopExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    slideOutHorizontally(tween(PUSH_MILLIS, easing = FastOutSlowInEasing)) { it / PUSH_OFFSET_DIVISOR } +
        fadeOut(tween(PUSH_MILLIS))
}

@PreviewLightDarkGermanLocale
@Composable
private fun PlannerAppPreview() {
    PlannerPreview {
        PlannerApp(rememberNavController(), deepLink = null, viewModel = rememberPreviewViewModel())
    }
}
