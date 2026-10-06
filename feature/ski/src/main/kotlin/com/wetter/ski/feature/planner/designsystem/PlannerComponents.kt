package com.wetter.ski.feature.planner.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wetter.ski.feature.planner.data.ChangeVerdict
import com.wetter.ski.feature.planner.data.Freshness

/** Sky gradient with soft illustrated mountains, the moodboard's background. */
@Composable
fun IllustratedBackground(modifier: Modifier = Modifier, showMountains: Boolean = true, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.fillMaxSize().background(Brush.verticalGradient(listOf(PlannerColors.skyTop, PlannerColors.skyBottom)))) {
        if (showMountains) {
            Canvas(Modifier.fillMaxWidth().height(260.dp).align(Alignment.TopCenter)) {
                val w = size.width; val h = size.height
                val back = Path().apply {
                    moveTo(0f, h * 0.75f); lineTo(w * 0.22f, h * 0.42f); lineTo(w * 0.38f, h * 0.62f); lineTo(w * 0.58f, h * 0.30f)
                    lineTo(w * 0.80f, h * 0.60f); lineTo(w, h * 0.45f); lineTo(w, h); lineTo(0f, h); close()
                }
                drawPath(back, Brush.verticalGradient(listOf(Color(0xFFEAF2FC), Color(0x00F6F9FD)), startY = h * 0.3f, endY = h))
                val front = Path().apply {
                    moveTo(0f, h * 0.9f); lineTo(w * 0.30f, h * 0.62f); lineTo(w * 0.52f, h * 0.84f); lineTo(w * 0.72f, h * 0.66f)
                    lineTo(w, h * 0.88f); lineTo(w, h); lineTo(0f, h); close()
                }
                drawPath(front, Brush.verticalGradient(listOf(Color(0xCCFFFFFF), Color(0x00FFFFFF)), startY = h * 0.6f, endY = h))
            }
        }
        content()
    }
}

