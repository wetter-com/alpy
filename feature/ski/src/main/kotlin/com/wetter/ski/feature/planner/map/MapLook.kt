package com.wetter.ski.feature.planner.map

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.plannerSwitchColors
import com.wetter.ski.feature.planner.designsystem.snowfall
import com.wetter.ski.feature.planner.preview.PlannerPreview

/** The 3D map's look, remembered in the settings: snow-covered winter imagery and snow falling over the map. */
data class MapLook(val snowfall: Boolean, val winter: Boolean)

/**
 * "Your 3D map": the two look options as a highlighted card (in the Profile and at the end of the set-up). The
 * same switches are in the map's layers sheet.
 */
@Composable
fun MapLookCard(
    look: MapLook,
    onSnowfall: (Boolean) -> Unit,
    onWinterLook: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    showIntro: Boolean = true,
) {
    PlannerCard(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // a little snow falls inside the badge while snowfall is on
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(PlannerColors.primary)
                    .then(if (look.snowfall) Modifier.snowfall(flakes = 10, maxRadius = 1.6.dp) else Modifier),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Outlined.AcUnit, null, tint = PlannerColors.onPrimary, modifier = Modifier.size(22.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.ski_planner_map_look_title), style = MaterialTheme.typography.titleLarge)
                if (showIntro) {
                    Text(
                        stringResource(R.string.ski_planner_map_look_text),
                        style = MaterialTheme.typography.bodySmall,
                        color = PlannerColors.inkMuted,
                    )
                }
            }
        }
        Spacer(Modifier.padding(top = 10.dp))
        LookRow(
            Icons.Outlined.Landscape,
            stringResource(R.string.ski_planner_map_layer_winter),
            stringResource(R.string.ski_planner_map_winter_subtitle),
            checked = look.winter,
            onChange = onWinterLook,
        )
        HorizontalDivider(color = PlannerColors.outline)
        LookRow(
            Icons.Outlined.AcUnit,
            stringResource(R.string.ski_planner_map_layer_snowfall),
            stringResource(R.string.ski_planner_map_snowfall_subtitle),
            checked = look.snowfall,
            onChange = onSnowfall,
        )
    }
}

@Composable
private fun LookRow(icon: ImageVector, title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    // the whole row is the switch, so TalkBack reads its title with the state
    Row(
        Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, null, tint = PlannerColors.accent, modifier = Modifier.size(22.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked, null, colors = plannerSwitchColors())
    }
}

@PreviewLightDark
@Composable
private fun MapLookCardPreview() {
    PlannerPreview {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MapLookCard(MapLook(snowfall = true, winter = true), onSnowfall = {}, onWinterLook = {})
            MapLookCard(MapLook(snowfall = false, winter = true), onSnowfall = {}, onWinterLook = {}, showIntro = false)
        }
    }
}
