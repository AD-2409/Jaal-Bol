package com.jaalbol.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val OceanDeep = Color(0xFF0B3C5D)
val OceanTeal = Color(0xFF0E7490)
val CrispBackground = Color(0xFFF5F8FA)
val CardWhite = Color(0xFFFFFFFF)
val InkPrimary = Color(0xFF0F172A)
val InkSecondary = Color(0xFF475569)

val SafeGreen = Color(0xFF15803D)
val SafeGreenBg = Color(0xFFE8F7EE)
val CautionAmber = Color(0xFFB45309)
val CautionAmberBg = Color(0xFFFEF3C7)
val DangerRed = Color(0xFFB91C1C)
val DangerRedBg = Color(0xFFFEE2E2)
val UnavailableSlate = Color(0xFF475569)
val UnavailableSlateBg = Color(0xFFE2E8F0)

private val JaalBolColorScheme = lightColorScheme(
    primary = OceanDeep,
    onPrimary = Color.White,
    secondary = OceanTeal,
    onSecondary = Color.White,
    background = CrispBackground,
    onBackground = InkPrimary,
    surface = CardWhite,
    onSurface = InkPrimary,
    surfaceVariant = Color(0xFFE8EFF5),
    onSurfaceVariant = InkSecondary,
    error = DangerRed,
    onError = Color.White
)

private val JaalBolTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontSize = 17.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 20.sp
    )
)

@Composable
fun JaalBolTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JaalBolColorScheme,
        typography = JaalBolTypography,
        content = content
    )
}
