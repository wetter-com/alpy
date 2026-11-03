@file:Suppress("TooManyFunctions") // the day score kit: pill, square, mini bars, strip, marker

package com.wetter.ski.feature.alpy.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.data.DayScore
import com.wetter.ski.feature.alpy.data.DayScoreCalculator
import com.wetter.ski.feature.alpy.data.HourScore
import com.wetter.ski.feature.alpy.data.ScoreBand
import com.wetter.ski.feature.alpy.theme.AlpyDarkColors
import com.wetter.ski.feature.alpy.theme.AlpyDarkScheme
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.theme.alpyShadow
import java.time.LocalTime

@Composable
fun ScoreBand.color(): Color = when (this) {
    ScoreBand.GREAT -> AlpyTheme.colors.scoreGreat
    ScoreBand.GOOD -> AlpyTheme.colors.scoreGood
    ScoreBand.POOR -> AlpyTheme.colors.scorePoor
}

@Composable
private fun ScoreBand?.containerColors(): Pair<Color, Color> = when (this) {
    ScoreBand.GREAT -> AlpyTheme.colors.scoreGreatContainer to AlpyTheme.colors.scoreOnGreatContainer
    ScoreBand.GOOD -> AlpyTheme.colors.scoreGoodContainer to AlpyTheme.colors.scoreOnGoodContainer
    ScoreBand.POOR -> AlpyTheme.colors.scorePoorContainer to AlpyTheme.colors.scoreOnPoorContainer
    null -> AlpyTheme.colors.scoreNoneContainer to AlpyTheme.colors.scoreOnNoneContainer
}

@Composable
fun ScoreBand.verdict(): String = stringResource(
    when (this) {
        ScoreBand.GREAT -> R.string.ski_alpy_verdict_great
        ScoreBand.GOOD -> R.string.ski_alpy_verdict_good
        ScoreBand.POOR -> R.string.ski_alpy_verdict_poor
    },
)

@Composable
fun ScoreBand.word(): String = stringResource(
    when (this) {
        ScoreBand.GREAT -> R.string.ski_alpy_band_great
        ScoreBand.GOOD -> R.string.ski_alpy_band_good
        ScoreBand.POOR -> R.string.ski_alpy_band_poor
    },
)

/** "08" */
fun hourLabel(hour: Int): String = "%02d".format(hour)

/**
 * Day score pill: the number and the verdict as one unit ("9.0 Great ski day"); [large] on the ski area page.
 * Without a score: `remove` and the reason ([noScore]).
 */
@Composable
fun DayScorePill(score: DayScore?, noScore: String, modifier: Modifier = Modifier, large: Boolean = false) {
    val (container, content) = score?.band.containerColors()
    Row(
        modifier.clip(AlpyShapes.medium).background(container)
            .padding(
                horizontal = if (large) AlpyDimens.space16 else AlpyDimens.space12,
                vertical = if (large) AlpyDimens.space6 else AlpyDimens.space4,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (large) AlpyDimens.space12 else AlpyDimens.space8),
    ) {
        if (score == null) {
            AlpyIcon(
                R.drawable.ski_alpy_ic_remove,
                contentDescription = stringResource(R.string.ski_alpy_no_day_score),
                tint = content,
                size = AlpyDimens.sizeIconSm,
            )
            Text(noScore, style = MaterialTheme.typography.titleSmall, color = content)
        } else {
            Text(
                score.label,
                style = if (large) AlpyTheme.typography.dataLarge else AlpyTheme.typography.dataMedium,
                color = content,
            )
            Text(
                score.band.verdict(),
                style = if (large) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                color = content,
            )
        }
    }
}

/** Day score S square (list rows): 32, corner 8, the number in the band's tone. */
@Composable
fun DayScoreSquare(score: Double?, modifier: Modifier = Modifier, size: Dp = AlpyDimens.sizeContainerXs) {
    val band = score?.let(ScoreBand::of)
    val (container, content) = band.containerColors()
    Box(modifier.size(size).clip(AlpyShapes.small).background(container), contentAlignment = Alignment.Center) {
        if (score == null) {
            AlpyIcon(R.drawable.ski_alpy_ic_remove, tint = content, size = AlpyDimens.sizeIconSm)
        } else {
            Text(
                "%.1f".format(java.util.Locale.ROOT, score),
                style = MaterialTheme.typography.titleSmall.merge(
                    AlpyTheme.typography.dataSmall.copy(
                        fontSize = MaterialTheme.typography.titleSmall.fontSize,
                        lineHeight = MaterialTheme.typography.titleSmall.lineHeight,
                    )
                ),
                color = content,
            )
        }
    }
}

