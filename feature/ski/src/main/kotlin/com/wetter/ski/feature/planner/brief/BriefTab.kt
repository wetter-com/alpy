@file:Suppress("TooManyFunctions")

package com.wetter.ski.feature.planner.brief

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.BriefPhase
import com.wetter.ski.feature.planner.PlannerEvents
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.briefDay
import com.wetter.ski.feature.planner.conditions.BestDayCard
import com.wetter.ski.feature.planner.conditions.LivecamLookCard
import com.wetter.ski.feature.planner.conditions.ResortConditionsSection
import com.wetter.ski.feature.planner.conditions.rememberBestDay
import com.wetter.ski.feature.planner.conditions.rememberNearestLivecam
import com.wetter.ski.feature.planner.conditions.rememberResortConditions
import com.wetter.ski.feature.planner.data.DemoPhase
import com.wetter.ski.feature.planner.data.EveningBrief
import com.wetter.ski.feature.planner.data.Freshness
import com.wetter.ski.feature.planner.data.MockSkiData
import com.wetter.ski.feature.planner.data.PlannerSettings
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
import com.wetter.ski.feature.planner.designsystem.breathing
import com.wetter.ski.feature.planner.designsystem.countUpText
import com.wetter.ski.feature.planner.designsystem.staggeredAppear
import com.wetter.ski.feature.planner.dotted
import com.wetter.ski.feature.planner.formatDriveOrNull
import com.wetter.ski.feature.planner.offline.rememberOnline
import com.wetter.ski.feature.planner.preview.PlannerPreview
import com.wetter.ski.feature.planner.preview.PreviewLightDarkGermanLocale
import com.wetter.ski.feature.planner.preview.PreviewSettings
import com.wetter.ski.feature.planner.preview.rememberPreviewViewModel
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
    // the brief itself (not the countdown): opening from a notification is tracked by the navigation
    LaunchedEffect(phase) {
        val name = BriefPhaseNames[phase]
        if (phaseOverride == null && name != null) {
            viewModel.track(
                PlannerEvents.briefOpened(name, fromNotification = false)
            )
        }
    }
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
                            stringResource(R.string.ski_planner_brief_from_notification),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = PlannerColors.ink
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Outlined.Close,
                            stringResource(R.string.ski_planner_brief_back_to_now),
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
                            stringResource(R.string.ski_planner_brief_share_plan_group),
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
                BriefPhase.COUNTDOWN -> {
                    val days = ChronoUnit.DAYS.between(LocalDate.now(), settings.trip!!.startDate).coerceAtLeast(0)
                    CountdownContent(resort, days, repo.snowBeforeTrip(resort.id, days), onOpenResort, onOpenInsights)
                }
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
            if (phase != BriefPhase.GENERAL) {
                TripConditions(viewModel, resort, briefDay(settings, phase, LocalDate.now()), onOpenMap)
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
    Eyebrow(stringResource(R.string.ski_planner_brief_evening_eyebrow, dayName))
    Text(resort.name, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 2.dp))
    FirstLiftLine(brief.firstLift, brief.driveMinutes)
    Spacer(Modifier.height(16.dp))
    // moodboard: three one-line steps; the details and the later steps are in the day plan
    BriefTimelineCard(brief, Modifier.staggeredAppear(index = 0), compact = true)
    Spacer(Modifier.height(12.dp))
    Box(Modifier.staggeredAppear(index = 1)) { BriefHighlightTiles(resort) }
    brief.risks.filterIsInstance<Freshness.CouldChange>().forEach {
        RiskNote(
            stringResource(R.string.ski_planner_brief_could_change_reason, it.reason),
            Modifier.padding(top = 12.dp).staggeredAppear(index = 2)
        )
    }
    Spacer(Modifier.height(12.dp))
    LeaveByBanner(brief.leaveBy, brief.firstLift, brief.driveMinutes, Modifier.staggeredAppear(index = 3))
    Spacer(Modifier.height(18.dp))
    PrimaryButton(stringResource(R.string.ski_planner_brief_see_day_plan), { onOpenDayPlan(resort.id) }, shimmer = true)
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        SecondaryButton(
            stringResource(R.string.ski_planner_brief_insights),
            { onOpenInsights(resort.id) },
            Modifier.weight(1f),
            leading = Icons.Outlined.Insights
        )
        SecondaryButton(
            stringResource(R.string.ski_planner_brief_3d_map),
            { onOpenMap(resort.id) },
            Modifier.weight(1f),
            leading = Icons.Outlined.Map
        )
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
    Eyebrow(stringResource(R.string.ski_planner_brief_morning_eyebrow, dayName))
    Text(
        stringResource(R.string.ski_planner_brief_overnight_changes),
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier.padding(top = 2.dp)
    )
    Text(
        stringResource(R.string.ski_planner_brief_since_last_night, resort.name),
        style = MaterialTheme.typography.bodyLarge,
        color = PlannerColors.inkMuted
    )
    Spacer(Modifier.height(16.dp))
    MorningUpdateCard(update, Modifier.staggeredAppear(index = 0))
    Spacer(Modifier.height(12.dp))
    LeaveByBanner(
        update.leaveBy,
        viewModel.repository.eveningBrief(resort.id).firstLift,
        resort.driveMinutes,
        Modifier.staggeredAppear(index = 1),
    )
    // "Understood" folds the card away
    AnimatedVisibility(!introSeen, exit = shrinkVertically() + fadeOut()) {
        PlannerCard(Modifier.fillMaxWidth().padding(top = 12.dp).staggeredAppear(index = 2)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Eyebrow(stringResource(R.string.ski_planner_brief_new_morning_update))
                    Text(
                        stringResource(R.string.ski_planner_brief_every_ski_morning),
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                WeatherGlyph(WeatherState.SUNNY, Modifier.size(56.dp).breathing())
            }
            Text(
                stringResource(R.string.ski_planner_brief_morning_intro),
                style = MaterialTheme.typography.bodyLarge,
                color = PlannerColors.inkMuted,
                modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)
            )
            Text(
                stringResource(R.string.ski_planner_brief_understood),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.CenterHorizontally).clickable(onClick = onIntroSeen).padding(12.dp)
            )
        }
    }
    Spacer(Modifier.height(18.dp))
    PrimaryButton(
        stringResource(R.string.ski_planner_brief_see_todays_plan),
        { onOpenDayPlan(resort.id) },
        shimmer = true
    )
}

