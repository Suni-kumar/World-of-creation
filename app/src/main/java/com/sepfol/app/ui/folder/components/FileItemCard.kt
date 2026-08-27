package com.sepfol.app.ui.folder.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PictureAsPdf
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.domain.model.CustomBadge
import com.sepfol.app.domain.model.VaultItem
import com.sepfol.app.ui.components.BadgeChip
import com.sepfol.app.ui.components.GlassCard
import com.sepfol.app.ui.components.TagPill
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXS
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class FileTypeVisual(
    val icon: ImageVector,
    val iconColor: Color,
    val bgTint: Color,
    val typeLabel: String
)

fun getFileTypeVisual(item: VaultItem): FileTypeVisual {
    val ext = item.extension.lowercase(Locale.ROOT)
    val mime = item.mimeType.lowercase(Locale.ROOT)

    return when {
        ext == "pdf" || mime.contains("pdf") -> {
            FileTypeVisual(
                icon = Icons.Rounded.PictureAsPdf,
                iconColor = Color(0xFFF43F5E), // Crimson / Rose
                bgTint = Color(0xFFF43F5E).copy(alpha = 0.15f),
                typeLabel = "PDF Document"
            )
        }
        ext == "md" || ext == "markdown" || ext == "txt" || mime.contains("markdown") || mime.contains("text") -> {
            FileTypeVisual(
                icon = Icons.Rounded.EditNote,
                iconColor = Color(0xFFA855F7), // Violet
                bgTint = Color(0xFFA855F7).copy(alpha = 0.15f),
                typeLabel = "Markdown Note"
            )
        }
        ext in listOf("png", "jpg", "jpeg", "webp", "gif", "svg") || mime.startsWith("image/") -> {
            FileTypeVisual(
                icon = Icons.Rounded.Image,
                iconColor = Color(0xFF10B981), // Emerald
                bgTint = Color(0xFF10B981).copy(alpha = 0.15f),
                typeLabel = "Image Asset"
            )
        }
        else -> {
            FileTypeVisual(
                icon = Icons.Rounded.Description,
                iconColor = Color(0xFF94A3B8), // Slate
                bgTint = Color(0xFF94A3B8).copy(alpha = 0.15f),
                typeLabel = "File"
            )
        }
    }
}

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB")
    var size = bytes.toDouble()
    var unitIndex = 0
    while (size >= 1024 && unitIndex < units.size - 1) {
        size /= 1024
        unitIndex++
    }
    return String.format(Locale.getDefault(), "%.1f %s", size, units[unitIndex])
}

fun formatTimestamp(epochMillis: Long): String {
    val formatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    return formatter.format(Date(epochMillis))
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun FileItemCard(
    item: VaultItem,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    badge: CustomBadge?,
    isGrid: Boolean,
    onOpenFile: (VaultItem) -> Unit,
    onToggleSelect: (String) -> Unit,
    onOpenActionMenu: (VaultItem) -> Unit,
    onTagClick: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(RadiusL)
    val visual = remember(item) { getFileTypeVisual(item) }
    val formattedSize = remember(item.sizeBytes) { formatFileSize(item.sizeBytes) }
    val formattedDate = remember(item.lastModified) { formatTimestamp(item.lastModified) }

    GlassCard(
        modifier = modifier
            .testTag("file_card_${item.id}")
            .fillMaxWidth()
            .clip(shape)
            .combinedClickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = ripple(color = SepFolTheme.colors.liquidGlow),
                onClick = {
                    if (isSelectionMode) {
                        onToggleSelect(item.id)
                    } else {
                        onOpenFile(item)
                    }
                },
                onLongClick = {
                    onToggleSelect(item.id)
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
                            .background(visual.bgTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = visual.icon,
                            contentDescription = visual.typeLabel,
                            tint = visual.iconColor,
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
                            onClick = { onOpenActionMenu(item) },
                            modifier = Modifier
                                .testTag("file_action_btn_${item.id}")
                                .size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "File actions",
                                tint = SepFolTheme.colors.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(SpacingM))

                Text(
                    text = item.name,
                    color = SepFolTheme.colors.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(SpacingXS))

                Text(
                    text = "$formattedSize • $formattedDate",
                    color = SepFolTheme.colors.textMuted,
                    fontSize = 10.sp
                )

                if (badge != null || item.tags.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(SpacingS))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(SpacingXS),
                        verticalArrangement = Arrangement.spacedBy(SpacingXS)
                    ) {
                        if (badge != null) {
                            BadgeChip(badge = badge, showDot = false)
                        }
                        item.tags.take(2).forEach { tag ->
                            TagPill(tag = tag, onTagClick = onTagClick)
                        }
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
                        .size(40.dp)
                        .clip(RoundedCornerShape(RadiusM))
                        .background(visual.bgTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = visual.typeLabel,
                        tint = visual.iconColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(SpacingM))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = item.name,
                        color = SepFolTheme.colors.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(SpacingS)
                    ) {
                        Text(
                            text = "$formattedSize • $formattedDate",
                            color = SepFolTheme.colors.textMuted,
                            fontSize = 11.sp
                        )
                    }

                    if (badge != null || item.tags.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(SpacingXS),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (badge != null) {
                                BadgeChip(badge = badge, showDot = false)
                            }
                            item.tags.take(3).forEach { tag ->
                                TagPill(tag = tag, onTagClick = onTagClick)
                            }
                        }
                    }
                }

                if (!isSelectionMode) {
                    IconButton(
                        onClick = { onOpenActionMenu(item) },
                        modifier = Modifier
                            .testTag("file_action_btn_${item.id}")
                            .size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "File actions",
                            tint = SepFolTheme.colors.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
