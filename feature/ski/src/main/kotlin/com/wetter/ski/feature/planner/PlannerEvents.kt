package com.wetter.ski.feature.planner

import com.wetter.ski.core.host.SkiEvent

/**
 * The planner's analytics events: the moments that tell whether the app works for people (set-up finished, trip
 * planned, brief opened, resort chosen, map used). Screen views are tracked separately by the navigation.
 */
@Suppress("TooManyFunctions") // the catalogue of all planner events, one function each
object PlannerEvents {
    const val PROPERTY_THEME = "app_theme"
    const val PROPERTY_LANGUAGE = "app_language"

    fun onboardingStarted() = SkiEvent("onboarding_start")

    fun onboardingCompleted(resortId: String?, days: Int?, groupSize: Int?, notifications: Boolean) = SkiEvent(
        "onboarding_complete",
        mapOf("resort_id" to resortId, "ski_days" to days, "group_size" to groupSize, "notifications" to notifications),
    )

    /** "No trip yet, just show me snow". */
    fun onboardingSkipped() = SkiEvent("onboarding_skip")

    fun tripPlanned(resortId: String, days: Int, startsInDays: Long, source: String) = SkiEvent(
        "trip_planned",
        mapOf("resort_id" to resortId, "ski_days" to days, "starts_in_days" to startsInDays, "source" to source),
    )

    fun resortOpened(resortId: String, live: Boolean, source: String) =
        SkiEvent("resort_open", mapOf("resort_id" to resortId, "live" to live, "source" to source))

    fun favouriteChanged(resortId: String, favourite: Boolean) =
        SkiEvent("resort_favourite", mapOf("resort_id" to resortId, "favourite" to favourite))

    /** Ski-area search: only how it was used, never the text typed. */
    fun skiAreaPicked(resortId: String, live: Boolean, fromNearby: Boolean) = SkiEvent(
        "ski_area_pick",
        mapOf("resort_id" to resortId, "live" to live, "source" to if (fromNearby) "nearby" else "search"),
    )

    fun locationPermission(granted: Boolean) = SkiEvent("location_permission", mapOf("granted" to granted))

    fun notificationPermission(granted: Boolean) = SkiEvent("notification_permission", mapOf("granted" to granted))

    /** "evening", "morning" or "trip_day". */
    fun briefOpened(phase: String, fromNotification: Boolean) =
        SkiEvent("brief_open", mapOf("phase" to phase, "from_notification" to fromNotification))

    fun dayPlanOpened(resortId: String) = SkiEvent("day_plan_open", mapOf("resort_id" to resortId))

    fun filtersApplied(count: Int, sort: String) = SkiEvent("resort_filter", mapOf("filters" to count, "sort" to sort))

    fun mapOpened(area: String?, resortId: String?) = SkiEvent(
        "map_open",
        mapOf("area" to area, "resort_id" to resortId)
    )

    fun mapStyleChanged(style: String) = SkiEvent("map_style", mapOf("style" to style))

    fun mapLayerChanged(layer: String, on: Boolean) = SkiEvent("map_layer", mapOf("layer" to layer, "on" to on))

    fun livecamOpened(area: String?) = SkiEvent("livecam_open", mapOf("area" to area))

    /** A home-screen widget was added and set up ("map"). */
    fun widgetAdded(kind: String) = SkiEvent("widget_add", mapOf("kind" to kind))

    fun alertsChanged(powder: Boolean, safety: Boolean) =
        SkiEvent("alerts_settings", mapOf("powder" to powder, "safety" to safety))

    /** A conditions card was tapped: `best_day`, `livecam`. */
    fun conditionsOpened(card: String, resortId: String) =
        SkiEvent("conditions_open", mapOf("card" to card, "resort_id" to resortId))

    /** The camera rides along a lift or piste. */
    fun rideStarted(kind: String) = SkiEvent("map_ride", mapOf("kind" to kind))

    /** An alpy:// link from a Braze push or in-app message was opened. */
    fun linkOpened(target: String) = SkiEvent("link_open", mapOf("target" to target))

    // ---- Alpy screens (design/alpy)

    /** Privacy sheet of the onboarding: accepted or denied (sent only if analytics is allowed in the end). */
    fun privacyChoice(accepted: Boolean) = SkiEvent("privacy_choice", mapOf("accepted" to accepted))

    fun alpyOnboardingCompleted(favourites: Int, skipped: Boolean) =
        SkiEvent("onboarding_complete", mapOf("favourites" to favourites, "skipped" to skipped))

    /** Map tab: today or tomorrow. */
    fun mapDay(day: String) = SkiEvent("map_day", mapOf("day" to day))

    /** A score marker on the map was tapped. */
    fun mapMarker(resortId: String, top: Boolean) = SkiEvent("map_marker", mapOf("resort_id" to resortId, "top" to top))

    /** In-area bar: Weather, Lifts, Pistes, 3D map. */
    fun areaTab(resortId: String, tab: String) = SkiEvent("area_tab", mapOf("resort_id" to resortId, "tab" to tab))

    /** The ski brief was turned on from a ski area (part-3). */
    fun briefActivated(resortId: String) = SkiEvent("brief_activate", mapOf("resort_id" to resortId))

    fun areaShared(resortId: String) = SkiEvent("area_share", mapOf("resort_id" to resortId))

    /** Snow Rush opened: from the onboarding sheet, Profile or a link. */
    fun gameOpened(source: String) = SkiEvent("game_open", mapOf("source" to source))

    /** A Snow Rush run ended (the game's onRunEnd). */
    fun gameRunEnded(score: Int, distance: Int, animal: String) =
        SkiEvent("game_run_end", mapOf("score" to score, "distance" to distance, "animal" to animal))
}
