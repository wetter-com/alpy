@file:Suppress("TooManyFunctions") // the small library parts the screens share

package com.wetter.ski.feature.alpy.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyStatusBar
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.theme.alpyShadow
import java.util.Locale

/** A one-colour Alpy icon (design-system/assets/icons as vector drawables), tinted with a role. */
@Composable
fun AlpyIcon(
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    size: Dp = AlpyDimens.sizeIcon,
    contentDescription: String? = null,
) {
    Icon(painterResource(icon), contentDescription, modifier.size(size), tint = tint)
}

enum class AlpyButtonStyle { FILLED, OUTLINED, TEXT, ELEVATED }

/** Library button sizes: XS 32, S 40, M 56 (on the mountain), L 96 (components/buttons.md). */
enum class AlpyButtonSize(val height: Dp, val padding: Dp, val icon: Dp) {
    XS(AlpyDimens.sizeContainerXs, AlpyDimens.space12, AlpyDimens.sizeIconSm),
    S(AlpyDimens.sizeContainerS, AlpyDimens.space16, AlpyDimens.sizeIconSm),
    M(AlpyDimens.sizeContainerM, AlpyDimens.space24, AlpyDimens.sizeIcon),
}

/**
 * The library Button: Filled (the one main action, `primary`), Outlined, Text, Elevated (over a map or photo).
 * Corner full at rest, 48 dp touch target.
 */
@Suppress("LongMethod", "LongParameterList")
@Composable
fun AlpyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: AlpyButtonStyle = AlpyButtonStyle.FILLED,
    size: AlpyButtonSize = AlpyButtonSize.S,
    @DrawableRes icon: Int? = null,
    enabled: Boolean = true,
) {
    val label: TextStyle = when (size) {
        AlpyButtonSize.XS -> MaterialTheme.typography.labelMedium
        AlpyButtonSize.S -> MaterialTheme.typography.labelLarge
        AlpyButtonSize.M -> MaterialTheme.typography.titleMedium
    }
    val content: @Composable RowScope.() -> Unit = {
        if (icon != null) {
            Icon(painterResource(icon), null, Modifier.size(size.icon))
            Spacer(Modifier.width(if (size == AlpyButtonSize.XS) AlpyDimens.space4 else AlpyDimens.space8))
        }
        Text(text, style = label, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    val sized = modifier.height(size.height).defaultMinSize(minWidth = AlpyDimens.sizeButtonMinWidth)
    val padding = PaddingValues(horizontal = size.padding)
    val disabled = MaterialTheme.colorScheme.onSurface
    when (style) {
        AlpyButtonStyle.FILLED -> Button(
            onClick,
            sized,
            enabled,
            shape = AlpyShapes.full,
            contentPadding = padding,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = disabled.copy(alpha = DISABLED_CONTAINER),
                disabledContentColor = disabled.copy(alpha = DISABLED_CONTENT),
            ),
            content = content,
        )
        AlpyButtonStyle.OUTLINED, AlpyButtonStyle.ELEVATED -> OutlinedButton(
            onClick,
            if (style == AlpyButtonStyle.ELEVATED) {
                sized.alpyShadow(AlpyTheme.elevation.level1, size.height / 2)
            } else {
                sized
            },
            enabled,
            shape = AlpyShapes.full,
            contentPadding = padding,
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
            border = if (style == AlpyButtonStyle.ELEVATED) {
                null
            } else {
                BorderStroke(AlpyDimens.strokeHairline, MaterialTheme.colorScheme.outlineVariant)
            },
            content = content,
        )
        AlpyButtonStyle.TEXT -> TextButton(
            onClick,
            sized,
            enabled,
            shape = AlpyShapes.full,
            contentPadding = padding,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
            content = content,
        )
    }
}

enum class Freshness { LIVE, UPDATED, DEGRADED, FALLBACK, BROKEN }

/** Freshness line: the age and source of a value ("Forecast · 17:00"), icon 16, Brand/Freshness. */
@Composable
fun FreshnessLine(text: String, modifier: Modifier = Modifier, status: Freshness = Freshness.UPDATED) {
    val (icon, iconTint) = when (status) {
        Freshness.LIVE -> R.drawable.ski_alpy_ic_live to AlpyTheme.colors.success
        Freshness.UPDATED -> R.drawable.ski_alpy_ic_update to AlpyTheme.colors.onSurfaceSecondary
        Freshness.DEGRADED -> R.drawable.ski_alpy_ic_warning to AlpyTheme.colors.caution
        Freshness.FALLBACK -> R.drawable.ski_alpy_ic_info to MaterialTheme.colorScheme.onSurfaceVariant
        Freshness.BROKEN -> R.drawable.ski_alpy_ic_do_not_disturb_on to MaterialTheme.colorScheme.error
    }
    val textColor = when (status) {
        Freshness.DEGRADED -> AlpyTheme.colors.caution
        Freshness.BROKEN -> AlpyTheme.colors.errorText
        Freshness.FALLBACK -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> AlpyTheme.colors.onSurfaceSecondary
    }
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        AlpyIcon(icon, tint = iconTint, size = AlpyDimens.space16)
        Text(text, style = AlpyTheme.typography.freshness, color = textColor, maxLines = 1)
    }
}

