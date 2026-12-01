package com.caro.racing.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CaroRed = Color(0xFFE53935)
val CaroYellow = Color(0xFFFFC107)
val CaroBlue = Color(0xFF29B6F6)
val CaroDark = Color(0xFF0D0F1A)
val CaroPanel = Color(0xFF1A1E34)
val CaroMuted = Color(0xFF8A8DA3)

private val scheme = darkColorScheme(
    primary = CaroRed,
    secondary = CaroYellow,
    background = CaroDark,
    surface = CaroPanel,
    onPrimary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun CaroTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}
