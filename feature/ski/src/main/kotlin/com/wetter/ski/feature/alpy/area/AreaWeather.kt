@file:Suppress("TooManyFunctions", "MagicNumber") // the Weather tab: hero, hourly chart drawing (geometry), next snow

package com.wetter.ski.feature.alpy.area

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.components.AlpyButton
import com.wetter.ski.feature.alpy.components.AlpyButtonStyle
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.components.BestConditions
import com.wetter.ski.feature.alpy.components.hourLabel
import com.wetter.ski.feature.alpy.data.AreaDay
import com.wetter.ski.feature.alpy.data.DayScoreCalculator
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.visual.CapTier
import com.wetter.ski.feature.alpy.visual.SnowCapped
import com.wetter.ski.feature.alpy.visual.TearShape
import com.wetter.ski.feature.alpy.visual.cardLight
import com.wetter.ski.feature.alpy.visual.tearDashes
import com.wetter.ski.feature.planner.conditions.MountainHour
import com.wetter.ski.feature.planner.formatMetres
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * Hour by hour (Today and Tomorrow): the snow load by the day's hourly snow, the title and height, the best conditions
 * caption, the sticky key column and every hour 07 to 18 (48 each) scrolling sideways; the key torn off below.
 */
@Suppress("LongMethod", "CyclomaticComplexMethod")
@Composable
internal fun HourByHour(day: AreaDay, date: LocalDate) {
    val forecast = day.forecast ?: return
    val hours = DayScoreCalculator.STRIP_HOURS.mapNotNull { h ->
        forecast.hours.firstOrNull {
            it.start.toLocalDate() == date && it.start.hour == h
        }
    }
    if (hours.isEmpty()) return
    val dry = hours.all { it.precMm <= 0.0 && it.snowCm <= 0.0 }
    val strongGusts = hours.any { (it.gustsKmh ?: 0) >= STRONG_GUSTS }
    val description = stringResource(R.string.ski_alpy_hourly_description)
    var tearAt by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current
    val outline = MaterialTheme.colorScheme.outline
    SnowCapped(CapTier.of(hours.sumOf { it.snowCm }.roundToInt())) {
        Column(
            Modifier.fillMaxWidth().cardLight(AlpyDimens.space16).clip(TearShape(AlpyDimens.space16, tearAt))
                .background(MaterialTheme.colorScheme.surfaceContainerLowest).tearDashes(tearAt, outline),
        ) {
            Column(
                Modifier.fillMaxWidth().onSizeChanged { tearAt = with(density) { it.height.toDp() } }
                    .padding(AlpyDimens.space16),
                verticalArrangement = Arrangement.spacedBy(AlpyDimens.space12),
            ) {
                Column {
                    Text(
                        stringResource(R.string.ski_alpy_hour_by_hour),
                        style = MaterialTheme.typography.titleLarge,
                        color = AlpyTheme.colors.title
                    )
                    if (day.resort.topAltitude > 0) {
                        Text(
                            stringResource(R.string.ski_alpy_at_altitude, formatMetres(day.resort.topAltitude)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = AlpyTheme.colors.onSurfaceSecondary,
                        )
                    }
                }
                day.score?.let { s -> if (s.bestFrom != null && s.bestTo != null) BestConditions(s.bestFrom, s.bestTo) }
                Row {
                    // the key column never scrolls: every band says what its numbers are, once
                    Column(Modifier.width(KEY_WIDTH).padding(top = HEAD_HEIGHT)) {
                        Box(Modifier.height(TEMP_BAND), contentAlignment = Alignment.CenterStart) {
                            Column(verticalArrangement = Arrangement.spacedBy(AlpyDimens.space24)) {
                                MiniKey(stringResource(R.string.ski_alpy_key_temp), dashed = false)
                                MiniKey(stringResource(R.string.ski_alpy_key_feels), dashed = true)
                            }
                        }
                        Box(
                            Modifier.height(if (dry) DRY_BAND else PRECIP_BAND),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space4)
                            ) {
                                AlpyIcon(
                                    R.drawable.ski_alpy_ic_fresh_snow,
                                    tint = AlpyTheme.colors.onSurfaceSecondary,
                                    size = AlpyDimens.space16
                                )
                                if (!dry) KeyText(stringResource(R.string.ski_alpy_key_cm))
                            }
                        }
                        Column(Modifier.height(WIND_BAND), verticalArrangement = Arrangement.Center) {
                            if (strongGusts) KeyText(stringResource(R.string.ski_alpy_key_gusts), color = GUST_RUST)
                            AlpyIcon(
                                R.drawable.ski_alpy_ic_wind_gust,
                                tint = AlpyTheme.colors.onSurfaceSecondary,
                                size = AlpyDimens.space16
                            )
                            KeyText(stringResource(R.string.ski_alpy_key_kmh))
                        }
                    }
                    Spacer(Modifier.width(AlpyDimens.space8))
                    Box(Modifier.weight(1f).semantics { contentDescription = description }) {
                        Column(Modifier.horizontalScroll(rememberScrollState())) {
                            Row {
                                hours.forEach { h ->
                                    Column(
                                        Modifier.width(COLUMN),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4)
                                    ) {
                                        Text(
                                            hourLabel(h.start.hour),
                                            style = AlpyTheme.typography.labelSmallProminent,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        weatherIcon(h.iconCode)?.let {
                                            Image(painterResource(it), null, Modifier.size(AlpyDimens.space32))
                                        }
                                            ?: Spacer(Modifier.height(AlpyDimens.space32))
                                    }
                                }
                            }
                            HourlyBands(hours, dry)
                        }
                        if (dry) {
                            Text(
                                stringResource(R.string.ski_alpy_dry_all_day),
                                style = MaterialTheme.typography.bodySmall,
                                color = AlpyTheme.colors.onSurfaceSecondary,
                                modifier = Modifier.padding(top = HEAD_HEIGHT + TEMP_BAND + AlpyDimens.space6),
                            )
                        }
                    }
                }
            }
            FlowRow(
                Modifier.fillMaxWidth().padding(AlpyDimens.space16),
                horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space24),
                verticalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
            ) {
                LegendRow(arrow = true, text = stringResource(R.string.ski_alpy_legend_arrow))
                LegendRow(arrow = false, text = stringResource(R.string.ski_alpy_legend_gusts))
            }
        }
    }
}