/** Info chip for neutral facts ("15 cm fresh"): white, 1 dp outline-variant edge (kit fact chip). */
@Composable
fun FactChip(text: String, @DrawableRes icon: Int, modifier: Modifier = Modifier) {
    Row(
        modifier.height(AlpyDimens.sizeContainerXs).clip(AlpyShapes.small)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(AlpyDimens.strokeHairline, MaterialTheme.colorScheme.outlineVariant, AlpyShapes.small)
            .padding(horizontal = AlpyDimens.space8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space4),
    ) {
        AlpyIcon(icon, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = AlpyDimens.space16)
        Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

/**
 * Card Elevated with the float look (0.3.1): translucent surface, 1 dp light outline, Elevation/Float. Cards on
 * the blurred screen background.
 */
@Composable
fun AlpyFloatCard(
    modifier: Modifier = Modifier,
    shape: Shape = AlpyShapes.large,
    corner: Dp = AlpyDimens.space16,
    padding: Dp = AlpyDimens.space16,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.alpyShadow(AlpyTheme.elevation.float, corner).clip(shape)
            .background(AlpyTheme.colors.surfaceFloat)
            .border(AlpyDimens.strokeHairline, AlpyTheme.colors.outlineFloat, shape)
            .padding(padding),
        content = content,
    )
}

/** A white card with Elevation/1 (lists and cards on the page). */
@Composable
fun AlpyCard(
    modifier: Modifier = Modifier,
    padding: Dp = AlpyDimens.space16,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.alpyShadow(AlpyTheme.elevation.level1, AlpyDimens.space16).clip(AlpyShapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .padding(padding),
        content = content,
    )
}

enum class DataState { HEALTHY, DEGRADED, FALLBACK, BROKEN, COULD_CHANGE }

/** Data state banner: degraded, fallback, broken or could change, icon plus words, above the data. */
@Composable
fun DataStateBanner(state: DataState, text: String, modifier: Modifier = Modifier) {
    if (state == DataState.HEALTHY) return
    val (container, content, icon) = when (state) {
        DataState.BROKEN -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            R.drawable.ski_alpy_ic_cloud_off,
        )
        DataState.FALLBACK -> Triple(
            MaterialTheme.colorScheme.surfaceContainer,
            MaterialTheme.colorScheme.onSurface,
            R.drawable.ski_alpy_ic_info,
        )
        else -> Triple(
            AlpyTheme.colors.cautionContainer,
            AlpyTheme.colors.onCautionContainer,
            R.drawable.ski_alpy_ic_warning,
        )
    }
    Row(
        modifier.fillMaxWidth().heightIn(min = AlpyDimens.sizeContainerS).clip(AlpyShapes.medium)
            .background(container).padding(horizontal = AlpyDimens.space12, vertical = AlpyDimens.space8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space8),
    ) {
        AlpyIcon(icon, tint = content, size = AlpyDimens.sizeIconSm)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = content)
    }
}

/**
 * Art badge: a float label on illustration art (an icon, a bold time or word, optional words); not interactive.
 * [icon] is a one-colour icon, or [image] the flat sun of the art.
 */
@Composable
fun ArtBadge(
    strong: String,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    @DrawableRes image: Int? = null,
    words: String? = null,
) {
    Row(
        modifier.height(
            AlpyDimens.sizeContainerXs + AlpyDimens.space8
        ).alpyShadow(AlpyTheme.elevation.level1, AlpyDimens.space12)
            .clip(AlpyShapes.medium).background(AlpyTheme.colors.surfaceFloat)
            .border(AlpyDimens.strokeHairline, AlpyTheme.colors.outlineFloat, AlpyShapes.medium)
            .padding(start = AlpyDimens.space6, end = AlpyDimens.space12),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AlpyDimens.space6),
    ) {
        icon?.let { AlpyIcon(it, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = AlpyDimens.sizeIconSm) }
        image?.let {
            androidx.compose.foundation.Image(
                painterResource(it),
                null,
                Modifier.size(AlpyDimens.sizeIconSm)
            )
        }
        Text(
            strong,
            style = AlpyTheme.typography.labelSmallProminent.merge(MaterialTheme.typography.labelLarge),
            color = AlpyTheme.colors.title
        )
        words?.let {
            Text(
                it,
                style = MaterialTheme.typography.labelSmall,
                color = AlpyTheme.colors.onSurfaceSecondary
            )
        }
    }
}

/**
 * A screen the design has not delivered yet (design/alpy PROGRESS.md "Planned"): its name and "Coming soon".
 * [onBack] adds a Back button (screens opened from a ski area); the tabs have none.
 */
@Composable
fun ComingSoon(title: String, modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) {
    AlpyStatusBar()
    Box(modifier.background(MaterialTheme.colorScheme.surface)) {
        if (onBack != null) {
            IconButton(onClick = onBack, modifier = Modifier.statusBarsPadding().padding(AlpyDimens.space4)) {
                AlpyIcon(
                    R.drawable.ski_alpy_ic_arrow_back,
                    contentDescription = androidx.compose.ui.res.stringResource(R.string.ski_alpy_back),
                )
            }
        }
        Column(
            Modifier.align(Alignment.Center).padding(AlpyDimens.space24),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = AlpyTheme.colors.title)
            Text(
                androidx.compose.ui.res.stringResource(R.string.ski_alpy_coming_soon),
                style = MaterialTheme.typography.bodyLarge,
                color = AlpyTheme.colors.onSurfaceSecondary,
                modifier = Modifier.padding(top = AlpyDimens.space8),
            )
        }
    }
}

/** Small squared tile (radius 8) used for icon backdrops. */
internal val TileShape = RoundedCornerShape(AlpyDimens.space8)

private const val DISABLED_CONTAINER = 0.10f
private const val DISABLED_CONTENT = 0.38f

/** The app's language (in-app choice included), read observably for composables. */
@Composable
@ReadOnlyComposable
fun alpyLocale(): Locale = LocalConfiguration.current.locales[0]
