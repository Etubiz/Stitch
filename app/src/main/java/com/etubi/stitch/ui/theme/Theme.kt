package com.etubi.stitch.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Light color scheme
val LightColorScheme = lightColorScheme(
    primary = ItchRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5E5),
    onPrimaryContainer = Color(0xFF4A0808),

    secondary = Color(0xFF444444),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE5E5E5),
    onSecondaryContainer = Color(0xFF222222),

    tertiary = Color(0xFF777777),
    onTertiary = Color.White,

    background = LightBackground,
    onBackground = LightText,

    surface = LightBackground,
    onSurface = LightText,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,

    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LightSurface,
    surfaceContainer = Color(0xFFF0F0F0),
    surfaceContainerHigh = Color(0xFFE8E8E8),
    surfaceContainerHighest = Color(0xFFDEDEDE),

    outline = LightOutline,
    outlineVariant = Color(0xFFE0E0E0),

    error = Color(0xFFBA1A1A),
    onError = Color.White
)

// Dark color scheme
val DarkColorScheme = darkColorScheme(
    primary = ItchRedDark,
    onPrimary = Color(0xFF2B0000),
    primaryContainer = Color(0xFF661E1E),
    onPrimaryContainer = Color(0xFFFFDAD6),

    secondary = Color(0xFFBBBBBB),
    onSecondary = Color(0xFF222222),
    secondaryContainer = Color(0xFF303030),
    onSecondaryContainer = Color(0xFFE5E5E5),

    tertiary = Color(0xFF999999),
    onTertiary = Color(0xFF171717),

    background = DarkBackground,
    onBackground = DarkText,

    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,

    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = DarkElevatedSurface,
    surfaceContainerHighest = Color(0xFF303030),

    outline = DarkOutline,
    outlineVariant = Color(0xFF292929),

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun StitchTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}