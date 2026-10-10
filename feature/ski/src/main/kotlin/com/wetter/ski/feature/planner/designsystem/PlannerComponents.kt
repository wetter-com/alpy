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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
        style = MaterialTheme.typography.labelSmall,
        color = color,
        modifier = modifier,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

/** Version 3 card: white with a warm glow top-left and a cool one bottom-right, soft shadow, 24 dp corners. */
@Suppress("LongParameterList")
@Composable
fun PlannerCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    background: Color = PlannerColors.surface,
    border: Color = PlannerColors.cardBorder,
    contentPadding: Dp = 16.dp,
    warm: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .shadow(10.dp, shape, ambientColor = PlannerColors.shadowAmbient, spotColor = PlannerColors.shadowSpot)
            .clip(shape)
            .background(background)
            .then(
                if (warm && background == PlannerColors.surface) {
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

/** Navy pill button ("See day plan"). */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: ImageVector? = null,
    shimmer: Boolean = false,
) {
    Row(
        modifier.fillMaxWidth().height(56.dp)
            .shadow(8.dp, RoundedCornerShape(28.dp), spotColor = PlannerColors.buttonShadow)
            .clip(RoundedCornerShape(28.dp)).background(PlannerColors.primary)
            .then(if (shimmer) Modifier.shimmerSweep() else Modifier)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.let {
            Icon(
                it,
                null,
                tint = PlannerColors.onPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = PlannerColors.onPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/** White pill button ("Compare resorts"). */
@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, leading: ImageVector? = null) {
    Row(
        modifier.fillMaxWidth().height(56.dp)
            .shadow(4.dp, RoundedCornerShape(28.dp), spotColor = PlannerColors.shadowSpot)
            .clip(
                RoundedCornerShape(28.dp)
            ).background(
                PlannerColors.surface
            ).border(1.dp, PlannerColors.cardBorder, RoundedCornerShape(28.dp)).clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.let {
            Icon(
                it,
                null,
                tint = PlannerColors.ink,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = PlannerColors.ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Filter chip: selected = navy with ×, unselected = white. */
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
    Row(
        modifier.height(40.dp).clip(RoundedCornerShape(20.dp))
            .background(if (selected) PlannerColors.primary else PlannerColors.surface)
            .border(1.dp, if (selected) PlannerColors.primary else PlannerColors.outline, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        leading?.invoke()
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (selected) PlannerColors.onPrimary else PlannerColors.ink,
            maxLines = 1
        )
        if (selected && removable) {
            Icon(
                Icons.Filled.Close,
                null,
                tint = PlannerColors.onPrimary,
                modifier = Modifier.size(15.dp)
            )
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

/** Data-freshness label used across the app (journey row "Data risk"). */
@Composable
fun FreshnessChip(freshness: Freshness, modifier: Modifier = Modifier, glass: Boolean = false) {
    val (text, kind) = freshnessText(freshness)
    val fg = when (kind) {
        FreshnessKind.LIVE, FreshnessKind.INFO -> PlannerColors.ink
        FreshnessKind.WARN -> PlannerColors.warnInk
        FreshnessKind.BAD -> PlannerColors.bad
    }
    val shape = RoundedCornerShape(20.dp)
    val container = when {
        glass -> Modifier.glass(shape)
        kind == FreshnessKind.WARN -> Modifier.clip(
            shape
        ).background(PlannerColors.surface).border(1.dp, PlannerColors.warnBorder, shape)
        kind == FreshnessKind.BAD -> Modifier.clip(shape).background(PlannerColors.badSoft)
        else -> Modifier.clip(shape).background(PlannerColors.surface).border(1.dp, PlannerColors.outline, shape)
    }
    // over a photo it is as tall as the glass buttons next to it (moodboard "Live · 4 min ago")
    val size = if (glass) {
        Modifier.heightIn(min = 48.dp).then(container).padding(horizontal = 16.dp)
    } else {
        container.padding(horizontal = 12.dp, vertical = 7.dp)
    }
    Row(modifier.then(size), verticalAlignment = Alignment.CenterVertically) {
        when (kind) {
            FreshnessKind.LIVE -> LiveDot(PlannerColors.ink)
            FreshnessKind.INFO -> Icon(Icons.Outlined.Update, null, tint = fg, modifier = Modifier.size(15.dp))
            FreshnessKind.WARN, FreshnessKind.BAD -> DataAgeIcon(fg)
        }
        Spacer(Modifier.width(7.dp))
        Text(
            text,
            style = if (glass) MaterialTheme.typography.titleSmall else MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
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

/** Navy switch of the moodboard; off = light grey track (Material's default off state reads pink here). */
@Composable
fun plannerSwitchColors() = androidx.compose.material3.SwitchDefaults.colors(
    checkedTrackColor = PlannerColors.ink,
    checkedThumbColor = PlannerColors.onPrimary,
    checkedBorderColor = PlannerColors.ink,
    uncheckedTrackColor = PlannerColors.primaryContainer,
    uncheckedThumbColor = PlannerColors.inkFaint,
    uncheckedBorderColor = PlannerColors.outline,
)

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
            PlannerCard(Modifier.fillMaxWidth(), onClick = {}, warm = false) {
                Text("Karte ohne Farbverlauf", style = MaterialTheme.typography.titleMedium)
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
