package com.sepfol.app.ui.flashcards.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.domain.model.FlashDeck
import com.sepfol.app.ui.components.GlassCard
import com.sepfol.app.ui.flashcards.theme.getDeckPalette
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
fun DeckActionBottomSheet(
    deck: FlashDeck,
    onDismiss: () -> Unit,
    onRename: (FlashDeck) -> Unit,
    onDuplicate: (FlashDeck) -> Unit,
    onResetMastery: (FlashDeck) -> Unit,
    onExportJson: (FlashDeck) -> Unit,
    onDelete: (FlashDeck) -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val palette = getDeckPalette(deck.paletteIndex)
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SepFolTheme.colors.surface,
        shape = RoundedCornerShape(topStart = RadiusL, topEnd = RadiusL),
        modifier = modifier.testTag("deck_action_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SpacingL)
                .padding(bottom = SpacingXL)
        ) {
            // Deck Header Preview
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = palette.lightTint.copy(alpha = 0.15f),
                borderColor = palette.primaryColor.copy(alpha = 0.35f),
                contentPadding = SpacingM
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(RadiusM))
                            .background(
                                Brush.linearGradient(
                                    listOf(palette.primaryColor, palette.secondaryColor)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Style,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(SpacingM))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = deck.name,
                            color = SepFolTheme.colors.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${deck.totalCardsCount} cards",
                                color = SepFolTheme.colors.textSecondary,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.width(SpacingS))
                            Text(
                                text = "•",
                                color = SepFolTheme.colors.textMuted,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.width(SpacingS))
                            Text(
                                text = "${deck.masteryPercentage}% mastered",
                                color = if (deck.masteryPercentage >= 70) Color(0xFF10B981) else palette.iconTint,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(SpacingM))

            // Action Items
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(SpacingXS)
            ) {
                DeckActionRow(
                    icon = Icons.Rounded.Edit,
                    label = "Rename Deck",
                    testTag = "deck_action_rename",
                    onClick = {
                        onDismiss()
                        onRename(deck)
                    }
                )

                DeckActionRow(
                    icon = Icons.Rounded.ContentCopy,
                    label = "Duplicate Deck",
                    testTag = "deck_action_duplicate",
                    onClick = {
                        onDismiss()
                        onDuplicate(deck)
                    }
                )

                DeckActionRow(
                    icon = Icons.Rounded.Refresh,
                    label = "Reset Mastery Progress (0%)",
                    testTag = "deck_action_reset_mastery",
                    onClick = {
                        showResetConfirm = true
                    }
                )

                DeckActionRow(
                    icon = Icons.Rounded.FileUpload,
                    label = "Export Deck as JSON",
                    testTag = "deck_action_export_json",
                    onClick = {
                        onDismiss()
                        onExportJson(deck)
                    }
                )

                DeckActionRow(
                    icon = Icons.Rounded.Delete,
                    label = "Delete Deck",
                    testTag = "deck_action_delete",
                    isDestructive = true,
                    onClick = {
                        showDeleteConfirm = true
                    }
                )
            }
        }
    }

    // Delete Deck Confirmation Dialog
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            modifier = Modifier.testTag("delete_deck_dialog"),
            shape = RoundedCornerShape(RadiusL),
            containerColor = SepFolTheme.colors.surface,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Delete Deck \"${deck.name}\"?",
                    color = SepFolTheme.colors.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "This will permanently delete this deck and all ${deck.totalCardsCount} card(s) inside it.",
                    color = SepFolTheme.colors.textSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDismiss()
                        onDelete(deck)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(RadiusM),
                    modifier = Modifier.testTag("confirm_delete_deck_btn")
                ) {
                    Text("Delete Deck", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = SepFolTheme.colors.textSecondary)
                }
            }
        )
    }

    // Reset Mastery Confirmation Dialog
    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            modifier = Modifier.testTag("reset_mastery_dialog"),
            shape = RoundedCornerShape(RadiusL),
            containerColor = SepFolTheme.colors.surface,
            title = {
                Text(
                    text = "Reset Mastery Progress?",
                    color = SepFolTheme.colors.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "This will mark all cards in \"${deck.name}\" as unmastered (0%) so you can start a fresh active recall cycle.",
                    color = SepFolTheme.colors.textSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onDismiss()
                        onResetMastery(deck)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SepFolTheme.colors.primary),
                    shape = RoundedCornerShape(RadiusM),
                    modifier = Modifier.testTag("confirm_reset_mastery_btn")
                ) {
                    Text("Reset to 0%")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = SepFolTheme.colors.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun DeckActionRow(
    icon: ImageVector,
    label: String,
    testTag: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(RadiusM))
            .clickable(onClick = onClick)
            .padding(horizontal = SpacingM, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isDestructive) Color(0xFFEF4444) else SepFolTheme.colors.textPrimary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(SpacingM))
        Text(
            text = label,
            color = if (isDestructive) Color(0xFFEF4444) else SepFolTheme.colors.textPrimary,
            fontSize = 14.sp,
            fontWeight = if (isDestructive) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}
