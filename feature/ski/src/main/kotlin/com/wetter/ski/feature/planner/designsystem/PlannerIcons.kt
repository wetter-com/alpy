@file:Suppress("MagicNumber")

package com.wetter.ski.feature.planner.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wetter.ski.core.ui.icons.SkiGlyph
import com.wetter.ski.core.ui.icons.SkiIcon
import com.wetter.ski.feature.planner.data.LiftKind
import com.wetter.ski.feature.planner.preview.PlannerPreview

/**
 * System icons from the moodboard: Brief, Resorts, Map, Profile, Lift, Piste, Snow depth, Temperature, Wind,
 * Updated.
 */
object PlannerIcons {
    val Brief = Icons.Outlined.Description
    val Resorts = Icons.Outlined.Landscape
    val Map = Icons.Outlined.Map
    val Profile = Icons.Outlined.Person
    val Temperature = Icons.Outlined.Thermostat
    val Wind = Icons.Outlined.Air
    val Updated = Icons.Outlined.Update

    /** Outline gondola as on the moodboard (the icon-font glyph is too thin at small sizes). */
    val Gondola: ImageVector = ImageVector.Builder("Gondola", 24.dp, 24.dp, 24f, 24f).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(3f, 5.5f)
            lineTo(21f, 2.5f) // cable
            moveTo(12f, 4f)
            lineTo(12f, 8f) // hanger
            moveTo(8.5f, 8f)
            horizontalLineTo(15.5f)
            arcTo(2.5f, 2.5f, 0f, false, true, 18f, 10.5f)
            verticalLineTo(17.5f)
            arcTo(2.5f, 2.5f, 0f, false, true, 15.5f, 20f)
            horizontalLineTo(8.5f)
            arcTo(2.5f, 2.5f, 0f, false, true, 6f, 17.5f)
            verticalLineTo(10.5f)
            arcTo(2.5f, 2.5f, 0f, false, true, 8.5f, 8f)
            close()
            moveTo(6f, 13.5f)
            lineTo(18f, 13.5f) // window line
        }
    }.build()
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
    tint = tint,
    size = size,
)

@Composable
fun PisteIcon(tint: Color = PlannerColors.primary, size: TextUnit = 16.sp) = SkiIcon(
    SkiGlyph.SKIAREA,
    tint = tint,
    size = size
)

@Composable
fun SnowDepthIcon(tint: Color = PlannerColors.primary, size: TextUnit = 16.sp) = SkiIcon(
    SkiGlyph.SNOW_HEIGHT,
    tint = tint,
    size = size
)

@PreviewLightDark
@Composable
private fun PlannerIconsPreview() {
    PlannerPreview {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(
                    PlannerIcons.Brief,
                    PlannerIcons.Resorts,
                    PlannerIcons.Map,
                    PlannerIcons.Profile,
                    PlannerIcons.Temperature,
                    PlannerIcons.Wind,
                    PlannerIcons.Updated,
                    PlannerIcons.Gondola,
                ).forEach { icon ->
                    Icon(icon, contentDescription = null, tint = PlannerColors.ink, modifier = Modifier.size(24.dp))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                LiftKind.entries.forEach { LiftIcon(it, size = 24.sp) }
                PisteIcon(size = 24.sp)
                SnowDepthIcon(size = 24.sp)
            }
        }
    }
}
