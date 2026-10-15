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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.planner.preview.PlannerPreview

/**
 * Small app mark on the welcome photo, the same scene as the launcher icon: a golden-hour sky, the sun rising behind
 * three ridges. No snow and no letters, so it fits any season and name.
 */
@Composable
internal fun AppMark(modifier: Modifier) {
    Canvas(modifier.clip(RoundedCornerShape(12.dp)).background(Sky)) {
        // icon coordinates (108 × 108 adaptive canvas) cropped to its visible middle (18…90)
        fun x(v: Float) = (v - ICON_INSET) / ICON_VISIBLE * size.width
        fun y(v: Float) = (v - ICON_INSET) / ICON_VISIBLE * size.height
        val sun = Offset(x(58f), y(63f))
        drawCircle(
            Brush.radialGradient(listOf(SunGlow, Color.Transparent), sun, x(58f + 30f) - sun.x),
            x(58f + 30f) - sun.x,
            sun
        )
        drawCircle(Sun, x(58f + 13f) - sun.x, sun)
        Ridges.forEach { (points, color) ->
            val path = Path().apply {
                moveTo(x(points.first().first), y(points.first().second))
                points.drop(1).forEach { (px, py) -> lineTo(x(px), y(py)) }
                lineTo(size.width * 2, size.height * 2)
                lineTo(-size.width, size.height * 2)
                close()
            }
            drawPath(path, color)
        }
    }
}

private const val ICON_INSET = 18f
private const val ICON_VISIBLE = 72f

private val Sky = Brush.verticalGradient(
    0f to Color(0xFF16233F),
    0.35f to Color(0xFF2E528F),
    0.62f to Color(0xFFA0809A),
    0.85f to Color(0xFFF4B278),
)
private val Sun = Color(0xFFFFD680)
private val SunGlow = Color(0x80FFB45A)

/** Far, middle and near ridge: lighter with distance, the nearest in the app's navy ink. */
private val Ridges = listOf(
    listOf(
        0f to 74f, 14f to 68f, 26f to 71f, 40f to 62f, 52f to 67f, 66f to 60f, 80f to 66f, 94f to 61f, 108f to 66f,
    ) to Color(0xFF7880AC),
    listOf(
        0f to 80f, 12f to 76f, 24f to 79f, 36f to 70f, 48f to 76f, 60f to 72f, 74f to 79f, 88f to 73f, 108f to 80f,
    ) to Color(0xFF3A548A),
    listOf(0f to 92f, 18f to 84f, 30f to 87f, 44f to 72f, 56f to 84f, 70f to 82f, 86f to 89f, 108f to 86f) to
        Color(0xFF14213A),
)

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
