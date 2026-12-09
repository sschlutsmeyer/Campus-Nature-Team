package com.example.campusexplorer.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.example.campusexplorer.ui.theme.LocalNaturePalette

// The app's colors for the current theme (light or dark mode). Use these instead of fixed colors
// like Color.White or Color.DarkGray, so every screen follows the Theme setting. The actual values
// are in ui/theme/Color.kt.
//
// They can be used anywhere inside a @Composable function. Inside a Canvas, read them into a
// local val first (drawing code isn't @Composable).

internal val Turquoise: Color
    @Composable @ReadOnlyComposable get() = LocalNaturePalette.current.turquoise

// Text and icons on a Turquoise background (white in light mode).
internal val OnTurquoise: Color
    @Composable @ReadOnlyComposable get() = LocalNaturePalette.current.onTurquoise

internal val CampusRed: Color
    @Composable @ReadOnlyComposable get() = LocalNaturePalette.current.campusRed

// Text on a CampusRed background, like the numbers on unread badges.
internal val OnCampusRed: Color
    @Composable @ReadOnlyComposable get() = LocalNaturePalette.current.onCampusRed

internal val LeafGreen: Color
    @Composable @ReadOnlyComposable get() = LocalNaturePalette.current.leafGreen

// Behind the frame and the home screen.
internal val Cream: Color
    @Composable @ReadOnlyComposable get() = LocalNaturePalette.current.cream

// Home squares, chips, dividers, and photo placeholders.
internal val LightGreen: Color
    @Composable @ReadOnlyComposable get() = LocalNaturePalette.current.lightGreen

// The background of pages, cards, and pop-ups (white in light mode).
internal val PageBackground: Color
    @Composable @ReadOnlyComposable get() = LocalNaturePalette.current.page

// Main text on a page (dark green in light mode).
internal val NatureText: Color
    @Composable @ReadOnlyComposable get() = LocalNaturePalette.current.text

// Secondary text, like times and descriptions.
internal val NatureMuted: Color
    @Composable @ReadOnlyComposable get() = LocalNaturePalette.current.muted

// Small print (dark gray in light mode).
internal val SubtleText: Color
    @Composable @ReadOnlyComposable get() = LocalNaturePalette.current.subtle

// Light borders (light gray in light mode).
internal val OutlineGray: Color
    @Composable @ReadOnlyComposable get() = LocalNaturePalette.current.outline

// Small round button backgrounds, like a pop-up's close button.
internal val SoftFill: Color
    @Composable @ReadOnlyComposable get() = LocalNaturePalette.current.softFill

// Other people's chat bubbles.
internal val ChatBubble: Color
    @Composable @ReadOnlyComposable get() = LocalNaturePalette.current.chatBubble

// True while dark mode is on.
internal val isDarkTheme: Boolean
    @Composable @ReadOnlyComposable get() = LocalNaturePalette.current.isDark
