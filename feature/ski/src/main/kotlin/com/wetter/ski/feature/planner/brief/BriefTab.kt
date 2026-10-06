package com.wetter.ski.feature.planner.brief

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.feature.planner.BriefPhase
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.data.EveningBrief
import com.wetter.ski.feature.planner.data.Freshness
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.designsystem.CircleIconButton
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.FreshnessChip
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PrimaryButton
import com.wetter.ski.feature.planner.designsystem.RiskNote
import com.wetter.ski.feature.planner.designsystem.SecondaryButton
import com.wetter.ski.feature.planner.designsystem.SectionHeader
import com.wetter.ski.feature.planner.designsystem.WeatherGlyph
import com.wetter.ski.feature.planner.onboarding.formatDrive
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Brief tab: shows the journey phase that matters right now. */
@Composable
fun BriefTab(
    viewModel: PlannerViewModel,
    onOpenResort: (String) -> Unit,
    onOpenEveningBrief: (String) -> Unit,
    onOpenMorningUpdate: (String) -> Unit,
    onOpenDayPlan: (String) -> Unit,
    onOpenInsights: (String) -> Unit,
    onSetUpTrip: () -> Unit,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val phase = viewModel.phase(settings)
    val resort = viewModel.tripResort()
    val repo = viewModel.repository
    val context = LocalContext.current

    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(Modifier.statusBarsPadding().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Eyebrow(
                        when (phase) {
                            BriefPhase.GENERAL -> "General mode · no trip yet"
                            BriefPhase.COUNTDOWN -> "Countdown · ${resort.name}"
                            BriefPhase.EVENING -> "Evening · plan tomorrow"
                            BriefPhase.MORNING -> "Morning · recheck and go"
                            BriefPhase.SKI_DAY -> "Ski day · ${resort.name}"
                        },
                    )
                    Text("Brief", style = MaterialTheme.typography.displaySmall)
                }
                if (phase == BriefPhase.EVENING) {
                    CircleIconButton(Icons.Outlined.Share, "Share plan", { shareBrief(context, resort, repo.eveningBrief(resort.id)) })
                }
            }
        }
        when (phase) {
            BriefPhase.GENERAL -> {
                item { GeneralModeHeader(onSetUpTrip) }
                item { SectionHeader("Fresh snow near you") }
                repo.nearbySnow().forEach { snow ->
                    val r = repo.resort(snow.resortId) ?: return@forEach
                    item(key = r.id) { NearbyResortCard(r) { onOpenResort(r.id) } }
                }
            }
            BriefPhase.COUNTDOWN -> {
                val days = ChronoUnit.DAYS.between(LocalDate.now(), settings.trip!!.startDate).coerceAtLeast(0)
                item { CountdownCard(resort, days) { onOpenResort(resort.id) } }
                item {
                    PlannerCard(Modifier.fillMaxWidth()) {
                        Text("Snow before your trip", style = MaterialTheme.typography.titleMedium)
                        Text(if (days <= 2) "8 – 14 cm" else "10 – 25 cm", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(vertical = 4.dp))
                        FreshnessChip(Freshness.CouldChange(if (days <= 2) "forecast still settling" else "$days days out, forecasts often miss"))
                        Text(
                            "We show a range and how sure we are, not one exact number. It narrows as the trip gets closer.",
                            style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp),
                        )
                        Spacer(Modifier.height(10.dp))
                        SecondaryButton("Open insights", { onOpenInsights(resort.id) })
                    }
                }
                item { FreshnessChip(Freshness.Updated("06:00 · forecast")) }
            }
            BriefPhase.EVENING -> {
                val brief = repo.eveningBrief(resort.id)
                item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { brief.sources.take(2).forEach { FreshnessChip(it) } } }
                item { EveningBriefCard(brief, resort, compact = false, onSeeDayPlan = { onOpenEveningBrief(resort.id) }) }
                item { LeaveByBanner(brief.leaveBy, brief.firstLift, brief.driveMinutes) }
                item { SecondaryButton("Summit vs valley, hour by hour", { onOpenInsights(resort.id) }) }
            }
            BriefPhase.MORNING -> {
                val update = repo.morningUpdate(resort.id)
                item { FreshnessChip(Freshness.Updated(update.updatedAt)) }
                item {
                    Column {
                        Eyebrow("Morning update · ${resort.name}")
                        Text("Overnight changes", style = MaterialTheme.typography.headlineSmall)
                        Text("Since last night's brief", style = MaterialTheme.typography.bodySmall)
                    }
                }
                item { MorningUpdateCard(update) }
                item { LeaveByBanner(update.leaveBy, viewModel.repository.eveningBrief(resort.id).firstLift, resort.driveMinutes) }
                item { PrimaryButton("See today's plan", { onOpenDayPlan(resort.id) }) }
                item { SecondaryButton("What is the morning update?", { onOpenMorningUpdate(resort.id) }) }
            }
            BriefPhase.SKI_DAY -> {
                item { LastLiftBanner(resort) }
                item { DayPlanContent(repo.eveningBrief(resort.id), resort, nowIndex = 2) }
                item { PrimaryButton("Open today's plan", { onOpenDayPlan(resort.id) }) }
            }
        }
    }
}

