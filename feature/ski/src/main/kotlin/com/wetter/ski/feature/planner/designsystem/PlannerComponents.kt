@file:Suppress("TooManyFunctions")

package com.wetter.ski.feature.planner.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.planner.data.ChangeVerdict
import com.wetter.ski.feature.planner.data.Freshness
import com.wetter.ski.feature.planner.data.WeatherState
import com.wetter.ski.feature.planner.preview.PlannerPreview

/** Small uppercase line above titles, e.g. "SATURDAY · 12 WITH FRESH SNOW". */
@Composable
fun Eyebrow(text: String, modifier: Modifier = Modifier, color: Color = PlannerColors.eyebrow) {
    Text(
        text.uppercase(),
        style = PlannerType.eyebrow,
        color = color,
        modifier = modifier,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

/**
 * Alpy Card Elevated with the float look (0.3.1): translucent surface, light outline and the soft Elevation/Float
 * shadow, 16 dp corners. [warm] adds the moodboard glow (warm top-left, cool bottom-right).
 */
@Suppress("LongParameterList")
@Composable
fun PlannerCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    background: Color = PlannerColors.surfaceFloat,
    border: Color = PlannerColors.outlineFloat,
    contentPadding: Dp = 16.dp,
    warm: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier
            .dropShadow(
                shape,
                Shadow(radius = 30.dp, offset = DpOffset(0.dp, 10.dp), color = PlannerColors.shadowFloat)
            )
            .clip(shape)
            .background(background)
            .then(
                if (warm) {
                    Modifier.drawWithCache {
                        val glow = Brush.linearGradient(
                            0f to PlannerColors.warmTint,
                            CARD_GLOW_MIDDLE to Color.White.copy(alpha = 0f),
                            1f to PlannerColors.coolTint,
                            start = Offset.Zero,
                            end = Offset(size.width, size.height),
                        )
                        onDrawBehind { drawRect(glow) }
                    }
                } else {
                    Modifier
                },
            )
            .border(1.dp, border, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content,
    )
}

/** Stat card: icon + label, big value, small sub line ("38/41 · open now"), optional progress. */
@Suppress("LongParameterList")
@Composable
fun StatCard(
    icon: @Composable () -> Unit,
    label: String,
    value: String,
    sub: String?,
    modifier: Modifier = Modifier,
    progress: Float? = null,
    progressColor: Color = PlannerColors.accent
) {
    PlannerCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            icon()
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.titleSmall, color = PlannerColors.inkMuted)
        }
        Spacer(Modifier.height(4.dp))
        Text(countUpText(value), style = MaterialTheme.typography.headlineSmall)
        sub?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = PlannerColors.inkMuted) }
        progress?.let {
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(PlannerColors.primaryContainer)) {
                Box(
                    Modifier.fillMaxWidth(it.coerceIn(0f, 1f)).height(4.dp).growFromStart()
                        .clip(CircleShape).background(progressColor),
                )
            }
        }
    }
}

/** Alpy Button Filled, size M: the one blue main action of a screen ("See day plan"). */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: ImageVector? = null,
    shimmer: Boolean = false,
) {
    PlannerButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        look = Modifier.clip(CircleShape).background(PlannerColors.action)
            .then(if (shimmer) Modifier.shimmerSweep() else Modifier),
        content = PlannerColors.onAction,
        leading = leading,
    )
}

/** Alpy Button Outlined, size M: secondary actions keep a neutral label ("Compare resorts"). */
@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, leading: ImageVector? = null) {
    PlannerButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        look = Modifier.clip(CircleShape).background(PlannerColors.surface)
            .border(1.dp, PlannerColors.outline, CircleShape),
        content = PlannerColors.ink,
        leading = leading,
    )
}

@Suppress("LongParameterList")
@Composable
private fun PlannerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    look: Modifier,
    content: Color,
    leading: ImageVector?,
) {
    Row(
        modifier.fillMaxWidth().height(56.dp).then(look)
            .clickable(onClick = onClick).padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.let { Icon(it, null, tint = content, modifier = Modifier.size(24.dp)) }
        Text(text, style = MaterialTheme.typography.titleMedium, color = content, maxLines = 1)
    }
}

