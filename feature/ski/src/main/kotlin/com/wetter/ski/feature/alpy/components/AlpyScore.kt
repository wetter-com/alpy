@file:Suppress("TooManyFunctions") // the day score kit: pill, square, mini bars, strip, marker

package com.wetter.ski.feature.alpy.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.HorizontalAlignmentLine
import androidx.compose.ui.layout.layout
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

/**
 * Day score row pill (kit-day-score--row): the band's word and the number in one full pill ("Great 8.2"), on list rows
 * and cards. [lead]: the bigger pill of the change card ("Good 5.4 now").
 */
@Composable
fun DayScoreRowPill(value: Double, modifier: Modifier = Modifier, lead: Boolean = false) {
    val band = ScoreBand.of(value)
    val (container, content) = band.containerColors()
    Row(
        modifier.heightIn(min = AlpyDimens.sizeContainerXs).clip(AlpyShapes.full).background(container)
            .padding(
                horizontal = if (lead) AlpyDimens.space16 else AlpyDimens.space12,
                vertical = if (lead) AlpyDimens.space6 else AlpyDimens.space0,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (lead) AlpyDimens.space8 else AlpyDimens.space6),
    ) {
        Text(
            band.word(),
            style = if (lead) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelLarge,
            color = content,
        )
        Text(
            "%.1f".format(java.util.Locale.ROOT, value),
            style = if (lead) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleSmall,
            color = content,
        )
    }
}

/**
 * Score missing (kit/score-missing.md): in place of the pill and the bars, no number at all; a 32 dp neutral disc with
 * the glyph of what is missing, "Can't judge tomorrow yet" and the reason in plain words.
 */
@Composable
fun ScoreMissing(@DrawableRes icon: Int, title: String, text: String, modifier: Modifier = Modifier) {
    Row(
        modifier.semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space12),
    ) {
        Box(
            Modifier.size(AlpyDimens.sizeContainerXs).clip(AlpyShapes.full)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            AlpyIcon(icon, tint = MaterialTheme.colorScheme.onSecondaryContainer, size = AlpyDimens.sizeIconSm)
        }
        Column(verticalArrangement = Arrangement.spacedBy(AlpyDimens.space2)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

/** Mini hourly bars (markers): 12 bars 07 to 18, 3 wide, 1 apart, heights 12 / 8 / 4; no-lift hours red and low. */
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
            val (height, color) = when {
                !h.lifts || h.band == ScoreBand.POOR -> MINI_POOR to colors[2]
                h.band == ScoreBand.GREAT -> MINI_GREAT to colors[0]
                else -> MINI_GOOD to colors[1]
            }
            Box(Modifier.width(MINI_WIDTH).height(height).clip(AlpyShapes.full).background(color))
        }
    }
}

/** The best window as the strip's caption: a 16 dp clock and "Best conditions 08 to 13" (Title/Small, title ink). */
@Composable
fun BestConditions(from: Int, to: Int, modifier: Modifier = Modifier) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
    ) {
        AlpyIcon(R.drawable.ski_alpy_ic_schedule, tint = AlpyTheme.colors.title, size = 16.dp)
        Text(
            stringResource(R.string.ski_alpy_best_skiing, hourLabel(from), hourLabel(to)),
            style = MaterialTheme.typography.titleSmall,
            color = AlpyTheme.colors.title,
        )
    }
}

/**
 * The hour strip (kit hour strip, r6 kv-answer): the best conditions caption, 12 bars 07 to 18 with round top caps and
 * a 3 dp tertiary line over the best hours, the axis every second hour. Lean (D256): no colour key, no lift bracket;
 * the hours and the lift hours are in the accessible name. Hours without lifts are red at the poor height.
 */
