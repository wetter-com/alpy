@file:Suppress("TooManyFunctions")

package com.wetter.ski.feature.planner.brief

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.data.ChangeKind
import com.wetter.ski.feature.planner.data.EveningBrief
import com.wetter.ski.feature.planner.data.LiftState
import com.wetter.ski.feature.planner.data.LiftStatus
import com.wetter.ski.feature.planner.data.MockSkiData
import com.wetter.ski.feature.planner.data.MorningUpdate
import com.wetter.ski.feature.planner.data.PlanStep
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.data.WeatherState
import com.wetter.ski.feature.planner.designsystem.BestWindowTimeline
import com.wetter.ski.feature.planner.designsystem.DataAgeIcon
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PlannerIcons
import com.wetter.ski.feature.planner.designsystem.VerdictBadge
import com.wetter.ski.feature.planner.designsystem.WeatherGlyph
import com.wetter.ski.feature.planner.designsystem.countUpText
import com.wetter.ski.feature.planner.formatDrive
import com.wetter.ski.feature.planner.preview.PlannerPreview
import java.time.LocalDate

fun tomorrowLabel(): String = LocalDate.now().plusDays(1).format(com.wetter.ski.feature.planner.DayNameFormat)

/** "First lift **08:30** · 42 min drive" */
@Composable
fun FirstLiftLine(firstLift: String, driveMinutes: Int) {
    val line = stringResource(R.string.ski_planner_brief_first_lift_line, firstLift, formatDrive(driveMinutes))
    val liftAt = line.indexOf(firstLift)
    Text(
        buildAnnotatedString {
            append(line)
            if (liftAt >= 0) addStyle(SpanStyle(fontWeight = FontWeight.ExtraBold), liftAt, liftAt + firstLift.length)
        },
        style = MaterialTheme.typography.bodyLarge,
        color = PlannerColors.inkMuted,
        fontSize = 17.sp,
    )
}

/** Timeline card of the evening brief: best window and the plan steps. */
@Composable
fun BriefTimelineCard(brief: EveningBrief, modifier: Modifier = Modifier, compact: Boolean = false) {
    PlannerCard(modifier.fillMaxWidth()) {
        BestWindowTimeline(brief.timelineFrom, brief.timelineTo, brief.bestFrom, brief.bestTo)
        Spacer(Modifier.height(8.dp))
        if (compact) {
            brief.steps.take(COMPACT_STEPS).forEach { PlanStepRow(it, showDetail = false) }
        } else {
            brief.steps.forEach { PlanStepRow(it) }
        }
    }
}

/** The two highlight tiles under the timeline: fresh snow overnight, sunny-from time. */
@Composable
fun BriefHighlightTiles(resort: Resort) {
    val sunTime = Regex("""\d{2}:\d{2}""").find(resort.sunNote)?.value
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PlannerCard(Modifier.weight(1f)) {
            WeatherGlyph(WeatherState.LIGHT_SNOW, Modifier.size(32.dp))
            Text(
                countUpText("${resort.newSnowCm} cm"),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                stringResource(R.string.ski_planner_brief_fresh_snow_overnight),
                style = MaterialTheme.typography.bodyMedium,
                color = PlannerColors.inkMuted
            )
        }
        PlannerCard(Modifier.weight(1f)) {
            WeatherGlyph(WeatherState.SUNNY, Modifier.size(32.dp))
            Text(
                sunTime ?: stringResource(R.string.ski_planner_brief_sun),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                resort.sunNote.replace(sunTime ?: "", "").trim().lowercase(),
                style = MaterialTheme.typography.bodyMedium,
                color = PlannerColors.inkMuted
            )
        }
    }
}

/** Onboarding step 3: a sample of the evening brief the user will get. */
@Composable
fun SampleEveningBrief(brief: EveningBrief, resort: Resort, modifier: Modifier = Modifier) {
    Column(modifier) {
        com.wetter.ski.feature.planner.designsystem.Eyebrow(
            stringResource(R.string.ski_planner_brief_sample_eyebrow, tomorrowLabel())
        )
        Text(resort.name, style = MaterialTheme.typography.headlineSmall)
        FirstLiftLine(brief.firstLift, brief.driveMinutes)
        Spacer(Modifier.height(12.dp))
        BriefTimelineCard(brief, compact = true)
    }
}

