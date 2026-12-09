package com.nadinee.secretsanta

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object SantaPalette {
    val NightBurgundy = Color(0xFF4A0E17)
    val CrimsonRed = Color(0xFFB91C1C)
    val CrimsonDark = Color(0xFF7F1D1D)
    val ForestGreen = Color(0xFF14532D)
    val MintBadge = Color(0xFFDCFCE7)
    val AmberGold = Color(0xFFB45309)
    val WarmGoldLight = Color(0xFFFEF3C7)
    val AmberText = Color(0xFF78350F)
    val CreamCanvas = Color(0xFFFFF6EA)
    val CardWhite = Color(0xFFFFFDF9)
    val CardWarm = Color(0xFFFDF0DC)
    val TextMain = Color(0xFF1F1815)
    val TextMuted = Color(0xFF5C4D47)
    val BorderSand = Color(0xFFE2C9A8)

    val BackgroundNightToSnow = Brush.verticalGradient(
        0.0f to NightBurgundy,
        0.22f to Color(0xFF6D1320),
        0.38f to Color(0xFF991B1B),
        0.55f to Color(0xFFEED5BC),
        0.72f to CreamCanvas,
        1.0f to CreamCanvas,
    )
}

private val LightColors = lightColorScheme(
    primary = SantaPalette.CrimsonRed,
    onPrimary = SantaPalette.CardWhite,
    secondary = SantaPalette.ForestGreen,
    onSecondary = SantaPalette.CardWhite,
    background = SantaPalette.CreamCanvas,
    onBackground = SantaPalette.TextMain,
    surface = SantaPalette.CardWhite,
    onSurface = SantaPalette.TextMain,
    surfaceVariant = SantaPalette.CardWarm,
    onSurfaceVariant = SantaPalette.TextMuted,
    outline = SantaPalette.BorderSand,
)

private val SantaType = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
)

@Composable
fun SantaAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = SantaType,
        content = content,
    )
}
