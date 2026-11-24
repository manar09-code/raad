package com.raad.app.ui.theme

import androidx.compose.ui.graphics.Color

// ---------------------------------------------------------------------------
// Ra’ad brand colors: black and white, with the red and the yellow of the logo.
// Every screen takes its colors from MaterialTheme.colorScheme, which is built
// from these values in Theme.kt, so changing a color here changes the whole app.
// ---------------------------------------------------------------------------

// Brand colors (the same in light and dark mode)
val RaadRed = Color(0xFFE70013)
val RaadYellow = Color(0xFFF5B921)

// Light mode: white cards on a very light gray background, near-black text
val LightBackground = Color(0xFFF6F6F7)
val LightSurface = Color(0xFFFFFFFF)
val LightText = Color(0xFF111114)
val LightTextMuted = Color(0xFF6B6B73)
val LightOutline = Color(0xFFD9D9DE)
val LightYellowContainer = Color(0xFFFFE9A8)

// Dark mode: near-black background, dark gray cards, white text
val DarkBackground = Color(0xFF0E0E10)
val DarkSurface = Color(0xFF1C1C20)
val DarkText = Color(0xFFF2F2F4)
val DarkTextMuted = Color(0xFFA5A5AE)
val DarkOutline = Color(0xFF3A3A40)
val DarkYellowContainer = Color(0xFF5A4600)
