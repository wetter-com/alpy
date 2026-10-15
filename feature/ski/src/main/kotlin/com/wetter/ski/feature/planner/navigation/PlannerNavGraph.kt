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
import androidx.compose.foundation.layout.fillMaxSize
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
import com.wetter.ski.core.host.ConsentState
import com.wetter.ski.core.host.SkiAnalytics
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
import com.wetter.ski.feature.planner.home.FloatingNavBar
import com.wetter.ski.feature.planner.home.bottomBarInset
import com.wetter.ski.feature.planner.insights.InsightsScreen
import com.wetter.ski.feature.planner.map.MapBridge
import com.wetter.ski.feature.planner.map.MapTab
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
import org.koin.compose.koinInject
import java.time.LocalDate

/**
 * Entry point of the ski planner. [deepLink] is [BriefNotifications.EXTRA_DESTINATION] from a tapped
 * notification; [onDeepLinkHandled] clears it so it is applied once.
 */
@Composable
fun PlannerApp(
    navController: NavHostController,
    deepLink: String?,
    onDeepLinkHandled: () -> Unit = {},
    viewModel: PlannerViewModel = koinViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    // decided once: later changes (e.g. "Restart set-up") navigate explicitly
    val start: PlannerRoute = remember { if (settings.onboardingDone) PlannerRoute.Main else PlannerRoute.Onboarding }

    LaunchedEffect(settings.onboardingDone) {
        val onOnboarding = navController.currentDestination?.hasRoute<PlannerRoute.Onboarding>() == true
        if (!settings.onboardingDone && !onOnboarding && navController.currentDestination != null) {
            navController.navigate(PlannerRoute.Onboarding) { popUpTo(0) { inclusive = true } }
        }
    }

    val consent: ConsentProvider = koinInject()
    val consentState by consent.state.collectAsStateWithLifecycle()
    PlannerTheme {
        // as in the wetter.com app: welcome and set-up first, then the PUR screen, then the app
        if (settings.onboardingDone) {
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
            composable<PlannerRoute.Main> {
                MainScreen(
                    viewModel,
                    deepLink,
                    onDeepLinkHandled,
                    onEditTrip = { navController.navigate(PlannerRoute.Onboarding) }
                )
            }
        }
    }
}

/** Main screen: one back stack per tab, the floating glass tab bar, and the shared 3D map. */
@Suppress("CyclomaticComplexMethod", "LongMethod")
@Composable
private fun MainScreen(
    viewModel: PlannerViewModel,
    deepLink: String?,
    onDeepLinkHandled: () -> Unit,
    onEditTrip: () -> Unit
) {
    val nav = rememberNavController()
    // the map's WebView is created on first use of the Map tab and then kept across tab switches
    val mapBridge = remember { MapBridge() }
    DisposableEffect(Unit) { onDispose { mapBridge.release() } }
    // withdrawing the map consent also drops the loaded map, so no more tiles are fetched from the third parties
    val consent: ConsentProvider = koinInject()
    val mapAllowed = consent.state.collectAsStateWithLifecycle().value.allows(ConsentPurpose.MAP_SERVICES)
    LaunchedEffect(mapAllowed) { if (!mapAllowed) mapBridge.release() }

    var briefOverride by rememberSaveable { mutableStateOf<BriefPhase?>(null) }
    // the selected tab follows the tab roots; screens pushed inside a tab (detail, insights) keep it
    var selectedTab by rememberSaveable { mutableStateOf(PlannerTab.BRIEF) }
    val currentEntry by nav.currentBackStackEntryAsState()
    val analytics: SkiAnalytics = koinInject()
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
        mapBridge.requestFocus(resortId)
        selectTab(PlannerTab.MAP)
    }

    LaunchedEffect(deepLink) {
        val link = deepLink ?: return@LaunchedEffect
        val widgetResort = PlannerWidgets.resortId(link)
        val widgetMap = PlannerWidgets.mapResortId(link)
        when {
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
    CompositionLocalProvider(LocalBottomBarInset provides bottomBarInset()) {
        Box(Modifier.fillMaxSize()) {
            NavHost(
                nav,
                startDestination = TabRoute.Brief,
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
                composable<TabRoute.Map> { MapTab(viewModel, mapBridge) }
                composable<TabRoute.Profile> {
                    ProfileTab(
                        viewModel,
                        onEditTrip = onEditTrip,
                        onOpenResort = { openResort(it, source = "profile") }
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
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = bottomBarInset() + 8.dp),
                )
                FloatingNavBar(selectedTab, ::selectTab, Modifier.align(Alignment.BottomCenter))
            }
        }
    }
}

/** Screen names for analytics ("screen_view"). */
private fun screenName(destination: NavDestination): String? = when {
    destination.hasRoute<TabRoute.Brief>() -> "brief"
    destination.hasRoute<TabRoute.Resorts>() -> "resorts"
    destination.hasRoute<TabRoute.Map>() -> "map"
    destination.hasRoute<TabRoute.Profile>() -> "profile"
    destination.hasRoute<TabRoute.ResortDetail>() -> "resort_detail"
    destination.hasRoute<TabRoute.Insights>() -> "insights"
    destination.hasRoute<TabRoute.DayPlan>() -> "day_plan"
    else -> null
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
