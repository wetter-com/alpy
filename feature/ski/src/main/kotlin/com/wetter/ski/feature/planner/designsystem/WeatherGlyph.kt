@file:Suppress("MagicNumber")

package com.wetter.ski.feature.planner.designsystem

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.wetter.ski.feature.planner.data.WeatherState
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
    Canvas(modifier) {
        // 0..1 through the 6 s cycle, and a -1..1 side-to-side drift
        val phase = time?.value ?: 0f
        val drift = sin(phase * 2 * PI).toFloat()
        when (state) {
            WeatherState.SUNNY -> sun(
                Offset(size.width / 2, size.height / 2),
                size.minDimension * 0.24f,
                rays = true,
                phase = phase
            )
            WeatherState.CLEAR_NIGHT -> moon()
            WeatherState.PARTLY_CLOUDY -> {
                sun(
                    Offset(size.width * 0.38f, size.height * 0.36f),
                    size.minDimension * 0.18f,
                    rays = true,
                    phase = phase
                )
                cloud(0.12f, drift = drift)
            }
            WeatherState.CLOUDY -> cloud(0f, color = Color(0xFFB9C7D8), drift = drift)
            WeatherState.FOG -> fog()
            WeatherState.LIGHT_SNOW -> {
                cloud(-0.08f, drift = drift)
                flakes(2, phase = phase)
            }
            WeatherState.HEAVY_SNOW -> {
                cloud(-0.08f, color = Color(0xFFAFC0D4), drift = drift)
                flakes(4, phase = phase)
            }
            WeatherState.RAIN -> {
                cloud(-0.08f, color = Color(0xFFAFC0D4), drift = drift)
                drops(3, phase = phase)
            }
            WeatherState.SLEET -> {
                cloud(-0.08f, drift = drift)
                drops(1, phase = phase)
                flakes(1, startIndex = 2, phase = phase)
            }
            WeatherState.THUNDER -> {
                cloud(-0.08f, color = Color(0xFF9DAFC5), drift = drift)
                bolt()
            }
        }
    }
}

private fun DrawScope.sun(center: Offset, r: Float, rays: Boolean, phase: Float = 0f) {
    if (rays) {
        for (i in 0 until 8) {
            val a = Math.toRadians(i * 45.0 + phase * 45.0)
            drawLine(
                PlannerColors.sun,
                Offset(center.x + cos(a).toFloat() * r * 1.35f, center.y + sin(a).toFloat() * r * 1.35f),
                Offset(center.x + cos(a).toFloat() * r * 1.8f, center.y + sin(a).toFloat() * r * 1.8f),
                strokeWidth = r * 0.22f,
                cap = StrokeCap.Round
            )
        }
    }
    drawCircle(PlannerColors.sun, r, center)
}

private fun DrawScope.cloud(dy: Float, color: Color = PlannerColors.cloud, drift: Float = 0f) {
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

private fun DrawScope.flakes(n: Int, startIndex: Int = 0, phase: Float = 0f) {
    val w = size.width
    val h = size.height
    for (i in startIndex until startIndex + n) {
        val fall = (phase * 2 + i * 0.37f) % 1f
        val c = Offset(w * (0.32f + (i % 4) * 0.13f), h * (0.76f + (i % 2) * 0.08f + fall * 0.12f))
        val r = w * 0.055f
        for (k in 0 until 3) {
            val a = Math.toRadians(k * 60.0)
            drawLine(
                PlannerColors.snow.copy(alpha = 1f - fall * fall),
                Offset(c.x - cos(a).toFloat() * r, c.y - sin(a).toFloat() * r),
                Offset(c.x + cos(a).toFloat() * r, c.y + sin(a).toFloat() * r),
                strokeWidth = w * 0.03f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drops(n: Int, phase: Float = 0f) {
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

private fun DrawScope.bolt() {
    val w = size.width
    val h = size.height
    val p = Path().apply {
        moveTo(w * 0.55f, h * 0.66f)
        lineTo(w * 0.44f, h * 0.84f)
        lineTo(w * 0.53f, h * 0.84f)
        lineTo(w * 0.46f, h * 0.98f)
        lineTo(w * 0.64f, h * 0.78f)
        lineTo(w * 0.55f, h * 0.78f)
        close()
    }
    drawPath(p, PlannerColors.sun)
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

private fun DrawScope.moon() {
    val c = Offset(size.width / 2, size.height / 2)
    val r = size.minDimension * 0.3f
    drawCircle(Color(0xFF6E86B8), r, c)
    // the crescent is cut out with the card colour behind the icon
    drawCircle(PlannerColors.surface, r * 0.85f, Offset(c.x + r * 0.45f, c.y - r * 0.3f))
}
