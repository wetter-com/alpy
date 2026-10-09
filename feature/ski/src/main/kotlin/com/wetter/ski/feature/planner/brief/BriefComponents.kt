package com.wetter.ski.feature.planner.brief

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wetter.ski.feature.planner.data.ChangeKind
import com.wetter.ski.feature.planner.data.EveningBrief
import com.wetter.ski.feature.planner.data.Freshness
import com.wetter.ski.feature.planner.data.LiftState
import com.wetter.ski.feature.planner.data.LiftStatus
import com.wetter.ski.feature.planner.data.MorningUpdate
import com.wetter.ski.feature.planner.data.PlanStep
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.data.WeatherState
import com.wetter.ski.feature.planner.designsystem.BestWindowTimeline
import com.wetter.ski.feature.planner.designsystem.DataAgeIcon
import com.wetter.ski.feature.planner.designsystem.LiftIcon
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PlannerIcons
import com.wetter.ski.feature.planner.designsystem.RiskNote
import com.wetter.ski.feature.planner.designsystem.VerdictBadge
import com.wetter.ski.feature.planner.designsystem.WeatherGlyph
import com.wetter.ski.feature.planner.onboarding.formatDrive
import java.time.LocalDate
import java.time.format.DateTimeFormatter

fun tomorrowLabel(): String = LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("EEEE"))

/** "First lift **08:30** · 42 min drive" */
@Composable
fun FirstLiftLine(firstLift: String, driveMinutes: Int) {
    Text(
        buildAnnotatedString {
            append("First lift ")
            withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append(firstLift) }
            append(" · ${formatDrive(driveMinutes)} drive")
        },
        style = MaterialTheme.typography.bodyLarge, color = PlannerColors.inkMuted, fontSize = 17.sp,
    )
}

/** Timeline card of the evening brief: best window and the plan steps. */
@Composable
fun BriefTimelineCard(brief: EveningBrief, compact: Boolean = false, modifier: Modifier = Modifier) {
    PlannerCard(modifier.fillMaxWidth()) {
        BestWindowTimeline(brief.timelineFrom, brief.timelineTo, brief.bestFrom, brief.bestTo)
        Spacer(Modifier.height(8.dp))
        (if (compact) brief.steps.take(3) else brief.steps).forEach { PlanStepRow(it) }
    }
}

/** The two highlight tiles under the timeline: fresh snow overnight, sunny-from time. */
@Composable
fun BriefHighlightTiles(resort: Resort) {
    val sunTime = Regex("""\d{2}:\d{2}""").find(resort.sunNote)?.value
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PlannerCard(Modifier.weight(1f)) {
            WeatherGlyph(WeatherState.LIGHT_SNOW, Modifier.size(32.dp))
            Text("${resort.newSnowCm} cm", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 6.dp))
            Text("fresh snow overnight", style = MaterialTheme.typography.bodyMedium, color = PlannerColors.inkMuted)
        }
        PlannerCard(Modifier.weight(1f)) {
            WeatherGlyph(WeatherState.SUNNY, Modifier.size(32.dp))
            Text(sunTime ?: "Sun", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 6.dp))
            Text(resort.sunNote.replace(sunTime ?: "", "").replace("sunny from", "sunny from").trim().lowercase(), style = MaterialTheme.typography.bodyMedium, color = PlannerColors.inkMuted)
        }
    }
}

