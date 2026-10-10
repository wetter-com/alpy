package com.wetter.ski.feature.planner.navigation

import kotlinx.serialization.Serializable

/** Outer routes: onboarding, then the main screen with the floating tab bar. */
sealed interface PlannerRoute {
    @Serializable data object Onboarding : PlannerRoute

    @Serializable data object Main : PlannerRoute
}

/** Routes inside the main screen. Each tab keeps its own back stack. */
sealed interface TabRoute {
    @Serializable data object Brief : TabRoute

    @Serializable data object Resorts : TabRoute

    @Serializable data object Map : TabRoute

    @Serializable data object Profile : TabRoute

    @Serializable data class ResortDetail(val resortId: String) : TabRoute

    @Serializable data class Insights(val resortId: String) : TabRoute

    @Serializable data class DayPlan(val resortId: String) : TabRoute
}

enum class PlannerTab { BRIEF, RESORTS, MAP, PROFILE }
