package com.wetter.ski.feature.alpy.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.theme.alpyShadow

/** The global destinations: Home · Map · Ski areas · Profile (the Profile icon is the game character). */
enum class AlpyTab(
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
    @param:DrawableRes val selectedIcon: Int
) {
    HOME(R.string.ski_alpy_nav_home, R.drawable.ski_alpy_ic_home, R.drawable.ski_alpy_ic_home_filled),
    MAP(R.string.ski_alpy_nav_map, R.drawable.ski_alpy_ic_map, R.drawable.ski_alpy_ic_map_filled),
    SKI_AREAS(R.string.ski_alpy_nav_ski_areas, R.drawable.ski_alpy_ic_resorts, R.drawable.ski_alpy_ic_resorts_filled),
    PROFILE(R.string.ski_alpy_nav_profile, R.drawable.ski_alpy_ic_profile, R.drawable.ski_alpy_ic_profile_filled),
}

/** The tabs inside a ski area: Weather · Lifts · Pistes · 3D map (kit/area-nav.md); Home leaves the area. */
enum class AreaTab(@param:StringRes val label: Int, @param:DrawableRes val icon: Int) {
    WEATHER(R.string.ski_alpy_nav_weather, R.drawable.ski_alpy_ic_cloud),
    LIFTS(R.string.ski_alpy_nav_lifts, R.drawable.ski_alpy_ic_gondola),
    PISTES(R.string.ski_alpy_nav_pistes, R.drawable.ski_alpy_ic_piste),
    MAP_3D(R.string.ski_alpy_nav_3d_map, R.drawable.ski_alpy_ic_summit),
}

/** Navigation bar in the nav inset: solid white, Elevation/3 upward, the gesture inset below it. */
@Composable
private fun NavInset(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Box(
        modifier.fillMaxWidth().alpyShadow(AlpyTheme.elevation.level3, 0.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Row(
            Modifier.fillMaxWidth().height(NAV_HEIGHT),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

/**
 * The global bar. Profile shows Nussi (kit/nav-avatar.md): the neutral pose until the first Snow Rush game
 * ([gamePlayed] false, named "Profile, no streak yet"), then the happy pose with the sun rays, named "Profile".
 */
@Composable
fun AlpyNavigationBar(
    selected: AlpyTab?,
    onSelect: (AlpyTab) -> Unit,
    modifier: Modifier = Modifier,
    gamePlayed: Boolean = false,
) {
    NavInset(modifier) {
        AlpyTab.entries.forEach { tab ->
            val label = stringResource(tab.label)
            if (tab == AlpyTab.PROFILE) {
                val name = if (gamePlayed) label else stringResource(R.string.ski_alpy_nav_profile_no_streak)
                NavItem(label, tab.icon, tab == selected, name = name, avatar = { NavAvatar(gamePlayed) }) {
                    onSelect(tab)
                }
            } else {
                NavItem(label, if (tab == selected) tab.selectedIcon else tab.icon, tab == selected) { onSelect(tab) }
            }
        }
    }
}

/** Nussi in the icon slot: happy 32 dp (the drawable carries disc and rays), neutral 24 dp with a 2 dp ring. */
@Composable
private fun NavAvatar(happy: Boolean) {
    if (happy) {
        Image(painterResource(R.drawable.ski_alpy_char_nav_1_happy), null, Modifier.size(AlpyDimens.space32))
    } else {
        Image(
            painterResource(R.drawable.ski_alpy_char_nav_1_neutral),
            null,
            Modifier.size(AlpyDimens.sizeIcon)
                .border(AVATAR_RING, MaterialTheme.colorScheme.surfaceContainerLowest, CircleShape)
                .clip(CircleShape),
        )
    }
}

private val AVATAR_RING = 2.dp

/** In-area bar: Home, a divider, then the area's tabs; no item selected on the area overview. */
@Composable
fun AreaNavigationBar(
    areaName: String,
    selected: AreaTab?,
    onHome: () -> Unit,
    onSelect: (AreaTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavInset(modifier.semantics { contentDescription = areaName }) {
        NavItem(stringResource(R.string.ski_alpy_nav_home), R.drawable.ski_alpy_ic_home, false, onClick = onHome)
        Box(
            Modifier.width(
                AlpyDimens.strokeHairline
            ).height(AlpyDimens.space32).background(MaterialTheme.colorScheme.outlineVariant)
        )
        AreaTab.entries.forEach { tab ->
            NavItem(stringResource(tab.label), tab.icon, tab == selected) { onSelect(tab) }
        }
    }
}

@Suppress("LongParameterList")
@Composable
private fun RowScope.NavItem(
    label: String,
    @DrawableRes icon: Int,
    selected: Boolean,
    name: String = label,
    avatar: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    Column(
        Modifier.weight(1f).fillMaxHeight()
            .selectable(selected = selected, onClick = onClick, role = Role.Tab)
            .semantics(mergeDescendants = true) { contentDescription = name }
            .padding(vertical = AlpyDimens.space4),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AlpyDimens.space4, Alignment.CenterVertically),
    ) {
        Box(
            Modifier.size(width = 56.dp, height = AlpyDimens.space32).clip(AlpyShapes.full)
                .background(
                    if (selected) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    }
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (avatar != null) {
                avatar()
            } else {
                AlpyIcon(
                    icon,
                    tint = if (selected) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

/** The library navigation bar's height (without the gesture inset). */
val NAV_HEIGHT = 64.dp
