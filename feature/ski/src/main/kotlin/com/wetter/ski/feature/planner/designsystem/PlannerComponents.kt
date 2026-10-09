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
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Update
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wetter.ski.feature.planner.data.ChangeVerdict
import com.wetter.ski.feature.planner.data.Freshness

/** Plain page background (screens without a photo header, e.g. the map). */
@Composable
fun IllustratedBackground(modifier: Modifier = Modifier, @Suppress("UNUSED_PARAMETER") showMountains: Boolean = true, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.fillMaxSize().background(PlannerColors.page), content = content)
}

/** Small uppercase line above titles, e.g. "SATURDAY · 12 WITH FRESH SNOW". */
@Composable
fun Eyebrow(text: String, modifier: Modifier = Modifier, color: Color = PlannerColors.eyebrow) {
    Text(text.uppercase(), style = MaterialTheme.typography.labelSmall, color = color, modifier = modifier, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/** Version 3 card: white with a warm glow in the top-left corner, soft shadow, 24 dp corners. */
@Composable
fun PlannerCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    background: Color = PlannerColors.surface,
    border: Color = Color.White,
    contentPadding: Dp = 16.dp,
    warm: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .shadow(10.dp, shape, ambientColor = Color(0x14223A66), spotColor = Color(0x1A223A66))
            .clip(shape)
            .background(background)
            .then(
                if (warm && background == PlannerColors.surface) {
                    Modifier.background(Brush.linearGradient(listOf(PlannerColors.warmTint, Color.White.copy(alpha = 0f)), start = Offset.Zero, end = Offset(520f, 520f)))
                } else Modifier,
            )
            .border(1.dp, border, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content,
    )
}

/** Stat card: icon + label, big value, small sub line ("38/41 · open now"), optional progress. */
@Composable
fun StatCard(icon: @Composable () -> Unit, label: String, value: String, sub: String?, modifier: Modifier = Modifier, progress: Float? = null, progressColor: Color = PlannerColors.accent) {
    PlannerCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            icon(); Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.titleSmall, color = PlannerColors.inkMuted)
        }
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall)
        sub?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = PlannerColors.inkMuted) }
        progress?.let {
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(PlannerColors.primaryContainer)) {
                Box(Modifier.fillMaxWidth(it.coerceIn(0f, 1f)).height(4.dp).clip(CircleShape).background(progressColor))
            }
        }
    }
}

