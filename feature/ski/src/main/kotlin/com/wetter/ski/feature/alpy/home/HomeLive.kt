package com.wetter.ski.feature.alpy.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.components.AlpyButton
import com.wetter.ski.feature.alpy.components.AlpyIcon
import com.wetter.ski.feature.alpy.components.DayScoreRowPill
import com.wetter.ski.feature.alpy.components.word
import com.wetter.ski.feature.alpy.data.BriefChange
import com.wetter.ski.feature.alpy.data.BriefReasons
import com.wetter.ski.feature.alpy.data.Reason
import com.wetter.ski.feature.alpy.data.ReasonKind
import com.wetter.ski.feature.alpy.data.ScoreBand
import com.wetter.ski.feature.alpy.data.liftsFrom
import com.wetter.ski.feature.alpy.data.liftsTo
import com.wetter.ski.feature.alpy.map.MapDay
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.visual.TearCard
import com.wetter.ski.feature.planner.data.LiftStatus
import com.wetter.ski.feature.planner.data.Resort
import java.time.format.DateTimeFormatter
import java.util.Locale

/*
 * Home on the ski day (part-5): what changed since last night's brief (`hometoday`), and on the mountain the lift
 * closure as the lead and the last lift down (`live`). Kit: status-card.md, visual-change-card.md, last-lift.md.
 */

/**
 * The closure lead (kv-lead + kit-closure): the area and the day switch, the 40 dp red mark with the block sign, the
 * red title, the reason, and the one Filled "See open lifts". Several closures: one row per lift, at most 3.
 */
@Suppress("LongMethod")
@Composable
internal fun ColumnScope.ClosureLead(
    resort: Resort,
    closures: List<LiftStatus>,
    day: MapDay,
    onDay: (MapDay) -> Unit,
    onLifts: () -> Unit,
) {
    val single = closures.singleOrNull()
    val title = single?.let { stringResource(R.string.ski_alpy_lift_closed, it.name) }
        ?: stringResource(R.string.ski_alpy_lifts_closed, closures.size)
    LeadRow(resort.name, day, onDay)
    Column(
        Modifier.padding(top = AlpyDimens.space8).semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space12)) {
            Box(
                Modifier.size(AlpyDimens.sizeContainerS).clip(AlpyShapes.full)
                    .background(MaterialTheme.colorScheme.error),
                contentAlignment = Alignment.Center,
            ) {
                AlpyIcon(
                    R.drawable.ski_alpy_ic_block,
                    tint = MaterialTheme.colorScheme.onError,
                    size = AlpyDimens.sizeIconFabM,
                )
            }
            Column(
                Modifier.heightIn(min = AlpyDimens.sizeContainerS),
                verticalArrangement = Arrangement.spacedBy(AlpyDimens.space2, Alignment.CenterVertically),
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = AlpyTheme.colors.errorText)
                single?.note?.takeIf { it.isNotBlank() }?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = AlpyTheme.colors.onSurfaceSecondary)
                }
            }
        }
        if (single == null) {
            Column {
                closures.take(MAX_CLOSURES).forEach { lift ->
                    RowDivider(inset = AlpyDimens.space0)
                    Column(Modifier.padding(vertical = AlpyDimens.space12)) {
                        Text(
                            lift.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            lift.note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AlpyTheme.colors.onSurfaceSecondary,
                        )
                    }
                }
                if (closures.size > MAX_CLOSURES) {
                    RowDivider(inset = AlpyDimens.space0)
                    Text(
                        stringResource(R.string.ski_alpy_and_more, closures.size - MAX_CLOSURES),
                        style = MaterialTheme.typography.bodyMedium,
                        color = AlpyTheme.colors.onSurfaceSecondary,
                        modifier = Modifier.padding(top = AlpyDimens.space12),
                    )
                }
            }
        }
        AlpyButton(stringResource(R.string.ski_alpy_see_open_lifts), onLifts, modifier = Modifier.fillMaxWidth())
    }
}

/**
 * The last lift card (kit-lastlift + kv-pass, simplified D368): "Last lift down 16:15" and the ring of time left
 * above the tear, the valley lift and where it leads below. Not interactive: it opens nothing.
 */
@Composable
internal fun LastLiftCard(lastLift: LastLift, stay: String?) {
    val hours = lastLift.left.toMinutes() / MINUTES_PER_HOUR
    val minutes = lastLift.left.toMinutes() % MINUTES_PER_HOUR
    val time = lastLift.time.format(TIME)
    val description = stringResource(R.string.ski_alpy_lastlift_description, time, lastLift.lift, hours, minutes)
    TearCard(
        Modifier.clearAndSetSemantics { contentDescription = description },
        main = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
            ) {
                AlpyIcon(R.drawable.ski_alpy_ic_gondola, tint = AlpyTheme.colors.title, size = AlpyDimens.sizeIconSm)
                Text(
                    stringResource(R.string.ski_alpy_lastlift_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = AlpyTheme.colors.title,
                )
            }
            Row(
                Modifier.padding(top = AlpyDimens.space12),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space16),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AlpyDimens.space2)) {
                    Text(
                        stringResource(R.string.ski_alpy_lastlift_down),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(time, style = AlpyTheme.typography.dataLarge, color = MaterialTheme.colorScheme.onSurface)
                }
                LiftTimer(lastLift, hours, minutes)
            }
        },
        stub = {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(lastLift.lift) }
                    stay?.let {
                        append(" ")
                        append(stringResource(R.string.ski_alpy_lastlift_to, it))
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
    )
}

