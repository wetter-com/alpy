package com.wetter.ski.feature.alpy.area

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wetter.ski.feature.alpy.components.AreaNavigationBar
import com.wetter.ski.feature.alpy.components.AreaTab
import com.wetter.ski.feature.alpy.theme.AlpyStatusBar
import com.wetter.ski.feature.alpy.theme.AlpyTheme

/** A screen inside a ski area with the in-area bar at the bottom ([selected] null on the area overview). */
@Composable
fun AreaScaffold(
    areaName: String,
    selected: AreaTab?,
    actions: AreaActions,
    content: @Composable () -> Unit,
) {
    // the tabs have a light top bar; the area page sets its own over the hero photo
    if (selected != null) AlpyStatusBar()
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
