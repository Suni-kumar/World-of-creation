package com.sepfol.app.ui.flashcards.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.domain.model.FlashDeck
import com.sepfol.app.ui.flashcards.theme.getDeckPalette
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.RadiusS
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingL
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXS
import com.sepfol.app.ui.theme.SpacingXXS

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DeckCard(
    deck: FlashDeck,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onNavigateToStudy: (String) -> Unit,
    onToggleSelect: (String) -> Unit,
    onActionMenuClick: (FlashDeck) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = getDeckPalette(deck.paletteIndex)
    val isDark = SepFolTheme.colors.isDark
    val mastery = deck.masteryPercentage
    val totalCards = deck.totalCardsCount

    val animatedProgress by animateFloatAsState(
        targetValue = if (totalCards > 0) mastery / 100f else 0f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "deck_progress"
    )

    val progressColor = when {
        mastery >= 80 -> Color(0xFF10B981) // Emerald
        mastery >= 40 -> Color(0xFFF59E0B) // Amber
        else -> palette.primaryColor.copy(alpha = 0.85f)
    }

    val cardBorderColor by animateColorAsState(
        targetValue = when {
            isSelected -> SepFolTheme.colors.primary
            isDark -> palette.primaryColor.copy(alpha = 0.22f)
            else -> palette.primaryColor.copy(alpha = 0.28f)
        },
        animationSpec = tween(durationMillis = 200),
        label = "deck_card_border"
    )

    val cardBackgroundColor = if (isDark) {
        palette.darkTint.copy(alpha = if (isSelected) 0.20f else 0.08f)
    } else {
        palette.lightTint.copy(alpha = if (isSelected) 0.30f else 0.15f)
    }

    Box(
        modifier = modifier
            .testTag("deck_card_${deck.id}")
            .fillMaxWidth()
            .clip(RoundedCornerShape(RadiusL))
            .background(cardBackgroundColor)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = cardBorderColor,
                shape = RoundedCornerShape(RadiusL)
            )
            .combinedClickable(
                onClick = {
                    if (isSelectionMode) {
                        onToggleSelect(deck.id)
                    } else {
                        onNavigateToStudy(deck.id)
                    }
                },
                onLongClick = {
                    onToggleSelect(deck.id)
                }
            )
            .padding(SpacingM)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Row: Palette Pill Icon, Title, Context Menu / Selection Checkbox
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(RadiusM))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        palette.primaryColor.copy(alpha = 0.85f),
                                        palette.secondaryColor.copy(alpha = 0.85f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Style,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(SpacingS))

                    Text(
                        text = deck.name,
                        color = SepFolTheme.colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (isSelectionMode) {
                    IconButton(
                        onClick = { onToggleSelect(deck.id) },
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("deck_select_checkbox_${deck.id}")
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = if (isSelected) "Selected" else "Not selected",
                            tint = if (isSelected) SepFolTheme.colors.primary else SepFolTheme.colors.textMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    IconButton(
                        onClick = { onActionMenuClick(deck) },
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("deck_menu_button_${deck.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Deck options",
                            tint = SepFolTheme.colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(SpacingS))

            // Card Count & Metadata Badge Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(SepFolTheme.dimensions.radiusFull))
                        .background(
                            if (isDark) palette.primaryColor.copy(alpha = 0.16f)
                            else palette.primaryColor.copy(alpha = 0.12f)
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "$totalCards Cards",
                        color = palette.iconTint,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = formatRelativeStudiedTime(deck.lastStudiedAt),
                    color = SepFolTheme.colors.textMuted,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(SpacingM))

            // Mastery Progress Indicator
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mastery",
                        color = SepFolTheme.colors.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "$mastery%",
                        color = progressColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(SpacingXXS))

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(RadiusS)),
                    color = progressColor,
                    trackColor = if (isDark) Color(0x1FFFFFFF) else Color(0x1F0F172A),
                )
            }

            Spacer(modifier = Modifier.height(SpacingM))

            // Primary CTA Button: Full-width Study Deck button
            Button(
                onClick = { onNavigateToStudy(deck.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .testTag("study_deck_button_${deck.id}"),
                shape = RoundedCornerShape(RadiusM),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primaryColor.copy(alpha = if (isDark) 0.90f else 0.95f),
                    contentColor = Color.White
                ),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = SpacingS)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(SpacingXS))
                Text(
                    text = "Study Deck",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun formatRelativeStudiedTime(timestamp: Long?): String {
    if (timestamp == null || timestamp <= 0) return "Not studied yet"
    val diff = System.currentTimeMillis() - timestamp
    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24

    return when {
        minutes < 1 -> "Studied just now"
        minutes < 60 -> "Studied ${minutes}m ago"
        hours < 24 -> "Studied ${hours}h ago"
        days < 7 -> "Studied ${days}d ago"
        else -> "Studied ${days / 7}w ago"
    }
}
