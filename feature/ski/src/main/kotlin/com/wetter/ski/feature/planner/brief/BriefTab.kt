@file:Suppress("TooManyFunctions")

package com.wetter.ski.feature.planner.brief

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.BriefPhase
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.briefDay
import com.wetter.ski.feature.planner.data.EveningBrief
import com.wetter.ski.feature.planner.data.Freshness
import com.wetter.ski.feature.planner.data.Resort
import com.wetter.ski.feature.planner.data.WeatherState
import com.wetter.ski.feature.planner.designsystem.CircleIconButton
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.FreshnessChip
import com.wetter.ski.feature.planner.designsystem.GlassPill
import com.wetter.ski.feature.planner.designsystem.PhotoHeaderScreen
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PrimaryButton
import com.wetter.ski.feature.planner.designsystem.RiskNote
import com.wetter.ski.feature.planner.designsystem.SecondaryButton
import com.wetter.ski.feature.planner.designsystem.SectionHeader
import com.wetter.ski.feature.planner.designsystem.WeatherGlyph
import com.wetter.ski.feature.planner.formatDrive
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Brief tab: shows the journey phase that matters right now, with the moodboard's photo header.
 * Evening brief and morning update live here directly; a tapped notification can force a phase.
 */
@Suppress("CyclomaticComplexMethod", "LongMethod", "LongParameterList")
@Composable
fun BriefTab(
    viewModel: PlannerViewModel,
    phaseOverride: BriefPhase?,
    onOpenResort: (String) -> Unit,
    onOpenDayPlan: (String) -> Unit,
    onOpenInsights: (String) -> Unit,
    onOpenMap: (String) -> Unit,
    onSetUpTrip: () -> Unit,
    onClearOverride: () -> Unit,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    // re-checked every minute: the tab moves on from countdown to the evening brief at 17:00 on its own
    val autoPhase by produceState(viewModel.phase(settings), settings) {
        while (true) {
            value = viewModel.phase(settings)
            delay(MINUTE_MILLIS - System.currentTimeMillis() % MINUTE_MILLIS)
        }
    }
    // a tapped notification's phase stays until the journey itself moves on
    val autoPhaseAtOverride = remember(phaseOverride) { autoPhase }
    LaunchedEffect(autoPhase) { if (phaseOverride != null && autoPhase != autoPhaseAtOverride) onClearOverride() }
    val phase = phaseOverride?.takeIf { settings.trip != null } ?: autoPhase
    val resort = viewModel.tripResort()
    val repo = viewModel.repository
    val context = LocalContext.current
    var morningIntroSeen by rememberSaveable { mutableStateOf(false) }

    val dayName = briefDay(settings, phase, LocalDate.now()).format(com.wetter.ski.feature.planner.DayNameFormat)

    val photo = when (phase) {
        BriefPhase.GENERAL -> R.drawable.ski_planner_bg_resorts
        BriefPhase.COUNTDOWN -> R.drawable.ski_planner_bg_insights
        BriefPhase.EVENING -> R.drawable.ski_planner_bg_evening
        BriefPhase.MORNING -> R.drawable.ski_planner_bg_morning
        BriefPhase.SKI_DAY -> R.drawable.ski_planner_bg_detail
    }
    // each phase is its own page: a phase change starts at the top again
    androidx.compose.runtime.key(phase) {
        PhotoHeaderScreen(
            photo = photo,
            topBar = {
                if (phaseOverride != null) {
                    GlassPill(Modifier.clickable(onClick = onClearOverride)) {
                        Text(
                            "From notification",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = PlannerColors.ink
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Outlined.Close,
                            "Back to now",
                            tint = PlannerColors.ink,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                when (phase) {
                    BriefPhase.EVENING -> {
                        FreshnessChip(Freshness.Updated(repo.eveningBrief(resort.id).updatedAt), glass = true)
                        Spacer(Modifier.width(8.dp))
                        CircleIconButton(
                            Icons.Outlined.Share,
                            "Share plan with the group",
                            { shareBrief(context, resort, repo.eveningBrief(resort.id)) }
                        )
                    }
                    BriefPhase.MORNING -> FreshnessChip(
                        Freshness.Updated(repo.morningUpdate(resort.id).updatedAt),
                        glass = true
                    )
                    BriefPhase.SKI_DAY, BriefPhase.COUNTDOWN -> FreshnessChip(resort.freshness, glass = true)
                    BriefPhase.GENERAL -> Unit
                }
            },
        ) {
            when (phase) {
                BriefPhase.GENERAL -> GeneralContent(viewModel, onOpenResort, onSetUpTrip)
                BriefPhase.COUNTDOWN -> CountdownContent(
                    resort,
                    ChronoUnit.DAYS.between(LocalDate.now(), settings.trip!!.startDate).coerceAtLeast(0),
                    onOpenResort,
                    onOpenInsights
                )
                BriefPhase.EVENING -> EveningContent(
                    repo.eveningBrief(resort.id),
                    resort,
                    dayName,
                    onOpenDayPlan,
                    onOpenInsights,
                    onOpenMap
                )
                BriefPhase.MORNING -> MorningContent(
                    viewModel,
                    resort,
                    dayName,
                    morningIntroSeen,
                    { morningIntroSeen = true },
                    onOpenDayPlan
                )
                BriefPhase.SKI_DAY -> SkiDayContent(repo.eveningBrief(resort.id), resort, onOpenMap)
            }
        }
    }
}

@Suppress("LongParameterList")
@Composable
private fun ColumnScope.EveningContent(
    brief: EveningBrief,
    resort: Resort,
    dayName: String,
    onOpenDayPlan: (String) -> Unit,
    onOpenInsights: (String) -> Unit,
    onOpenMap: (String) -> Unit,
) {
    Eyebrow("Evening brief · tomorrow, $dayName")
    Text(resort.name, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 2.dp))
    FirstLiftLine(brief.firstLift, brief.driveMinutes)
    Spacer(Modifier.height(16.dp))
    // moodboard: three one-line steps; the details and the later steps are in the day plan
    BriefTimelineCard(brief, compact = true)
    Spacer(Modifier.height(12.dp))
    BriefHighlightTiles(resort)
    brief.risks.filterIsInstance<Freshness.CouldChange>().forEach {
        RiskNote(
            "Could change: ${it.reason}.",
            Modifier.padding(top = 12.dp)
        )
    }
    Spacer(Modifier.height(12.dp))
    LeaveByBanner(brief.leaveBy, brief.firstLift, brief.driveMinutes)
    Spacer(Modifier.height(18.dp))
    PrimaryButton("See day plan", { onOpenDayPlan(resort.id) })
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        SecondaryButton(
            "Insights",
            { onOpenInsights(resort.id) },
            Modifier.weight(1f),
            leading = Icons.Outlined.Insights
        )
        SecondaryButton("3D map", { onOpenMap(resort.id) }, Modifier.weight(1f), leading = Icons.Outlined.Map)
    }
}

@Suppress("LongParameterList")
@Composable
private fun ColumnScope.MorningContent(
    viewModel: PlannerViewModel,
    resort: Resort,
    dayName: String,
    introSeen: Boolean,
    onIntroSeen: () -> Unit,
    onOpenDayPlan: (String) -> Unit,
) {
    val update = viewModel.repository.morningUpdate(resort.id)
    Eyebrow("Morning update · $dayName")
    Text("Overnight changes", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 2.dp))
    Text(
        "${resort.name}, since last night's brief",
        style = MaterialTheme.typography.bodyLarge,
        color = PlannerColors.inkMuted
    )
    Spacer(Modifier.height(16.dp))
    MorningUpdateCard(update)
    Spacer(Modifier.height(12.dp))
    LeaveByBanner(update.leaveBy, viewModel.repository.eveningBrief(resort.id).firstLift, resort.driveMinutes)
    if (!introSeen) {
        Spacer(Modifier.height(12.dp))
        PlannerCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Eyebrow("New · morning update")
                    Text(
                        "Every ski morning at 06:30",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                WeatherGlyph(WeatherState.SUNNY, Modifier.size(56.dp))
            }
            Text(
                "We check lifts, snow and wind before you leave, and only tell you what changed.",
                style = MaterialTheme.typography.bodyLarge,
                color = PlannerColors.inkMuted,
                modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)
            )
            Text(
                "Understood",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.CenterHorizontally).clickable(onClick = onIntroSeen).padding(12.dp)
            )
        }
    }
    Spacer(Modifier.height(18.dp))
    PrimaryButton("See today's plan", { onOpenDayPlan(resort.id) })
}

