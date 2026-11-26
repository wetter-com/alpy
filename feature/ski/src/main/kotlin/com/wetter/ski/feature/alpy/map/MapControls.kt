package com.wetter.ski.feature.alpy.map

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.theme.alpyShadow

/**
 * Day pill (kit/map-controls.md, compact): Today | Tomorrow as library connected buttons at XS on white; the
 * selected one in `secondary` with the check. 40 high, 48 dp targets.
 */
@Composable
fun DayPill(day: MapDay, onDay: (MapDay) -> Unit, modifier: Modifier = Modifier, onPage: Boolean = false) {
    // on a page (Home's answer, kv-daypill) the pill is flat with a hairline; over the map it floats
    val edge = if (onPage) {
        Modifier.border(AlpyDimens.strokeHairline, MaterialTheme.colorScheme.outlineVariant, AlpyShapes.full)
    } else {
        Modifier.alpyShadow(AlpyTheme.elevation.level2, 20.dp)
    }
    Row(
        modifier.then(edge).clip(AlpyShapes.full)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest).padding(AlpyDimens.space4)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space2),
    ) {
        listOf(
            MapDay.TODAY to R.string.ski_alpy_today,
            MapDay.TOMORROW to R.string.ski_alpy_tomorrow
        ).forEach { (d, label) ->
            val selected = d == day
            Row(
                Modifier.height(AlpyDimens.sizeContainerXs).defaultMinSize(minWidth = 58.dp)
                    .clip(AlpyShapes.full)
                    .background(
                        if (selected) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        }
                    )
                    .selectable(selected, onClick = { onDay(d) }, role = Role.RadioButton)
                    .padding(horizontal = AlpyDimens.space12),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space4, Alignment.CenterHorizontally),
            ) {
                if (selected) {
                    AlpyIcon(
                        R.drawable.ski_alpy_ic_check,
                        tint = MaterialTheme.colorScheme.onSecondary,
                        size = 18.dp
                    )
                }
                Text(
                    stringResource(label),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onSecondary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

enum class MapLayer { SCORES, SUN }

/**
 * The score / sun switch (kit/map-controls.md, D280 sizes): horizontal, two 40 x 32 dp buttons 8 dp apart in a 96 x 40
 * pill, 48 dp targets; the selected one filled `secondary`.
 */
@Composable
fun LayerPill(layer: MapLayer, onLayer: (MapLayer) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.alpyShadow(AlpyTheme.elevation.level2, AlpyDimens.space24).clip(AlpyShapes.full)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest).padding(AlpyDimens.space4).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
    ) {
        LayerItem(
            R.drawable.ski_alpy_ic_day_score,
            stringResource(R.string.ski_alpy_layer_scores),
            layer == MapLayer.SCORES
        ) {
            onLayer(MapLayer.SCORES)
        }
        LayerItem(R.drawable.ski_alpy_ic_sun, stringResource(R.string.ski_alpy_layer_sun), layer == MapLayer.SUN) {
            onLayer(MapLayer.SUN)
        }
    }
}

@Composable
private fun LayerItem(@DrawableRes icon: Int, label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(width = AlpyDimens.sizeContainerS, height = AlpyDimens.sizeContainerXs).clip(AlpyShapes.full)
            .background(
                if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainerLowest
            )
            .selectable(selected, onClick = onClick, role = Role.RadioButton)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        AlpyIcon(
            icon,
            tint = if (selected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
            size = AlpyDimens.sizeIconSm,
        )
    }
}
