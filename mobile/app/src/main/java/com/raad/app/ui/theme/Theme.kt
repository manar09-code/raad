package com.raad.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Light colors: white cards on a light gray background, red buttons, yellow highlights
private val LightColors = lightColorScheme(
    primary = RaadRed,
    onPrimary = Color.White,
    secondary = RaadYellow,
    onSecondary = LightText,
    secondaryContainer = LightYellowContainer,
    onSecondaryContainer = LightText,
    background = LightBackground,
    onBackground = LightText,
    surface = LightSurface,
    onSurface = LightText,
    surfaceVariant = LightBackground,
    onSurfaceVariant = LightTextMuted,
    surfaceContainerLowest = LightSurface,   // cards
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightBackground,
    surfaceContainerHighest = LightBackground,
    outline = LightOutline,
    outlineVariant = LightOutline,
    error = Color(0xFFB3261E)
)

// Dark colors: the same brand red and yellow on a near-black background
private val DarkColors = darkColorScheme(
    primary = RaadRed,
    onPrimary = Color.White,
    secondary = RaadYellow,
    onSecondary = Color(0xFF111114),
    secondaryContainer = DarkYellowContainer,
    onSecondaryContainer = Color(0xFFFFE9A8),
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = DarkTextMuted,
    surfaceContainerLowest = DarkSurface,   // cards
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkOutline,
    surfaceContainerHighest = DarkOutline,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
    error = Color(0xFFFF6B63)
)

// Rounded corners for cards, text fields and dialogs
private val RaadShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

// The theme of the whole app. darkTheme decides between the light and the dark colors.
@Composable
fun RaadTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = RaadShapes,
        content = content
    )
}
