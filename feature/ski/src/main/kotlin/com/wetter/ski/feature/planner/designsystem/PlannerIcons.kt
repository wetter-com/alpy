package com.wetter.ski.feature.planner.designsystem

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.Update
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wetter.ski.core.ui.icons.SkiGlyph
import com.wetter.ski.core.ui.icons.SkiIcon
import com.wetter.ski.feature.planner.data.LiftKind

/** System icons from the moodboard: Brief, Resorts, Map, Profile, Lift, Piste, Snow depth, Temperature, Wind, Updated. */
object PlannerIcons {
    val Brief = Icons.Outlined.Description
    val Resorts = Icons.Outlined.Landscape
    val Map = Icons.Outlined.Map
    val Profile = Icons.Outlined.Person
    val Temperature = Icons.Outlined.Thermostat
    val Wind = Icons.Outlined.Air
    val Updated = Icons.Outlined.Update
    val Fresh = Icons.Outlined.AcUnit
}

@Composable
fun LiftIcon(kind: LiftKind = LiftKind.GONDOLA, tint: Color = PlannerColors.primary, size: TextUnit = 16.sp) = SkiIcon(
    when (kind) {
        LiftKind.GONDOLA -> SkiGlyph.GONDOLA
        LiftKind.CABLE_CAR -> SkiGlyph.AERIAL_CABLEWAY
        LiftKind.CHAIR -> SkiGlyph.CHAIR
        LiftKind.DRAG -> SkiGlyph.TBAR_LIFT
        LiftKind.CARPET -> SkiGlyph.MAGIC_CARPET
    },
    tint = tint, size = size,
)

@Composable
fun PisteIcon(tint: Color = PlannerColors.primary, size: TextUnit = 16.sp) = SkiIcon(SkiGlyph.SKIAREA, tint = tint, size = size)

@Composable
fun SnowDepthIcon(tint: Color = PlannerColors.primary, size: TextUnit = 16.sp) = SkiIcon(SkiGlyph.SNOW_HEIGHT, tint = tint, size = size)

@Composable
fun SmallIcon(vector: androidx.compose.ui.graphics.vector.ImageVector, tint: Color = PlannerColors.primary) =
    Icon(vector, null, tint = tint, modifier = Modifier.size(16.dp))
