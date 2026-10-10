@file:Suppress("MagicNumber")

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.data.DayForecast
import com.wetter.ski.feature.planner.data.MockSkiData
import com.wetter.ski.feature.planner.preview.PlannerPreview

@Suppress("LongParameterList")
private fun DrawScope.label(
    m: TextMeasurer,
    text: String,
    at: Offset,
    color: Color = PlannerColors.inkMuted,
    size: Float = 11f,
    bold: Boolean = false,
) {
    drawText(
        m,
        text,
        at,
        style = TextStyle(
            fontSize = size.sp,
            color = color,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
    )
}

/** "Next 7 days": weather icons, a smooth new-snow line and the selected day highlighted. */
@Suppress("LongMethod")
@Composable
fun SnowWeekChart(days: List<DayForecast>, selected: Int, modifier: Modifier = Modifier) {
    val m = rememberTextMeasurer()
    Column(modifier.fillMaxWidth().revealFromStart()) {
        Box(Modifier.fillMaxWidth().height(184.dp)) {
            Canvas(Modifier.fillMaxWidth().height(184.dp)) {
                val n = days.size
                val slot = size.width / n
                val top = 72.dp.toPx()
                val bottom = size.height - 26.dp.toPx()
                val max = (days.maxOf { it.newSnowCm }).coerceAtLeast(1).toFloat()
                fun x(i: Int) = slot * i + slot / 2
                fun y(v: Int) = bottom - (bottom - top) * 0.85f * v / max
                if (selected in days.indices) {
                    drawRoundRect(
                        Brush.verticalGradient(listOf(PlannerColors.chartFillTop, PlannerColors.chartFillBottom)),
                        Offset(slot * selected + slot * 0.1f, 0f),
                        Size(slot * 0.8f, size.height),
                        CornerRadius(18.dp.toPx()),
                    )
                }
                val path = Path().apply {
                    moveTo(x(0), y(days[0].newSnowCm))
                    for (i in 1 until n) {
                        val cx = (x(i - 1) + x(i)) / 2
                        cubicTo(cx, y(days[i - 1].newSnowCm), cx, y(days[i].newSnowCm), x(i), y(days[i].newSnowCm))
                    }
                }
                val fill = Path().apply {
                    addPath(path)
                    lineTo(x(n - 1), bottom)
                    lineTo(x(0), bottom)
                    close()
                }
                drawPath(
                    fill,
                    Brush.verticalGradient(
                        listOf(PlannerColors.valley.copy(alpha = 0.22f), Color.Transparent),
                        startY = top,
                        endY = bottom
                    )
                )
                drawPath(path, PlannerColors.valley, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
                days.forEachIndexed { i, d ->
                    val c = Offset(x(i), y(d.newSnowCm))
                    val r = if (i == selected) 7.dp.toPx() else 4.5.dp.toPx()
                    drawCircle(PlannerColors.surface, r, c)
                    drawCircle(PlannerColors.valley, r, c, style = Stroke(2.dp.toPx()))
                    if (i == selected) {
                        label(
                            m,
                            "${d.newSnowCm} cm",
                            Offset(c.x - 17.dp.toPx(), c.y - 26.dp.toPx()),
                            PlannerColors.ink,
                            13f,
                            bold = true
                        )
                    }
                    label(
                        m,
                        d.label,
                        Offset(x(i) - 10.dp.toPx(), bottom + 6.dp.toPx()),
                        if (i == selected) PlannerColors.ink else PlannerColors.inkMuted,
                        12f,
                        bold = i == selected
                    )
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                days.forEach { d ->
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        WeatherGlyph(d.state, Modifier.size(28.dp))
                    }
                }
            }
        }
    }
}

/** Summit and valley temperature with the band between them and end labels (journey O10). */
@Suppress("LongMethod")
@Composable
fun TemperatureBandChart(summit: List<Int>, valley: List<Int>, hours: List<Int>, modifier: Modifier = Modifier) {
    val m = rememberTextMeasurer()
    val valleyLabel = stringResource(R.string.ski_planner_core_chart_valley, valley.last())
    val summitLabel = stringResource(R.string.ski_planner_core_chart_summit, summit.last())
    Canvas(modifier.fillMaxWidth().height(150.dp).revealFromStart()) {
        // round axis steps (0°, -5°, -10°) as on the moodboard instead of the data's own extremes
        val rawMin = (summit + valley).min()
        val rawMax = (summit + valley).max()
        val step = if (rawMax - rawMin > 15) 10 else 5
        val min = Math.floorDiv(rawMin, step) * step
        val max = (-Math.floorDiv(-rawMax, step) * step).coerceAtLeast(min + step)
        val left = 34.dp.toPx()
        val right = size.width - 92.dp.toPx()
        val top = 10.dp.toPx()
        val bottom = size.height - 22.dp.toPx()
        fun x(i: Int) = left + (right - left) * i / (hours.size - 1)
        fun y(v: Int) = bottom - (bottom - top) * (v - min) / (max - min).toFloat()
        val ticks = (min..max step step).toList()
        ticks.forEach { t ->
            drawLine(
                PlannerColors.outline,
                Offset(left, y(t)),
                Offset(right, y(t)),
                1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
            )
            label(m, "$t°", Offset(0f, y(t) - 8.dp.toPx()), PlannerColors.inkMuted, 12f)
        }
        val band = Path().apply {
            valley.forEachIndexed { i, v -> if (i == 0) moveTo(x(i), y(v)) else lineTo(x(i), y(v)) }
            for (i in summit.indices.reversed()) lineTo(x(i), y(summit[i]))
            close()
        }
        drawPath(band, PlannerColors.valley.copy(alpha = 0.16f))
        listOf(valley to PlannerColors.valley, summit to PlannerColors.summit).forEach { (vals, color) ->
            val p = Path().apply {
                vals.forEachIndexed { i, v ->
                    if (i == 0) {
                        moveTo(
                            x(i),
                            y(v)
                        )
                    } else {
                        lineTo(x(i), y(v))
                    }
                }
            }
            drawPath(p, color, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
            val end = Offset(x(vals.lastIndex), y(vals.last()))
            drawCircle(PlannerColors.surface, 5.dp.toPx(), end)
            drawCircle(color, 4.dp.toPx(), end)
        }
        label(
            m,
            valleyLabel,
            Offset(right + 10.dp.toPx(), y(valley.last()) - 9.dp.toPx()),
            PlannerColors.ink,
            13f,
            bold = true
        )
        label(
            m,
            summitLabel,
            Offset(right + 10.dp.toPx(), y(summit.last()) - 9.dp.toPx()),
            PlannerColors.ink,
            13f,
            bold = true
        )
        hours.forEachIndexed { i, h ->
            if (i % 2 == 0) {
                label(
                    m,
                    "%02d".format(h),
                    Offset(x(i) - 8.dp.toPx(), bottom + 5.dp.toPx()),
                    PlannerColors.inkMuted,
                    12f
                )
            }
        }
    }
}

/** Bars with an optional dashed limit; bars over the limit turn brown (wind at summit). */
@Suppress("CyclomaticComplexMethod", "LongMethod", "LongParameterList")
@Composable
fun BarChart(
    values: List<Int>,
    xLabels: List<String>,
    modifier: Modifier = Modifier,
    limit: Int? = null,
    highlightIndex: Int? = null,
    unit: String = ""
) {
    val m = rememberTextMeasurer()
    val limitLabel = limit?.let { stringResource(R.string.ski_planner_core_chart_lift_limit, it) }
    Canvas(modifier.fillMaxWidth().height(150.dp).revealFromStart()) {
        val top = 22.dp.toPx()
        val bottom = size.height - 22.dp.toPx()
        val left = 30.dp.toPx()
        val right = size.width
        val max = maxOf(values.max(), limit ?: 0) * 1.2f
        val slot = (right - left) / values.size
        val bw = slot * 0.52f
        fun y(v: Float) = bottom - (bottom - top) * v / max
        listOf(0f, max / 2, max).forEach { t ->
            label(m, "${(t / 10).toInt() * 10}", Offset(0f, y(t) - 8.dp.toPx()), PlannerColors.inkMuted, 12f)
            drawLine(
                PlannerColors.outline,
                Offset(left, y(t)),
                Offset(right, y(t)),
                1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 6f))
            )
        }
        val peak = values.indices.maxBy { values[it] }
        values.forEachIndexed { i, v ->
            val over = limit != null && v > limit
            val color = when { over -> PlannerColors.overLimit
                highlightIndex != null && i != highlightIndex -> PlannerColors.valley
                else -> PlannerColors.accent }
            val x = left + slot * i + (slot - bw) / 2
            drawRoundRect(
                color,
                Offset(x, y(v.toFloat())),
                Size(bw, bottom - y(v.toFloat())),
                CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            if (i == peak && (over || highlightIndex == null)) {
                label(
                    m,
                    "$v$unit",
                    Offset(x, y(v.toFloat()) - 17.dp.toPx()),
                    PlannerColors.ink,
                    12f,
                    bold = true
                )
            }
            if (i == highlightIndex && v > 0) {
                label(
                    m,
                    "$v$unit",
                    Offset(x - 4.dp.toPx(), y(v.toFloat()) - 17.dp.toPx()),
                    PlannerColors.ink,
                    12f,
                    bold = true
                )
            }
        }
        if (limit != null && limitLabel != null) {
            drawLine(
                PlannerColors.overLimit,
                Offset(left, y(limit.toFloat())),
                Offset(right, y(limit.toFloat())),
                1.6.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f))
            )
            label(
                m,
                limitLabel,
                Offset(left + 4.dp.toPx(), y(limit.toFloat()) - 18.dp.toPx()),
                PlannerColors.overLimit,
                12f,
                bold = true
            )
        }
        xLabels.forEachIndexed { i, l ->
            if (i % 2 == 0) {
                label(
                    m,
                    l,
                    Offset(left + slot * i + slot / 2 - 8.dp.toPx(), bottom + 5.dp.toPx()),
                    PlannerColors.inkMuted,
                    12f
                )
            }
        }
    }
}

