package com.sepfol.app.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Shape

data class SepFolShapes(
    val cardSmall: Shape = RoundedCornerShape(RadiusS),
    val cardMedium: Shape = RoundedCornerShape(RadiusM),
    val cardLarge: Shape = RoundedCornerShape(RadiusL),
    val cardExtraLarge: Shape = RoundedCornerShape(RadiusXL),
    val pill: Shape = RoundedCornerShape(RadiusFull),
    val circular: Shape = CircleShape
)

val AppShapes = Shapes(
    small = RoundedCornerShape(RadiusS),
    medium = RoundedCornerShape(RadiusM),
    large = RoundedCornerShape(RadiusL),
    extraLarge = RoundedCornerShape(RadiusXL)
)