/**
 * The lift timer S (kit-lift-timer, 112 dp): the full ring is the valley lift's day, the arc from 12 o'clock the time
 * left; under 30 minutes the arc and the number turn red (with the words, never colour alone).
 */
@Composable
private fun LiftTimer(lastLift: LastLift, hours: Long, minutes: Long) {
    val track = MaterialTheme.colorScheme.secondaryContainer
    val arc = if (lastLift.soon) MaterialTheme.colorScheme.error else AlpyTheme.colors.title
    val ink = if (lastLift.soon) AlpyTheme.colors.errorText else AlpyTheme.colors.title
    Box(Modifier.size(TIMER), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(TIMER)) {
            val stroke = RING.toPx()
            val inset = Offset(stroke / 2, stroke / 2)
            val ring = Size(size.width - stroke, size.height - stroke)
            drawArc(track, 0f, FULL_CIRCLE, useCenter = false, topLeft = inset, size = ring, style = Stroke(stroke))
            drawArc(
                arc,
                startAngle = TWELVE_O_CLOCK,
                sweepAngle = FULL_CIRCLE * lastLift.share,
                useCenter = false,
                topLeft = inset,
                size = ring,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                if (hours > 0) "%d:%02d".format(Locale.ROOT, hours, minutes) else minutes.toString(),
                style = AlpyTheme.typography.dataMedium,
                color = ink,
            )
            Text(
                stringResource(if (hours > 0) R.string.ski_alpy_hours_left else R.string.ski_alpy_minutes_left),
                style = MaterialTheme.typography.labelMedium,
                color = if (lastLift.soon) ink else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * The change card (kit-status-card change + kv-pass): "Changed since last night's brief", what changed where, the new
 * pill with "now" and last night's value struck through; under the tear what it means and the top pick.
 */
@Suppress("LongMethod")
@Composable
internal fun ChangeCard(change: BriefChange, state: HomeUiState) {
    val area = state.areas.firstOrNull { it.resort.id == change.areaId } ?: return
    val reason = area.forecast?.let { BriefReasons.main(it, state.date, area.resort.liftsFrom, area.resort.liftsTo) }
    val pick = state.topPick
    val was = stringResource(
        R.string.ski_alpy_band_score,
        ScoreBand.of(change.was).word(),
        "%.1f".format(Locale.ROOT, change.was),
    )
    val stub = listOfNotNull(
        // what it means for the day, with the clock; the change's own picture is the spot beside the title
        reason?.text()?.copy(picture = R.drawable.ski_alpy_reason_clock),
        pick?.let {
            ReasonText(
                R.drawable.ski_alpy_reason_flag,
                it.resort.name,
                stringResource(
                    if (it.resort.id == change.briefTopPickId) {
                        R.string.ski_alpy_still_top_pick
                    } else {
                        R.string.ski_alpy_now_top_pick
                    },
                ),
            )
        },
    )
    TearCard(
        main = {
            Row(horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AlpyDimens.space12)) {
                    Text(
                        stringResource(R.string.ski_alpy_changed_since_brief),
                        style = AlpyTheme.typography.labelSmallProminent,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        changeTitle(reason, area.resort.name),
                        style = MaterialTheme.typography.titleLarge,
                        color = AlpyTheme.colors.title,
                    )
                }
                if (reason?.kind == ReasonKind.WIND) {
                    Image(painterResource(R.drawable.ski_alpy_windsock_spot), null, Modifier.size(SPOT))
                }
            }
            Row(
                Modifier.padding(top = AlpyDimens.space12),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
            ) {
                DayScoreRowPill(change.now, lead = true)
                Text(
                    stringResource(R.string.ski_alpy_now),
                    style = MaterialTheme.typography.bodyLarge,
                    color = AlpyTheme.colors.onSurfaceSecondary,
                )
            }
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, textDecoration = TextDecoration.LineThrough)) {
                        append(was)
                    }
                    append(" ")
                    append(stringResource(R.string.ski_alpy_in_your_brief))
                },
                style = MaterialTheme.typography.bodyMedium,
                color = AlpyTheme.colors.onSurfaceSecondary,
                modifier = Modifier.padding(start = AlpyDimens.space16, top = AlpyDimens.space8),
            )
        },
        stub = { ReasonRows(stub) },
    )
}

/** "Wind at Hochzillertal": what changed, where. */
@Composable
private fun changeTitle(reason: Reason?, areaName: String): String = stringResource(
    when (reason?.kind) {
        ReasonKind.WIND -> R.string.ski_alpy_change_wind
        ReasonKind.SNOW -> R.string.ski_alpy_change_snow
        ReasonKind.SUN -> R.string.ski_alpy_change_sun
        ReasonKind.CLOUD -> R.string.ski_alpy_change_cloud
        ReasonKind.RAIN -> R.string.ski_alpy_change_rain
        null -> R.string.ski_alpy_change_other
    },
    areaName,
)

private val TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private const val MINUTES_PER_HOUR = 60
private const val MAX_CLOSURES = 3
private const val FULL_CIRCLE = 360f
private const val TWELVE_O_CLOCK = -90f
private val TIMER = 112.dp
private val RING = 8.dp
private val SPOT = 48.dp