/** Alpy Filter chip, Flat: selected = neutral container with a check, unselected = outlined. */
@Suppress("LongParameterList")
@Composable
fun PlannerChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    removable: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(8.dp)
    Row(
        modifier.minimumInteractiveComponentSize().height(32.dp).clip(shape)
            .background(if (selected) PlannerColors.primaryContainer else PlannerColors.surface)
            .then(if (selected) Modifier else Modifier.border(1.dp, PlannerColors.inkFaint, shape))
            .clickable(onClick = onClick).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when {
            leading != null -> leading()
            selected -> Icon(Icons.Filled.Check, null, tint = PlannerColors.ink, modifier = Modifier.size(18.dp))
        }
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = PlannerColors.ink,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        if (selected && removable) {
            Icon(Icons.Filled.Close, null, tint = PlannerColors.ink, modifier = Modifier.size(18.dp))
        }
        trailing?.invoke()
    }
}

/** The moodboard's dashed circle for old or uncertain data. */
@Composable
fun DataAgeIcon(color: Color = PlannerColors.warn, size: Dp = 13.dp) {
    Canvas(Modifier.size(size)) {
        drawCircle(
            color,
            radius = this.size.minDimension / 2 - 1.dp.toPx(),
            style = Stroke(
                1.6.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(DASH_LENGTH, DASH_LENGTH))
            )
        )
    }
}

