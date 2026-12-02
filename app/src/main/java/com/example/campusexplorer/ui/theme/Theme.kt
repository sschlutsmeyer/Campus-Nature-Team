package com.example.campusexplorer.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Material's colors for its built-in parts (buttons, switches, menus, pop-ups, text boxes), made
// from the nature palette in Color.kt so they match the rest of the app.
private val LightColorScheme = lightColorScheme(
    primary = LightNaturePalette.turquoise,
    onPrimary = LightNaturePalette.onTurquoise,
    primaryContainer = Color(0xFFC9EEF0),
    onPrimaryContainer = Color(0xFF002022),
    inversePrimary = DarkNaturePalette.turquoise,
    secondary = LightNaturePalette.leafGreen,
    onSecondary = Color.White,
    secondaryContainer = LightNaturePalette.lightGreen,
    onSecondaryContainer = LightNaturePalette.text,
    tertiary = LightNaturePalette.campusRed,
    onTertiary = LightNaturePalette.onCampusRed,
    tertiaryContainer = Color(0xFFFFDAD8),
    onTertiaryContainer = Color(0xFF410006),
    background = LightNaturePalette.cream,
    onBackground = Color(0xFF1A1C19),
    surface = LightNaturePalette.page,
    onSurface = Color(0xFF1A1C19),
    surfaceVariant = Color(0xFFDDE5DC),
    onSurfaceVariant = Color(0xFF414941),
    surfaceTint = LightNaturePalette.turquoise,
    inverseSurface = Color(0xFF2E312D),
    inverseOnSurface = Color(0xFFF0F1EB),
    outline = Color(0xFF717970),
    outlineVariant = Color(0xFFC1C9C0),
    surfaceBright = Color.White,
    surfaceDim = Color(0xFFD8DBD5),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7F9F4),
    surfaceContainer = Color(0xFFF1F4EE),
    surfaceContainerHigh = Color(0xFFEBEFE9),
    surfaceContainerHighest = Color(0xFFE5E9E3),
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkNaturePalette.turquoise,
    onPrimary = DarkNaturePalette.onTurquoise,
    primaryContainer = Color(0xFF004F55),
    onPrimaryContainer = Color(0xFFA6EEF3),
    inversePrimary = LightNaturePalette.turquoise,
    secondary = DarkNaturePalette.leafGreen,
    onSecondary = Color(0xFF0E3812),
    secondaryContainer = DarkNaturePalette.lightGreen,
    onSecondaryContainer = DarkNaturePalette.text,
    tertiary = DarkNaturePalette.campusRed,
    onTertiary = DarkNaturePalette.onCampusRed,
    tertiaryContainer = Color(0xFF8C1D23),
    onTertiaryContainer = Color(0xFFFFDAD8),
    background = DarkNaturePalette.cream,
    onBackground = Color(0xFFE1E4DE),
    surface = DarkNaturePalette.page,
    onSurface = Color(0xFFE1E4DE),
    surfaceVariant = Color(0xFF3F4940),
    onSurfaceVariant = Color(0xFFBFC9BE),
    surfaceTint = DarkNaturePalette.turquoise,
    inverseSurface = Color(0xFFE1E4DE),
    inverseOnSurface = Color(0xFF2C322E),
    outline = Color(0xFF899389),
    outlineVariant = Color(0xFF3F4940),
    surfaceBright = Color(0xFF353B36),
    surfaceDim = DarkNaturePalette.cream,
    surfaceContainerLowest = Color(0xFF0A0F0C),
    surfaceContainerLow = DarkNaturePalette.page,
    surfaceContainer = Color(0xFF1B211D),
    surfaceContainerHigh = Color(0xFF252B27),
    surfaceContainerHighest = Color(0xFF303632),
)

// The app's theme. Everything inside it uses these colors and fonts. (The Text size setting is
// applied by MainActivity, so it also reaches pop-ups, which are drawn in their own windows.)
@Composable
fun CampusExplorerTheme(

    // Dark mode. MainActivity passes the Theme setting; by default, follow the phone.
    darkTheme: Boolean = isSystemInDarkTheme(),

    // Use colors from the user's wallpaper for Material's built-in parts (Android 12+ only).
    // The app's own colors (frames, squares, headings) always stay the same.
    dynamicColor: Boolean = false,

    // The UI drawn inside the theme.
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkNaturePalette else LightNaturePalette

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            val wallpaper = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)

            // Keep the page and background colors so wallpaper colors don't tint the frame.
            wallpaper.copy(background = palette.cream, surface = palette.page)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    CompositionLocalProvider(LocalNaturePalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
