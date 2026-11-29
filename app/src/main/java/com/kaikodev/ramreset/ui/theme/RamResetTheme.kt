package com.kaikodev.ramreset.ui.theme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
val Paper=Color(0xFFF4F3EE); val Ink=Color(0xFF202A27); val Forest=Color(0xFF24594B)
val Sage=Color(0xFFDCE9E1); val Muted=Color(0xFF75817A); val CardWhite=Color(0xFFFFFEFB)
private val Palette=lightColorScheme(primary=Forest,onPrimary=Color.White,secondary=Color(0xFFB5CDBE),
 onSecondary=Ink,background=Paper,onBackground=Ink,surface=CardWhite,onSurface=Ink,
 surfaceVariant=Sage,onSurfaceVariant=Muted,outline=Color(0xFFE2E4DC))
@Composable fun RamResetTheme(content:@Composable()->Unit){MaterialTheme(colorScheme=Palette,content=content)}
