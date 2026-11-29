package com.wilink.net.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp

val Bg       = Color(0xFF000000)
val Green    = Color(0xFF00FF41)
val GreenDim = Color(0xFF007A1F)
val Amber    = Color(0xFFFFB000)
val Red      = Color(0xFFFF3B30)
val Cyan     = Color(0xFF40C4FF)

val Mono = FontFamily.Monospace

val TermStyle = TextStyle(fontFamily = Mono, fontSize = 13.sp, color = Green, lineHeight = 17.sp)

private val Scheme = darkColorScheme(
    background = Bg, surface = Bg, onBackground = Green, onSurface = Green,
    primary = Green, onPrimary = Bg, secondary = Amber, outline = GreenDim
)

@Composable
fun WiLinkTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, typography = Typography(bodyMedium = TermStyle)) {
        Surface(color = Bg) { content() }
    }
}