@Composable
fun PlanStepRow(step: PlanStep, active: Boolean = false, done: Boolean = false, showDetail: Boolean = true) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.Top) {
        Text(
            step.time,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = if (done) PlannerColors.inkFaint else PlannerColors.ink,
            modifier = Modifier.width(62.dp)
        )
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (active) {
                    Box(
                        Modifier.size(8.dp).clip(CircleShape).background(PlannerColors.ink)
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    step.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                    color = if (done) PlannerColors.inkFaint else PlannerColors.ink
                )
            }
            if (showDetail) {
                step.detail?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = PlannerColors.inkMuted
                    )
                }
            }
            if (showDetail && step.couldChange) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                    DataAgeIcon()
                    Spacer(Modifier.width(5.dp))
                    Text(
                        stringResource(R.string.ski_planner_brief_could_change),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = PlannerColors.warnInk
                    )
                }
            }
        }
    }
}

/** Morning update (moodboard): "Your plan still holds" and only the overnight changes. */
@Suppress("LongMethod")
@Composable
fun MorningUpdateCard(update: MorningUpdate, modifier: Modifier = Modifier) {
    PlannerCard(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(
                    38.dp
                ).clip(CircleShape).background(if (update.planStillHolds) PlannerColors.ink else PlannerColors.warn),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (update.planStillHolds) Icons.Filled.Check else Icons.Filled.PriorityHigh,
                    null,
                    tint = PlannerColors.onPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    stringResource(
                        if (update.planStillHolds) {
                            R.string.ski_planner_brief_plan_holds
                        } else {
                            R.string.ski_planner_brief_plan_changed
                        }
                    ),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(update.summary, style = MaterialTheme.typography.bodyMedium, color = PlannerColors.inkMuted)
            }
        }
        Spacer(Modifier.height(6.dp))
        update.changes.forEach { c ->
            HorizontalDivider(color = PlannerColors.outline, modifier = Modifier.padding(start = 52.dp))
            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(52.dp), contentAlignment = Alignment.CenterStart) {
                    when {
                        c.from.isEmpty() -> DataAgeIcon(size = 18.dp)
                        c.kind == ChangeKind.SNOW -> WeatherGlyph(WeatherState.LIGHT_SNOW, Modifier.size(34.dp))
                        c.kind == ChangeKind.LIFT -> Icon(
                            PlannerIcons.Gondola,
                            null,
                            tint = PlannerColors.ink,
                            modifier = Modifier.size(26.dp)
                        )
                        c.kind == ChangeKind.WIND -> Icon(
                            PlannerIcons.Wind,
                            null,
                            tint = PlannerColors.ink,
                            modifier = Modifier.size(26.dp)
                        )
                        else -> Icon(
                            PlannerIcons.Temperature,
                            null,
                            tint = PlannerColors.ink,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text(c.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (c.from.isNotEmpty()) changeText(c.from, c.to) else AnnotatedString(c.note.orEmpty()),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (c.from.isEmpty()) FontWeight.Bold else FontWeight.Normal,
                        color = if (c.from.isEmpty()) PlannerColors.warnInk else PlannerColors.inkMuted,
                    )
                }
                VerdictBadge(c.verdict)
            }
        }
    }
}

/** "11 cm → 15 cm" becomes "11 → 15 cm" (moodboard); the arrow is set bold so it reads at body size. */
fun changeText(from: String, to: String): AnnotatedString {
    val unit = from.substringAfter(' ', "")
    val start = if (unit.isNotEmpty() && to.endsWith(" $unit")) from.substringBefore(' ') else from
    return buildAnnotatedString {
        append(start)
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(" → ") }
        append(to)
    }
}

/**
 * "Lifts right now". Collapsed it shows one running lift plus the one to watch (moodboard resort detail);
 * [onToggle] null = always the full list with the open count (day plan).
 */
