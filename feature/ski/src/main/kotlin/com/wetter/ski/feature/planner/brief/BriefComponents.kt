package com.wetter.ski.feature.planner.brief

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wetter.ski.feature.planner.data.ChangeKind
import com.wetter.ski.feature.planner.data.EveningBrief
import com.wetter.ski.feature.planner.data.Freshness
import com.wetter.ski.feature.planner.data.HighlightKind
import com.wetter.ski.feature.planner.data.LiftState
import com.wetter.ski.feature.planner.data.LiftStatus
import com.wetter.ski.feature.planner.data.MorningUpdate
import com.wetter.ski.feature.planner.data.PlanStep
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.data.WeatherState
import com.wetter.ski.feature.planner.designsystem.BestWindowTimeline
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.LiftIcon
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PlannerIcons
import com.wetter.ski.feature.planner.designsystem.PrimaryButton
import com.wetter.ski.feature.planner.designsystem.RiskNote
import com.wetter.ski.feature.planner.designsystem.SnowDepthIcon
import com.wetter.ski.feature.planner.designsystem.VerdictBadge
import com.wetter.ski.feature.planner.designsystem.WeatherGlyph
import com.wetter.ski.feature.planner.onboarding.formatDrive
import java.time.LocalDate
import java.time.format.DateTimeFormatter

fun tomorrowLabel(): String = LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("EEEE"))

/** Evening brief content (moodboard "Evening brief"): timeline, plan steps, highlights, what could change. */
@Composable
fun EveningBriefCard(brief: EveningBrief, resort: Resort, compact: Boolean, onSeeDayPlan: (() -> Unit)?, modifier: Modifier = Modifier) {
    PlannerCard(modifier.fillMaxWidth()) {
        Eyebrow("Evening brief · tomorrow, ${tomorrowLabel()}")
        Text(resort.name, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 2.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)) {
            Text("First lift ${brief.firstLift}", style = MaterialTheme.typography.titleSmall)
            Text(" · ", style = MaterialTheme.typography.bodySmall)
            Icon(Icons.Outlined.DirectionsCar, null, tint = PlannerColors.inkMuted, modifier = Modifier.size(14.dp))
            Text(" ${formatDrive(brief.driveMinutes)} drive", style = MaterialTheme.typography.bodySmall)
        }
        BestWindowTimeline(brief.timelineFrom, brief.timelineTo, brief.bestFrom, brief.bestTo)
        Spacer(Modifier.height(10.dp))
        val steps = if (compact) brief.steps.take(3) else brief.steps
        steps.forEach { PlanStepRow(it) }
        if (!compact) {
            Spacer(Modifier.height(6.dp))
            HorizontalDivider(color = PlannerColors.outline)
            Spacer(Modifier.height(8.dp))
            brief.highlights.forEach { h ->
                Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    when (h.kind) {
                        HighlightKind.SNOW -> SnowDepthIcon()
                        HighlightKind.SUN -> WeatherGlyph(WeatherState.SUNNY, Modifier.size(18.dp))
                        HighlightKind.WIND -> Icon(PlannerIcons.Wind, null, tint = PlannerColors.primary, modifier = Modifier.size(16.dp))
                        HighlightKind.CLOUD -> WeatherGlyph(WeatherState.CLOUDY, Modifier.size(18.dp))
                        HighlightKind.LIFT -> LiftIcon()
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(h.text, style = MaterialTheme.typography.bodyMedium)
                }
            }
            brief.risks.filterIsInstance<Freshness.CouldChange>().forEach { RiskNote("Could change: ${it.reason}.", Modifier.padding(top = 8.dp)) }
        }
        onSeeDayPlan?.let { Spacer(Modifier.height(14.dp)); PrimaryButton("See day plan", it) }
    }
}

@Composable
fun PlanStepRow(step: PlanStep, active: Boolean = false, done: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.Top) {
        Text(step.time, style = MaterialTheme.typography.titleSmall, color = if (done) PlannerColors.inkFaint else PlannerColors.ink, modifier = Modifier.width(52.dp))
        Box(
            Modifier.padding(top = 4.dp, end = 10.dp).size(10.dp).clip(CircleShape)
                .background(if (active) PlannerColors.primary else if (done) PlannerColors.outline else Color.White)
                .border(2.dp, if (step.couldChange) PlannerColors.warn else PlannerColors.primary, CircleShape),
        )
        Column(Modifier.weight(1f)) {
            Text(step.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = if (done) PlannerColors.inkFaint else PlannerColors.ink)
            step.detail?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            if (step.couldChange) Text("Could change", style = MaterialTheme.typography.labelMedium, color = PlannerColors.warnInk)
        }
    }
}

/** Morning update content (moodboard "Morning update"): only what changed overnight. */
@Composable
fun MorningUpdateCard(update: MorningUpdate, modifier: Modifier = Modifier) {
    PlannerCard(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.CheckCircle, null, tint = if (update.planStillHolds) PlannerColors.ink else PlannerColors.warn, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(if (update.planStillHolds) "Your plan still holds" else "Your plan changed", style = MaterialTheme.typography.titleSmall)
                Text(update.summary, style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(8.dp))
        update.changes.forEach { c ->
            HorizontalDivider(color = PlannerColors.outline)
            Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(30.dp)) {
                    when (c.kind) {
                        ChangeKind.SNOW -> SnowDepthIcon(tint = PlannerColors.inkMuted)
                        ChangeKind.LIFT -> LiftIcon(tint = PlannerColors.inkMuted)
                        ChangeKind.WIND -> Icon(PlannerIcons.Wind, null, tint = PlannerColors.inkMuted, modifier = Modifier.size(18.dp))
                        ChangeKind.TEMPERATURE -> Icon(PlannerIcons.Temperature, null, tint = PlannerColors.inkMuted, modifier = Modifier.size(18.dp))
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text(c.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (c.from.isNotEmpty()) "${c.from} → ${c.to}" else c.note.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (c.from.isEmpty()) PlannerColors.warnInk else PlannerColors.inkMuted,
                    )
                }
                VerdictBadge(c.verdict)
            }
        }
    }
}

/** Live lift row with state colour (resort detail, day plan). */
@Composable
fun LiftRow(lift: LiftStatus) {
    val (dot, noteColor) = when (lift.state) {
        LiftState.OPEN -> PlannerColors.good to PlannerColors.inkMuted
        LiftState.OPENS_LATER -> PlannerColors.sun to PlannerColors.sunInk
        LiftState.COULD_CLOSE -> PlannerColors.warn to PlannerColors.warnInk
        LiftState.CLOSED -> PlannerColors.bad to PlannerColors.bad
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(dot))
        Spacer(Modifier.width(10.dp))
        LiftIcon(lift.kind, tint = PlannerColors.inkMuted, size = 15.sp)
        Spacer(Modifier.width(8.dp))
        Text(lift.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(lift.note, style = MaterialTheme.typography.bodySmall, color = noteColor)
    }
}

@Composable
fun LeaveByBanner(leaveBy: String, firstLift: String, driveMinutes: Int, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(PlannerColors.primary).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(Icons.Outlined.DirectionsCar, null, tint = Color.White)
        Column(Modifier.weight(1f)) {
            Text("Leave by $leaveBy", style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text("${formatDrive(driveMinutes)} drive · first lift $firstLift", style = MaterialTheme.typography.bodySmall, color = Color(0xDDFFFFFF))
        }
    }
}