/** Kept for onboarding: a compact preview of the evening brief. */
@Composable
fun EveningBriefCard(brief: EveningBrief, resort: Resort, compact: Boolean, onSeeDayPlan: (() -> Unit)?, modifier: Modifier = Modifier) {
    Column(modifier) {
        com.wetter.ski.feature.planner.designsystem.Eyebrow(if (compact) "Sample evening brief · tomorrow, ${tomorrowLabel()}" else "Evening brief · tomorrow, ${tomorrowLabel()}")
        Text(resort.name, style = MaterialTheme.typography.headlineSmall)
        FirstLiftLine(brief.firstLift, brief.driveMinutes)
        Spacer(Modifier.height(12.dp))
        BriefTimelineCard(brief, compact)
        if (!compact) {
            Spacer(Modifier.height(12.dp)); BriefHighlightTiles(resort)
            brief.risks.filterIsInstance<Freshness.CouldChange>().forEach { RiskNote("Could change: ${it.reason}.", Modifier.padding(top = 12.dp)) }
        }
        onSeeDayPlan?.let { Spacer(Modifier.height(14.dp)); com.wetter.ski.feature.planner.designsystem.PrimaryButton("See day plan", it) }
    }
}

@Composable
fun PlanStepRow(step: PlanStep, active: Boolean = false, done: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.Top) {
        Text(step.time, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold,
            color = if (done) PlannerColors.inkFaint else PlannerColors.ink, modifier = Modifier.width(62.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (active) { Box(Modifier.size(8.dp).clip(CircleShape).background(PlannerColors.ink)); Spacer(Modifier.width(6.dp)) }
                Text(step.title, style = MaterialTheme.typography.bodyLarge, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                    color = if (done) PlannerColors.inkFaint else PlannerColors.ink)
            }
            step.detail?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = PlannerColors.inkMuted) }
            if (step.couldChange) Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                DataAgeIcon(); Spacer(Modifier.width(5.dp)); Text("Could change", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = PlannerColors.warnInk)
            }
        }
    }
}

/** Morning update (moodboard): "Your plan still holds" and only the overnight changes. */
@Composable
fun MorningUpdateCard(update: MorningUpdate, modifier: Modifier = Modifier) {
    PlannerCard(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).clip(CircleShape).background(if (update.planStillHolds) PlannerColors.ink else PlannerColors.warn), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(if (update.planStillHolds) "Your plan still holds" else "Your plan changed", style = MaterialTheme.typography.titleLarge)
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
                        c.kind == ChangeKind.SNOW -> WeatherGlyph(WeatherState.LIGHT_SNOW, Modifier.size(30.dp))
                        c.kind == ChangeKind.LIFT -> LiftIcon(tint = PlannerColors.ink, size = 20.sp)
                        c.kind == ChangeKind.WIND -> Icon(PlannerIcons.Wind, null, tint = PlannerColors.ink, modifier = Modifier.size(22.dp))
                        else -> Icon(PlannerIcons.Temperature, null, tint = PlannerColors.ink, modifier = Modifier.size(22.dp))
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text(c.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (c.from.isNotEmpty()) "${c.from} → ${c.to}" else c.note.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium, fontWeight = if (c.from.isEmpty()) FontWeight.Bold else FontWeight.Normal,
                        color = if (c.from.isEmpty()) PlannerColors.warnInk else PlannerColors.inkMuted,
                    )
                }
                VerdictBadge(c.verdict)
            }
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
        LiftState.CLOSED -> PlannerColors.bad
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
        Text(lift.note, style = MaterialTheme.typography.bodyMedium, color = noteColor,
            fontWeight = if (lift.state == LiftState.COULD_CLOSE || lift.state == LiftState.CLOSED) FontWeight.Bold else FontWeight.Normal)
    }
}

/** Leave-by time from drive time and first lift (journey O13). */
@Composable
fun LeaveByBanner(leaveBy: String, firstLift: String, driveMinutes: Int, modifier: Modifier = Modifier) {
    PlannerCard(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(PlannerColors.primaryContainer), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.DirectionsCar, null, tint = PlannerColors.ink)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text("Leave by $leaveBy", style = MaterialTheme.typography.titleLarge)
                Text("${formatDrive(driveMinutes)} drive · first lift $firstLift", style = MaterialTheme.typography.bodyMedium, color = PlannerColors.inkMuted)
            }
        }
    }
}
