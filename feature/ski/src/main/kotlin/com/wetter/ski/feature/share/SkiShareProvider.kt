package com.wetter.ski.feature.share

import android.content.Context
import androidx.core.content.FileProvider

/**
 * Shares files the ski screens make (the brief's picture) with other apps. Its own class, so its manifest entry never
 * collides with a `FileProvider` of the host app; only the cache folder [FOLDER] is exposed
 * (`res/xml/ski_share_paths`).
 */
class SkiShareProvider : FileProvider() {
    companion object {
        const val FOLDER = "ski_share"

        fun authority(context: Context): String = "${context.packageName}.ski.share"
    }
}
