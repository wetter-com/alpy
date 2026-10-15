package com.wetter.ski.feature.planner.offline

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wetter.ski.core.host.NetworkStatus
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.designsystem.PlannerColors
import com.wetter.ski.feature.planner.designsystem.glass
import com.wetter.ski.feature.planner.dotted
import com.wetter.ski.feature.planner.formatSavedAt
import com.wetter.ski.feature.planner.preview.PlannerPreview
import org.koin.compose.getKoin

/** Whether the device is online, from the host's [NetworkStatus]; always online when the host has none. */
@Composable
fun rememberOnline(): Boolean {
    val koin = getKoin()
    val status = remember(koin) { koin.getOrNull<NetworkStatus>() ?: NetworkStatus.AlwaysOnline }
    val online by status.online.collectAsStateWithLifecycle()
    return online
}

/** "Offline · Saved data from 09:12" while there is no connection; [savedAt]: the last sync of the saved places. */
@Composable
fun OfflineBadge(visible: Boolean, savedAt: Long?, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible,
        modifier,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
    ) {
        Row(
            Modifier.glass(CircleShape, tint = PlannerColors.surface.copy(alpha = 0.92f))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = PlannerColors.ink,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                dotted(
                    stringResource(R.string.ski_planner_offline),
                    savedAt?.let { stringResource(R.string.ski_planner_offline_saved_at, formatSavedAt(it)) }
                        ?: stringResource(R.string.ski_planner_offline_saved),
                ),
                color = PlannerColors.ink,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun OfflineBadgePreview() {
    PlannerPreview {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OfflineBadge(visible = true, savedAt = System.currentTimeMillis() - PREVIEW_HOURS_AGO)
            OfflineBadge(visible = true, savedAt = null)
        }
    }
}

private const val PREVIEW_HOURS_AGO = 26L * 60 * 60 * 1000
