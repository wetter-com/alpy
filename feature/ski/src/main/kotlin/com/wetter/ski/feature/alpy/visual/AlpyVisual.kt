package com.wetter.ski.feature.alpy.visual

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.wetter.ski.feature.R
import com.wetter.ski.feature.alpy.theme.AlpyShadow
import com.wetter.ski.feature.alpy.theme.alpyShadow

/*
 * The r6 visual layer of delivery 2 (design/alpy kit-visual.css, specs kit/visual-*.md): the snow page, the ending,
 * the card light, the snow load on plain cards, the character peeking over a card and the tear line. Decoration only:
 * no data, no hit areas, hidden from screen readers.
 */

/** Page tone (kit/visual-page.md: token change of `background`, #f3f8ff). */
val SnowPageTone = Color(PAGE_TONE)

/** The card light (`--kv-pass-light`): white cards on the snow page get their edge from a soft blue light pool. */
val CardLight = listOf(
    AlpyShadow(1.dp, 2.dp, Color(LIGHT_EDGE)),
    AlpyShadow(10.dp, 22.dp, Color(LIGHT_POOL)),
)

/** A card's light on its own shape (corner [corner]). */
fun Modifier.cardLight(corner: Dp): Modifier = alpyShadow(CardLight, corner)

/**
 * The snow page behind a scrolling screen: the page tone, the far snowflake tile everywhere and the near snowflake tile
 * from 300 dp down (kit/visual-page.md). Static: it does not scroll with the content.
 */
@Composable
fun SnowPage(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val far = ImageBitmap.imageResource(R.drawable.ski_alpy_snow_dust_pellet)
    val near = ImageBitmap.imageResource(R.drawable.ski_alpy_snow_near_pellet)
    val farBrush = remember(far) { ShaderBrush(ImageShader(far, TileMode.Repeated, TileMode.Repeated)) }
    val nearBrush = remember(near) { ShaderBrush(ImageShader(near, TileMode.Repeated, TileMode.Repeated)) }
    Box(
        modifier.background(SnowPageTone).drawBehind {
            // near snow: none above 300 dp, full from 380 to 900 dp, 70 % at 1800 dp; the page tone masks it
            val y = { v: Dp -> v.toPx() / size.height }
            drawRect(nearBrush)
            drawRect(
                Brush.verticalGradient(
                    y(NEAR_FROM) to SnowPageTone,
                    y(NEAR_FULL) to Color.Transparent,
                    y(NEAR_FADE) to Color.Transparent,
                    y(NEAR_UNTIL) to SnowPageTone.copy(alpha = NEAR_END_FADE),
                ),
            )
            // the far snow everywhere, over the mask so the top of the page keeps it
            drawRect(farBrush)
        },
        content = content,
    )
}

/** The page's end (`kv-ending`): settled snow, firs and a small lift over a ridge, full width, at a page's foot. */
@Composable
fun PageEnding(modifier: Modifier = Modifier) {
    Image(
        painterResource(R.drawable.ski_alpy_ground_lift),
        contentDescription = null,
        contentScale = ContentScale.FillWidth,
        modifier = modifier.fillMaxWidth().aspectRatio(ENDING_RATIO),
    )
}

/** Depth of the snow load (kit/visual-cap.md): settled (no data needed, or data not fresh), then by new snow. */
enum class CapTier(@param:DrawableRes val art: Int, val height: Float, val edge: Float) {
    SETTLED(R.drawable.ski_alpy_cap_6, CAP6_H, CAP6_EDGE),
    LIGHT(R.drawable.ski_alpy_cap_12, CAP12_H, CAP12_EDGE),
    DEEP(R.drawable.ski_alpy_cap_18, CAP18_H, CAP18_EDGE),
    ;

    companion object {
        /** 1 to 9 cm: 12 dp; 10 cm or more: 18 dp; no figure or stale data: settled. */
        fun of(newSnowCm: Int?): CapTier = when {
            newSnowCm == null || newSnowCm < 1 -> SETTLED
            newSnowCm < DEEP_FROM_CM -> LIGHT
            else -> DEEP
        }
    }
}

