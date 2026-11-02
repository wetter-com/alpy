@file:Suppress("MagicNumber")

package com.wetter.ski.feature.planner.designsystem

import androidx.compose.ui.graphics.Color

/**
 * Primitive colours of the Alpy design system (Figma "Design-System", collection Primitives). Screens never use
 * them directly: the Light and Dark palettes and colour schemes pick from them.
 */
internal object AlpyPrimitives {
    val slate0 = Color(0xFFFFFFFF)
    val slate50 = Color(0xFFF1F5F8)
    val slate100 = Color(0xFFEAF0F4)
    val slate150 = Color(0xFFE3E9EE)
    val slate200 = Color(0xFFDCE3E8)
    val slate300 = Color(0xFFC2CDD7)
    val slate400 = Color(0xFF798D9E)
    val slate600 = Color(0xFF44637D)
    val slate700 = Color(0xFF27465F)
    val slate900 = Color(0xFF0D243C)

    val night950 = Color(0xFF07111B)
    val night900 = Color(0xFF0B1622)
    val night850 = Color(0xFF0F1C2A)
    val night800 = Color(0xFF142636)
    val night750 = Color(0xFF1A2E40)
    val night700 = Color(0xFF223A4F)
    val night600 = Color(0xFF2E4A63)

    val frost100 = Color(0xFFE8F0F7)
    val frost200 = Color(0xFFC5D3DF)
    val frost300 = Color(0xFF9FB2C3)
    val frost400 = Color(0xFF7E93A6)

    val blue100 = Color(0xFFDCEBFA)
    val blue200 = Color(0xFFB9D6F4)
    val blue300 = Color(0xFF8DBBEB)
    val blue500 = Color(0xFF1F68BC)
    val blue600 = Color(0xFF245A8C)
    val blue700 = Color(0xFF17406F)
    val blue800 = Color(0xFF133150)

    val sun100 = Color(0xFFFFF5D2)
    val sun200 = Color(0xFFFCE7A0)
    val sun300 = Color(0xFFF5D25B)
    val sun400 = Color(0xFFE4B828)
    val sun700 = Color(0xFF7A5A00)
    val sun900 = Color(0xFF3A3214)

    val red50 = Color(0xFFFDECEC)
    val red100 = Color(0xFFFFDAD6)
    val red200 = Color(0xFFFFA59C)
    val red300 = Color(0xFFFF8A80)
    val red700 = Color(0xFFC62828)
    val red750 = Color(0xFF9B1C1C)
    val red800 = Color(0xFF8E1B1B)
    val red900 = Color(0xFF5A1414)
    val red950 = Color(0xFF3B0A0A)

    val green50 = Color(0xFFE3F4EA)
    val green300 = Color(0xFF7FD3A2)
    val green700 = Color(0xFF155A39)
    val green900 = Color(0xFF12301F)

    val amber50 = Color(0xFFFFF1D6)
    val amber300 = Color(0xFFF2C46B)
    val amber700 = Color(0xFF6A4600)
    val amber900 = Color(0xFF33260A)

    val ice100 = Color(0xFFD7F1FF)
    val ice900 = Color(0xFF163A50)

    /** DACH piste signage; the same in Light and Dark. */
    val pisteBlue = Color(0xFF1D5FC4)
    val pisteRed = Color(0xFFD22F3A)
    val pisteBlack = Color(0xFF111111)

    val chartSummit = Color(0xFF005C95)
    val chartSummitDark = Color(0xFF6FB6F0)
    val chartValley = Color(0xFF3AAAF0)
    val chartValleyDark = Color(0xFF9AD7FF)

    val ink14 = Color(0x240D243C)
    val ink40 = Color(0x660D243C)
    val black60 = Color(0x99000000)
    val white16 = Color(0x29FFFFFF)
    val white8 = Color(0x14FFFFFF)
    val white93 = Color(0xEDFFFFFF)
    val white95 = Color(0xF2FFFFFF)
    val night93 = Color(0xED142636)
    val black40 = Color(0x66000000)
    val blue12 = Color(0x1F17406F)
    val night95 = Color(0xF2142636)

    /** Shadow colour of the Elevation/3 style (the bottom bar) at its alphas. */
    val elevationBarAmbient = Color(0x0D0E1A2C)
    val elevationBarSpot = Color(0x140E1A2C)
}