@Composable
private fun GeneralModeHeader(onSetUpTrip: () -> Unit) {
    PlannerCard(Modifier.fillMaxWidth(), background = PlannerColors.primaryContainer, border = Color(0xFFBFD5F7)) {
        Text("Add your trip to get a daily brief", style = MaterialTheme.typography.titleMedium)
        Text(
            "Until then we show snow and resorts near you. With a trip, you get one clear plan every evening and what changed every morning.",
            style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
        )
        PrimaryButton("Add trip", onSetUpTrip)
    }
}

@Composable
fun NearbyResortCard(resort: Resort, onClick: () -> Unit) {
    PlannerCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            WeatherGlyph(resort.weather, Modifier.size(40.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(resort.name, style = MaterialTheme.typography.titleSmall)
                Text("${resort.countryCode} · ${formatDrive(resort.driveMinutes)} · ${resort.temperatureSummit}° on top", style = MaterialTheme.typography.bodySmall)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${resort.newSnowCm} cm", style = MaterialTheme.typography.titleLarge, color = PlannerColors.primary)
                Text("fresh snow", style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(8.dp))
        FreshnessChip(resort.freshness)
    }
}

@Composable
private fun CountdownCard(resort: Resort, days: Long, onOpen: () -> Unit) {
    PlannerCard(Modifier.fillMaxWidth(), onClick = onOpen) {
        Eyebrow("Your trip")
        Row(verticalAlignment = Alignment.Bottom) {
            Text("$days", style = MaterialTheme.typography.displaySmall, color = PlannerColors.primary)
            Text(if (days == 1L) " day to go" else " days to go", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 4.dp))
        }
        Text(resort.name, style = MaterialTheme.typography.headlineSmall)
        Text("${resort.countryName} · ${resort.region} · ${formatDrive(resort.driveMinutes)}", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            MiniStat("${resort.snowSummitCm} cm", "snow on top")
            MiniStat("${resort.liftsOpen}/${resort.liftsTotal}", "lifts open")
            MiniStat("${resort.newSnowCm} cm", "fresh")
        }
        RiskNote(
            if (days <= 1) "Your first evening brief arrives tonight at 19:00." else "The trip forecast is still unsure. The brief starts the evening before your first ski day.",
            Modifier.padding(top = 12.dp),
        )
    }
}

@Composable
private fun MiniStat(value: String, label: String) {
    Column {
        Text(value, style = MaterialTheme.typography.titleMedium)
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

/** Time left to reach the last lift home (journey O16). Demo clock: 12:55. */
@Composable
fun LastLiftBanner(resort: Resort) {
    val home = resort.lifts.firstOrNull { it.lastLiftHome != null }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(PlannerColors.sunSoft).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.Timer, null, tint = PlannerColors.sunInk)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("3 h 20 min to the last lift home", style = MaterialTheme.typography.titleSmall, color = PlannerColors.sunInk)
            Text("${home?.name ?: "Valley lift"} runs until ${home?.lastLiftHome ?: resort.openTo}", style = MaterialTheme.typography.bodySmall, color = PlannerColors.sunInk)
        }
    }
}

/** Today's plan with the current step highlighted, plus live lifts (journey phase 7). */
@Composable
fun DayPlanContent(brief: EveningBrief, resort: Resort, nowIndex: Int) {
    PlannerCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Today's plan", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            FreshnessChip(resort.freshness)
        }
        Spacer(Modifier.height(8.dp))
        brief.steps.forEachIndexed { i, s -> PlanStepRow(s, active = i == nowIndex, done = i < nowIndex) }
    }
    Spacer(Modifier.height(12.dp))
    PlannerCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Lifts right now", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text("${resort.liftsOpen}/${resort.liftsTotal} open", style = MaterialTheme.typography.bodySmall)
        }
        resort.lifts.forEach { LiftRow(it) }
        if (resort.lifts.isEmpty()) Text("No live lift status for this resort.", style = MaterialTheme.typography.bodySmall)
    }
}

fun shareBrief(context: android.content.Context, resort: Resort, brief: EveningBrief) {
    val text = buildString {
        appendLine("Tomorrow: ${resort.name}, best ${brief.bestFrom} to ${brief.bestTo}")
        appendLine("Leave by ${brief.leaveBy} · first lift ${brief.firstLift}")
        brief.steps.forEach { appendLine("${it.time}  ${it.title}") }
        brief.highlights.forEach { appendLine("• ${it.text}") }
    }
    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), "Share plan"))
}