/** Data-freshness label used across the app (journey row "Data risk"): an Alpy Info chip in the tone of the data. */
@Composable
fun FreshnessChip(freshness: Freshness, modifier: Modifier = Modifier, glass: Boolean = false) {
    val (text, kind) = freshnessText(freshness)
    val (background, fg) = when {
        glass -> Color.Transparent to PlannerColors.ink
        kind == FreshnessKind.LIVE -> PlannerColors.successContainer to PlannerColors.onSuccessContainer
        kind == FreshnessKind.INFO -> PlannerColors.skyTop to PlannerColors.ink
        kind == FreshnessKind.WARN -> PlannerColors.warnSoft to PlannerColors.warnInk
        else -> PlannerColors.badSoft to PlannerColors.onBadSoft
    }
    // over a photo it is as tall as the glass buttons next to it (moodboard "Live · 4 min ago")
    val container = if (glass) {
        Modifier.heightIn(min = 48.dp).glass(RoundedCornerShape(20.dp)).padding(horizontal = 16.dp)
    } else {
        Modifier.heightIn(min = 32.dp).clip(RoundedCornerShape(8.dp)).background(background)
            .padding(start = 8.dp, end = 12.dp)
    }
    Row(
        modifier.then(container),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        when (kind) {
            FreshnessKind.LIVE -> LiveDot(fg)
            FreshnessKind.INFO -> Icon(Icons.Outlined.Update, null, tint = fg, modifier = Modifier.size(18.dp))
            FreshnessKind.WARN, FreshnessKind.BAD -> DataAgeIcon(fg, size = 15.dp)
        }
        Text(
            text,
            style = if (glass) MaterialTheme.typography.titleSmall else MaterialTheme.typography.labelMedium,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

enum class FreshnessKind { LIVE, INFO, WARN, BAD }

@Composable
fun freshnessText(f: Freshness): Pair<String, FreshnessKind> = when (f) {
    is Freshness.Live -> stringResource(R.string.ski_planner_core_fresh_live, f.minutesAgo) to FreshnessKind.LIVE
    is Freshness.Updated -> stringResource(R.string.ski_planner_core_fresh_updated, f.time) to FreshnessKind.INFO
    is Freshness.Fallback ->
        stringResource(R.string.ski_planner_core_fresh_fallback, f.what, f.age, f.source) to FreshnessKind.WARN
    is Freshness.NoLiveStatus ->
        stringResource(R.string.ski_planner_core_fresh_no_live, f.source) to FreshnessKind.WARN
    is Freshness.CouldChange ->
        stringResource(R.string.ski_planner_core_fresh_could_change, f.reason) to FreshnessKind.WARN
    is Freshness.Degraded -> stringResource(R.string.ski_planner_core_fresh_degraded, f.age) to FreshnessKind.BAD
}

/** Warm warning box: "Could change: summit wind may close the …" with a bold prefix. */
@Composable
fun RiskNote(text: String, modifier: Modifier = Modifier) {
    val prefix = text.substringBefore(":", missingDelimiterValue = "").takeIf { it.length in 1..MAX_RISK_PREFIX_LENGTH }
    Row(
        modifier.fillMaxWidth().clip(
            RoundedCornerShape(20.dp)
        ).background(PlannerColors.warnSoft).padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Box(Modifier.padding(top = 3.dp, end = 10.dp)) { DataAgeIcon(size = 15.dp) }
        Text(
            buildAnnotatedString {
                if (prefix != null) {
                    withStyle(
                        SpanStyle(fontWeight = FontWeight.ExtraBold, color = PlannerColors.warnInk)
                    ) { append("$prefix:") }
                    withStyle(SpanStyle(color = PlannerColors.ink)) { append(text.substringAfter(":")) }
                } else {
                    withStyle(SpanStyle(color = PlannerColors.ink)) { append(text) }
                }
            },
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** "Better" / "Later" gray pills, "Watch" outlined in brown. */
@Composable
fun VerdictBadge(verdict: ChangeVerdict, modifier: Modifier = Modifier) {
    val text = stringResource(
        when (verdict) {
            ChangeVerdict.BETTER -> R.string.ski_planner_core_verdict_better
            ChangeVerdict.LATER -> R.string.ski_planner_core_verdict_later
            ChangeVerdict.WORSE -> R.string.ski_planner_core_verdict_worse
            ChangeVerdict.WATCH -> R.string.ski_planner_core_verdict_watch
        }
    )
    val outlined = verdict == ChangeVerdict.WATCH
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = if (outlined || verdict == ChangeVerdict.WORSE) PlannerColors.warnInk else PlannerColors.ink,
        modifier = modifier.clip(RoundedCornerShape(16.dp))
            .background(if (outlined) PlannerColors.surface else PlannerColors.primaryContainer)
            .then(if (outlined) Modifier.border(1.5.dp, PlannerColors.warn, RoundedCornerShape(16.dp)) else Modifier)
            .padding(horizontal = 12.dp, vertical = 5.dp),
    )
}

/** Round icon button; glass when shown over a photo header. */
@Composable
fun CircleIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = PlannerColors.ink
) {
    if (LocalHazeState.current != null) {
        GlassCircle(onClick, modifier) { Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(20.dp)) }
    } else {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = PlannerColors.surface,
            border = BorderStroke(1.dp, PlannerColors.outline),
            modifier = modifier.size(44.dp),
            shadowElevation = 2.dp
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) { Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(20.dp)) }
        }
    }
}

@Composable
fun BackButton(onBack: () -> Unit, modifier: Modifier = Modifier) =
    CircleIconButton(
        Icons.AutoMirrored.Filled.ArrowBackIos,
        stringResource(R.string.ski_planner_core_back),
        onBack,
        modifier
    )

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(modifier.fillMaxWidth().padding(top = 20.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        if (action != null && onAction != null) {
            Text(
                action,
                style = MaterialTheme.typography.titleSmall,
                color = PlannerColors.ink,
                modifier = Modifier.clickable(onClick = onAction).padding(4.dp)
            )
        }
    }
}

@Composable
fun KeyValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    leading: (@Composable RowScope.() -> Unit)? = null,
    valueColor: Color = PlannerColors.ink
) {
    Row(modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        leading?.invoke(this)
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(value, style = MaterialTheme.typography.bodyMedium, color = valueColor)
    }
}

