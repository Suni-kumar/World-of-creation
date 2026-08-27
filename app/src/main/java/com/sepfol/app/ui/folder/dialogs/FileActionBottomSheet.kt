package com.sepfol.app.ui.folder.dialogs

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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.sepfol.app.domain.model.VaultItem
import com.sepfol.app.ui.folder.components.formatFileSize
import com.sepfol.app.ui.folder.components.formatTimestamp
import com.sepfol.app.ui.folder.components.getFileTypeVisual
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
fun FileActionBottomSheet(
    item: VaultItem,
    onDismiss: () -> Unit,
    onRename: () -> Unit,
    onAssignBadge: () -> Unit,
    onEditTags: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val visual = remember(item) { getFileTypeVisual(item) }
    val formattedSize = remember(item.sizeBytes) { formatFileSize(item.sizeBytes) }
    val formattedDate = remember(item.lastModified) { formatTimestamp(item.lastModified) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SepFolTheme.colors.surface,
        shape = RoundedCornerShape(topStart = RadiusL, topEnd = RadiusL),
        modifier = Modifier.testTag("file_action_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SpacingL, vertical = SpacingS)
        ) {
            // Item Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(RadiusM))
                        .background(visual.bgTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = visual.typeLabel,
                        tint = visual.iconColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(SpacingM))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        color = SepFolTheme.colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${visual.typeLabel} • $formattedSize • $formattedDate",
                        color = SepFolTheme.colors.textMuted,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(SpacingM))
            HorizontalDivider(color = SepFolTheme.colors.glassBorder)
            Spacer(modifier = Modifier.height(SpacingS))

            // Action Items
            ActionRowItem(
                icon = Icons.Rounded.DriveFileRenameOutline,
                title = "Rename",
                iconTint = SepFolTheme.colors.textPrimary,
                testTag = "action_rename",
                onClick = {
                    onDismiss()
                    onRename()
                }
            )

            ActionRowItem(
                icon = Icons.Rounded.Palette,
                title = "Assign Color Badge",
                iconTint = Color(0xFFF59E0B), // Amber
                testTag = "action_assign_badge",
                onClick = {
                    onDismiss()
                    onAssignBadge()
                }
            )

            ActionRowItem(
                icon = Icons.Rounded.Label,
                title = "Edit Smart Tags",
                iconTint = Color(0xFF38BDF8), // Sky
                testTag = "action_edit_tags",
                onClick = {
                    onDismiss()
                    onEditTags()
                }
            )

            ActionRowItem(
                icon = Icons.Rounded.Share,
                title = "Export / Share",
                iconTint = SepFolTheme.colors.primary,
                testTag = "action_share",
                onClick = {
                    onDismiss()
                    onShare()
                }
            )

            HorizontalDivider(
                color = SepFolTheme.colors.glassBorder,
                modifier = Modifier.padding(vertical = SpacingXS)
            )

            ActionRowItem(
                icon = Icons.Rounded.DeleteOutline,
                title = if (item.isDirectory) "Delete Folder" else "Delete File",
                iconTint = Color(0xFFF43F5E), // Rose / Red
                textColor = Color(0xFFF43F5E),
                testTag = "action_delete",
                onClick = {
                    onDismiss()
                    onDelete()
                }
            )

            Spacer(modifier = Modifier.height(SpacingXL))
        }
    }
}

@Composable
private fun ActionRowItem(
    icon: ImageVector,
    title: String,
    iconTint: Color,
    textColor: Color = SepFolTheme.colors.textPrimary,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .testTag(testTag)
            .fillMaxWidth()
            .clip(RoundedCornerShape(RadiusM))
            .clickable(onClick = onClick)
            .padding(horizontal = SpacingM, vertical = SpacingM),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(SpacingL))
        Text(
            text = title,
            color = textColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
