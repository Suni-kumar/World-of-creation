package com.sepfol.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingL

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(RadiusL),
    backgroundColor: Color = SepFolTheme.colors.glassFill,
    borderColor: Color = SepFolTheme.colors.glassBorder,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 0.dp,
    glowBrush: Brush? = null,
    isHighlighted: Boolean = false,
    contentPadding: Dp = SpacingL,
    onClick: (() -> Unit)? = null,
    testTag: String = "glass_card",
    content: @Composable BoxScope.() -> Unit
) {
    val effectiveBorderColor = if (isHighlighted) {
        SepFolTheme.colors.liquidGlow.copy(alpha = 0.65f)
    } else {
        borderColor
    }

    val effectiveBgColor = if (isHighlighted) {
        SepFolTheme.colors.liquidGlow.copy(alpha = 0.08f)
    } else {
        backgroundColor
    }

    val interactionSource = remember { MutableInteractionSource() }

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = SepFolTheme.colors.liquidGlow),
            onClick = onClick
        )
    } else {
        Modifier
    }

    val shadowModifier = if (elevation > 0.dp) {
        Modifier.shadow(elevation = elevation, shape = shape)
    } else {
        Modifier
    }

    val borderModifier = if (glowBrush != null) {
        Modifier.border(width = borderWidth, brush = glowBrush, shape = shape)
    } else {
        Modifier.border(width = borderWidth, color = effectiveBorderColor, shape = shape)
    }

    Box(
        modifier = modifier
            .testTag(testTag)
            .then(shadowModifier)
            .clip(shape)
            .background(effectiveBgColor)
            .then(borderModifier)
            .then(clickModifier)
            .padding(contentPadding),
        content = content
    )
}
