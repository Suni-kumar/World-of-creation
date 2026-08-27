package com.sepfol.app.ui.folder.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.domain.model.CustomBadge
import com.sepfol.app.domain.model.VaultItem
import com.sepfol.app.ui.components.BadgeChip
import com.sepfol.app.ui.components.GlassCard
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXS

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderItemCard(
    folder: VaultItem,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    badge: CustomBadge?,
    isGrid: Boolean,
    onNavigate: (VaultItem) -> Unit,
    onToggleSelect: (String) -> Unit,
    onOpenActionMenu: (VaultItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(RadiusL)
    val folderColor = Color(0xFF38BDF8) // Sky-400

    GlassCard(
        modifier = modifier
            .testTag("folder_card_${folder.id}")
            .fillMaxWidth()
            .clip(shape)
            .combinedClickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = ripple(color = SepFolTheme.colors.liquidGlow),
                onClick = {
                    if (isSelectionMode) {
                        onToggleSelect(folder.id)
                    } else {
                        onNavigate(folder)
                    }
                },
                onLongClick = {
                    onToggleSelect(folder.id)
                }
            ),
        isHighlighted = isSelected,
        contentPadding = SpacingM
    ) {
        if (isGrid) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(RadiusM))
                            .background(folderColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Folder,
                            contentDescription = "Folder",
                            tint = folderColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    if (isSelectionMode) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) SepFolTheme.colors.primary else Color.Transparent
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    } else {
                        IconButton(
                            onClick = { onOpenActionMenu(folder) },
                            modifier = Modifier
                                .testTag("folder_action_btn_${folder.id}")
                                .size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Folder actions",
                                tint = SepFolTheme.colors.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(SpacingM))

                Text(
                    text = folder.name,
                    color = SepFolTheme.colors.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(SpacingXS))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Directory",
                        color = SepFolTheme.colors.textMuted,
                        fontSize = 11.sp
                    )

                    if (badge != null) {
                        BadgeChip(
                            badge = badge,
                            showDot = false
                        )
                    }
                }
            }
        } else {
            // List layout
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSelectionMode) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) SepFolTheme.colors.primary else Color.Transparent
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(SpacingS))
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(RadiusM))
                        .background(folderColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = "Folder",
                        tint = folderColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(SpacingM))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = folder.name,
                        color = SepFolTheme.colors.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Folder • Subdirectory",
                        color = SepFolTheme.colors.textMuted,
                        fontSize = 11.sp
                    )
                }

                if (badge != null) {
                    BadgeChip(badge = badge)
                    Spacer(modifier = Modifier.width(SpacingS))
                }

                if (!isSelectionMode) {
                    IconButton(
                        onClick = { onOpenActionMenu(folder) },
                        modifier = Modifier
                            .testTag("folder_action_btn_${folder.id}")
                            .size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Folder actions",
                            tint = SepFolTheme.colors.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