/**
 * A plain card with the snow that fell on it: the load sits over the card's top edge, its round ends 10 dp past the
 * card's sides. The load takes 4 dp of the gap above (the wrapper's top padding is edge - 4).
 */
@Composable
fun SnowCapped(tier: CapTier, modifier: Modifier = Modifier, card: @Composable () -> Unit) {
    Box(modifier.padding(top = (tier.edge - CAP_ONTO).dp)) {
        card()
        Image(
            painterResource(tier.art),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.zIndex(1f).layout { measurable, constraints ->
                val width = constraints.maxWidth + (CAP_OVERHANG * 2).dp.roundToPx()
                val height = (width * tier.height / CAP_ART_WIDTH).toInt()
                val placeable = measurable.measure(
                    constraints.copy(minWidth = width, maxWidth = width, minHeight = height, maxHeight = height)
                )
                layout(constraints.maxWidth, 0) {
                    placeable.place(-CAP_OVERHANG.dp.roundToPx(), -(height * tier.edge / tier.height).toInt())
                }
            },
        )
    }
}

/** A character pose that peeks over a card (kit/visual-peek.md): art size and how much shows above the card. */
enum class Peek(@param:DrawableRes val art: Int, val width: Float, val height: Float, val edge: Float) {
    SUN(R.drawable.ski_alpy_peek_sun_nussi, PEEK_SUN_W, PEEK_SUN_H, PEEK_SUN_EDGE),
    BRIEF(R.drawable.ski_alpy_peek_brief_nussi, PEEK_BRIEF_W, PEEK_BRIEF_H, PEEK_BRIEF_H),
    MORE_SNOW(R.drawable.ski_alpy_peek_moresnow_nussi, PEEK_SNOW_W, PEEK_SNOW_H, PEEK_SNOW_H),
    CHOOSING(R.drawable.ski_alpy_peek_choosing_nussi, PEEK_CHOOSE_W, PEEK_CHOOSE_H, PEEK_CHOOSE_EDGE),

    /** Over "Official warnings": only the worried eyes and the paws; with a wind warning the ears blown back. */
    WORRIED(R.drawable.ski_alpy_peek_worried_nussi, PEEK_WORRIED_W, PEEK_WORRIED_H, PEEK_WORRIED_H),
    WORRIED_WIND(R.drawable.ski_alpy_peek_worried_wind_nussi, PEEK_WIND_W, PEEK_WORRIED_H, PEEK_WORRIED_H),
}

/**
 * [card] with the character behind its top edge, [inset] from the right (16 dp; the brief 8 dp). [air] above the
 * drawing (12 dp; under the hero 16 dp). Only where the card's fresh data earns the pose; at most one per viewport.
 */
@Suppress("LongParameterList")
@Composable
fun Peeking(
    peek: Peek,
    modifier: Modifier = Modifier,
    inset: Dp = PEEK_INSET,
    air: Dp = PEEK_AIR,
    headroom: Boolean = true,
    card: @Composable () -> Unit,
) {
    // without headroom the drawing stands beside the head above (kv-perch--beside): the head keeps the room
    Box(modifier.padding(top = if (headroom) peek.edge.dp + air - PAGE_GAP else 0.dp)) {
        Image(
            painterResource(peek.art),
            contentDescription = null,
            modifier = Modifier.align(Alignment.TopEnd).padding(end = inset)
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
                    layout(placeable.width, 0) { placeable.place(0, -peek.edge.dp.roundToPx()) }
                }
                .size(peek.width.dp, peek.height.dp),
        )
        Box(Modifier.zIndex(1f)) { card() }
    }
}

/**
 * The tear line's card shape (kit/visual-pass.md): rounded rect ([corner] at the top, [bottomCorner] at the foot)
 * minus a half circle of radius 9 dp at both edges [tearAt] from the top.
 */
