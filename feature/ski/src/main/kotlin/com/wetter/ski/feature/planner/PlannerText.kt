package com.wetter.ski.feature.planner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.data.MatchReason
import com.wetter.ski.feature.planner.preview.PlannerPreview

/** A best-match reason in the user's language. */
@Composable
fun MatchReason.text(): String = when (this) {
    is MatchReason.EasySlopes -> stringResource(R.string.ski_planner_match_easy_slopes, percent)
    is MatchReason.BlackRuns -> stringResource(R.string.ski_planner_match_black_runs, percent)
    MatchReason.WholeGroup -> stringResource(R.string.ski_planner_match_whole_group)
    is MatchReason.SnowSure -> stringResource(R.string.ski_planner_match_snow_sure, formatMetres(topAltitude))
    is MatchReason.Sunny -> note
}

@PreviewLightDark
@Composable
private fun MatchReasonTextPreview() {
    PlannerPreview {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                MatchReason.EasySlopes(percent = 45),
                MatchReason.BlackRuns(percent = 18),
                MatchReason.WholeGroup,
                MatchReason.SnowSure(topAltitude = 2500),
                MatchReason.Sunny(note = "Sonne bis 15 Uhr am Kreuzjoch"),
            ).forEach { Text(it.text(), style = MaterialTheme.typography.bodyMedium) }
        }
    }
}