/** Navy pill button ("See day plan"). */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, leading: ImageVector? = null) {
    Row(
        modifier.fillMaxWidth().height(56.dp)
            .shadow(8.dp, RoundedCornerShape(28.dp), spotColor = Color(0x33223A66))
            .clip(RoundedCornerShape(28.dp)).background(PlannerColors.primary).clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.let { Icon(it, null, tint = Color.White, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
        Text(text, style = MaterialTheme.typography.labelLarge, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

/** White pill button ("Compare resorts"). */
@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, leading: ImageVector? = null) {
    Row(
        modifier.fillMaxWidth().height(56.dp)
            .shadow(4.dp, RoundedCornerShape(28.dp), spotColor = Color(0x1A223A66))
            .clip(RoundedCornerShape(28.dp)).background(Color.White).border(1.dp, Color.White, RoundedCornerShape(28.dp)).clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.let { Icon(it, null, tint = PlannerColors.ink, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
        Text(text, style = MaterialTheme.typography.labelLarge, color = PlannerColors.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

/** Filter chip: selected = navy with ×, unselected = white. */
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
            .background(if (selected) PlannerColors.primary else Color.White)
            .border(1.dp, if (selected) PlannerColors.primary else PlannerColors.outline, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        leading?.invoke()
        Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (selected) Color.White else PlannerColors.ink, maxLines = 1)
        if (selected && removable) Icon(Icons.Filled.Close, null, tint = Color.White, modifier = Modifier.size(15.dp))
        trailing?.invoke()
    }
}

/** Amber info chip, e.g. "Sunny until 13:40"; white for "Shade from 14:00". */
@Composable
fun InfoChip(text: String, modifier: Modifier = Modifier, sunny: Boolean = true) {
    Row(
        modifier.clip(RoundedCornerShape(18.dp)).background(if (sunny) PlannerColors.sunSoft else Color.White)
            .border(1.dp, if (sunny) Color(0xFFF1D08A) else PlannerColors.outline, RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WeatherGlyph(if (sunny) com.wetter.ski.feature.planner.data.WeatherState.SUNNY else com.wetter.ski.feature.planner.data.WeatherState.CLOUDY, Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = PlannerColors.ink)
    }
}

/** The moodboard's dashed circle for old or uncertain data. */
@Composable
fun DataAgeIcon(color: Color = PlannerColors.warn, size: Dp = 13.dp) {
    Canvas(Modifier.size(size)) {
        drawCircle(color, radius = this.size.minDimension / 2 - 1.dp.toPx(), style = Stroke(1.6.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 3f))))
    }
}

/** Data-freshness label used across the app (journey row "Data risk"). */
@Composable
fun FreshnessChip(freshness: Freshness, modifier: Modifier = Modifier, onDark: Boolean = false, glass: Boolean = false) {
    val (text, kind) = freshnessText(freshness)
    val fg = when (kind) {
        FreshnessKind.LIVE, FreshnessKind.INFO -> PlannerColors.ink
        FreshnessKind.WARN -> PlannerColors.warnInk
        FreshnessKind.BAD -> PlannerColors.bad
    }
    val shape = RoundedCornerShape(20.dp)
    val container = when {
        glass -> Modifier.glass(shape)
        kind == FreshnessKind.WARN -> Modifier.clip(shape).background(Color.White).border(1.dp, Color(0xFFEBC9A9), shape)
        kind == FreshnessKind.BAD -> Modifier.clip(shape).background(PlannerColors.badSoft)
        else -> Modifier.clip(shape).background(Color.White).border(1.dp, PlannerColors.outline, shape)
    }
    Row(modifier.then(container).padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        when (kind) {
            FreshnessKind.LIVE -> Box(Modifier.size(8.dp).clip(CircleShape).background(PlannerColors.ink))
            FreshnessKind.INFO -> Icon(Icons.Outlined.Update, null, tint = fg, modifier = Modifier.size(15.dp))
            FreshnessKind.WARN, FreshnessKind.BAD -> DataAgeIcon(fg)
        }
        Spacer(Modifier.width(7.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (onDark) Color.White else fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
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

/** Warm warning box: "Could change: summit wind may close the …" with a bold prefix. */
@Composable
fun RiskNote(text: String, modifier: Modifier = Modifier) {
    val prefix = text.substringBefore(":", missingDelimiterValue = "").takeIf { it.length in 1..20 }
    Box(modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(PlannerColors.warnSoft).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(
            buildAnnotatedString {
                if (prefix != null) {
                    withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = PlannerColors.warnInk)) { append("$prefix:") }
                    withStyle(SpanStyle(color = PlannerColors.ink)) { append(text.substringAfter(":")) }
                } else withStyle(SpanStyle(color = PlannerColors.ink)) { append(text) }
            },
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** "Better" / "Later" gray pills, "Watch" outlined in brown. */
@Composable
fun VerdictBadge(verdict: ChangeVerdict, modifier: Modifier = Modifier) {
    val text = when (verdict) { ChangeVerdict.BETTER -> "Better"; ChangeVerdict.LATER -> "Later"; ChangeVerdict.WORSE -> "Worse"; ChangeVerdict.WATCH -> "Watch" }
    val outlined = verdict == ChangeVerdict.WATCH
    Text(
        text, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold,
        color = if (outlined || verdict == ChangeVerdict.WORSE) PlannerColors.warnInk else PlannerColors.ink,
        modifier = modifier.clip(RoundedCornerShape(16.dp))
            .background(if (outlined) Color.White else PlannerColors.primaryContainer)
            .then(if (outlined) Modifier.border(1.5.dp, PlannerColors.warn, RoundedCornerShape(16.dp)) else Modifier)
            .padding(horizontal = 12.dp, vertical = 5.dp),
    )
}

/** Round icon button; glass when shown over a photo header. */
@Composable
fun CircleIconButton(icon: ImageVector, contentDescription: String?, onClick: () -> Unit, modifier: Modifier = Modifier, tint: Color = PlannerColors.ink) {
    if (LocalHazeState.current != null) {
        GlassCircle(onClick, modifier) { Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(20.dp)) }
    } else {
        Surface(onClick = onClick, shape = CircleShape, color = Color.White, border = BorderStroke(1.dp, PlannerColors.outline), modifier = modifier.size(44.dp), shadowElevation = 2.dp) {
            Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(20.dp)) }
        }
    }
}

@Composable
fun BackButton(onBack: () -> Unit, modifier: Modifier = Modifier) =
    CircleIconButton(Icons.AutoMirrored.Filled.ArrowBackIos, "Back", onBack, modifier.then(Modifier))

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(modifier.fillMaxWidth().padding(top = 20.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        if (action != null && onAction != null) {
            Text(action, style = MaterialTheme.typography.titleSmall, color = PlannerColors.ink, modifier = Modifier.clickable(onClick = onAction).padding(4.dp))
        }
    }
}

@Composable
fun KeyValueRow(label: String, value: String, modifier: Modifier = Modifier, leading: (@Composable RowScope.() -> Unit)? = null, valueColor: Color = PlannerColors.ink) {
    Row(modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        leading?.invoke(this)
        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = valueColor)
    }
}
