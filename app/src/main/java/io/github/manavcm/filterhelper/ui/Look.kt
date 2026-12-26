package io.github.manavcm.filterhelper.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Colours of a laboratory: paper, dark glass, clear liquid, amber particles. */
object Look {
    val Paper = Color(0xFFF5F7F3)
    val Card = Color(0xFFFFFFFF)
    val Ink = Color(0xFF0E2B2E)
    val Glass = Color(0xFF14393D)
    val Soft = Color(0xFF5B7072)
    val Line = Color(0xFFDDE4DE)
    val Water = Color(0xFF0B7F79)
    val WaterLight = Color(0xFF5CC8C0)
    val Amber = Color(0xFFF2A541)
    val AmberInk = Color(0xFF8A5200)
    val Red = Color(0xFFB3372B)
}

private val type = Typography(
    displaySmall = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Medium, fontSize = 34.sp, lineHeight = 39.sp, letterSpacing = (-0.4).sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Medium, fontSize = 23.sp, lineHeight = 29.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp),
)

@Composable
fun FilterHelperTheme(content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = lightColorScheme(primary = Look.Water, onPrimary = Color.White, background = Look.Paper, onBackground = Look.Ink,
        surface = Look.Card, onSurface = Look.Ink, onSurfaceVariant = Look.Soft, outline = Look.Line, error = Look.Red),
    typography = type,
    content = content,
)
