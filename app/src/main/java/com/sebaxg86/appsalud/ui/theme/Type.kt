package com.sebaxg86.appsalud.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sebaxg86.appsalud.R

private val Montserrat = FontFamily(
    Font(R.font.montserrat_400, FontWeight.Normal),
    Font(R.font.montserrat_500, FontWeight.Medium),
    Font(R.font.montserrat_600, FontWeight.SemiBold),
    Font(R.font.montserrat_700, FontWeight.Bold),
    Font(R.font.montserrat_800, FontWeight.ExtraBold)
)

private fun type(size: Int, lineHeight: Int, weight: FontWeight) = TextStyle(
    fontFamily = Montserrat,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    fontWeight = weight
)

val AppTypography = Typography(
    displayLarge = type(52, 56, FontWeight.ExtraBold),
    displayMedium = type(42, 46, FontWeight.Bold),
    displaySmall = type(36, 42, FontWeight.Bold),
    headlineLarge = type(32, 38, FontWeight.Bold),
    headlineMedium = type(26, 32, FontWeight.Bold),
    headlineSmall = type(22, 28, FontWeight.Bold),
    titleLarge = type(20, 25, FontWeight.Bold),
    titleMedium = type(16, 22, FontWeight.SemiBold),
    titleSmall = type(14, 19, FontWeight.Bold),
    bodyLarge = type(16, 24, FontWeight.Medium),
    bodyMedium = type(14, 21, FontWeight.Medium),
    bodySmall = type(12, 17, FontWeight.Medium),
    labelLarge = type(13, 18, FontWeight.Bold),
    labelMedium = type(11, 15, FontWeight.Bold),
    labelSmall = type(10, 14, FontWeight.SemiBold)
)
