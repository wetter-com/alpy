package com.wetter.ski.feature.planner

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.data.MatchReason

/** A best-match reason in the user's language. */
@Composable
fun MatchReason.text(): String = when (this) {
    is MatchReason.EasySlopes -> stringResource(R.string.ski_planner_match_easy_slopes, percent)
    is MatchReason.BlackRuns -> stringResource(R.string.ski_planner_match_black_runs, percent)
    MatchReason.WholeGroup -> stringResource(R.string.ski_planner_match_whole_group)
    is MatchReason.SnowSure -> stringResource(R.string.ski_planner_match_snow_sure, formatMetres(topAltitude))
    is MatchReason.Sunny -> note
}
