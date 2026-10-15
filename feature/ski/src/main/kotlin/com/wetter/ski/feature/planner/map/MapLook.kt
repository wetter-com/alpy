package com.wetter.ski.feature.planner.map

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Layers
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.data.MapStyle
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.plannerSwitchColors
import com.wetter.ski.feature.planner.designsystem.selectionBounce
import com.wetter.ski.feature.planner.designsystem.snowfall
import com.wetter.ski.feature.planner.preview.PlannerPreview

/** The 3D map's look, remembered in the settings: the map style and snow falling over the map. */
data class MapLook(val snowfall: Boolean, val style: MapStyle)

/**
 * "Your 3D map": the map style (three pictures to pick from) and snowfall, as a highlighted card in the Profile and
 * at the end of the set-up. The same choices are in the map's layers sheet.
 */
@Composable
fun MapLookCard(
    look: MapLook,
    onSnowfall: (Boolean) -> Unit,
    onStyle: (MapStyle) -> Unit,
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
            ) { Icon(Icons.Outlined.Layers, null, tint = PlannerColors.onPrimary, modifier = Modifier.size(22.dp)) }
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
        MapStylePicker(look.style, onStyle, Modifier.padding(top = 14.dp, bottom = 6.dp))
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

/** The three map styles as pictures of the same view; the chosen one is framed and ticked. */
@Composable
fun MapStylePicker(selected: MapStyle, onSelect: (MapStyle) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        MapStyle.entries.forEach { style ->
            val option = StyleOptions.getValue(style)
            val isSelected = style == selected
            Column(
                Modifier.weight(1f).selectable(isSelected, role = Role.RadioButton) { onSelect(style) },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.selectionBounce(isSelected)) {
                    val shape = RoundedCornerShape(16.dp)
                    Image(
                        painterResource(option.picture),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(shape).border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) PlannerColors.ink else PlannerColors.outline,
                            shape = shape,
                        ),
                    )
                    if (isSelected) {
                        Box(
                            Modifier.align(Alignment.TopEnd).padding(6.dp).size(22.dp).clip(CircleShape)
                                .background(PlannerColors.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Filled.Check,
                                null,
                                tint = PlannerColors.onPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
                Text(
                    stringResource(option.name),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(top = 6.dp),
                )
                Text(
                    stringResource(option.description),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                )
            }
        }
    }
}

private class StyleOption(
    @param:DrawableRes val picture: Int,
    @param:StringRes val name: Int,
    @param:StringRes val description: Int,
)

private val StyleOptions = mapOf(
    MapStyle.WINTER to StyleOption(
        R.drawable.ski_map_style_winter,
        R.string.ski_planner_map_style_winter,
        R.string.ski_planner_map_style_winter_text,
    ),
    MapStyle.NATURAL to StyleOption(
        R.drawable.ski_map_style_natural,
        R.string.ski_planner_map_style_natural,
        R.string.ski_planner_map_style_natural_text,
    ),
    MapStyle.RELIEF to StyleOption(
        R.drawable.ski_map_style_relief,
        R.string.ski_planner_map_style_relief,
        R.string.ski_planner_map_style_relief_text,
    ),
)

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
            MapLookCard(MapLook(snowfall = true, style = MapStyle.WINTER), onSnowfall = {}, onStyle = {})
            MapLookCard(
                MapLook(snowfall = false, style = MapStyle.RELIEF),
                onSnowfall = {},
                onStyle = {},
                showIntro = false,
            )
        }
    }
}