/** Alpy Switch: selected uses the neutral secondary role (blue stays on the one main action). */
@Composable
fun plannerSwitchColors() = with(MaterialTheme.colorScheme) {
    androidx.compose.material3.SwitchDefaults.colors(
        checkedTrackColor = secondary,
        checkedThumbColor = onSecondary,
        checkedBorderColor = secondary,
        uncheckedTrackColor = surfaceContainerHighest,
        uncheckedThumbColor = onSurfaceVariant,
        uncheckedBorderColor = outline,
    )
}

/** Where the warm top-left glow of a card has faded out. */
private const val CARD_GLOW_MIDDLE = 0.45f
private const val DASH_LENGTH = 3f

/** "Could change: …" gets a bold prefix only when the part before the colon is short. */
private const val MAX_RISK_PREFIX_LENGTH = 20

@PreviewLightDark
@Composable
private fun ButtonsPreview() {
    PlannerPreview {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PrimaryButton("Tagesplan ansehen", onClick = {}, leading = PlannerIcons.Brief, shimmer = true)
            PrimaryButton("Weiter", onClick = {})
            SecondaryButton("Skigebiete vergleichen", onClick = {}, leading = PlannerIcons.Resorts)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                BackButton(onBack = {})
                CircleIconButton(PlannerIcons.Map, contentDescription = null, onClick = {})
                Switch(checked = true, onCheckedChange = {}, colors = plannerSwitchColors())
                Switch(checked = false, onCheckedChange = {}, colors = plannerSwitchColors())
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun CardsPreview() {
    PlannerPreview {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PlannerCard(Modifier.fillMaxWidth()) {
                Eyebrow("Samstag · 12 mit Neuschnee")
                SectionHeader("Hochzillertal", action = "Alle", onAction = {})
                KeyValueRow(
                    "Erster Lift",
                    "08:30",
                    leading = {
                        LiftIcon()
                        Spacer(Modifier.width(8.dp))
                    },
                )
                KeyValueRow("Losfahren bis", "07:45", valueColor = PlannerColors.warnInk)
            }
            PlannerCard(Modifier.fillMaxWidth(), onClick = {}, warm = true) {
                Text("Karte mit Farbverlauf", style = MaterialTheme.typography.titleMedium)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    icon = { LiftIcon() },
                    label = "Lifte",
                    value = "38/41",
                    sub = "jetzt offen",
                    modifier = Modifier.weight(1f),
                    progress = 0.92f,
                )
                StatCard(
                    icon = { SnowDepthIcon() },
                    label = "Schnee",
                    value = "145 cm",
                    sub = null,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ChipsAndBadgesPreview() {
    PlannerPreview {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlannerChip("Familie", selected = true, onClick = {}, removable = true)
                PlannerChip(
                    "Sonnig",
                    selected = false,
                    onClick = {},
                    leading = { WeatherGlyph(WeatherState.SUNNY, Modifier.size(18.dp), animated = false) },
                )
                PlannerChip("Gletscher", selected = false, onClick = {}, trailing = { DataAgeIcon() })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChangeVerdict.entries.forEach { VerdictBadge(it) }
            }
            RiskNote("Kann sich ändern: Gipfelwind könnte die Gipfelbahn schließen")
            RiskNote("Die Lifte melden heute keinen Live-Status.")
        }
    }
}

@PreviewLightDark
@Composable
private fun FreshnessChipsPreview() {
    PlannerPreview {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                Freshness.Live(minutesAgo = 4),
                Freshness.Updated(time = "18:05"),
                Freshness.Fallback(what = "Lifte", age = "3 h", source = "TouriSpo"),
                Freshness.NoLiveStatus(source = "OpenStreetMap"),
                Freshness.CouldChange(reason = "Gipfelwind"),
                Freshness.Degraded(reason = "Quelle offline", age = "6 h"),
            ).forEach { FreshnessChip(it) }
            FreshnessChip(Freshness.Live(minutesAgo = 4), glass = true)
        }
    }
}
