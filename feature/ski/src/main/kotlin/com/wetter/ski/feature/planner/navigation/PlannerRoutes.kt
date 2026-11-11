package com.wetter.ski.feature.planner.navigation

import kotlinx.serialization.Serializable

/** Outer routes: the Alpy onboarding, then the main screen with the tab bar. */
sealed interface PlannerRoute {
    @Serializable data object Main : PlannerRoute

    /** Alpy onboarding (design/alpy onboarding): stories, privacy choices, Snow Rush, favourite ski areas. */
    @Serializable data object AlpyOnboarding : PlannerRoute
}

/**
 * Routes inside the main screen: the four global tabs, the ski area with its in-area tabs (design/alpy part-1 to
 * part-3), and [Planned] for every screen the design has not delivered yet.
 */
sealed interface TabRoute {
    /** Home (design/alpy rows 4 to 6): not designed yet. */
    @Serializable data object Home : TabRoute

    @Serializable data object Map : TabRoute

    /** Resort (row 7): not designed yet. */
    @Serializable data object Resort : TabRoute

    /** Profile (row 7): not designed yet. */
    @Serializable data object Profile : TabRoute

    // inside a ski area: the in-area bar replaces the global one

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

    /** A screen the design has not delivered yet (design/alpy PROGRESS.md "Planned"): "Coming soon". */
    @Serializable data class Planned(val title: String) : TabRoute
}
