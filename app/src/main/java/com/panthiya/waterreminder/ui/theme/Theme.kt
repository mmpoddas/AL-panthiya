package com.panthiya.waterreminder.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Aqua = Color(0xFF00E5FF)
val DeepBlue = Color(0xFF0A1931)
val Ocean = Color(0xFF13315C)
val Mint = Color(0xFF64FFDA)
val Ice = Color(0xFFE0F7FA)

private val WaterColors = darkColorScheme(
    primary = Aqua,
    onPrimary = DeepBlue,
    secondary = Mint,
    onSecondary = DeepBlue,
    background = DeepBlue,
    surface = Ocean,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun WaterTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = WaterColors, content = content)
}
