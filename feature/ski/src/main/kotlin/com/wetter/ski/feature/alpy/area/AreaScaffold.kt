package com.wetter.ski.feature.alpy.area

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wetter.ski.feature.alpy.components.AreaNavigationBar
import com.wetter.ski.feature.alpy.components.AreaTab
import com.wetter.ski.feature.alpy.theme.AlpyTheme

/** A screen inside a ski area with the in-area bar at the bottom ([selected] null on the area overview). */
@Composable
fun AreaScaffold(
    areaName: String,
    selected: AreaTab?,
    actions: AreaActions,
    content: @Composable () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        content()
        AlpyTheme(darkTheme = false) {
            AreaNavigationBar(
                areaName = areaName,
                selected = selected,
                onHome = actions.onHome,
                onSelect = { if (it != selected) actions.onTab(it) },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

/** The 3D map tab: the area's 3D map ([map], the existing MapLibre map) with the in-area bar. */
@Suppress("UnusedParameter") // sun: the sun and shade layer comes with the sun3d build
@Composable
fun Area3dScreen(areaId: String, sun: Boolean, actions: AreaActions, map: @Composable () -> Unit) {
    AreaScaffold(areaName = areaId, selected = AreaTab.MAP_3D, actions = actions) { map() }
}
