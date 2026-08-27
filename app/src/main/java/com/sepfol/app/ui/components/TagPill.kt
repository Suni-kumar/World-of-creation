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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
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
import com.sepfol.app.ui.theme.SepFolTheme
import kotlin.math.abs

data class TagColorStyle(
    val background: Color,
    val border: Color,
    val text: Color
)

fun generateTagColor(tag: String, isDark: Boolean): TagColorStyle {
    val cleanTag = tag.trim().removePrefix("#")
    val hash = abs(cleanTag.hashCode())

    val hues = listOf(
        // Indigo / Cyan
        Triple(Color(0xFF6366F1), Color(0xFF818CF8), Color(0xFFA5B4FC)),
        // Emerald / Teal
        Triple(Color(0xFF10B981), Color(0xFF34D399), Color(0xFF6EE7B7)),
        // Amber / Orange
        Triple(Color(0xFFF59E0B), Color(0xFFFBBF24), Color(0xFFFDE68A)),
        // Rose / Pink
        Triple(Color(0xFFF43F5E), Color(0xFFFB7185), Color(0xFFFDA4AF)),
        // Purple / Violet
        Triple(Color(0xFFA855F7), Color(0xFFC084FC), Color(0xFFE9D5FF)),
        // Sky / Blue
        Triple(Color(0xFF0EA5E9), Color(0xFF38BDF8), Color(0xFF7DD3FC)),
        // Lime / Green
        Triple(Color(0xFF84CC16), Color(0xFFA3E635), Color(0xFFBEF264))
    )

    val selected = hues[hash % hues.size]

    return if (isDark) {
        TagColorStyle(
            background = selected.first.copy(alpha = 0.16f),
            border = selected.second.copy(alpha = 0.35f),
            text = selected.third
        )
    } else {
        TagColorStyle(
            background = selected.first.copy(alpha = 0.10f),
            border = selected.first.copy(alpha = 0.30f),
            text = selected.first
        )
    }
}

@Composable
fun TagPill(
    tag: String,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onTagClick: ((String) -> Unit)? = null,
    onRemoveClick: (() -> Unit)? = null
) {
    val isDark = SepFolTheme.colors.isDark
    val tagStyle = generateTagColor(tag, isDark)
    val formattedTag = if (tag.startsWith("#")) tag else "#$tag"

    val shape = RoundedCornerShape(SepFolTheme.dimensions.radiusFull)

    val backgroundColor = if (isSelected) {
        tagStyle.text.copy(alpha = 0.28f)
    } else {
        tagStyle.background
    }

    val borderColor = if (isSelected) {
        tagStyle.text.copy(alpha = 0.80f)
    } else {
        tagStyle.border
    }

    val clickableModifier = if (onTagClick != null) {
        Modifier.clickable { onTagClick(tag) }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .testTag("tag_pill_${tag.removePrefix("#")}")
            .clip(shape)
            .background(backgroundColor)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .then(clickableModifier)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formattedTag,
                color = tagStyle.text,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.02.sp
            )

            if (onRemoveClick != null) {
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .testTag("tag_remove_button_${tag.removePrefix("#")}")
                        .size(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .clickable { onRemoveClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Remove tag $tag",
                        tint = tagStyle.text,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
        }
    }
}