/** Sun (amber) and shade (blue) per hour and zone (journey O10). */
@Composable
fun SunShadeBars(zones: List<Pair<String, List<Boolean>>>, hours: List<Int>, modifier: Modifier = Modifier) {
    Column(modifier.revealFromStart(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        zones.forEach { (zone, sun) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    zone,
                    style = MaterialTheme.typography.bodySmall,
                    color = PlannerColors.ink,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.width(78.dp)
                )
                Row(
                    Modifier.weight(1f).height(16.dp).clip(RoundedCornerShape(8.dp)),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    sun.forEach { s ->
                        Box(
                            Modifier.weight(1f).fillMaxHeight().background(
                                if (s) PlannerColors.sun else PlannerColors.valley.copy(alpha = 0.7f)
                            )
                        )
                    }
                }
            }
        }
        Row {
            Spacer(Modifier.width(78.dp))
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf(hours.first(), hours[hours.size / 2], hours.last()).forEach {
                    Text("%02d".format(it), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

/** Day timeline with the amber "Best 9 to 12" window and the current-time marker (evening brief). */
@Composable
fun BestWindowTimeline(from: Int, to: Int, bestFrom: Int, bestTo: Int, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(40.dp)) {
            Row(
                Modifier.fillMaxWidth().height(40.dp).clip(
                    RoundedCornerShape(12.dp)
                ).background(PlannerColors.chartChip).padding(horizontal = 6.dp, vertical = 5.dp)
            ) {
                val total = (to - from).toFloat()
                if (bestFrom > from) Spacer(Modifier.weight((bestFrom - from) / total))
                if (bestTo > bestFrom) {
                    Box(
                        Modifier.weight((bestTo - bestFrom) / total).fillMaxHeight().growFromStart(durationMillis = 900)
                            .clip(RoundedCornerShape(9.dp)).background(PlannerColors.sun),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            stringResource(R.string.ski_planner_core_chart_best_window, bestFrom, bestTo),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = PlannerColors.ink
                        )
                    }
                }
                if (to > bestTo) Spacer(Modifier.weight((to - bestTo) / total))
            }
            Box(
                Modifier.padding(
                    start = 3.dp,
                    top = 0.dp
                ).width(3.dp).height(40.dp).clip(RoundedCornerShape(2.dp)).background(PlannerColors.ink)
            )
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            for (hour in from..to step 2) {
                Text("%02d".format(hour), style = MaterialTheme.typography.bodySmall, color = PlannerColors.inkMuted)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ForecastChartsPreview() {
    val insights = MockSkiData.insights(MockSkiData.resorts.first())
    PlannerPreview {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SnowWeekChart(insights.days, selected = 2)
            TemperatureBandChart(insights.temperatureSummit, insights.temperatureValley, insights.hours)
        }
    }
}

@PreviewLightDark
@Composable
private fun DayChartsPreview() {
    val insights = MockSkiData.insights(MockSkiData.resorts.first())
    val hourLabels = insights.hours.map { "%02d".format(it) }
    PlannerPreview {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BarChart(insights.windSummit, hourLabels, limit = insights.windLimit, unit = " km/h")
            BarChart(listOf(0, 1, 3, 5, 2, 1, 0, 0, 0), hourLabels, highlightIndex = 3, unit = " cm")
            SunShadeBars(insights.sunAndShade.map { it.zone to it.sun }, insights.hours)
            BestWindowTimeline(from = 8, to = 16, bestFrom = 9, bestTo = 12)
        }
    }
}
