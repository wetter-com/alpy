package com.wetter.ski.feature.planner.brief

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.PlannerViewModel
import com.wetter.ski.feature.planner.designsystem.BackButton
import com.wetter.ski.feature.planner.designsystem.Eyebrow
import com.wetter.ski.feature.planner.designsystem.FreshnessChip
import com.wetter.ski.feature.planner.designsystem.PhotoHeaderScreen
import com.wetter.ski.feature.planner.designsystem.PrimaryButton
import com.wetter.ski.feature.planner.preview.PlannerPreview
import com.wetter.ski.feature.planner.preview.PreviewLightDarkGermanLocale
import com.wetter.ski.feature.planner.preview.rememberPreviewViewModel

/** Today's plan and live lifts (journey phase 7), opened from "See day plan". */
@Composable
fun DayPlanScreen(viewModel: PlannerViewModel, resortId: String, onBack: () -> Unit, onOpenMap: () -> Unit) {
    val resort = viewModel.resort(resortId) ?: return
    PhotoHeaderScreen(
        photo = R.drawable.ski_planner_bg_detail,
        topBar = {
            BackButton(onBack)
            Spacer(Modifier.weight(1f))
            FreshnessChip(resort.freshness, glass = true)
        },
    ) {
        Eyebrow(stringResource(R.string.ski_planner_brief_day_plan_eyebrow, resort.name))
        Text(
            stringResource(R.string.ski_planner_brief_your_day),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 2.dp)
        )
        FirstLiftLine(resort.openFrom, resort.driveMinutes)
        Spacer(Modifier.height(16.dp))
        LastLiftBanner(resort)
        Spacer(Modifier.height(12.dp))
        DayPlanContent(viewModel.repository.eveningBrief(resortId), resort, nowIndex = 2)
        Spacer(Modifier.height(18.dp))
        PrimaryButton(stringResource(R.string.ski_planner_brief_open_3d_map), onOpenMap, leading = Icons.Outlined.Map)
    }
}

@PreviewLightDarkGermanLocale
@Composable
private fun DayPlanScreenPreview() {
    PlannerPreview {
        DayPlanScreen(rememberPreviewViewModel(), resortId = "hochzillertal", onBack = {}, onOpenMap = {})
    }
}