@Composable
private fun MiniKey(text: String, dashed: Boolean) {
    val color = if (dashed) AlpyTheme.colors.chartAxis else AlpyTheme.colors.chartSummit
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space4)
    ) {
        Canvas(Modifier.size(width = 12.dp, height = 2.dp)) {
            drawLine(
                color,
                Offset(0f, size.height / 2),
                Offset(size.width, size.height / 2),
                strokeWidth = size.height,
                pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(4f, 4f)) else null
            )
        }
        KeyText(text)
    }
}

@Composable
private fun KeyText(text: String, color: Color = AlpyTheme.colors.onSurfaceSecondary) {
    Text(text, style = MaterialTheme.typography.labelSmall, color = color, maxLines = 1)
}

/** Temperature and feels like curves, precipitation bars on a fixed scale, wind arrows and speeds. */
@Suppress("CyclomaticComplexMethod", "LongMethod")
@Composable
private fun HourlyBands(hours: List<MountainHour>, dry: Boolean) {
    val measurer = rememberTextMeasurer()
    val summit = AlpyTheme.colors.chartSummit
    val axis = AlpyTheme.colors.chartAxis
    val grid = AlpyTheme.colors.chartGrid
    val ink = MaterialTheme.colorScheme.onSurface
    val secondary = AlpyTheme.colors.onSurfaceSecondary
    val dot = MaterialTheme.colorScheme.surfaceContainerLowest
    val value = MaterialTheme.typography.titleSmall
    val small = MaterialTheme.typography.labelSmall
    val snowBlue = AlpyTheme.colors.chartValley
    val height = TEMP_BAND + (if (dry) DRY_BAND else PRECIP_BAND) + WIND_BAND
    Canvas(Modifier.width(COLUMN * hours.size).height(height)) {
        val col = COLUMN.toPx()
        val tempTop = 0f
        val tempH = TEMP_BAND.toPx()
        val temps = hours.map { (it.temperature ?: 0).toFloat() }
        val feels = hours.map { (it.windchill ?: it.temperature ?: 0).toFloat() }
        val max = (temps + feels).max()
        val min = (temps + feels).min()
        val span = (max - min).coerceAtLeast(1f)
        fun y(t: Float) = tempTop + tempH * 0.28f + (max - t) / span * tempH * 0.5f
        val pts = temps.mapIndexed { i, t -> Offset(col * i + col / 2, y(t)) }
        val feelPts = feels.mapIndexed { i, t -> Offset(col * i + col / 2, y(t) + 6) }
        drawPath(
            smooth(feelPts),
            axis,
            style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())))
        )
        drawPath(smooth(pts), summit, style = Stroke(2.dp.toPx()))
        pts.forEachIndexed { i, p ->
            drawCircle(dot, 3.dp.toPx(), p)
            drawCircle(summit, 3.dp.toPx(), p, style = Stroke(1.5.dp.toPx()))
            label(measurer, degrees(temps[i]), value.copy(color = ink), Offset(p.x, p.y - 22.dp.toPx()))
            label(
                measurer,
                degrees(feels[i]),
                small.copy(color = secondary),
                Offset(feelPts[i].x, feelPts[i].y + 6.dp.toPx())
            )
        }
        var top = tempH
        if (!dry) {
            val base = top + 56.dp.toPx()
            drawLine(grid, Offset(0f, base), Offset(size.width, base), strokeWidth = 1.dp.toPx())
            hours.forEachIndexed { i, h ->
                val amount = if (h.snowCm > 0) h.snowCm else h.precMm
                if (amount <= 0.0) return@forEachIndexed
                val barH = (amount.toFloat() * 3.6f).coerceIn(3f, 36f).dp.toPx()
                val x = col * i + col / 2 - 10.dp.toPx()
                drawRoundRect(snowBlue, Offset(x, base - barH), Size(20.dp.toPx(), barH), CornerRadius(3.dp.toPx()))
                label(
                    measurer,
                    "${amount.roundToInt()}",
                    small.copy(color = secondary),
                    Offset(col * i + col / 2, base - barH - 16.dp.toPx())
                )
            }
            top += PRECIP_BAND.toPx()
        } else {
            top += DRY_BAND.toPx()
        }
        hours.forEachIndexed { i, h ->
            val gusts = h.gustsKmh ?: 0
            val strong = gusts >= STRONG_GUSTS
            val c = Offset(col * i + col / 2, top + 18.dp.toPx())
            arrow(
                this,
                c,
                ((h.windDegree ?: 270) + 180f),
                (14f + 0.3f * (h.windKmh ?: 0)).coerceAtMost(24f).dp.toPx(),
                if (strong) GUST_RUST else axis
            )
            val speed = if (strong) "$gusts" else "${h.windKmh ?: 0}"
            if (strong) {
                val w = 28.dp.toPx()
                drawRoundRect(
                    GUST_RUST,
                    Offset(c.x - w / 2, top + 36.dp.toPx()),
                    Size(w, 16.dp.toPx()),
                    CornerRadius(8.dp.toPx())
                )
                label(measurer, speed, small.copy(color = Color.White), Offset(c.x, top + 36.dp.toPx()))
            } else {
                label(measurer, speed, small.copy(color = secondary), Offset(c.x, top + 36.dp.toPx()))
            }
        }
    }
}