class TearShape(
    private val corner: Dp,
    private val tearAt: Dp,
    private val bottomCorner: Dp = corner,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val top = androidx.compose.ui.geometry.CornerRadius(with(density) { corner.toPx() })
        val bottom = androidx.compose.ui.geometry.CornerRadius(with(density) { bottomCorner.toPx() })
        val y = with(density) { tearAt.toPx() }
        val notch = with(density) { NOTCH.toPx() }
        val card = Path().apply {
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height),
                    topLeft = top,
                    topRight = top,
                    bottomRight = bottom,
                    bottomLeft = bottom,
                ),
            )
        }
        val holes = Path().apply {
            addOval(androidx.compose.ui.geometry.Rect(Offset(0f, y), notch))
            addOval(androidx.compose.ui.geometry.Rect(Offset(size.width, y), notch))
        }
        return Outline.Generic(Path().apply { op(card, holes, PathOperation.Difference) })
    }
}

/**
 * A pass (kit/visual-pass.md): one white card torn in two at the dashed line, [main] above it and [stub] below, each
 * with the card's 16 dp padding. The tear follows the height of [main].
 */
@Composable
fun TearCard(
    modifier: Modifier = Modifier,
    main: @Composable ColumnScope.() -> Unit,
    stub: @Composable ColumnScope.() -> Unit,
) {
    var tearAt by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current
    val outline = MaterialTheme.colorScheme.outline
    Column(
        modifier.fillMaxWidth().cardLight(CARD_CORNER).clip(TearShape(CARD_CORNER, tearAt))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest).tearDashes(tearAt, outline),
    ) {
        Column(
            Modifier.fillMaxWidth().onSizeChanged { tearAt = with(density) { it.height.toDp() } }.padding(CARD_CORNER),
            content = main,
        )
        Column(Modifier.fillMaxWidth().padding(CARD_CORNER), content = stub)
    }
}

/** The dashes of the tear line at [tearAt], from notch + 8 dp to notch + 8 dp, colour `outline`. */
fun Modifier.tearDashes(tearAt: Dp, color: Color): Modifier = drawWithContent {
    drawContent()
    val y = tearAt.toPx()
    val start = (NOTCH + DASH_INSET).toPx()
    drawLine(
        color,
        Offset(start, y),
        Offset(size.width - start, y),
        strokeWidth = DASH_HEIGHT.toPx(),
        cap = StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(DASH.toPx(), DASH_GAP.toPx())),
    )
}

private const val PAGE_TONE = 0xFFF3F8FF
private const val LIGHT_EDGE = 0x140D243C // slate-900 8 %
private const val LIGHT_POOL = 0x425A98DC // blue-400 26 %
private val NEAR_FROM = 300.dp
private val NEAR_FULL = 380.dp
private val NEAR_FADE = 900.dp
private val NEAR_UNTIL = 1800.dp
private const val NEAR_END_FADE = 0.3f
private const val ENDING_RATIO = 360f / 190f

private const val CAP_ART_WIDTH = 348f
private const val CAP_OVERHANG = 10f
private const val CAP_ONTO = 4f
private const val DEEP_FROM_CM = 10
private const val CAP6_H = 18.6f
private const val CAP6_EDGE = 9f
private const val CAP12_H = 29.5f
private const val CAP12_EDGE = 15f
private const val CAP18_H = 40.7f
private const val CAP18_EDGE = 21f

private val PEEK_INSET = 16.dp
private val PEEK_AIR = 12.dp
private val PAGE_GAP = 16.dp
private const val PEEK_SUN_W = 76.6f
private const val PEEK_SUN_H = 63.0f
private const val PEEK_SUN_EDGE = 55.1f
private const val PEEK_BRIEF_W = 78.6f
private const val PEEK_BRIEF_H = 47.6f
private const val PEEK_SNOW_W = 96.0f
private const val PEEK_SNOW_H = 58.1f
private const val PEEK_CHOOSE_W = 92.8f
private const val PEEK_CHOOSE_H = 78.0f
private const val PEEK_CHOOSE_EDGE = 66.8f
private const val PEEK_WORRIED_W = 40f
private const val PEEK_WIND_W = 58.3f
private const val PEEK_WORRIED_H = 28.5f

private val CARD_CORNER = 16.dp
private val NOTCH = 9.dp
private val DASH_INSET = 8.dp
private val DASH = 6.dp
private val DASH_GAP = 5.dp
private val DASH_HEIGHT = 3.dp