@Composable
private fun ColumnScope.CountdownContent(
    resort: Resort,
    days: Long,
    onOpenResort: (String) -> Unit,
    onOpenInsights: (String) -> Unit
) {
    Eyebrow("Countdown · ${resort.name}")
    Text(
        if (days == 1L) "1 day to go" else "$days days to go",
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier.padding(top = 2.dp)
    )
    Text(
        "${resort.countryName} · ${resort.region} · ${formatDrive(resort.driveMinutes)}",
        style = MaterialTheme.typography.bodyLarge,
        color = PlannerColors.inkMuted
    )
    Spacer(Modifier.height(16.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MiniStatCard("${resort.snowSummitCm} cm", "snow on top", Modifier.weight(1f))
        MiniStatCard("${resort.liftsOpen}/${resort.liftsTotal}", "lifts open", Modifier.weight(1f))
        MiniStatCard("${resort.newSnowCm} cm", "fresh", Modifier.weight(1f))
    }
    Spacer(Modifier.height(12.dp))
    PlannerCard(Modifier.fillMaxWidth()) {
        Text("Snow before your trip", style = MaterialTheme.typography.titleLarge)
        Text(
            if (days <= 2) "8 – 14 cm" else "10 – 25 cm",
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.padding(vertical = 4.dp)
        )
        FreshnessChip(
            Freshness.CouldChange(if (days <= 2) "forecast still settling" else "$days days out, forecasts often miss")
        )
        Text(
            "We show a range and how sure we are, not one exact number. It narrows as the trip gets closer.",
            style = MaterialTheme.typography.bodyMedium,
            color = PlannerColors.inkMuted,
            modifier = Modifier.padding(top = 10.dp)
        )
    }
    RiskNote(
        if (days <= 1) {
            "Tonight: your first evening brief arrives at 19:00."
        } else {
            "Heads-up: the brief starts the evening before your first ski day."
        },
        Modifier.padding(top = 12.dp),
    )
    Spacer(Modifier.height(18.dp))
    PrimaryButton("See ${resort.name}", { onOpenResort(resort.id) })
    Spacer(Modifier.height(10.dp))
    SecondaryButton("Insights", { onOpenInsights(resort.id) }, leading = Icons.Outlined.Insights)
}

@Composable
private fun MiniStatCard(value: String, label: String, modifier: Modifier) {
    PlannerCard(modifier, contentPadding = 14.dp) {
        Text(value, style = MaterialTheme.typography.titleLarge)
        Text(label, style = MaterialTheme.typography.bodySmall, color = PlannerColors.inkMuted)
    }
}

@Composable
private fun ColumnScope.GeneralContent(
    viewModel: PlannerViewModel,
    onOpenResort: (String) -> Unit,
    onSetUpTrip: () -> Unit
) {
    Eyebrow("General mode · no trip yet")
    Text("Snow near you", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 2.dp))
    Text(
        "Add a trip to get one clear plan every evening.",
        style = MaterialTheme.typography.bodyLarge,
        color = PlannerColors.inkMuted
    )
    Spacer(Modifier.height(16.dp))
    PrimaryButton("Add trip", onSetUpTrip)
    SectionHeader("Fresh snow nearby")
    viewModel.repository.nearbySnow().forEach { snow ->
        val r = viewModel.repository.resort(snow.resortId) ?: return@forEach
        NearbyResortCard(r) { onOpenResort(r.id) }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun ColumnScope.SkiDayContent(brief: EveningBrief, resort: Resort, onOpenMap: (String) -> Unit) {
    Eyebrow("Today · ${resort.name}")
    Text("Day plan", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 2.dp))
    Text(
        "Open ${resort.openFrom} to ${resort.openTo}",
        style = MaterialTheme.typography.bodyLarge,
        color = PlannerColors.inkMuted
    )
    Spacer(Modifier.height(16.dp))
    LastLiftBanner(resort)
    Spacer(Modifier.height(12.dp))
    DayPlanContent(brief, resort, nowIndex = 2)
    Spacer(Modifier.height(18.dp))
    PrimaryButton("Open 3D map", { onOpenMap(resort.id) }, leading = Icons.Outlined.Map)
}

@Composable
fun NearbyResortCard(resort: Resort, onClick: () -> Unit) {
    PlannerCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            WeatherGlyph(resort.weather, Modifier.size(42.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(resort.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${resort.countryCode} · ${formatDrive(resort.driveMinutes)} · ${resort.temperatureSummit}° on top",
                    style = MaterialTheme.typography.bodySmall,
                    color = PlannerColors.inkMuted
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${resort.newSnowCm} cm", style = MaterialTheme.typography.titleLarge)
                Text("fresh snow", style = MaterialTheme.typography.bodySmall, color = PlannerColors.inkMuted)
            }
        }
        if (resort.freshness !is Freshness.Live) {
            Spacer(Modifier.height(8.dp))
            FreshnessChip(resort.freshness)
        }
    }
}

/** Time left to reach the last lift home (journey O16). Demo clock: 12:55. */
@Composable
fun LastLiftBanner(resort: Resort) {
    val home = resort.lifts.firstOrNull { it.lastLiftHome != null }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(PlannerColors.sunSoft).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.Timer, null, tint = PlannerColors.sunInk, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "3 h 20 min to the last lift home",
                style = MaterialTheme.typography.titleMedium,
                color = PlannerColors.sunInk
            )
            Text(
                "${home?.name ?: "Valley lift"} runs until ${home?.lastLiftHome ?: resort.openTo}",
                style = MaterialTheme.typography.bodyMedium,
                color = PlannerColors.sunInk
            )
        }
    }
}

/** Today's plan with the current step highlighted, plus live lifts (journey phase 7). */
@Composable
fun DayPlanContent(brief: EveningBrief, resort: Resort, nowIndex: Int) {
    PlannerCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Today's plan", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            FreshnessChip(resort.freshness)
        }
        Spacer(Modifier.height(6.dp))
        brief.steps.forEachIndexed { i, s -> PlanStepRow(s, active = i == nowIndex, done = i < nowIndex) }
    }
    Spacer(Modifier.height(12.dp))
    LiftsNowCard(resort, expanded = true, onToggle = null)
}

fun shareBrief(context: android.content.Context, resort: Resort, brief: EveningBrief) {
    val text = buildString {
        appendLine("Tomorrow: ${resort.name}, best ${brief.bestFrom} to ${brief.bestTo}")
        appendLine("Leave by ${brief.leaveBy} · first lift ${brief.firstLift}")
        brief.steps.forEach { appendLine("${it.time}  ${it.title}") }
        brief.highlights.forEach { appendLine("• ${it.text}") }
    }
    context.startActivity(
        Intent.createChooser(
            Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text),
            "Share plan"
        )
    )
}

private const val MINUTE_MILLIS = 60_000L
