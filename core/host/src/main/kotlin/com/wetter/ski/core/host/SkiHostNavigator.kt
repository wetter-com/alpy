package com.wetter.ski.core.host

import android.net.Uri

/**
 * Replacement for `navigate` bridge events that leave the ski feature.
 * Navigation between the four ski screens is handled inside the feature's own nav graph.
 */
interface SkiHostNavigator {
    fun open(destination: HostDestination)
}

sealed interface HostDestination {
    /** `/livecams/{slug}-{id}` – the livecam player lives in the host app. */
    data class LivecamDetail(val id: String, val slug: String) : HostDestination

    /** Radar map for a ski area, formerly `nativeAppRadarUrl` in `helpers/urls/getRoute.ts`. */
    data class RadarMap(
        val lat: Double,
        val lng: Double,
        val label: String,
        val skiAreaId: String,
    ) : HostDestination {
        val url: String
            get() = "https://app.wttr.io/maps/radar/coordinates/$lat,$lng" +
                "/label/${Uri.encode(label)}/locationid/$skiAreaId/type/skiarea"
    }

    data class ExternalUrl(val url: String) : HostDestination
    data class Dial(val phoneNumber: String) : HostDestination
    data class Email(val address: String) : HostDestination
    data class Video(val id: String) : HostDestination
}