/** Mini hourly bars (markers, list rows): 12 bars 07 to 18, 3 wide, 1 apart, heights 12 / 8 / 4. */
@Composable
fun HourBarsMini(hours: List<HourScore>, modifier: Modifier = Modifier, dark: Boolean = false) {
    val colors = if (dark) {
        listOf(AlpyDarkScore.great, AlpyDarkScore.good, AlpyDarkScore.poor)
    } else {
        listOf(ScoreBand.GREAT.color(), ScoreBand.GOOD.color(), ScoreBand.POOR.color())
    }
    Row(
        modifier.height(MINI_GREAT),
        horizontalArrangement = Arrangement.spacedBy(1.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        hours.forEach { h ->
            val (height, color) = when (h.band) {
                ScoreBand.GREAT -> MINI_GREAT to colors[0]
                ScoreBand.GOOD -> MINI_GOOD to colors[1]
                ScoreBand.POOR -> MINI_POOR to colors[2]
            }
            Box(Modifier.width(MINI_WIDTH).height(height).clip(AlpyShapes.full).background(color))
        }
    }
}

/** The best hours chip: day score icon + "Best skiing 08 to 13", tertiary container. */
@Composable
fun BestSkiingChip(from: Int, to: Int, modifier: Modifier = Modifier) {
    Row(
        modifier.height(AlpyDimens.space24).clip(AlpyShapes.small)
            .background(MaterialTheme.colorScheme.tertiaryContainer).padding(horizontal = AlpyDimens.space8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space4),
    ) {
        AlpyIcon(R.drawable.ski_alpy_ic_day_score, tint = MaterialTheme.colorScheme.onTertiaryContainer, size = 16.dp)
        Text(
            stringResource(R.string.ski_alpy_best_skiing, hourLabel(from), hourLabel(to)),
            style = AlpyTheme.typography.labelSmallProminent,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            maxLines = 1,
        )
    }
}

/** Legend: a mini bar of each height and its word (Great · Good · Poor). */
@Composable
fun HourLegend(modifier: Modifier = Modifier) {
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(
            ScoreBand.GREAT to MINI_GREAT,
            ScoreBand.GOOD to MINI_GOOD,
            ScoreBand.POOR to MINI_POOR
        ).forEach { (band, h) ->
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space6)) {
                Box(
                    Modifier.padding(bottom = AlpyDimens.space2).width(AlpyDimens.space4).height(h)
                        .clip(AlpyShapes.full).background(band.color()),
                )
                Text(
                    band.word(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * The large hour strip (sheets and pages): best chip and legend, one segment per hour 07 to 18 with the best window
 * band behind, the axis every second hour and the lift hours bracket.
 */
@Suppress("LongMethod")
@Composable
fun HourStrip(
    score: DayScore,
    liftsFrom: LocalTime,
    liftsTo: LocalTime,
    modifier: Modifier = Modifier,
    background: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
) {
    val hours = DayScoreCalculator.STRIP_HOURS.map { h -> score.hours.firstOrNull { it.hour == h } }
    val first = DayScoreCalculator.STRIP_HOURS.first
    val count = hours.size
    val description = stringResource(R.string.ski_alpy_lifts_from_to, liftsFrom.toString(), liftsTo.toString())
    Column(
        modifier.semantics { contentDescription = description },
        verticalArrangement = Arrangement.spacedBy(AlpyDimens.space8)
    ) {
        Row(Modifier.fillMaxWidth().height(AlpyDimens.space24), verticalAlignment = Alignment.CenterVertically) {
            if (score.bestFrom != null && score.bestTo != null) BestSkiingChip(score.bestFrom, score.bestTo)
            Spacer(Modifier.weight(1f))
            HourLegend()
        }
        BoxWithConstraints(Modifier.fillMaxWidth().height(LARGE_GREAT + AlpyDimens.space8)) {
            val inner = maxWidth - AlpyDimens.space8
            val step = (inner + AlpyDimens.space4) / count
            if (score.bestFrom != null && score.bestTo != null) {
                val from = (score.bestFrom - first).coerceAtLeast(0)
                val span = (score.bestTo - score.bestFrom).coerceAtLeast(1)
                Box(
                    Modifier.offset(x = step * from).width(step * span + AlpyDimens.space4).fillMaxHeight()
                        .padding(
                            bottom = 0.dp
                        ).clip(AlpyShapes.small).background(MaterialTheme.colorScheme.tertiaryContainer),
                )
            }
            Row(
                Modifier.fillMaxSize().padding(
                    start = AlpyDimens.space4,
                    end = AlpyDimens.space4,
                    top = AlpyDimens.space4
                ),
                horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space4),
                verticalAlignment = Alignment.Bottom,
            ) {
                hours.forEach { h ->
                    val (height, color) = when (h?.band) {
                        ScoreBand.GREAT -> LARGE_GREAT to ScoreBand.GREAT.color()
                        ScoreBand.GOOD -> LARGE_GOOD to ScoreBand.GOOD.color()
                        ScoreBand.POOR -> LARGE_POOR to ScoreBand.POOR.color()
                        null -> 0.dp to Color.Transparent
                    }
                    Box(
                        Modifier.weight(1f).height(height)
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(4.dp, 4.dp, 2.dp, 2.dp))
                            .background(color),
                    )
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = AlpyDimens.space4),
            horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space4)
        ) {
            DayScoreCalculator.STRIP_HOURS.forEach { h ->
                Text(
                    if ((h - first) % 2 == 0) hourLabel(h) else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                )
            }
        }
        LiftsBracket(liftsFrom, liftsTo, first, count, background)
    }
}

/** A 2 dp outline dimension line from the first to the last lift, "Lifts 08:30 to 16:30" centred on it. */
@Composable
private fun LiftsBracket(from: LocalTime, to: LocalTime, firstHour: Int, hours: Int, background: Color) {
    val start = ((from.hour + from.minute / MINUTES) - firstHour) / hours
    val end = ((to.hour + to.minute / MINUTES) - firstHour) / hours
    val outline = MaterialTheme.colorScheme.outline
    BoxWithConstraints(Modifier.fillMaxWidth().height(AlpyDimens.space16).padding(horizontal = AlpyDimens.space4)) {
        Canvas(Modifier.fillMaxSize()) {
            val x0 = size.width * start.toFloat()
            val x1 = size.width * end.toFloat()
            val top = size.height / 2 - AlpyDimens.space4.toPx()
            val bottom = top + AlpyDimens.space8.toPx()
            val stroke = AlpyDimens.strokeIndicator.toPx()
            val path = Path().apply {
                moveTo(x0, top)
                lineTo(x0, bottom)
                lineTo(x1, bottom)
                lineTo(x1, top)
            }
            drawPath(path, outline, style = androidx.compose.ui.graphics.drawscope.Stroke(stroke))
        }
        Text(
            stringResource(R.string.ski_alpy_lifts_from_to, from.toString(), to.toString()),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.Center)
                .offset(x = maxWidth * ((start + end) / 2 - HALF).toFloat())
                .background(background).padding(horizontal = AlpyDimens.space6),
        )
    }
}

/**
 * Score marker: white body with the day score and the mini bars, pointer down to the area; [top] is the dark top
 * pick with the name; no score shows `remove` (no number, no bar).
 */
@Suppress("CyclomaticComplexMethod", "LongMethod", "LongParameterList")
@Composable
fun ScoreMarker(
    name: String,
    score: DayScore?,
    modifier: Modifier = Modifier,
    favourite: Boolean = false,
    top: Boolean = false,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val dark = top
    val body = if (dark) AlpyDarkScore.surface else MaterialTheme.colorScheme.surfaceContainerLowest
    val valueColor = if (dark) AlpyDarkScore.onSurface else AlpyTheme.colors.title
    val corner = if (top) AlpyDimens.space16 else AlpyDimens.space12
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(corner)
    val description = score?.let { stringResource(R.string.ski_alpy_marker_description, name, it.label) }
        ?: stringResource(R.string.ski_alpy_marker_no_score, name)
    Column(
        modifier.semantics { contentDescription = description }
            .then(if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier.alpyShadow(if (top || selected) AlpyTheme.elevation.level4 else AlpyTheme.elevation.level2, corner)
                .then(
                    if (selected) {
                        Modifier.border(AlpyDimens.strokeControl, MaterialTheme.colorScheme.secondary, shape)
                    } else {
                        Modifier
                    },
                )
                .clip(shape).background(body).widthIn(min = AlpyDimens.sizeContainerS)
                .padding(
                    start = if (top) AlpyDimens.space12 else AlpyDimens.space8,
                    end = if (top) AlpyDimens.space12 else AlpyDimens.space8,
                    top = if (top) AlpyDimens.space6 else AlpyDimens.space4,
                    bottom = AlpyDimens.space8,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4),
        ) {
            if (top) {
                Text(
                    name,
                    style = AlpyTheme.typography.labelSmallProminent,
                    color = AlpyDarkScore.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            if (score == null) {
                AlpyIcon(
                    R.drawable.ski_alpy_ic_remove,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    size = AlpyDimens.sizeIconSm
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space2)
                ) {
                    Text(
                        score.label,
                        style = if (top) MaterialTheme.typography.titleLarge else AlpyTheme.typography.dataSmall,
                        color = valueColor,
                    )
                    if (favourite) {
                        AlpyIcon(
                            R.drawable.ski_alpy_ic_favorite_filled,
                            tint = AlpyTheme.colors.favourite,
                            size = 16.dp
                        )
                    }
                }
                HourBarsMini(score.hours, dark = dark)
            }
        }
        Canvas(Modifier.size(width = AlpyDimens.space12, height = AlpyDimens.space6)) {
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width / 2, size.height)
                close()
            }
            drawPath(path, body)
        }
    }
}

/** The Dark roles of the top pick marker (kit: its body is `data-theme="dark"`), from the generated tokens. */
internal object AlpyDarkScore {
    val surface = AlpyDarkScheme.surfaceContainerLowest
    val onSurface = AlpyDarkScheme.onSurface
    val onSurfaceVariant = AlpyDarkScheme.onSurfaceVariant
    val great = AlpyDarkColors.scoreGreat
    val good = AlpyDarkColors.scoreGood
    val poor = AlpyDarkColors.scorePoor
}

private val MINI_WIDTH = 3.dp
private val MINI_GREAT = 12.dp
private val MINI_GOOD = 8.dp
private val MINI_POOR = 4.dp
private val LARGE_GREAT = 32.dp
private val LARGE_GOOD = 20.dp
private val LARGE_POOR = 8.dp
private const val MINUTES = 60.0
private const val HALF = 0.5
