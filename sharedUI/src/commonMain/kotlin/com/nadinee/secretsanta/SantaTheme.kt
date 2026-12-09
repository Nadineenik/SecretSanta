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
        0.00f to Color(0xFF4A0E17),
        0.18f to Color(0xFF6D1320),
        0.32f to Color(0xFF991B1B),
        0.44f to Color(0xFFEED5BC),
        0.58f to Color(0xFFFFF6EA),
        1.00f to Color(0xFFF8E2C6),
    )

    val HeaderCrimsonFade = Brush.verticalGradient(
        listOf(
            Color(0xFFB91C1C),
            Color(0xFF991B1B),
            Color.Transparent,
        ),
    )
}

private val SantaColorScheme = lightColorScheme(
    primary = SantaPalette.CrimsonRed,
    onPrimary = SantaPalette.CardWhite,
    secondary = SantaPalette.ForestGreen,
    onSecondary = SantaPalette.CardWhite,
    tertiary = SantaPalette.AmberGold,
    background = SantaPalette.CreamCanvas,
    onBackground = SantaPalette.TextMain,
    surface = SantaPalette.CardWhite,
    onSurface = SantaPalette.TextMain,
    surfaceVariant = SantaPalette.CardWarm,
    onSurfaceVariant = SantaPalette.TextMuted,
    outline = SantaPalette.BorderSand,
)

private val SantaTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Bold,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.Bold,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Bold,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
    ),
)

@Composable
fun SantaAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SantaColorScheme,
        typography = SantaTypography,
        content = content,
    )
}
