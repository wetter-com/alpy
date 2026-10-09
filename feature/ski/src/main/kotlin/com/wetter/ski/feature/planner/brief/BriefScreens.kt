package com.wetter.ski.feature.planner.brief

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.designsystem.BackButton
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.FreshnessChip
import com.wetter.ski.feature.planner.designsystem.PhotoHeaderScreen
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.PrimaryButton

/** Today's plan and live lifts (journey phase 7), opened from "See day plan". */
@Composable
fun DayPlanScreen(viewModel: PlannerViewModel, resortId: String, onBack: () -> Unit, onOpenMap: () -> Unit) {
    val resort = viewModel.resort(resortId) ?: return
    PhotoHeaderScreen(
        photo = R.drawable.planner_bg_detail,
        topBar = { BackButton(onBack); Spacer(Modifier.weight(1f)); FreshnessChip(resort.freshness, glass = true) },
    ) {
        Eyebrow("Day plan · ${resort.name}")
        Text("Your day", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 2.dp))
        FirstLiftLine(resort.openFrom, resort.driveMinutes)
        Spacer(Modifier.height(16.dp))
        LastLiftBanner(resort)
        Spacer(Modifier.height(12.dp))
        DayPlanContent(viewModel.repository.eveningBrief(resortId), resort, nowIndex = 2)
        Spacer(Modifier.height(18.dp))
        PrimaryButton("Open 3D map", onOpenMap, leading = Icons.Outlined.Map)
    }
}

