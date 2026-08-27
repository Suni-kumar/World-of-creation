package com.sepfol.app.ui.flashcards.revision

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.domain.model.FlashCard
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingL
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXL
import com.sepfol.app.ui.theme.SpacingXS

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardJumpGridModal(
    cards: List<FlashCard>,
    currentIndex: Int,
    onSelectCard: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = SepFolTheme.colors.isDark

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SepFolTheme.colors.surface,
        shape = RoundedCornerShape(topStart = RadiusL, topEnd = RadiusL),
        modifier = Modifier.testTag("card_jump_grid_modal")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SpacingL)
                .padding(bottom = SpacingXL)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SepFolTheme.colors.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Numbers,
                            contentDescription = null,
                            tint = SepFolTheme.colors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(SpacingS))
                    Column {
                        Text(
                            text = "Jump to Card",
                            color = SepFolTheme.colors.textPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        val masteredCount = cards.count { it.isMastered }
                        Text(
                            text = "$masteredCount / ${cards.size} Mastered",
                            color = SepFolTheme.colors.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_jump_grid_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = SepFolTheme.colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(SpacingM))

            // Legend Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpacingM),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981))
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Mastered",
                        color = SepFolTheme.colors.textSecondary,
                        fontSize = 11.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF59E0B))
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Pending / Unmastered",
                        color = SepFolTheme.colors.textSecondary,
                        fontSize = 11.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(SepFolTheme.colors.primary)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Current",
                        color = SepFolTheme.colors.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(SpacingL))

            // Grid of Card Index Chips
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 52.dp),
                contentPadding = PaddingValues(bottom = SpacingL),
                horizontalArrangement = Arrangement.spacedBy(SpacingS),
                verticalArrangement = Arrangement.spacedBy(SpacingS),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                itemsIndexed(cards) { index, card ->
                    val isCurrent = index == currentIndex
                    val isMastered = card.isMastered

                    val chipBg = when {
                        isCurrent -> SepFolTheme.colors.primary
                        isMastered -> Color(0xFF10B981).copy(alpha = if (isDark) 0.20f else 0.12f)
                        else -> SepFolTheme.colors.glassFill
                    }

                    val chipBorder = when {
                        isCurrent -> SepFolTheme.colors.primary
                        isMastered -> Color(0xFF10B981).copy(alpha = 0.60f)
                        else -> Color(0xFFF59E0B).copy(alpha = 0.35f)
                    }

                    val textColor = when {
                        isCurrent -> Color.White
                        isMastered -> Color(0xFF10B981)
                        else -> SepFolTheme.colors.textPrimary
                    }

                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(RadiusM))
                            .background(chipBg)
                            .border(width = if (isCurrent) 2.dp else 1.dp, color = chipBorder, shape = RoundedCornerShape(RadiusM))
                            .clickable {
                                onSelectCard(index)
                                onDismiss()
                            }
                            .testTag("jump_card_chip_$index"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                color = textColor,
                                fontSize = 15.sp,
                                fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            if (isMastered && !isCurrent) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
