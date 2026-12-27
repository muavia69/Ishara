package com.ishara.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object IsharaColors {
    val Background = Color(0xFF0B0E14)
    val Surface = Color(0xFF131823)
    val SurfaceElevated = Color(0xFF1A2232)
    val SurfaceStroke = Color(0xFF263248)
    val Accent = Color(0xFF2DD4BF)
    val AccentSoft = Color(0x1F2DD4BF)
    val AccentGlow = Color(0x402DD4BF)
    val Amber = Color(0xFFF59E0B)
    val AmberSoft = Color(0x22F59E0B)
    val Rose = Color(0xFFFB7185)
    val RoseSoft = Color(0x22FB7185)
    val Indigo = Color(0xFF818CF8)
    val IndigoSoft = Color(0x22818CF8)
    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)
    val Success = Color(0xFF34D399)
    val SuccessSoft = Color(0x2234D399)
}

private val IsharaDarkColorScheme = darkColorScheme(
    primary = IsharaColors.Accent,
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF115E59),
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = IsharaColors.Amber,
    onSecondary = Color(0xFF271702),
    tertiary = IsharaColors.Indigo,
    background = IsharaColors.Background,
    onBackground = IsharaColors.TextPrimary,
    surface = IsharaColors.Surface,
    onSurface = IsharaColors.TextPrimary,
    surfaceVariant = IsharaColors.SurfaceElevated,
    onSurfaceVariant = IsharaColors.TextSecondary,
    outline = IsharaColors.SurfaceStroke,
    error = IsharaColors.Rose
)

// Generous line heights ensure Urdu script ascenders/descenders never clip.
private val IsharaTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 36.sp,
        color = IsharaColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 30.sp,
        color = IsharaColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 26.sp,
        color = IsharaColors.TextPrimary
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 24.sp,
        color = IsharaColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 20.sp,
        color = IsharaColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = IsharaColors.TextSecondary
    )
)

@Composable
fun IsharaTheme(content: @Composable () -> Unit) {
    // Dark theme ONLY as requested
    MaterialTheme(
        colorScheme = IsharaDarkColorScheme,
        typography = IsharaTypography,
        content = content
    )
}
