package com.wetter.ski.core.ui.icons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wetter.ski.core.ui.R
import com.wetter.ski.core.ui.theme.SkiTheme

/**
 * The web app's two icon fonts (`app/common/fonts/snowIcons.woff2`, `wcomIcons.woff2`), converted to
 * TTF. Codepoints are copied from `snowIcons.scss` / `wcomIcons.scss`, so a glyph renders exactly
 * like its `snow-icon-*` / `icon-*` CSS class.
 */
val SnowIconFont = FontFamily(Font(R.font.ski_snow_icons))
val WcomIconFont = FontFamily(Font(R.font.ski_wcom_icons))

enum class SkiGlyph(val codepoint: Char, val font: FontFamily) {
    // snowIcons
    SNOW_HEIGHT('', SnowIconFont),
    DISTANCE('', SnowIconFont),
    AERIAL_CABLEWAY('', SnowIconFont),
    CHAIR('', SnowIconFont),
    FUNICULAR('', SnowIconFont),
    GONDOLA('', SnowIconFont),
    MAGIC_CARPET('', SnowIconFont),
    ROPE_TOW('', SnowIconFont),
    TBAR_LIFT('', SnowIconFont),
    SNOW_ALT('', SnowIconFont),
    TRAILS('', SnowIconFont),
    FREERIDE('', SnowIconFont),
    HOUSE('', SnowIconFont),
    NEWBIE('', SnowIconFont),
    ARROW('', SnowIconFont),
    SNOW('', SnowIconFont),
    WARNINGS('', SnowIconFont),
    SKIAREA('', SnowIconFont),
    CALENDAR('', SnowIconFont),
    FAMILY('', SnowIconFont),
    FAMILY2('', SnowIconFont),
    FILTER('', SnowIconFont),
    FREESTYLE('', SnowIconFont),
    MOUNTAIN_HEIGHT('', SnowIconFont),
    APRES_SKI('', SnowIconFont),
    SORT_DESC('', SnowIconFont),
    WIND('', SnowIconFont),
    DROP('', SnowIconFont),
    SUN('', SnowIconFont),

    // sunrise / sunset are three stacked glyphs on the web (path1..3); rendered as one string
    SUNSET_1('', SnowIconFont),
    SUNSET_2('', SnowIconFont),
    SUNSET_3('', SnowIconFont),
    SUNRISE_1('', SnowIconFont),
    SUNRISE_2('', SnowIconFont),
    SUNRISE_3('', SnowIconFont),

    // wcomIcons (`icon-*`)
    WCOM_FILTER('', WcomIconFont),
    WCOM_SORT_DESC('', WcomIconFont),
    WCOM_SORT_ASC('', WcomIconFont),
    WCOM_CROSS('', WcomIconFont),
    WCOM_ARROW('', WcomIconFont),
    WCOM_FULLSCREEN('', WcomIconFont),
    WCOM_DROPDOWN('', WcomIconFont),
    WCOM_PLAY('', WcomIconFont),
    WCOM_PIN('', WcomIconFont),
}

/** Renders one icon-font glyph, like `<span class="snow-icon-…"/>` on the web. */
@Composable
fun SkiIcon(
    glyph: SkiGlyph,
    modifier: Modifier = Modifier,
    size: TextUnit = 16.sp,
    tint: Color = LocalContentColor.current,
    contentDescription: String? = null,
) {
    Text(
        text = glyph.codepoint.toString(),
        modifier = if (contentDescription != null) {
            modifier.semantics { this.contentDescription = contentDescription }
        } else {
            modifier.clearAndSetSemantics { }
        },
        style = TextStyle(fontFamily = glyph.font, fontSize = size, lineHeight = size, color = tint),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@PreviewLightDark
@Composable
private fun SkiIconPreview() {
    SkiTheme {
        Surface {
            FlowRow(
                modifier = Modifier.padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SkiGlyph.entries.forEach { glyph ->
                    SkiIcon(
                        glyph = glyph,
                        size = 24.sp,
                        tint = SkiTheme.colors.primary,
                        contentDescription = glyph.name,
                    )
                }
            }
        }
    }
}
