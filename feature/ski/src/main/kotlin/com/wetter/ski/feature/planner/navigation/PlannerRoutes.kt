package com.wetter.ski.feature.planner.navigation

import kotlinx.serialization.Serializable

/** Outer routes: onboarding, then the main screen with the floating tab bar. */
sealed interface PlannerRoute {
    @Serializable data object Onboarding : PlannerRoute

    @Serializable data object Main : PlannerRoute

    /** Alpy onboarding (design/alpy onboarding): stories, privacy choices, favourite ski areas. */
    @Serializable data object AlpyOnboarding : PlannerRoute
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

    // inside a ski area (design/alpy part-1 to part-3): the in-area bar replaces the global one

    @Serializable data class AreaPage(val areaId: String) : TabRoute

    @Serializable data class AreaWeather(val areaId: String) : TabRoute

    @Serializable data class AreaLifts(val areaId: String) : TabRoute

    @Serializable data class AreaPistes(val areaId: String) : TabRoute

    /** [feature]: a lift (by name) or a piste (by id) to select on arrival. */
    @Serializable data class Area3d(
        val areaId: String,
        val sun: Boolean = false,
        val feature: String? = null
    ) : TabRoute

    /** A screen the design has not delivered yet (design/alpy PROGRESS.md "Planned"): "Design comes later". */
    @Serializable data class Planned(val title: String) : TabRoute
}

enum class PlannerTab { BRIEF, RESORTS, MAP, PROFILE }
