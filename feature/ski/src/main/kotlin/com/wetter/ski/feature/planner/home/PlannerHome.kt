package com.wetter.ski.feature.planner.home

import androidx.annotation.StringRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PlannerIcons
import com.wetter.ski.feature.planner.designsystem.glass
import com.wetter.ski.feature.planner.navigation.PlannerTab
import com.wetter.ski.feature.planner.preview.PlannerPreview

private data class TabItem(
    val tab: PlannerTab,
    @param:StringRes val label: Int,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
)

private val items = listOf(
    TabItem(PlannerTab.BRIEF, R.string.ski_planner_core_tab_brief, PlannerIcons.Brief, Icons.Filled.Description),
    TabItem(PlannerTab.RESORTS, R.string.ski_planner_core_tab_resorts, PlannerIcons.Resorts, Icons.Filled.Landscape),
    TabItem(PlannerTab.MAP, R.string.ski_planner_core_tab_map, PlannerIcons.Map, Icons.Filled.Map),
    TabItem(PlannerTab.PROFILE, R.string.ski_planner_core_tab_profile, PlannerIcons.Profile, Icons.Filled.Person),
)

/** Height the floating bar occupies above the system navigation bar, plus its margin. */
val FloatingBarHeight = 96.dp

/**
 * The moodboard's floating glass navigation: Brief · Resorts · Map · Profile. One highlight pill springs to the
 * selected tab, and the selected icon pops a little.
 */
@Composable
fun FloatingNavBar(selected: PlannerTab, onSelect: (PlannerTab) -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(30.dp)
    BoxWithConstraints(
        modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp).fillMaxWidth().height(76.dp)
            .shadow(
                18.dp,
                shape,
                ambientColor = PlannerColors.barShadowAmbient,
                spotColor = PlannerColors.barShadowSpot
            )
            .glass(shape, tint = PlannerColors.glass.copy(alpha = 0.62f))
            .padding(6.dp),
    ) {
        val gap = 4.dp
        val itemWidth = (maxWidth - gap * (items.size - 1)) / items.size
        val selectedIndex = items.indexOfFirst { it.tab == selected }.coerceAtLeast(0)
        val pillOffset by animateDpAsState(
            targetValue = (itemWidth + gap) * selectedIndex,
            animationSpec = spring(dampingRatio = PILL_DAMPING, stiffness = Spring.StiffnessMediumLow),
            label = "tab-pill",
        )
        Box(
            Modifier.offset { IntOffset(pillOffset.roundToPx(), 0) }.width(itemWidth).fillMaxHeight()
                .clip(RoundedCornerShape(24.dp)).background(PlannerColors.ink.copy(alpha = PILL_ALPHA)),
        )
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            items.forEach { item -> TabItem(item, isSelected = item.tab == selected, onSelect = onSelect) }
        }
    }
}

@Composable
private fun RowScope.TabItem(item: TabItem, isSelected: Boolean, onSelect: (PlannerTab) -> Unit) {
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected) SELECTED_ICON_SCALE else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "tab-icon",
    )
    Column(
        Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(24.dp))
            // read as "Brief, tab, selected" (the label below names it, so the icon has no description)
            .selectable(isSelected, remember { MutableInteractionSource() }, indication = null, role = Role.Tab) {
                onSelect(item.tab)
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            if (isSelected) item.selectedIcon else item.icon,
            null,
            tint = if (isSelected) PlannerColors.ink else PlannerColors.inkMuted,
            modifier = Modifier.size(25.dp).graphicsLayer {
                scaleX = iconScale
                scaleY = iconScale
            },
        )
        Text(
            stringResource(item.label),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (isSelected) PlannerColors.ink else PlannerColors.inkMuted,
            modifier = Modifier.padding(top = 3.dp),
        )
    }
}

private const val PILL_DAMPING = 0.72f
private const val PILL_ALPHA = 0.08f
private const val SELECTED_ICON_SCALE = 1.12f

@Composable
fun bottomBarInset() = FloatingBarHeight + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

@PreviewLightDark
@Composable
private fun FloatingNavBarPreview() {
    PlannerPreview {
        Column {
            FloatingNavBar(selected = PlannerTab.BRIEF, onSelect = {})
            FloatingNavBar(selected = PlannerTab.MAP, onSelect = {})
        }
    }
}
