package com.sepfol.app.ui.folder.dialogs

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
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.domain.model.CustomBadge
import com.sepfol.app.domain.model.VaultItem
import com.sepfol.app.ui.components.parseColorSafe
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXS

@Composable
fun BadgeSelectorModal(
    item: VaultItem,
    badges: List<CustomBadge>,
    onDismiss: () -> Unit,
    onSelectBadge: (String?) -> Unit
) {
    var selectedBadgeId by remember { mutableStateOf<String?>(item.badgeId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("badge_selector_modal"),
        shape = RoundedCornerShape(RadiusL),
        containerColor = SepFolTheme.colors.surface,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = "Badges",
                tint = Color(0xFFF59E0B),
                modifier = Modifier.padding(top = SpacingS)
            )
        },
        title = {
            Text(
                text = "Assign Color Badge",
                color = SepFolTheme.colors.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Select a badge for '${item.name}':",
                    color = SepFolTheme.colors.textMuted,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(SpacingM))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(SpacingS),
                    verticalArrangement = Arrangement.spacedBy(SpacingS),
                    contentPadding = PaddingValues(vertical = SpacingXS)
                ) {
                    // Option to remove/clear badge
                    item {
                        val isSelected = selectedBadgeId == null
                        Box(
                            modifier = Modifier
                                .testTag("badge_option_none")
                                .clip(RoundedCornerShape(RadiusM))
                                .background(
                                    if (isSelected) SepFolTheme.colors.glassBorder else SepFolTheme.colors.glassFill
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) SepFolTheme.colors.textMuted else Color.Transparent,
                                    shape = RoundedCornerShape(RadiusM)
                                )
                                .clickable { selectedBadgeId = null }
                                .padding(horizontal = SpacingM, vertical = SpacingM),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Block,
                                    contentDescription = "None",
                                    tint = SepFolTheme.colors.textMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(SpacingS))
                                Text(
                                    text = "None",
                                    color = SepFolTheme.colors.textMuted,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    items(badges, key = { it.id }) { badge ->
                        val isSelected = selectedBadgeId == badge.id
                        val badgeColor = parseColorSafe(badge.colorHex, SepFolTheme.colors.primary)
                        val bgTint = parseColorSafe(badge.bgTint, badgeColor.copy(alpha = 0.15f))

                        Box(
                            modifier = Modifier
                                .testTag("badge_option_${badge.id}")
                                .clip(RoundedCornerShape(RadiusM))
                                .background(if (isSelected) badgeColor.copy(alpha = 0.25f) else bgTint)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) badgeColor else badgeColor.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(RadiusM)
                                )
                                .clickable { selectedBadgeId = badge.id }
                                .padding(horizontal = SpacingM, vertical = SpacingM),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(badgeColor)
                                    )
                                    Spacer(modifier = Modifier.width(SpacingS))
                                    Text(
                                        text = badge.name,
                                        color = badgeColor,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = badgeColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSelectBadge(selectedBadgeId) },
                shape = RoundedCornerShape(RadiusM),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SepFolTheme.colors.primary,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("apply_badge_btn")
            ) {
                Text("Apply Badge")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(RadiusM),
                modifier = Modifier.testTag("cancel_badge_btn")
            ) {
                Text("Cancel", color = SepFolTheme.colors.textMuted)
            }
        }
    )
}