@Composable
fun LiftsNowCard(resort: Resort, expanded: Boolean, onToggle: (() -> Unit)?) {
    PlannerCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.ski_planner_brief_lifts_right_now),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
            if (onToggle != null) {
                Text(
                    if (expanded) {
                        stringResource(R.string.ski_planner_brief_show_less)
                    } else {
                        stringResource(R.string.ski_planner_brief_see_all, resort.liftsTotal)
                    },
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.clip(
                        RoundedCornerShape(12.dp)
                    ).clickable(onClick = onToggle).padding(horizontal = 8.dp, vertical = 12.dp),
                )
            } else {
                Text(
                    stringResource(
                        R.string.ski_planner_brief_lifts_open_count,
                        "${resort.liftsOpen}/${resort.liftsTotal}"
                    ),
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
        val atRisk = resort.lifts.firstOrNull { it.state == LiftState.COULD_CLOSE || it.state == LiftState.CLOSED }
        val shown = if (expanded) {
            resort.lifts
        } else {
            resort.lifts.filter {
                it != atRisk
            }.take(if (atRisk != null) 1 else 2) + listOfNotNull(atRisk)
        }
        shown.forEach { lift ->
            HorizontalDivider(color = PlannerColors.outline)
            LiftRow(lift)
        }
        if (resort.lifts.isEmpty()) {
            Text(
                stringResource(R.string.ski_planner_brief_no_live_lifts),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

/** Live lift row: navy dot when open, dashed brown circle when it could close. */
@Composable
fun LiftRow(lift: LiftStatus) {
    val noteColor = when (lift.state) {
        LiftState.OPEN -> PlannerColors.inkMuted
        LiftState.OPENS_LATER -> PlannerColors.sunInk
        LiftState.COULD_CLOSE -> PlannerColors.warnInk
        LiftState.CLOSED -> PlannerColors.errorText
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(26.dp)) {
            when (lift.state) {
                LiftState.OPEN -> Box(Modifier.size(9.dp).clip(CircleShape).background(PlannerColors.ink))
                LiftState.COULD_CLOSE -> DataAgeIcon(size = 15.dp)
                LiftState.OPENS_LATER -> Box(Modifier.size(9.dp).clip(CircleShape).background(PlannerColors.sun))
                LiftState.CLOSED -> Box(Modifier.size(9.dp).clip(CircleShape).background(PlannerColors.bad))
            }
        }
        Text(lift.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Text(
            lift.note,
            style = MaterialTheme.typography.bodyMedium,
            color = noteColor,
            fontWeight = if (lift.state == LiftState.COULD_CLOSE || lift.state == LiftState.CLOSED) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            }
        )
    }
}

/** Leave-by time from drive time and first lift (journey O13). */
@Composable
fun LeaveByBanner(leaveBy: String, firstLift: String, driveMinutes: Int, modifier: Modifier = Modifier) {
    PlannerCard(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(PlannerColors.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.DirectionsCar, null, tint = PlannerColors.ink)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    stringResource(R.string.ski_planner_brief_leave_by, leaveBy),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    stringResource(R.string.ski_planner_brief_drive_first_lift, formatDrive(driveMinutes), firstLift),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlannerColors.inkMuted
                )
            }
        }
    }
}

/** The evening brief shows three one-line steps (moodboard); the day plan has the rest. */
private const val COMPACT_STEPS = 3

@PreviewLightDark
@Composable
private fun EveningBriefPiecesPreview() {
    val resort = MockSkiData.resorts.first()
    val brief = MockSkiData.eveningBrief(resort)
    PlannerPreview {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FirstLiftLine(brief.firstLift, brief.driveMinutes)
            BriefTimelineCard(brief)
            BriefHighlightTiles(resort)
            LeaveByBanner(brief.leaveBy, brief.firstLift, brief.driveMinutes)
        }
    }
}

@PreviewLightDark
@Composable
private fun SampleEveningBriefPreview() {
    val resort = MockSkiData.resorts.first()
    PlannerPreview {
        SampleEveningBrief(MockSkiData.eveningBrief(resort), resort, Modifier.padding(16.dp))
    }
}

@PreviewLightDark
@Composable
private fun PlanStepRowStatesPreview() {
    val steps = MockSkiData.eveningBrief(MockSkiData.resorts.first()).steps
    PlannerPreview {
        Column(Modifier.padding(16.dp)) {
            PlanStepRow(steps[0], done = true)
            PlanStepRow(steps[1], active = true)
            PlanStepRow(steps[2], showDetail = false)
            PlanStepRow(steps.last())
        }
    }
}

@PreviewLightDark
@Composable
private fun MorningUpdateCardPreview() {
    val update = MockSkiData.morningUpdate(MockSkiData.resorts.first())
    PlannerPreview {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MorningUpdateCard(update)
            MorningUpdateCard(update.copy(planStillHolds = false))
        }
    }
}

@PreviewLightDark
@Composable
private fun LiftsNowCardPreview() {
    val resort = MockSkiData.resorts.first()
    PlannerPreview {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            LiftsNowCard(resort, expanded = false, onToggle = {})
            LiftsNowCard(resort, expanded = true, onToggle = null)
            LiftsNowCard(resort.copy(lifts = emptyList()), expanded = true, onToggle = null)
        }
    }
}
