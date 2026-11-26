package com.wetter.ski.feature.alpy.map

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.components.MarkerTip
import com.wetter.ski.feature.alpy.components.ScoreMarker
import com.wetter.ski.feature.alpy.data.AreaDay
import com.wetter.ski.feature.alpy.theme.AlpyDimens
import com.wetter.ski.feature.alpy.theme.AlpyShapes
import com.wetter.ski.feature.alpy.theme.AlpyTheme
import com.wetter.ski.feature.alpy.theme.alpyShadow
import com.wetter.ski.feature.planner.data.Resort
import kotlin.math.roundToInt

/**
 * The basemap of the handoff (Tyrol and Bavaria, kit/basemap.md) with its projection, 360 × 800 dp at the frame
 * width. Placeholder for a map SDK with the Alpy style (see design/alpy/QUESTIONS.md).
 */
private object TyrolBasemap {
    const val WIDTH = 360f
    const val HEIGHT = 800f
    private const val X0 = 40f
    private const val LON0 = 11.12
    private const val X_PER_LON = 220f
    private const val Y0 = 200f
    private const val LAT0 = 47.66
    private const val Y_PER_LAT = 324f

    fun x(lon: Double): Float = X0 + ((lon - LON0) * X_PER_LON).toFloat()
    fun y(lat: Double): Float = Y0 + ((LAT0 - lat) * Y_PER_LAT).toFloat()

    fun contains(resort: Resort) = x(resort.longitude) in 0f..WIDTH && y(resort.latitude) in 0f..HEIGHT
}

/** How a marker is drawn after the collision rule (the SDK's: top pick > selected > your areas > others). */
private enum class MarkerKind { TOP, MARKER, DOT }

private data class Placed(val day: AreaDay, val x: Float, val y: Float, val kind: MarkerKind)

/**
 * The score map: basemap, score markers anchored to the areas, other areas as dots. Pinch to zoom (1 to 3) and drag
 * to pan; it opens fitted to the areas inside [focusTop]..[focusBottom] (dp from the top: the part above the sheet).
 */
@Suppress("LongParameterList", "LongMethod")
@Composable
fun ScoreMap(
    areas: List<AreaDay>,
    topPickId: String?,
    selectedId: String?,
    favourites: Set<String>,
    modifier: Modifier = Modifier,
    focusTop: Dp = 96.dp,
    focusBottom: Dp? = null,
    onMarker: ((String) -> Unit)? = null,
    /** The word in the number's place for areas without a score, by area id ("From 20 Nov"); else "No score yet". */
    noScoreWords: Map<String, String> = emptyMap(),
    /** Drawn under the top pick's pointer, full width (the one-time coach mark). */
    belowTopPick: (@Composable (Modifier) -> Unit)? = null,
) {
    BoxWithConstraints(modifier.clipToBounds().background(MaterialTheme.colorScheme.surface)) {
        val scale = maxWidth.value / TyrolBasemap.WIDTH
        val viewW = maxWidth.value
        val viewH = maxHeight.value
        val bottom = (focusBottom ?: maxHeight).value
        val onMap = areas.filter { TyrolBasemap.contains(it.resort) }
        // the camera: zoom and the basemap point at the view's top left (basemap units)
        var zoom by remember { mutableFloatStateOf(1f) }
        var origin by remember { mutableStateOf(Offset.Zero) }
        var fitted by remember { mutableStateOf(false) }
        fun clampOrigin(o: Offset, z: Float): Offset {
            val w = viewW / (scale * z)
            val h = viewH / (scale * z)
            return Offset(
                o.x.coerceIn(0f, (TyrolBasemap.WIDTH - w).coerceAtLeast(0f)),
                o.y.coerceIn(0f, (TyrolBasemap.HEIGHT - h).coerceAtLeast(0f))
            )
        }
        if (!fitted && onMap.isNotEmpty()) {
            val xs = onMap.map { TyrolBasemap.x(it.resort.longitude) }
            val ys = onMap.map { TyrolBasemap.y(it.resort.latitude) }
            val spanX = (xs.max() - xs.min()).coerceAtLeast(1f)
            val spanY = (ys.max() - ys.min()).coerceAtLeast(1f)
            val focusH = bottom - focusTop.value
            zoom = minOf(viewW * FIT / (spanX * scale), focusH * FIT / (spanY * scale), MAX_ZOOM).coerceAtLeast(1f)
            val cx = (xs.max() + xs.min()) / 2
            // markers rise above their anchor: aim the centre a little lower so the tallest marker fits
            val cy = (ys.max() + ys.min()) / 2 - MARKER_H / 2 / zoom
            origin = clampOrigin(
                Offset(cx - viewW / 2 / (scale * zoom), cy - (focusTop.value + focusH / 2) / (scale * zoom)),
                zoom,
            )
            fitted = true
        }
        val k = scale * zoom
        Box(
            Modifier.fillMaxSize().pointerInput(Unit) {
                detectTransformGestures { centroid, pan, gestureZoom, _ ->
                    val c = Offset(centroid.x / density, centroid.y / density)
                    val newZoom = (zoom * gestureZoom).coerceIn(1f, MAX_ZOOM)
                    val under = origin + c / (scale * zoom)
                    val panned = Offset(pan.x / density, pan.y / density)
                    val moved = under - c / (scale * newZoom) - panned / (scale * newZoom)
                    zoom = newZoom
                    origin = clampOrigin(moved, newZoom)
                }
            },
        ) {
            Image(
                painterResource(R.drawable.ski_alpy_basemap_tyrol),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (-origin.x * k * density).roundToInt(),
                            (-origin.y * k * density).roundToInt()
                        )
                    }
                    .wrapContentSize(Alignment.TopStart, unbounded = true)
                    .requiredWidth((TyrolBasemap.WIDTH * k).dp).requiredHeight((TyrolBasemap.HEIGHT * k).dp),
            )
            val placed =
                place(
                    onMap,
                    topPickId,
                    selectedId,
                    favourites
                ) { x, y -> Offset((x - origin.x) * k, (y - origin.y) * k) }
            placed.sortedBy { -it.kind.ordinal }.forEach { p ->
                val x = p.x.dp
                val y = p.y.dp
                when (p.kind) {
                    MarkerKind.DOT -> MapDot(Modifier.offset(x - DOT / 2, y - DOT / 2))
                    else -> ScoreMarker(
                        name = p.day.resort.name,
                        score = p.day.score,
                        favourite = p.day.resort.id in favourites,
                        // the dark card: the area the sheet shows (tapped, else the top pick)
                        dark = p.day.resort.id == (selectedId ?: topPickId),
                        noScore = noScoreWords[p.day.resort.id]
                            ?: stringResource(R.string.ski_alpy_marker_no_score_word),
                        onClick = onMarker?.let { { it(p.day.resort.id) } },
                        modifier = Modifier.wrapContentSize(unbounded = true).anchoredAbove(x, y),
                    )
                }
            }
            placed.firstOrNull { it.kind == MarkerKind.TOP }?.let { top ->
                belowTopPick?.invoke(Modifier.offset(y = top.y.dp + LABEL_H.dp + AlpyDimens.space8))
            }
        }
    }
}

