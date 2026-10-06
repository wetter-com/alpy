package com.wetter.ski.feature.planner.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.brief.DayPlanScreen
import com.wetter.ski.feature.planner.brief.EveningBriefScreen
import com.wetter.ski.feature.planner.brief.MorningUpdateScreen
import com.wetter.ski.feature.planner.data.Trip
import com.wetter.ski.feature.planner.designsystem.PlannerTheme
import com.wetter.ski.feature.planner.detail.ResortDetailScreen
import com.wetter.ski.feature.planner.home.PlannerHome
import com.wetter.ski.feature.planner.insights.InsightsScreen
import com.wetter.ski.feature.planner.map.MapTab
import com.wetter.ski.feature.planner.notify.BriefNotifications
import com.wetter.ski.feature.planner.onboarding.OnboardingScreen
import java.time.LocalDate
import org.koin.androidx.compose.koinViewModel

/**
 * Entry point of the ski planner. [deepLink] is [BriefNotifications.EXTRA_DESTINATION] from a tapped notification.
 */
@Composable
fun PlannerApp(navController: NavHostController, deepLink: String?, viewModel: PlannerViewModel = koinViewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val start: PlannerRoute = if (settings.onboardingDone) PlannerRoute.Home() else PlannerRoute.Onboarding
    val go: (PlannerRoute) -> Unit = { navController.navigate(it) }

    LaunchedEffect(deepLink, settings.onboardingDone) {
        if (!settings.onboardingDone || deepLink == null) return@LaunchedEffect
        val resortId = viewModel.tripResort().id
        when (deepLink) {
            BriefNotifications.DESTINATION_EVENING -> go(PlannerRoute.EveningBrief(resortId))
            BriefNotifications.DESTINATION_MORNING -> go(PlannerRoute.MorningUpdate(resortId))
        }
    }

    PlannerTheme {
        NavHost(navController, startDestination = start) {
            composable<PlannerRoute.Onboarding> {
                OnboardingScreen(viewModel, onFinished = {
                    navController.navigate(PlannerRoute.Home()) { popUpTo(0) { inclusive = true } }
                })
            }
            composable<PlannerRoute.Home> { entry ->
                PlannerHome(viewModel, entry.toRoute<PlannerRoute.Home>().tab, go)
            }
            composable<PlannerRoute.ResortDetail> { entry ->
                ResortDetailScreen(
                    viewModel, entry.toRoute<PlannerRoute.ResortDetail>().resortId, onBack = { navController.popBackStack() },
                    onOpenResort = { go(PlannerRoute.ResortDetail(it)) }, onOpenMap = { go(PlannerRoute.Map(it)) },
                    onOpenInsights = { go(PlannerRoute.Insights(it)) },
                    onPlanTrip = { viewModel.setTrip(Trip(it, LocalDate.now().plusDays(1), 1)); navController.navigate(PlannerRoute.Home()) { popUpTo(0) { inclusive = true } } },
                )
            }
            composable<PlannerRoute.EveningBrief> { entry ->
                val id = entry.toRoute<PlannerRoute.EveningBrief>().resortId
                EveningBriefScreen(viewModel, id, onBack = { navController.popBackStack() }, onOpenDayPlan = { go(PlannerRoute.DayPlan(id)) },
                    onOpenInsights = { go(PlannerRoute.Insights(id)) }, onOpenMap = { go(PlannerRoute.Map(id)) })
            }
            composable<PlannerRoute.MorningUpdate> { entry ->
                val id = entry.toRoute<PlannerRoute.MorningUpdate>().resortId
                MorningUpdateScreen(viewModel, id, onBack = { navController.popBackStack() }, onOpenDayPlan = { go(PlannerRoute.DayPlan(id)) })
            }
            composable<PlannerRoute.DayPlan> { entry ->
                val id = entry.toRoute<PlannerRoute.DayPlan>().resortId
                DayPlanScreen(viewModel, id, onBack = { navController.popBackStack() }, onOpenMap = { go(PlannerRoute.Map(id)) })
            }
            composable<PlannerRoute.Insights> { entry ->
                InsightsScreen(viewModel, entry.toRoute<PlannerRoute.Insights>().resortId, onBack = { navController.popBackStack() })
            }
            composable<PlannerRoute.Map> { entry ->
                MapTab(viewModel, focusResortId = entry.toRoute<PlannerRoute.Map>().resortId, onBack = { navController.popBackStack() })
            }
        }
    }
}
