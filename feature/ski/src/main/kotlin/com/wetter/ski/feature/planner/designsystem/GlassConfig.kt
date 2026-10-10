package com.wetter.ski.feature.planner.designsystem

/** Global switch for the backdrop blur (debug builds can turn it off with `--ez noBlur true`). */
object GlassConfig {
    @Volatile var blurEnabled: Boolean = true
}
