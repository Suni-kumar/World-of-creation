package com.sepfol.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.data.entity.CustomBadgeEntity
import com.sepfol.app.domain.model.CustomBadge
import com.sepfol.app.ui.theme.SepFolTheme

fun parseColorSafe(hexString: String, defaultColor: Color = Color(0xFF6366F1)): Color {
    return try {
        val clean = hexString.trim().removePrefix("#")
        val colorInt = when (clean.length) {
            6 -> (0xFF000000 or clean.toLong(16)).toInt()
            8 -> clean.toLong(16).toInt()
            else -> defaultColor.hashCode()
        }
        Color(colorInt)
    } catch (e: Exception) {
        defaultColor
    }
}

@Composable
fun BadgeChip(
    badge: CustomBadge,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    showDot: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val borderColor = parseColorSafe(badge.colorHex, SepFolTheme.colors.primary)
    val bgColor = parseColorSafe(badge.bgTint, borderColor.copy(alpha = 0.15f))

    val shape = RoundedCornerShape(SepFolTheme.dimensions.radiusFull)

    val effectiveBg = if (isSelected) {
        borderColor.copy(alpha = 0.35f)
    } else {
        bgColor
    }

    val effectiveBorder = if (isSelected) {
        borderColor
    } else {
        borderColor.copy(alpha = 0.60f)
    }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable { onClick() }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .testTag("badge_chip_${badge.id}")
            .clip(shape)
            .background(effectiveBg)
            .border(width = 1.dp, color = effectiveBorder, shape = shape)
            .then(clickableModifier)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showDot) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(borderColor)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = badge.name,
                color = borderColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.03.sp
            )
        }
    }
}

@Composable
fun BadgeChip(
    badge: CustomBadgeEntity,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    showDot: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    BadgeChip(
        badge = CustomBadge(
            id = badge.id,
            name = badge.name,
            colorHex = badge.colorHex,
            bgTint = badge.bgTint
        ),
        modifier = modifier,
        isSelected = isSelected,
        showDot = showDot,
        onClick = onClick
    )
}
