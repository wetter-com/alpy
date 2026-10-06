package com.wetter.ski.feature.planner.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class LineSeries(val label: String, val values: List<Int>, val color: Color)

/** Line chart with hour labels, e.g. summit vs valley temperature (journey O10). */
@Composable
fun LineChart(series: List<LineSeries>, xLabels: List<String>, modifier: Modifier = Modifier, unit: String = "°") {
    val measurer = rememberTextMeasurer()
    Canvas(modifier.fillMaxWidth().height(150.dp)) {
        val all = series.flatMap { it.values }
        val min = (all.minOrNull() ?: 0) - 2; val max = (all.maxOrNull() ?: 0) + 2
        val left = 28.dp.toPx(); val bottom = size.height - 18.dp.toPx(); val top = 8.dp.toPx(); val right = size.width - 6.dp.toPx()
        fun x(i: Int, n: Int) = left + (right - left) * i / (n - 1).coerceAtLeast(1)
        fun y(v: Int) = bottom - (bottom - top) * (v - min) / (max - min).coerceAtLeast(1).toFloat()
        // grid + zero line
        listOf(min + 2, (min + max) / 2, max - 2).forEach { v ->
            drawLine(PlannerColors.outline, Offset(left, y(v)), Offset(right, y(v)), 1.dp.toPx())
            label(measurer, "$v$unit", Offset(0f, y(v) - 7.dp.toPx()))
        }
        if (0 in min..max) drawLine(PlannerColors.inkFaint, Offset(left, y(0)), Offset(right, y(0)), 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)))
        series.forEach { s ->
            val path = Path()
            s.values.forEachIndexed { i, v -> if (i == 0) path.moveTo(x(i, s.values.size), y(v)) else path.lineTo(x(i, s.values.size), y(v)) }
            drawPath(path, s.color, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
            s.values.forEachIndexed { i, v -> drawCircle(s.color, 3.dp.toPx(), Offset(x(i, s.values.size), y(v))) }
        }
        xLabels.forEachIndexed { i, l -> if (i % 2 == 0) label(measurer, l, Offset(x(i, xLabels.size) - 7.dp.toPx(), bottom + 4.dp.toPx())) }
    }
}

/** Bar chart with an optional limit line; bars above the limit turn orange (wind at summit). */
@Composable
fun BarChart(values: List<Int>, xLabels: List<String>, modifier: Modifier = Modifier, limit: Int? = null, highlightIndex: Int? = null, unit: String = "") {
    val measurer = rememberTextMeasurer()
    Canvas(modifier.fillMaxWidth().height(140.dp)) {
        val max = (values.maxOrNull() ?: 1).coerceAtLeast(limit ?: 0) * 1.15f
        val left = 24.dp.toPx(); val bottom = size.height - 18.dp.toPx(); val top = 10.dp.toPx(); val right = size.width
        val slot = (right - left) / values.size; val bw = slot * 0.5f
        fun y(v: Float) = bottom - (bottom - top) * v / max
        values.forEachIndexed { i, v ->
            val over = limit != null && v > limit
            val color = when { over -> PlannerColors.warn; i == highlightIndex -> PlannerColors.primary; else -> PlannerColors.valley }
            val x = left + slot * i + (slot - bw) / 2
            drawRoundRect(color, Offset(x, y(v.toFloat())), Size(bw, bottom - y(v.toFloat())), androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()))
            if (i == highlightIndex && v > 0) label(measurer, "$v$unit", Offset(x - 2.dp.toPx(), y(v.toFloat()) - 14.dp.toPx()), PlannerColors.primary)
        }
        limit?.let {
            drawLine(PlannerColors.bad, Offset(left, y(it.toFloat())), Offset(right, y(it.toFloat())), 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
            label(measurer, "Lift limit $it", Offset(left + 2.dp.toPx(), y(it.toFloat()) - 14.dp.toPx()), PlannerColors.bad)
        }
        label(measurer, "0", Offset(0f, bottom - 8.dp.toPx()))
        xLabels.forEachIndexed { i, l -> label(measurer, l, Offset(left + slot * i + slot / 2 - 8.dp.toPx(), bottom + 4.dp.toPx())) }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.label(m: TextMeasurer, text: String, at: Offset, color: Color = PlannerColors.inkFaint) {
    drawText(m, text, at, style = TextStyle(fontSize = 10.sp, color = color))
}

/** Sun (amber) and shade (blue) per hour and zone (journey O10). */
@Composable
fun SunShadeBars(zones: List<Pair<String, List<Boolean>>>, hours: List<Int>, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        zones.forEach { (zone, sun) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(zone, style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(76.dp))
                Row(Modifier.weight(1f).height(14.dp).clip(RoundedCornerShape(7.dp))) {
                    sun.forEach { s -> Box(Modifier.weight(1f).fillMaxHeight().background(if (s) PlannerColors.sun else PlannerColors.valley.copy(alpha = 0.55f))) }
                }
            }
        }
        Row {
            Spacer(Modifier.width(76.dp))
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf(hours.first(), hours[hours.size / 2], hours.last()).forEach { Text("%02d".format(it), style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}

/** Day timeline with the "Best 9 to 12" window (evening brief). */
@Composable
fun BestWindowTimeline(from: Int, to: Int, bestFrom: Int, bestTo: Int, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(30.dp).clip(RoundedCornerShape(8.dp)).background(PlannerColors.primaryContainer)) {
            Row(Modifier.fillMaxSize()) {
                val total = (to - from).toFloat()
                if (bestFrom > from) Spacer(Modifier.weight((bestFrom - from) / total))
                Box(Modifier.weight((bestTo - bestFrom) / total).fillMaxHeight().background(PlannerColors.sun.copy(alpha = 0.85f)), contentAlignment = Alignment.Center) {
                    Text("Best $bestFrom to $bestTo", style = MaterialTheme.typography.labelMedium, color = PlannerColors.ink)
                }
                if (to > bestTo) Spacer(Modifier.weight((to - bestTo) / total))
            }
            Box(Modifier.padding(start = 4.dp).width(3.dp).fillMaxHeight().background(PlannerColors.primary))
        }
        Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            (from..to step 2).forEach { Text("%02d".format(it), style = MaterialTheme.typography.bodySmall) }
        }
    }
}

private fun Modifier.fillMaxSize() = this.fillMaxWidth().fillMaxHeight()