@Suppress("LongMethod")
@Composable
private fun ColumnScope.CountdownContent(
    resort: Resort,
    days: Long,
    snowRange: String,
    onOpenResort: (String) -> Unit,
    onOpenInsights: (String) -> Unit
) {
    Eyebrow(stringResource(R.string.ski_planner_brief_countdown_eyebrow, resort.name))
    Text(
        countUpText(pluralStringResource(R.plurals.ski_planner_brief_days_to_go, days.toInt(), days.toInt())),
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier.padding(top = 2.dp)
    )
    Text(
        dotted(resort.countryName, resort.region, formatDriveOrNull(resort.driveMinutes)),
        style = MaterialTheme.typography.bodyLarge,
        color = PlannerColors.inkMuted
    )
    Spacer(Modifier.height(16.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MiniStatCard(
            "${resort.snowSummitCm} cm",
            stringResource(R.string.ski_planner_brief_snow_on_top),
            Modifier.weight(1f)
        )
        MiniStatCard(
            "${resort.liftsOpen}/${resort.liftsTotal}",
            stringResource(R.string.ski_planner_brief_lifts_open),
            Modifier.weight(1f)
        )
        MiniStatCard("${resort.newSnowCm} cm", stringResource(R.string.ski_planner_brief_fresh), Modifier.weight(1f))
    }
    Spacer(Modifier.height(12.dp))
    PlannerCard(Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.ski_planner_brief_snow_before_trip), style = MaterialTheme.typography.titleLarge)
        Text(
            snowRange,
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.padding(vertical = 4.dp)
        )
        FreshnessChip(
            Freshness.CouldChange(
                if (days <= 2) {
                    stringResource(R.string.ski_planner_brief_forecast_settling)
                } else {
                    pluralStringResource(R.plurals.ski_planner_brief_days_out, days.toInt(), days.toInt())
                }
            )
        )
        Text(
            stringResource(R.string.ski_planner_brief_range_explainer),
            style = MaterialTheme.typography.bodyMedium,
            color = PlannerColors.inkMuted,
            modifier = Modifier.padding(top = 10.dp)
        )
    }
    RiskNote(
        if (days <= 1) {
            stringResource(R.string.ski_planner_brief_first_brief_tonight)
        } else {
            stringResource(R.string.ski_planner_brief_heads_up)
        },
        Modifier.padding(top = 12.dp),
    )
    Spacer(Modifier.height(18.dp))
    PrimaryButton(stringResource(R.string.ski_planner_brief_see_resort, resort.name), { onOpenResort(resort.id) })
    Spacer(Modifier.height(10.dp))
    SecondaryButton(
        stringResource(R.string.ski_planner_brief_insights),
        { onOpenInsights(resort.id) },
        leading = Icons.Outlined.Insights
    )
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
    Eyebrow(stringResource(R.string.ski_planner_brief_general_eyebrow))
    Text(
        stringResource(R.string.ski_planner_brief_snow_near_you),
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier.padding(top = 2.dp)
    )
    Text(
        stringResource(R.string.ski_planner_brief_add_trip_hint),
        style = MaterialTheme.typography.bodyLarge,
        color = PlannerColors.inkMuted
    )
    Spacer(Modifier.height(16.dp))
    PrimaryButton(stringResource(R.string.ski_planner_brief_add_trip), onSetUpTrip)
    rememberBestDay()?.let { best ->
        Spacer(Modifier.height(16.dp))
        BestDayCard(best, onOpen = {
            viewModel.track(PlannerEvents.conditionsOpened("best_day", best.resort.id))
            onOpenResort(best.resort.id)
        })
    }
    SectionHeader(stringResource(R.string.ski_planner_brief_fresh_snow_nearby))
    viewModel.repository.nearbySnow().forEach { snow ->
        val r = viewModel.repository.resort(snow.resortId) ?: return@forEach
        NearbyResortCard(r) { onOpenResort(r.id) }
        Spacer(Modifier.height(10.dp))
    }
}

