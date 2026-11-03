package com.wetter.ski.feature.alpy.area

import com.wetter.ski.feature.alpy.components.AreaTab

/** What the screens of a ski area can open; the navigation graph implements it. */
data class AreaActions(
    val onBack: () -> Unit,
    val onHome: () -> Unit,
    val onTab: (AreaTab) -> Unit,
    /** A lift or piste on the area's 3D map; null opens the map at the area. */
    val onShowOn3d: (String?) -> Unit,
    /** Tomorrow's brief (planned screen). */
    val onOpenBrief: () -> Unit = {},
    /** The full-screen live cam viewer (planned screen). */
    val onWebcam: () -> Unit = {},
)
