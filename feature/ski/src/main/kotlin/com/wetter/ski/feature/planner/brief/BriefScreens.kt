package com.wetter.ski.feature.planner.brief

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.data.Freshness
import com.wetter.ski.feature.planner.designsystem.BackButton
import com.wetter.ski.feature.planner.designsystem.CircleIconButton
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.FreshnessChip
import com.wetter.ski.feature.planner.designsystem.IllustratedBackground
import com.wetter.ski.feature.planner.designsystem.PlannerCard
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PrimaryButton
import com.wetter.ski.feature.planner.designsystem.SecondaryButton
import com.wetter.ski.feature.planner.designsystem.WeatherGlyph
import com.wetter.ski.feature.planner.data.WeatherState
import androidx.compose.foundation.layout.size

@Composable
private fun ScreenScaffold(onBack: () -> Unit, topRight: @Composable () -> Unit = {}, content: @Composable () -> Unit) {
    IllustratedBackground {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BackButton(onBack)
                Spacer(Modifier.weight(1f))
                topRight()
            }
            content()
            Spacer(Modifier.height(24.dp))
        }
    }
}

/** Evening brief (journey phase 5, key moment, O9). */
@Composable
fun EveningBriefScreen(viewModel: PlannerViewModel, resortId: String, onBack: () -> Unit, onOpenDayPlan: () -> Unit, onOpenInsights: () -> Unit, onOpenMap: () -> Unit) {
    val resort = viewModel.resort(resortId) ?: return
    val brief = viewModel.repository.eveningBrief(resortId)
    val context = LocalContext.current
    ScreenScaffold(onBack, topRight = {
        FreshnessChip(Freshness.Updated(brief.updatedAt))
        CircleIconButton(Icons.Outlined.Share, "Share plan with the group", { shareBrief(context, resort, brief) })
    }) {
        Eyebrow("Evening brief · tomorrow, ${tomorrowLabel()}")
        Text(resort.name, style = MaterialTheme.typography.headlineMedium)
        Text("First lift ${brief.firstLift} · ${brief.driveMinutes} min drive", style = MaterialTheme.typography.bodyMedium, color = PlannerColors.inkMuted)
        Spacer(Modifier.height(14.dp))
        EveningBriefCard(brief, resort, compact = false, onSeeDayPlan = null)
        Spacer(Modifier.height(12.dp))
        LeaveByBanner(brief.leaveBy, brief.firstLift, brief.driveMinutes)
        Spacer(Modifier.height(12.dp))
        PlannerCard(Modifier.fillMaxWidth()) {
            Text("How fresh is this?", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Text("Lifts from the resort website", style = MaterialTheme.typography.bodySmall); FreshnessChip(brief.sources[0], Modifier.padding(top = 2.dp, bottom = 8.dp))
            Text("Snow report", style = MaterialTheme.typography.bodySmall); FreshnessChip(brief.sources[1], Modifier.padding(top = 2.dp, bottom = 8.dp))
            Text("Weather forecast", style = MaterialTheme.typography.bodySmall); FreshnessChip(brief.sources[2], Modifier.padding(top = 2.dp))
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton("See day plan", onOpenDayPlan)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryButton("Insights", onOpenInsights, Modifier.weight(1f))
            SecondaryButton("3D map", onOpenMap, Modifier.weight(1f), leading = Icons.Outlined.Map)
        }
    }
}

/** Morning update (journey phase 6, key moment, O12, O13). */
@Composable
fun MorningUpdateScreen(viewModel: PlannerViewModel, resortId: String, onBack: () -> Unit, onOpenDayPlan: () -> Unit) {
    val resort = viewModel.resort(resortId) ?: return
    val update = viewModel.repository.morningUpdate(resortId)
    ScreenScaffold(onBack, topRight = { FreshnessChip(Freshness.Updated(update.updatedAt)) }) {
        Eyebrow("Morning update · ${tomorrowLabel()}")
        Text("Overnight changes", style = MaterialTheme.typography.headlineMedium)
        Text("${resort.name}, since last night's brief", style = MaterialTheme.typography.bodyMedium, color = PlannerColors.inkMuted)
        Spacer(Modifier.height(14.dp))
        MorningUpdateCard(update)
        Spacer(Modifier.height(12.dp))
        LeaveByBanner(update.leaveBy, viewModel.repository.eveningBrief(resortId).firstLift, resort.driveMinutes)
        Spacer(Modifier.height(12.dp))
        PlannerCard(Modifier.fillMaxWidth()) {
            WeatherGlyph(WeatherState.SUNNY, Modifier.size(44.dp))
            Eyebrow("New · morning update", Modifier.padding(top = 8.dp))
            Text("Every ski morning at 06:30", style = MaterialTheme.typography.titleLarge)
            Text(
                "We check lifts, snow and wind before you leave, and only tell you what changed. You can read it right in the notification.",
                style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp, bottom = 10.dp),
            )
            SecondaryButton("Understood", onBack)
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton("See today's plan", onOpenDayPlan)
    }
}

/** Today's plan and live lifts (journey phase 7). */
@Composable
fun DayPlanScreen(viewModel: PlannerViewModel, resortId: String, onBack: () -> Unit, onOpenMap: () -> Unit) {
    val resort = viewModel.resort(resortId) ?: return
    ScreenScaffold(onBack, topRight = { FreshnessChip(resort.freshness) }) {
        Eyebrow("Today · ${resort.name}")
        Text("Day plan", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        LastLiftBanner(resort)
        Spacer(Modifier.height(12.dp))
        DayPlanContent(viewModel.repository.eveningBrief(resortId), resort, nowIndex = 2)
        Spacer(Modifier.height(16.dp))
        PrimaryButton("Open 3D map", onOpenMap, leading = Icons.Outlined.Map)
    }
}
