@file:Suppress("MagicNumber")

package com.wetter.ski.feature.planner.designsystem

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.planner.data.WeatherState
import com.wetter.ski.feature.planner.preview.PlannerPreview
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Flat, illustrated weather icons from the moodboard's icon sheet, drawn in code (no assets, offline). They move
 * gently: the sun's rays turn, clouds drift, snow and rain fall. Only the drawing is redone, nothing recomposes.
 */
@Composable
fun WeatherGlyph(state: WeatherState, modifier: Modifier = Modifier, animated: Boolean = true) {
    val time = if (animated) {
        rememberInfiniteTransition(label = "weather").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(6_000, easing = LinearEasing)),
            label = "weather-time",
        )
    } else {
        null
    }
    val palette = PlannerColors.palette
    Canvas(modifier) {
        // 0..1 through the 6 s cycle
        drawWeatherGlyph(state, palette, phase = time?.value ?: 0f)
    }
}

/**
 * Draws a weather icon in the current size, e.g. into a bitmap for the home-screen widgets. [phase] (0..1) is the
 * position in the 6 s animation cycle; 0 is the still icon.
 */
fun DrawScope.drawWeatherGlyph(state: WeatherState, palette: PlannerPalette, phase: Float = 0f) {
    val drift = sin(phase * 2 * PI).toFloat()
    val p = palette
    when (state) {
        WeatherState.SUNNY -> sun(p, Offset(size.width / 2, size.height / 2), size.minDimension * 0.24f, phase)
        WeatherState.CLEAR_NIGHT -> moon(p)
        WeatherState.PARTLY_CLOUDY -> {
            sun(p, Offset(size.width * 0.38f, size.height * 0.36f), size.minDimension * 0.18f, phase)
            cloud(0.12f, p.cloud, drift)
        }
        WeatherState.CLOUDY -> cloud(0f, Color(0xFFB9C7D8), drift)
        WeatherState.FOG -> fog()
        WeatherState.LIGHT_SNOW -> {
            cloud(-0.08f, p.cloud, drift)
            flakes(p, 2, phase = phase)
        }
        WeatherState.HEAVY_SNOW -> {
            cloud(-0.08f, Color(0xFFAFC0D4), drift)
            flakes(p, 3, phase = phase)
        }
        WeatherState.RAIN -> {
            cloud(-0.08f, Color(0xFFAFC0D4), drift)
            drops(3, phase)
        }
        WeatherState.SLEET -> {
            cloud(-0.08f, p.cloud, drift)
            drops(1, phase)
            flakes(p, 1, startIndex = 2, phase = phase)
        }
        WeatherState.THUNDER -> {
            cloud(-0.08f, Color(0xFF9DAFC5), drift)
            bolt(p)
        }
    }
}

private fun DrawScope.sun(p: PlannerPalette, center: Offset, r: Float, phase: Float) {
    for (i in 0 until 8) {
        val a = Math.toRadians(i * 45.0 + phase * 45.0)
        drawLine(
            p.sun,
            Offset(center.x + cos(a).toFloat() * r * 1.35f, center.y + sin(a).toFloat() * r * 1.35f),
            Offset(center.x + cos(a).toFloat() * r * 1.8f, center.y + sin(a).toFloat() * r * 1.8f),
            strokeWidth = r * 0.22f,
            cap = StrokeCap.Round
        )
    }
    drawCircle(p.sun, r, center)
}

private fun DrawScope.cloud(dy: Float, color: Color, drift: Float) {
    val w = size.width
    val h = size.height
    val y = h * (0.58f + dy)
    val x = drift * w * 0.03f
    drawCircle(color, w * 0.17f, Offset(w * 0.36f + x, y))
    drawCircle(color, w * 0.22f, Offset(w * 0.56f + x, y - h * 0.06f))
    drawCircle(color, w * 0.14f, Offset(w * 0.75f + x, y + h * 0.03f))
    drawRoundRect(
        color,
        Offset(w * 0.2f + x, y),
        Size(w * 0.68f, h * 0.17f),
        androidx.compose.ui.geometry.CornerRadius(h * 0.09f)
    )
}

private fun DrawScope.flakes(p: PlannerPalette, n: Int, startIndex: Int = 0, phase: Float) {
    val w = size.width
    val h = size.height
    for (i in startIndex until startIndex + n) {
        val fall = (phase * 2 + i * 0.37f) % 1f
        val c = Offset(w * (0.32f + (i % 4) * 0.13f), h * (0.76f + (i % 2) * 0.08f + fall * 0.12f))
        val r = w * 0.055f
        for (k in 0 until 3) {
            val a = Math.toRadians(k * 60.0)
            drawLine(
                p.snow.copy(alpha = 1f - fall * fall),
                Offset(c.x - cos(a).toFloat() * r, c.y - sin(a).toFloat() * r),
                Offset(c.x + cos(a).toFloat() * r, c.y + sin(a).toFloat() * r),
                strokeWidth = w * FLAKE_STROKE,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drops(n: Int, phase: Float) {
    val w = size.width
    val h = size.height
    for (i in 0 until n) {
        val x = w * (0.34f + i * 0.15f)
        val fall = (phase * 4 + i * 0.29f) % 1f
        val y = h * (0.74f + fall * 0.1f)
        drawLine(
            Color(0xFF4F95E6).copy(alpha = 1f - fall),
            Offset(x, y),
            Offset(x - w * 0.04f, y + h * 0.14f),
            strokeWidth = w * 0.045f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.bolt(p: PlannerPalette) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.55f, h * 0.66f)
        lineTo(w * 0.44f, h * 0.84f)
        lineTo(w * 0.53f, h * 0.84f)
        lineTo(w * 0.46f, h * 0.98f)
        lineTo(w * 0.64f, h * 0.78f)
        lineTo(w * 0.55f, h * 0.78f)
        close()
    }
    drawPath(path, p.sun)
}

private fun DrawScope.fog() {
    val w = size.width
    val h = size.height
    listOf(0.35f, 0.5f, 0.65f).forEachIndexed { i, y ->
        drawLine(
            Color(0xFFB9C7D8),
            Offset(w * (0.18f + i * 0.05f), h * y),
            Offset(w * (0.82f - i * 0.04f), h * y),
            strokeWidth = h * 0.07f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.moon(p: PlannerPalette) {
    val c = Offset(size.width / 2, size.height / 2)
    val r = size.minDimension * 0.3f
    drawCircle(Color(0xFF6E86B8), r, c)
    // the crescent is cut out with the card colour behind the icon
    drawCircle(p.surface, r * 0.85f, Offset(c.x + r * 0.45f, c.y - r * 0.3f))
}

@PreviewLightDark
@Composable
private fun WeatherGlyphsPreview() {
    PlannerPreview {
        PlannerCard(Modifier.padding(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                WeatherState.entries.chunked(5).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { state ->
                            Column(Modifier.width(60.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                WeatherGlyph(state, Modifier.size(44.dp))
                                Text(
                                    state.name.lowercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PlannerColors.inkMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Alpy 0.3 (step G2): flakes drawn thinner for legibility, stroke 2.2 to 1.6 on the 24 px icon grid. */
private const val FLAKE_STROKE = 0.03f * 1.6f / 2.2f
