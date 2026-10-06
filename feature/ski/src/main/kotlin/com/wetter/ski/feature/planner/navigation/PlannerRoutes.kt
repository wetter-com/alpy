package com.wetter.ski.feature.planner.navigation

import kotlinx.serialization.Serializable

/** Type-safe routes of the ski planner. */
sealed interface PlannerRoute {
    @Serializable data object Onboarding : PlannerRoute
    @Serializable data class Home(val tab: String = TAB_BRIEF) : PlannerRoute
    @Serializable data class ResortDetail(val resortId: String) : PlannerRoute
    @Serializable data class EveningBrief(val resortId: String) : PlannerRoute
    @Serializable data class MorningUpdate(val resortId: String) : PlannerRoute
    @Serializable data class DayPlan(val resortId: String) : PlannerRoute
    @Serializable data class Insights(val resortId: String) : PlannerRoute
    @Serializable data class Map(val resortId: String) : PlannerRoute

    companion object {
        const val TAB_BRIEF = "brief"
        const val TAB_RESORTS = "resorts"
        const val TAB_MAP = "map"
        const val TAB_PROFILE = "profile"
    }
}
