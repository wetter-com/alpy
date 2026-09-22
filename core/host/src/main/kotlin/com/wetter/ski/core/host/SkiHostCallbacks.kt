package com.wetter.ski.core.host

/** Replacement for the `skiArea:data` bridge event. */
interface SkiHostCallbacks {
    fun onSkiAreaLoaded(id: String, isSponsored: Boolean)
}
