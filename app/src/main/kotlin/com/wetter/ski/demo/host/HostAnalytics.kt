package com.wetter.ski.demo.host

import com.wetter.ski.core.host.SkiAnalytics
import com.wetter.ski.core.host.SkiEvent
import com.wetter.ski.core.host.SkiPageTrack

/** Screens and events to every tracker of the app (Firebase Analytics, Braze); each one checks its own consent. */
class HostAnalytics(private val trackers: List<SkiAnalytics>) : SkiAnalytics {
    override fun trackPage(track: SkiPageTrack) = trackers.forEach { it.trackPage(track) }

    override fun trackOverlay(overlayType: String, open: Boolean) =
        trackers.forEach { it.trackOverlay(overlayType, open) }

    override fun trackScreen(screen: String) = trackers.forEach { it.trackScreen(screen) }

    override fun trackEvent(event: SkiEvent) = trackers.forEach { it.trackEvent(event) }

    override fun setUserProperty(name: String, value: String?) = trackers.forEach { it.setUserProperty(name, value) }
}
