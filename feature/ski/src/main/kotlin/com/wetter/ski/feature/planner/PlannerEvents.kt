package com.wetter.ski.feature.planner

import com.wetter.ski.core.host.SkiEvent

/**
 * The app's analytics events (Firebase; a few also go to Braze): the moments that tell whether the Alpy screens
 * work for people. Screen views are tracked separately by the navigation.
 */
@Suppress("TooManyFunctions") // the catalogue of all events, one function each
object PlannerEvents {
    const val PROPERTY_LANGUAGE = "app_language"

    fun resortOpened(resortId: String, live: Boolean, source: String) =
        SkiEvent("resort_open", mapOf("resort_id" to resortId, "live" to live, "source" to source))

    fun favouriteChanged(resortId: String, favourite: Boolean) =
        SkiEvent("resort_favourite", mapOf("resort_id" to resortId, "favourite" to favourite))

    fun mapOpened(area: String?, resortId: String?) = SkiEvent(
        "map_open",
        mapOf("area" to area, "resort_id" to resortId)
    )

    /** An alpy:// link from a Braze push or in-app message was opened. */
    fun linkOpened(target: String) = SkiEvent("link_open", mapOf("target" to target))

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

    /** Snow Rush opened: from the onboarding sheet, a link or the Profile. */
    fun gameOpened(source: String) = SkiEvent("game_open", mapOf("source" to source))

    /** Home: today or tomorrow. */
    fun homeDay(day: String) = SkiEvent("home_day", mapOf("day" to day))

    /** The stay was changed in the place switcher (Home or Settings). */
    fun stayChanged() = SkiEvent("stay_change")

    /** The brief's picture went to Android's share menu. */
    fun briefShared() = SkiEvent("brief_share")

    /** A push was turned on or off in Settings. */
    fun notificationChanged(notification: String, on: Boolean) =
        SkiEvent("notification_change", mapOf("notification" to notification, "on" to on))

    /** The official piste map: opened, downloaded or shared. */
    fun pisteMap(resortId: String, action: String) =
        SkiEvent("piste_map", mapOf("resort_id" to resortId, "action" to action))

    /** A Snow Rush run ended (the game's onRunEnd). */
    fun gameRunEnded(score: Int, distance: Int, animal: String) =
        SkiEvent("game_run_end", mapOf("score" to score, "distance" to distance, "animal" to animal))
}