/** The trip resort's conditions for the brief's ski day, with a look at the nearest livecam (online only). */
@Composable
private fun ColumnScope.TripConditions(
    viewModel: PlannerViewModel,
    resort: Resort,
    day: LocalDate,
    onOpenMap: (String) -> Unit,
) {
    val cam = rememberNearestLivecam(resort.id)
    if (cam != null && rememberOnline()) {
        Spacer(Modifier.height(16.dp))
        LivecamLookCard(cam, onOpen = {
            viewModel.track(PlannerEvents.conditionsOpened("livecam", resort.id))
            onOpenMap(resort.id)
        })
    }
    ResortConditionsSection(rememberResortConditions(resort.id), resort, day = day, withClimate = false)
}

@Composable
private fun ColumnScope.SkiDayContent(brief: EveningBrief, resort: Resort, onOpenMap: (String) -> Unit) {
    Eyebrow(stringResource(R.string.ski_planner_brief_today_eyebrow, resort.name))
    Text(
        stringResource(R.string.ski_planner_brief_day_plan),
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier.padding(top = 2.dp)
    )
    Text(
        stringResource(R.string.ski_planner_brief_open_hours, resort.openFrom, resort.openTo),
        style = MaterialTheme.typography.bodyLarge,
        color = PlannerColors.inkMuted
    )
    Spacer(Modifier.height(16.dp))
    LastLiftBanner(resort)
    Spacer(Modifier.height(12.dp))
    DayPlanContent(brief, resort, nowIndex = 2)
    Spacer(Modifier.height(18.dp))
    PrimaryButton(
        stringResource(R.string.ski_planner_brief_open_3d_map),
        { onOpenMap(resort.id) },
        leading = Icons.Outlined.Map
    )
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
                    dotted(
                        resort.countryCode,
                        formatDriveOrNull(resort.driveMinutes),
                        stringResource(R.string.ski_planner_brief_temp_on_top, resort.temperatureSummit)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = PlannerColors.inkMuted
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${resort.newSnowCm} cm", style = MaterialTheme.typography.titleLarge)
                Text(
                    stringResource(R.string.ski_planner_brief_fresh_snow),
                    style = MaterialTheme.typography.bodySmall,
                    color = PlannerColors.inkMuted
                )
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
                stringResource(R.string.ski_planner_brief_last_lift_countdown),
                style = MaterialTheme.typography.titleMedium,
                color = PlannerColors.sunInk
            )
            Text(
                stringResource(
                    R.string.ski_planner_brief_runs_until,
                    home?.name ?: stringResource(R.string.ski_planner_brief_valley_lift),
                    home?.lastLiftHome ?: resort.openTo
                ),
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
            Text(
                stringResource(R.string.ski_planner_brief_todays_plan),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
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
        appendLine(
            context.getString(R.string.ski_planner_brief_share_tomorrow, resort.name, brief.bestFrom, brief.bestTo)
        )
        appendLine(context.getString(R.string.ski_planner_brief_share_leave_by, brief.leaveBy, brief.firstLift))
        brief.steps.forEach { appendLine("${it.time}  ${it.title}") }
        brief.highlights.forEach { appendLine("• ${it.text}") }
    }
    context.startActivity(
        Intent.createChooser(
            Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text),
            context.getString(R.string.ski_planner_brief_share_plan)
        )
    )
}

