@file:Suppress("MagicNumber")

package com.wetter.ski.feature.planner.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.planner.designsystem.LightPalette
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.preview.PlannerPreview

/** Small app mark (mountain and sun) on the welcome photo. */
@Composable
internal fun AppMark(modifier: Modifier) {
    Canvas(
        modifier.clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(PlannerColors.markSkyTop, LightPalette.primary)))
    ) {
        val w = size.width
        val h = size.height
        drawCircle(PlannerColors.markSun, w * 0.13f, Offset(w * 0.34f, h * 0.36f))
        val mountain = Path().apply {
            moveTo(w * 0.18f, h * 0.8f)
            lineTo(w * 0.56f, h * 0.24f)
            lineTo(w * 0.86f, h * 0.8f)
            close()
        }
        drawPath(mountain, PlannerColors.markMountain)
        val shade = Path().apply {
            moveTo(w * 0.56f, h * 0.24f)
            lineTo(w * 0.86f, h * 0.8f)
            lineTo(w * 0.6f, h * 0.8f)
            close()
        }
        drawPath(shade, PlannerColors.markShade)
    }
}

@PreviewLightDark
@Composable
private fun AppMarkPreview() {
    PlannerPreview {
        Row(
            Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppMark(Modifier.size(32.dp))
            AppMark(Modifier.size(56.dp))
            AppMark(Modifier.size(96.dp))
        }
    }
}