/** Small uppercase line above titles, e.g. "SATURDAY · 12 WITH FRESH SNOW". */
@Composable
fun Eyebrow(text: String, modifier: Modifier = Modifier, color: Color = PlannerColors.eyebrow) {
    Text(text.uppercase(), style = MaterialTheme.typography.labelSmall, color = color, modifier = modifier, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
fun PlannerCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    background: Color = PlannerColors.surface,
    border: Color = PlannerColors.outline,
    contentPadding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier
            .shadow(2.dp, shape, ambientColor = Color(0x1A1B3A6B), spotColor = Color(0x1A1B3A6B))
            .clip(shape)
            .background(background)
            .border(1.dp, border, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content,
    )
}

/** Stat card: icon, big value, label, small sub line ("38/41 · open now"). */
@Composable
fun StatCard(icon: @Composable () -> Unit, label: String, value: String, sub: String?, modifier: Modifier = Modifier, progress: Float? = null) {
    PlannerCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            icon(); Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall)
        sub?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        progress?.let {
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(PlannerColors.primaryContainer)) {
                Box(Modifier.fillMaxWidth(it.coerceIn(0f, 1f)).height(4.dp).clip(CircleShape).background(PlannerColors.primary))
            }
        }
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, leading: ImageVector? = null) {
    Row(
        modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(26.dp)).background(PlannerColors.primary).clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.let { Icon(it, null, tint = Color.White, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
        Text(text, style = MaterialTheme.typography.labelLarge, color = Color.White)
    }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, leading: ImageVector? = null) {
    Row(
        modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(26.dp)).background(PlannerColors.surface)
            .border(1.dp, PlannerColors.outline, RoundedCornerShape(26.dp)).clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.let { Icon(it, null, tint = PlannerColors.primary, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
        Text(text, style = MaterialTheme.typography.labelLarge, color = PlannerColors.primary)
    }
}

/** Filter chip. Selected chips are filled and can show a remove ×. */
@Composable
fun PlannerChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    removable: Boolean = false,
) {
    Row(
        modifier.height(34.dp).clip(RoundedCornerShape(17.dp))
            .background(if (selected) PlannerColors.primary else PlannerColors.surface)
            .border(1.dp, if (selected) PlannerColors.primary else PlannerColors.outline, RoundedCornerShape(17.dp))
            .clickable(onClick = onClick).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        leading?.invoke()
        Text(text, style = MaterialTheme.typography.labelMedium, color = if (selected) Color.White else PlannerColors.ink, maxLines = 1)
        if (selected && removable) Icon(Icons.Filled.Close, null, tint = Color.White, modifier = Modifier.size(14.dp))
    }
}

/** Amber info chip, e.g. "Sunny until 13:40", "Shade from 14:00". */
@Composable
fun InfoChip(text: String, modifier: Modifier = Modifier, sunny: Boolean = true) {
    Row(
        modifier.clip(RoundedCornerShape(14.dp)).background(if (sunny) PlannerColors.sunSoft else PlannerColors.surfaceSoft)
            .border(1.dp, if (sunny) Color(0xFFF4D592) else PlannerColors.outline, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WeatherGlyph(if (sunny) com.wetter.ski.feature.planner.data.WeatherState.SUNNY else com.wetter.ski.feature.planner.data.WeatherState.CLOUDY, Modifier.size(14.dp))
        Spacer(Modifier.width(5.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = if (sunny) PlannerColors.sunInk else PlannerColors.inkMuted)
    }
}

/** Data-freshness label used across the app (journey row "Data risk"). */
@Composable
fun FreshnessChip(freshness: Freshness, modifier: Modifier = Modifier, onDark: Boolean = false) {
    val (text, kind) = freshnessText(freshness)
    val (bg, fg, border) = when (kind) {
        FreshnessKind.LIVE -> Triple(if (onDark) Color(0x33FFFFFF) else PlannerColors.surface, if (onDark) Color.White else PlannerColors.ink, PlannerColors.outline)
        FreshnessKind.INFO -> Triple(PlannerColors.surface, PlannerColors.inkMuted, PlannerColors.outline)
        FreshnessKind.WARN -> Triple(PlannerColors.warnSoft, PlannerColors.warnInk, Color(0xFFF3C29A))
        FreshnessKind.BAD -> Triple(PlannerColors.badSoft, PlannerColors.bad, Color(0xFFF2B5B5))
    }
    Row(
        modifier.clip(RoundedCornerShape(14.dp)).background(bg).border(1.dp, border, RoundedCornerShape(14.dp)).padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (kind) {
            FreshnessKind.LIVE -> Box(Modifier.size(7.dp).clip(CircleShape).background(PlannerColors.good))
            FreshnessKind.INFO -> Icon(Icons.Filled.Schedule, null, tint = fg, modifier = Modifier.size(12.dp))
            FreshnessKind.WARN -> Icon(Icons.Outlined.History, null, tint = fg, modifier = Modifier.size(12.dp))
            FreshnessKind.BAD -> Icon(Icons.Outlined.ErrorOutline, null, tint = fg, modifier = Modifier.size(12.dp))
        }
        Spacer(Modifier.width(5.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

enum class FreshnessKind { LIVE, INFO, WARN, BAD }

fun freshnessText(f: Freshness): Pair<String, FreshnessKind> = when (f) {
    is Freshness.Live -> "Live · ${f.minutesAgo} min ago" to FreshnessKind.LIVE
    is Freshness.Updated -> "Updated ${f.time}" to FreshnessKind.INFO
    is Freshness.Fallback -> "${f.what} ${f.age} · via ${f.source}" to FreshnessKind.WARN
    is Freshness.NoLiveStatus -> "No live status · basic data via ${f.source}" to FreshnessKind.WARN
    is Freshness.CouldChange -> "Could change: ${f.reason}" to FreshnessKind.WARN
    is Freshness.Degraded -> "Source down · last data ${f.age}" to FreshnessKind.BAD
}

/** Inline warning row, e.g. "Could change: summit wind may close the …". */
@Composable
fun RiskNote(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(PlannerColors.warnSoft).padding(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(Modifier.padding(top = 4.dp).size(10.dp).clip(CircleShape).border(2.dp, PlannerColors.warn, CircleShape))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = PlannerColors.warnInk)
    }
}

@Composable
fun VerdictBadge(verdict: ChangeVerdict, modifier: Modifier = Modifier) {
    val (text, bg, fg, outlined) = when (verdict) {
        ChangeVerdict.BETTER -> Quad("Better", PlannerColors.goodSoft, PlannerColors.good, false)
        ChangeVerdict.LATER -> Quad("Later", PlannerColors.warnSoft, PlannerColors.warnInk, false)
        ChangeVerdict.WORSE -> Quad("Worse", PlannerColors.badSoft, PlannerColors.bad, false)
        ChangeVerdict.WATCH -> Quad("Watch", PlannerColors.surface, PlannerColors.warnInk, true)
    }
    Text(
        text, style = MaterialTheme.typography.labelMedium, color = fg, fontWeight = FontWeight.SemiBold,
        modifier = modifier.clip(RoundedCornerShape(10.dp)).background(bg)
            .then(if (outlined) Modifier.border(1.dp, PlannerColors.warn, RoundedCornerShape(10.dp)) else Modifier)
            .padding(horizontal = 9.dp, vertical = 3.dp),
    )
}

private data class Quad(val a: String, val b: Color, val c: Color, val d: Boolean)

/** Round translucent icon button used on top bars (back, favourite, map). */
@Composable
fun CircleIconButton(icon: ImageVector, contentDescription: String?, onClick: () -> Unit, modifier: Modifier = Modifier, tint: Color = PlannerColors.ink) {
    Surface(
        onClick = onClick, shape = CircleShape, color = Color(0xE6FFFFFF), border = BorderStroke(1.dp, PlannerColors.outline),
        modifier = modifier.size(40.dp),
    ) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(20.dp)) }
    }
}

@Composable
fun BackButton(onBack: () -> Unit, modifier: Modifier = Modifier) =
    CircleIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", onBack, modifier)

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        if (action != null && onAction != null) {
            Text(action, style = MaterialTheme.typography.labelMedium, color = PlannerColors.primary, modifier = Modifier.clickable(onClick = onAction).padding(4.dp))
        }
    }
}

@Composable
fun KeyValueRow(label: String, value: String, modifier: Modifier = Modifier, leading: (@Composable RowScope.() -> Unit)? = null, valueColor: Color = PlannerColors.ink) {
    Row(modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        leading?.invoke(this)
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(value, style = MaterialTheme.typography.bodySmall, color = valueColor, fontSize = 13.sp)
    }
}
