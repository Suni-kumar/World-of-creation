package com.sepfol.app.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val SpacingXXS: Dp = 2.dp
val SpacingXS: Dp = 4.dp
val SpacingS: Dp = 8.dp
val SpacingM: Dp = 12.dp
val SpacingL: Dp = 16.dp
val SpacingXL: Dp = 24.dp
val SpacingXXL: Dp = 32.dp

val RadiusS: Dp = 8.dp
val RadiusM: Dp = 12.dp
val RadiusL: Dp = 16.dp
val RadiusXL: Dp = 24.dp
val RadiusFull: Dp = 9999.dp

val MinTouchTargetSize: Dp = 48.dp

data class SepFolDimensions(
    val spacingXXS: Dp = SpacingXXS,
    val spacingXS: Dp = SpacingXS,
    val spacingS: Dp = SpacingS,
    val spacingM: Dp = SpacingM,
    val spacingL: Dp = SpacingL,
    val spacingXL: Dp = SpacingXL,
    val spacingXXL: Dp = SpacingXXL,
    val radiusS: Dp = RadiusS,
    val radiusM: Dp = RadiusM,
    val radiusL: Dp = RadiusL,
    val radiusXL: Dp = RadiusXL,
    val radiusFull: Dp = RadiusFull,
    val minTouchTarget: Dp = MinTouchTargetSize
)
