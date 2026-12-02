package com.example.campusexplorer.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Colors are written as 0xAARRGGBB: opacity, then red, green, blue.

// The app's own colors: CSU Channel Islands turquoise and red, plus leafy greens, in a light and a
// dark version. Screens use them through the names in ui/NatureColors.kt (Turquoise,
// PageBackground, and so on), which pick the right version for the Theme setting.
@Immutable
data class NaturePalette(
    val isDark: Boolean,

    // Brand colors, and the color for text and icons drawn on top of them.
    val turquoise: Color,
    val onTurquoise: Color,
    val campusRed: Color,
    val onCampusRed: Color,
    val leafGreen: Color,

    // Behind the frame and the home screen.
    val cream: Color,

    // The "paper" inside the frame, plus cards and pop-ups. White in light mode.
    val page: Color,

    // Home squares, chips, dividers, and photo placeholders.
    val lightGreen: Color,

    // Small round button backgrounds.
    val softFill: Color,

    // Other people's chat bubbles.
    val chatBubble: Color,

    // Main text, secondary text, small print, and light borders.
    val text: Color,
    val muted: Color,
    val subtle: Color,
    val outline: Color,
)

// The original colors.
val LightNaturePalette = NaturePalette(
    isDark = false,
    turquoise = Color(0xFF008C95),
    onTurquoise = Color.White,
    campusRed = Color(0xFFC6323A),
    onCampusRed = Color.White,
    leafGreen = Color(0xFF427A46),
    cream = Color(0xFFF7F8F2),
    page = Color.White,
    lightGreen = Color(0xFFE8F3EC),
    softFill = Color(0xFFF0F2F0),
    chatBubble = Color(0xFFEDF1EE),
    text = Color(0xFF294C39),
    muted = Color(0xFF65756C),
    subtle = Color(0xFF444444),
    outline = Color(0xFFCCCCCC),
)

// Dark mode: deep green-black backgrounds, and lighter brand colors so text stays easy to read.
// Turquoise and red get dark text on top of them instead of white.
val DarkNaturePalette = NaturePalette(
    isDark = true,
    turquoise = Color(0xFF52BDC5),
    onTurquoise = Color(0xFF00363A),
    campusRed = Color(0xFFEF6F6C),
    onCampusRed = Color(0xFF410002),
    leafGreen = Color(0xFF8CC98F),
    cream = Color(0xFF0F1411),
    page = Color(0xFF171D19),
    lightGreen = Color(0xFF213027),
    softFill = Color(0xFF2A322D),
    chatBubble = Color(0xFF26302A),
    text = Color(0xFFD7E6DC),
    muted = Color(0xFF9DB0A4),
    subtle = Color(0xFFB8C4BC),
    outline = Color(0xFF4A564E),
)

// The palette for the current theme. CampusExplorerTheme sets it.
val LocalNaturePalette = staticCompositionLocalOf { LightNaturePalette }