private fun DrawScope.label(measurer: TextMeasurer, text: String, style: TextStyle, center: Offset) {
    val layout = measurer.measure(text, style.copy(textAlign = TextAlign.Center))
    drawText(layout, topLeft = Offset(center.x - layout.size.width / 2f, center.y))
}

/** A wind vane: short shaft and a filled head, pointing where the wind blows. */
private fun arrow(scope: DrawScope, center: Offset, degrees: Float, length: Float, color: Color) = with(scope) {
    rotate(degrees - 90f, center) {
        val half = length / 2
        drawLine(
            color,
            Offset(center.x - half, center.y),
            Offset(center.x + half - 7.dp.toPx(), center.y),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        val head = Path().apply {
            moveTo(center.x + half, center.y)
            lineTo(center.x + half - 7.dp.toPx(), center.y - 4.5.dp.toPx())
            lineTo(center.x + half - 7.dp.toPx(), center.y + 4.5.dp.toPx())
            close()
        }
        drawPath(head, color)
    }
}

/** Catmull-Rom through the points (no overshoot at one point per 48 dp). */
private fun smooth(points: List<Offset>): Path = Path().apply {
    if (points.isEmpty()) return@apply
    moveTo(points[0].x, points[0].y)
    for (i in 0 until points.lastIndex) {
        val p0 = points[(i - 1).coerceAtLeast(0)]
        val p1 = points[i]
        val p2 = points[i + 1]
        val p3 = points[(i + 2).coerceAtMost(points.lastIndex)]
        cubicTo(
            p1.x + (p2.x - p0.x) / 6,
            p1.y + (p2.y - p0.y) / 6,
            p2.x - (p3.x - p1.x) / 6,
            p2.y - (p3.y - p1.y) / 6,
            p2.x,
            p2.y
        )
    }
}

/** "−8°" with the true minus sign. */
private fun degrees(t: Float) = "${t.roundToInt()}°".replace('-', '−')

@Composable
private fun LegendRow(arrow: Boolean, text: String) {
    val axis = AlpyTheme.colors.chartAxis
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8)
    ) {
        Canvas(Modifier.size(width = 28.dp, height = 16.dp)) {
            if (arrow) {
                arrow(this, center, 90f, 22.dp.toPx(), axis)
            } else {
                drawRoundRect(
                    GUST_RUST,
                    Offset(0f, 2.dp.toPx()),
                    Size(size.width, 12.dp.toPx()),
                    CornerRadius(6.dp.toPx())
                )
            }
        }
        Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Broken: the source-offline spot, "No forecast right now", once the source line. */
@Composable
internal fun ForecastBroken(onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(top = AlpyDimens.space48),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AlpyDimens.space12)
    ) {
        Image(painterResource(R.drawable.ski_alpy_spot_source_offline), null, Modifier.width(216.dp))
        Text(
            stringResource(R.string.ski_alpy_forecast_none),
            style = MaterialTheme.typography.titleLarge,
            color = AlpyTheme.colors.title
        )
        com.wetter.ski.feature.alpy.components.FreshnessLine(
            stringResource(R.string.ski_alpy_forecast_service_down),
            status = com.wetter.ski.feature.alpy.components.Freshness.BROKEN,
        )
        AlpyButton(stringResource(R.string.ski_alpy_try_again), onRetry, style = AlpyButtonStyle.OUTLINED)
    }
}

private val KEY_WIDTH = 48.dp
private val COLUMN = 48.dp
private val HEAD_HEIGHT = 16.dp + 4.dp + 32.dp
private val TEMP_BAND = 96.dp
private val PRECIP_BAND = 64.dp
private val DRY_BAND = 32.dp
private val WIND_BAND = 64.dp
private const val STRONG_GUSTS = 50

/** Kit token `--kit-gust-strong` = primitive rust-700 (6.4:1 on white): strong gusts, neither score nor piste. */
private val GUST_RUST = Color(0xFF9A4B12)
