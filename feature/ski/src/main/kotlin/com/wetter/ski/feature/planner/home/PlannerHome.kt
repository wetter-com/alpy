package com.wetter.ski.feature.planner.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.brief.BriefTab
import com.wetter.ski.feature.planner.designsystem.IllustratedBackground
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PlannerIcons
import com.wetter.ski.feature.planner.map.MapTab
import com.wetter.ski.feature.planner.navigation.PlannerRoute
import com.wetter.ski.feature.planner.profile.ProfileTab
import com.wetter.ski.feature.planner.resorts.ResortsTab

private data class Tab(val key: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(PlannerRoute.TAB_BRIEF, "Brief", PlannerIcons.Brief),
    Tab(PlannerRoute.TAB_RESORTS, "Resorts", PlannerIcons.Resorts),
    Tab(PlannerRoute.TAB_MAP, "Map", PlannerIcons.Map),
    Tab(PlannerRoute.TAB_PROFILE, "Profile", PlannerIcons.Profile),
)

/** Bottom navigation of the moodboard: Brief · Resorts · Map · Profile. */
@Composable
fun PlannerHome(
    viewModel: PlannerViewModel,
    initialTab: String,
    navigate: (PlannerRoute) -> Unit,
) {
    var tab by rememberSaveable { mutableStateOf(initialTab) }
    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            NavigationBar(containerColor = Color(0xF7FFFFFF)) {
                tabs.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t.key, onClick = { tab = t.key },
                        icon = { Icon(t.icon, t.label) }, label = { Text(t.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PlannerColors.primary, selectedTextColor = PlannerColors.primary,
                            indicatorColor = PlannerColors.primaryContainer, unselectedIconColor = PlannerColors.inkMuted, unselectedTextColor = PlannerColors.inkMuted,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        IllustratedBackground(Modifier.padding(bottom = padding.calculateBottomPadding()), showMountains = tab != PlannerRoute.TAB_MAP) {
            Box(Modifier.fillMaxSize()) {
                when (tab) {
                    PlannerRoute.TAB_BRIEF -> BriefTab(
                        viewModel,
                        onOpenResort = { navigate(PlannerRoute.ResortDetail(it)) },
                        onOpenEveningBrief = { navigate(PlannerRoute.EveningBrief(it)) },
                        onOpenMorningUpdate = { navigate(PlannerRoute.MorningUpdate(it)) },
                        onOpenDayPlan = { navigate(PlannerRoute.DayPlan(it)) },
                        onOpenInsights = { navigate(PlannerRoute.Insights(it)) },
                        onSetUpTrip = { navigate(PlannerRoute.Onboarding) },
                    )
                    PlannerRoute.TAB_RESORTS -> ResortsTab(viewModel, onOpenResort = { navigate(PlannerRoute.ResortDetail(it)) }, onOpenMap = { tab = PlannerRoute.TAB_MAP })
                    PlannerRoute.TAB_MAP -> MapTab(viewModel, focusResortId = null)
                    PlannerRoute.TAB_PROFILE -> ProfileTab(viewModel, onEditTrip = { navigate(PlannerRoute.Onboarding) }, onOpenResort = { navigate(PlannerRoute.ResortDetail(it)) })
                }
            }
        }
    }
}
