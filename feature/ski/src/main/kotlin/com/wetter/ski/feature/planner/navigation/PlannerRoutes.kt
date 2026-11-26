package com.wetter.ski.feature.planner.navigation

import kotlinx.serialization.Serializable

/** Outer routes: the Alpy onboarding, then the main screen with the tab bar. */
sealed interface PlannerRoute {
    @Serializable data object Main : PlannerRoute

    /** Alpy onboarding (design/alpy onboarding): stories, privacy choices, Snow Rush, favourite ski areas. */
    @Serializable data object AlpyOnboarding : PlannerRoute
}

/**
 * Routes inside the main screen: the four global tabs, the brief and Settings, the ski area with its in-area tabs
 * and piste map (design/alpy, all 31 screens), and [Planned] for the pages the design has not delivered yet.
 */
sealed interface TabRoute {
    /** Home, the start tab (design/alpy parts 4 to 6, part-8 `offseason-home`). */
    @Serializable data object Home : TabRoute

    @Serializable data object Map : TabRoute

    /** Ski areas (part-7 `resorts`). */
    @Serializable data object SkiAreas : TabRoute

    /** Profile (part-7 `profile`). */
    @Serializable data object Profile : TabRoute

    // pushed over the tabs, without the navigation bar

    /** Your ski brief (part-4 `brief`), with its share sheet. */
    @Serializable data object Brief : TabRoute

    /** Settings (part-7 `settings`), from the Profile's gear. */
    @Serializable data object Settings : TabRoute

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

    /** The resort's official piste map (part-1 `pisteplan`). */
    @Serializable data class PistePlan(val areaId: String) : TabRoute

    /** A page the design has not delivered (the live cam viewer, Units, Data sources, About): "To be continued…". */
    @Serializable data class Planned(val title: String) : TabRoute
}
