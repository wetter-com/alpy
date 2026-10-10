package com.wetter.ski.feature.planner.home

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PlannerIcons
import com.wetter.ski.feature.planner.designsystem.glass
import com.wetter.ski.feature.planner.navigation.PlannerTab

private data class TabItem(val tab: PlannerTab, val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

private val items = listOf(
    TabItem(PlannerTab.BRIEF, "Brief", PlannerIcons.Brief, Icons.Filled.Description),
    TabItem(PlannerTab.RESORTS, "Resorts", PlannerIcons.Resorts, Icons.Filled.Landscape),
    TabItem(PlannerTab.MAP, "Map", PlannerIcons.Map, Icons.Filled.Map),
    TabItem(PlannerTab.PROFILE, "Profile", PlannerIcons.Profile, Icons.Filled.Person),
)

/** Height the floating bar occupies above the system navigation bar, plus its margin. */
val FloatingBarHeight = 96.dp

/** The moodboard's floating glass navigation: Brief · Resorts · Map · Profile. */
@Composable
fun FloatingNavBar(selected: PlannerTab, onSelect: (PlannerTab) -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(30.dp)
    Row(
        modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp).fillMaxWidth().height(76.dp)
            .shadow(
                18.dp,
                shape,
                ambientColor = PlannerColors.barShadowAmbient,
                spotColor = PlannerColors.barShadowSpot
            )
            .glass(shape, tint = Color.White.copy(alpha = 0.62f))
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items.forEach { item ->
            val isSelected = item.tab == selected
            Column(
                Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(24.dp))
                    .background(if (isSelected) PlannerColors.ink.copy(alpha = 0.08f) else Color.Transparent)
                    // read as "Brief, tab, selected" (the label below names it, so the icon has no description)
                    .selectable(
                        isSelected,
                        remember {
                            MutableInteractionSource()
                        },
                        indication = null,
                        role = Role.Tab
                    ) { onSelect(item.tab) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    if (isSelected) item.selectedIcon else item.icon,
                    null,
                    tint = if (isSelected) PlannerColors.ink else PlannerColors.inkMuted,
                    modifier = Modifier.size(25.dp)
                )
                Text(
                    item.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                    color = if (isSelected) PlannerColors.ink else PlannerColors.inkMuted,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
        }
    }
}

@Composable
fun bottomBarInset() = FloatingBarHeight + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