private const val MINUTE_MILLIS = 60_000L

/** Phases that are a brief, with their analytics names. */
private val BriefPhaseNames = mapOf(
    BriefPhase.EVENING to "evening",
    BriefPhase.MORNING to "morning",
    BriefPhase.SKI_DAY to "trip_day",
)

@Composable
private fun BriefTabPreviewContent(settings: PlannerSettings, phaseOverride: BriefPhase? = null) {
    BriefTab(
        viewModel = rememberPreviewViewModel(settings),
        phaseOverride = phaseOverride,
        onOpenResort = {},
        onOpenDayPlan = {},
        onOpenInsights = {},
        onOpenMap = {},
        onSetUpTrip = {},
        onClearOverride = {},
    )
}

@PreviewLightDarkGermanLocale
@Composable
private fun BriefTabGeneralPreview() {
    PlannerPreview { BriefTabPreviewContent(PreviewSettings.copy(trip = null)) }
}

@PreviewLightDarkGermanLocale
@Composable
private fun BriefTabCountdownPreview() {
    PlannerPreview { BriefTabPreviewContent(PreviewSettings.copy(demoPhase = DemoPhase.COUNTDOWN)) }
}

@PreviewLightDarkGermanLocale
@Composable
private fun BriefTabEveningPreview() {
    PlannerPreview { BriefTabPreviewContent(PreviewSettings.copy(demoPhase = DemoPhase.EVENING)) }
}

@PreviewLightDarkGermanLocale
@Composable
private fun BriefTabMorningPreview() {
    PlannerPreview { BriefTabPreviewContent(PreviewSettings.copy(demoPhase = DemoPhase.MORNING)) }
}

@PreviewLightDarkGermanLocale
@Composable
private fun BriefTabSkiDayPreview() {
    PlannerPreview { BriefTabPreviewContent(PreviewSettings.copy(demoPhase = DemoPhase.SKI_DAY)) }
}

@PreviewLightDarkGermanLocale
@Composable
private fun BriefTabFromNotificationPreview() {
    PlannerPreview {
        BriefTabPreviewContent(PreviewSettings.copy(demoPhase = DemoPhase.EVENING), phaseOverride = BriefPhase.EVENING)
    }
}

@PreviewLightDark
@Composable
private fun NearbyResortCardAndLastLiftBannerPreview() {
    PlannerPreview {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            NearbyResortCard(MockSkiData.resorts.first(), onClick = {})
            NearbyResortCard(MockSkiData.resorts.first { it.id == "hintertux" }, onClick = {})
            LastLiftBanner(MockSkiData.resorts.first())
        }
    }
}

@PreviewLightDark
@Composable
private fun DayPlanContentPreview() {
    val resort = MockSkiData.resorts.first()
    PlannerPreview {
        Column(Modifier.padding(16.dp)) {
            DayPlanContent(MockSkiData.eveningBrief(resort), resort, nowIndex = 2)
        }
    }
}
