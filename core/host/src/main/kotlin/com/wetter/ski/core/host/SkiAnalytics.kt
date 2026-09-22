package com.wetter.ski.core.host

/**
 * Replacement for the GTM `pagetrack` dataLayer pushes (`helpers/dataLayer.ts`).
 * The host app forwards these to its own analytics stack.
 */
interface SkiAnalytics {
    fun trackPage(track: SkiPageTrack)
    fun trackOverlay(overlayType: String, open: Boolean)
}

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
