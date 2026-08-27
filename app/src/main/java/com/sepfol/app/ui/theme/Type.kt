package com.sepfol.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

val DisplayBold = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Bold,
    fontSize = 22.sp,
    lineHeight = 28.sp,
    letterSpacing = (-0.02).em
)

val H1 = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Bold,
    fontSize = 18.sp,
    lineHeight = 24.sp,
    letterSpacing = (-0.01).em
)

val H2 = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.SemiBold,
    fontSize = 15.sp,
    lineHeight = 20.sp
)

val BodyRegular = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
    lineHeight = 22.sp
)

val BodyMedium = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Medium,
    fontSize = 13.sp,
    lineHeight = 18.sp
)

val CaptionBold = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Bold,
    fontSize = 11.sp,
    lineHeight = 14.sp,
    letterSpacing = 0.05.em
)

val CaptionRegular = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Normal,
    fontSize = 11.sp,
    lineHeight = 14.sp
)

val MonoMetric = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.SemiBold,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.04.em
)

data class SepFolTypography(
    val displayBold: TextStyle = DisplayBold,
    val h1: TextStyle = H1,
    val h2: TextStyle = H2,
    val bodyRegular: TextStyle = BodyRegular,
    val bodyMedium: TextStyle = BodyMedium,
    val captionBold: TextStyle = CaptionBold,
    val captionRegular: TextStyle = CaptionRegular,
    val monoMetric: TextStyle = MonoMetric
)

val AppTypography = Typography(
    headlineLarge = DisplayBold,
    headlineMedium = H1,
    headlineSmall = H2,
    bodyLarge = BodyRegular,
    bodyMedium = BodyMedium,
    labelLarge = CaptionBold,
    labelMedium = CaptionRegular,
    labelSmall = MonoMetric
)