@Suppress("LongMethod")
@Composable
fun HourStrip(
    score: DayScore,
    liftsFrom: LocalTime,
    liftsTo: LocalTime,
    modifier: Modifier = Modifier,
) {
    val hours = DayScoreCalculator.STRIP_HOURS.map { h -> score.hours.firstOrNull { it.hour == h } }
    val first = DayScoreCalculator.STRIP_HOURS.first
    val count = hours.size
    val description = stringResource(R.string.ski_alpy_lifts_from_to, liftsFrom.toString(), liftsTo.toString())
    Column(
        modifier.semantics(mergeDescendants = true) { contentDescription = description },
        verticalArrangement = Arrangement.spacedBy(AlpyDimens.space8)
    ) {
        if (score.bestFrom != null && score.bestTo != null) BestConditions(score.bestFrom, score.bestTo)
        BoxWithConstraints(Modifier.fillMaxWidth().height(LARGE_GREAT + BEST_MARK + AlpyDimens.space4)) {
            val step = (maxWidth + BAR_GAP) / count
            if (score.bestFrom != null && score.bestTo != null) {
                val from = (score.bestFrom - first).coerceAtLeast(0)
                val span = (score.bestTo - score.bestFrom).coerceAtLeast(1)
                Box(
                    Modifier.offset(x = step * from).width(step * span - BAR_GAP).height(BEST_MARK)
                        .clip(AlpyShapes.full).background(MaterialTheme.colorScheme.tertiary),
                )
            }
            Row(
                Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(BAR_GAP),
                verticalAlignment = Alignment.Bottom,
            ) {
                hours.forEach { h ->
                    val (height, color) = when {
                        h == null -> 0.dp to Color.Transparent
                        !h.lifts || h.band == ScoreBand.POOR -> LARGE_POOR to ScoreBand.POOR.color()
                        h.band == ScoreBand.GREAT -> LARGE_GREAT to ScoreBand.GREAT.color()
                        else -> LARGE_GOOD to ScoreBand.GOOD.color()
                    }
                    Box(
                        Modifier.weight(1f).height(height)
                            .clip(RoundedCornerShape(BAR_CAP, BAR_CAP, 2.dp, 2.dp))
                            .background(color),
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(BAR_GAP)) {
            DayScoreCalculator.STRIP_HOURS.forEach { h ->
                Text(
                    if ((h - first) % 2 == 0) hourLabel(h) else "",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Score marker (kit/score-marker.md, D300, D311, D380): white body with the day score (and the heart for your areas)
 * and the mini bars, the pointer down to the area and the area's short name under the tip. [dark]: the area the sheet
 * shows (tapped, or the top pick while nothing is tapped). Without a score a word ([noScore]) in the number's place.
 */
@Suppress("CyclomaticComplexMethod", "LongMethod", "LongParameterList")
@Composable
fun ScoreMarker(
    name: String,
    score: DayScore?,
    modifier: Modifier = Modifier,
    favourite: Boolean = false,
    dark: Boolean = false,
    noScore: String = stringResource(R.string.ski_alpy_marker_no_score_word),
    onClick: (() -> Unit)? = null,
) {
    val body = if (dark) AlpyDarkScore.surface else MaterialTheme.colorScheme.surfaceContainerLowest
    val valueColor = if (dark) AlpyDarkScore.onSurface else AlpyTheme.colors.title
    val corner = if (dark) AlpyDimens.space16 else AlpyDimens.space12
    val shape = RoundedCornerShape(corner)
    val description = score?.let { stringResource(R.string.ski_alpy_marker_description, name, it.label) }
        ?: stringResource(R.string.ski_alpy_marker_no_score, name)
    Column(
        modifier.semantics(mergeDescendants = true) { contentDescription = description }
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier.alpyShadow(if (dark) AlpyTheme.elevation.level4 else AlpyTheme.elevation.level2, corner)
                .clip(shape).background(body).widthIn(min = AlpyDimens.sizeContainerS)
                .padding(
                    horizontal = if (dark) AlpyDimens.space12 else AlpyDimens.space8,
                    vertical = if (dark) AlpyDimens.space8 else AlpyDimens.space6,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4),
        ) {
            if (score == null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space4),
                ) {
                    Text(
                        noScore,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (dark) AlpyDarkScore.onSurface else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                    if (favourite) {
                        AlpyIcon(
                            R.drawable.ski_alpy_ic_favorite_filled,
                            tint = if (dark) AlpyDarkScore.onSurface else AlpyTheme.colors.favourite,
                            size = 12.dp,
                        )
                    }
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space2)
                ) {
                    Text(
                        score.label,
                        style = if (dark) MaterialTheme.typography.titleLarge else AlpyTheme.typography.dataSmall,
                        color = valueColor,
                    )
                    if (favourite) {
                        AlpyIcon(
                            R.drawable.ski_alpy_ic_favorite_filled,
                            tint = if (dark) AlpyDarkScore.onSurface else AlpyTheme.colors.favourite,
                            size = 16.dp
                        )
                    }
                }
                HourBarsMini(score.hours, dark = dark)
            }
        }
        Canvas(
            Modifier.size(width = AlpyDimens.space12, height = AlpyDimens.space6).layout { measurable, constraints ->
                val p = measurable.measure(constraints)
                layout(p.width, p.height, mapOf(MarkerTip to p.height)) { p.place(0, 0) }
            },
        ) {
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width / 2, size.height)
                close()
            }
            drawPath(path, body)
        }
        Text(
            name,
            style = if (dark) MaterialTheme.typography.titleSmall else AlpyTheme.typography.labelSmallProminent,
            color = AlpyTheme.colors.title,
            maxLines = 1,
            modifier = Modifier.padding(top = AlpyDimens.space2).labelHalo(),
        )
    }
}

/** Where the marker's pointer ends (its tip sits on the area; the name label hangs under it). */
val MarkerTip = HorizontalAlignmentLine(::minOf)

/** The land-colour halo behind a map label, so it reads over roads and rivers. */
private fun Modifier.labelHalo(): Modifier = drawBehind {
    drawRoundRect(LandHalo, cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2))
}

private val LandHalo = Color(LAND_HALO)
private const val LAND_HALO = 0xB3EEF2F6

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
private val BAR_GAP = 6.dp
private val BAR_CAP = 10.dp
private val BEST_MARK = 3.dp
