package com.kaikodev.ramreset.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Paper = Color(0xFFF7F9FC)
val Ink = Color(0xFF17243A)
val Forest = Color(0xFF142B4A)
val Sage = Color(0xFFE7EEF7)
val Muted = Color(0xFF66758B)
val CardWhite = Color(0xFFFFFFFF)
val NavyStripe = Color(0xFF243F63)
val SoftLine = Color(0xFFDCE4EF)

private val Palette = lightColorScheme(
    primary = Forest,
    onPrimary = Color.White,
    secondary = NavyStripe,
    onSecondary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = CardWhite,
    onSurface = Ink,
    surfaceVariant = Sage,
    onSurfaceVariant = Muted,
    outline = SoftLine
)

@Composable
fun RamResetTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Palette, content = content)
}