/** Places a marker with its pointer tip ([MarkerTip], else its bottom centre) on (x, y). */
private fun Modifier.anchoredAbove(x: Dp, y: Dp) = layout { measurable, constraints ->
    val p = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
    val tip = p[MarkerTip].takeIf { it != AlignmentLine.Unspecified } ?: p.height
    layout(0, 0) { p.place(x.roundToPx() - p.width / 2, y.roundToPx() - tip) }
}

private fun place(
    onMap: List<AreaDay>,
    topPickId: String?,
    selectedId: String?,
    favourites: Set<String>,
    toView: (Float, Float) -> Offset,
): List<Placed> {
    @Suppress("MagicNumber") // marker priority: top pick, selected, favourites, the rest
    val order = onMap.sortedBy {
        when (it.resort.id) {
            topPickId -> 0
            selectedId -> 1
            in favourites -> 2
            else -> 3
        }
    }
    val boxes = mutableListOf<Rect>()
    return order.map { day ->
        val p = toView(TyrolBasemap.x(day.resort.longitude), TyrolBasemap.y(day.resort.latitude))
        val top = day.resort.id == topPickId
        val dark = day.resort.id == (selectedId ?: topPickId)
        // the marker above the point, its name (about 7 dp a letter) under it
        val w = maxOf(if (dark) TOP_W else MARKER_W, day.resort.name.length * LETTER_W)
        val h = if (dark) TOP_H else MARKER_H
        val box = Rect(p.x - w / 2 - GAP, p.y - h - GAP, p.x + w / 2 + GAP, p.y + LABEL_H + GAP)
        val free = boxes.none { it.overlaps(box) }
        if (free) boxes += box
        Placed(day, p.x, p.y, if (!free) MarkerKind.DOT else if (top) MarkerKind.TOP else MarkerKind.MARKER)
    }
}

/** Another ski area: 12 dp white dot with a 2 dp outline ring, no number (D127). */
@Composable
private fun MapDot(modifier: Modifier = Modifier) {
    Box(
        modifier.size(DOT).alpyShadow(AlpyTheme.elevation.level1, DOT / 2).clip(AlpyShapes.full)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(AlpyDimens.strokeControl, MaterialTheme.colorScheme.outline, AlpyShapes.full),
    )
}

private val DOT = 12.dp
private const val MARKER_W = 60f
private const val MARKER_H = 50f
private const val TOP_W = 80f
private const val TOP_H = 70f
private const val LETTER_W = 7.5f
private const val LABEL_H = 22f
private const val GAP = 4f
private const val MAX_ZOOM = 2.2f

/** The areas fill this share of the view when the map opens. */
private const val FIT = 0.6f
