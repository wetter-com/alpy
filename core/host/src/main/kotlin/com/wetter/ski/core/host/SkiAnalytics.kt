package com.wetter.ski.core.host

/**
 * Replacement for the GTM `pagetrack` dataLayer pushes (`helpers/dataLayer.ts`).
 * The host app forwards these to its own analytics stack.
 */
interface SkiAnalytics {
    fun trackPage(track: SkiPageTrack)
    fun trackOverlay(overlayType: String, open: Boolean)

    /** A screen became visible, e.g. "brief", "resort_detail". */
    fun trackScreen(screen: String) {}

    /** A user action worth measuring (see the planner's `PlannerEvents`). Only sent with the analytics consent. */
    fun trackEvent(event: SkiEvent) {}

    /** Describes the user for all later events, e.g. "app_theme" = "dark". */
    fun setUserProperty(name: String, value: String?) {}
}

/**
 * An analytics event: [name] in snake_case (max. 40 characters, Firebase rules), [params] with short string, number or
 * boolean values; no personal data (no free text the user typed, no exact location).
 */
data class SkiEvent(val name: String, val params: Map<String, Any?> = emptyMap())

data class SkiPageTrack(
    val pageTypeDetail: PageTypeDetail,
    val pageName: String,
    val pageCity: String? = null,
    val pageId: String? = null,
    val pageCountry: String? = null,
) {
    val pageType: String = "ski_areas"

    enum class PageTypeDetail(val value: String) {
        LIST("overview"),
        DETAIL("location_overview"),
        WEATHER("location_weather"),
        SLOPES_AND_LIFTS("location_lifts"),
    }
}

object SkiOverlayType {
    const val FILTER = "ski_filter"
    const val LIVECAM = "ski_livecam"
}
