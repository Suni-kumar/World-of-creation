package com.sepfol.app.ui.flashcards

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.domain.model.TagMasteryStat
import com.sepfol.app.ui.components.GlassCard
import com.sepfol.app.ui.components.TagPill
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
fun TagHubModal(
    tagStats: List<TagMasteryStat>,
    onDismiss: () -> Unit,
    onRenameTag: (oldTag: String, newTag: String) -> Unit,
    onDeleteTag: (tag: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }

    var tagToRename by remember { mutableStateOf<String?>(null) }
    var tagToDelete by remember { mutableStateOf<String?>(null) }

    val filteredTags = remember(tagStats, searchQuery) {
        if (searchQuery.isBlank()) tagStats
        else {
            val q = searchQuery.trim().lowercase()
            tagStats.filter { it.tagName.lowercase().contains(q) }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SepFolTheme.colors.surface,
        shape = RoundedCornerShape(topStart = RadiusL, topEnd = RadiusL),
        modifier = modifier.testTag("tag_hub_modal")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SpacingL)
                .padding(bottom = SpacingXL)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(RadiusM))
                            .background(SepFolTheme.colors.primary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalOffer,
                            contentDescription = null,
                            tint = SepFolTheme.colors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(SpacingS))
                    Column {
                        Text(
                            text = "Workspace Tag Hub",
                            color = SepFolTheme.colors.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Manage & Reorganize Global Deck Tags",
                            color = SepFolTheme.colors.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_tag_hub_modal")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = SepFolTheme.colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(SpacingM))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tag_hub_search_input"),
                placeholder = {
                    Text(
                        text = "Search workspace tags...",
                        color = SepFolTheme.colors.textMuted,
                        fontSize = 13.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = SepFolTheme.colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = SepFolTheme.colors.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(RadiusM),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SepFolTheme.colors.primary,
                    unfocusedBorderColor = SepFolTheme.colors.glassBorder,
                    focusedTextColor = SepFolTheme.colors.textPrimary,
                    unfocusedTextColor = SepFolTheme.colors.textPrimary,
                    focusedContainerColor = SepFolTheme.colors.glassFill,
                    unfocusedContainerColor = SepFolTheme.colors.glassFill
                )
            )

            Spacer(modifier = Modifier.height(SpacingM))

            // Tag List
            if (filteredTags.isEmpty()) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = SpacingL
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (searchQuery.isBlank()) "No tags found." else "No tags matching \"$searchQuery\"",
                            color = SepFolTheme.colors.textSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(SpacingS)
                ) {
                    items(filteredTags, key = { it.tagName }) { stat ->
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tag_hub_row_${stat.tagName.removePrefix("#")}"),
                            contentPadding = SpacingM
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    TagPill(tag = stat.tagName)
                                    Spacer(modifier = Modifier.width(SpacingS))
                                    Text(
                                        text = "${stat.totalCards} card(s)",
                                        color = SepFolTheme.colors.textMuted,
                                        fontSize = 12.sp
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Rename Action
                                    IconButton(
                                        onClick = { tagToRename = stat.tagName },
                                        modifier = Modifier
                                            .size(34.dp)
                                            .testTag("rename_tag_${stat.tagName.removePrefix("#")}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Rename tag",
                                            tint = SepFolTheme.colors.textSecondary,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }

                                    // Delete Action
                                    IconButton(
                                        onClick = { tagToDelete = stat.tagName },
                                        modifier = Modifier
                                            .size(34.dp)
                                            .testTag("delete_tag_${stat.tagName.removePrefix("#")}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Delete tag",
                                            tint = Color(0xFFEF4444),
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Rename Tag Dialog
    if (tagToRename != null) {
        val oldTag = tagToRename!!
        var newTagName by remember(oldTag) { mutableStateOf(oldTag.removePrefix("#")) }

        AlertDialog(
            onDismissRequest = { tagToRename = null },
            modifier = Modifier.testTag("rename_tag_dialog"),
            shape = RoundedCornerShape(RadiusL),
            containerColor = SepFolTheme.colors.surface,
            title = {
                Text(
                    text = "Rename Tag",
                    color = SepFolTheme.colors.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Renaming will update all flashcards across all decks in your vault.",
                        color = SepFolTheme.colors.textSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(SpacingM))
                    OutlinedTextField(
                        value = newTagName,
                        onValueChange = { newTagName = it.replace(" ", "_") },
                        label = { Text("New Tag Name") },
                        prefix = { Text("#") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rename_tag_input_field"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SepFolTheme.colors.primary,
                            unfocusedBorderColor = SepFolTheme.colors.glassBorder,
                            focusedTextColor = SepFolTheme.colors.textPrimary,
                            unfocusedTextColor = SepFolTheme.colors.textPrimary
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val formattedNew = if (newTagName.startsWith("#")) newTagName.trim() else "#${newTagName.trim()}"
                        if (formattedNew.isNotBlank() && formattedNew != oldTag) {
                            onRenameTag(oldTag, formattedNew)
                        }
                        tagToRename = null
                    },
                    enabled = newTagName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = SepFolTheme.colors.primary),
                    shape = RoundedCornerShape(RadiusM),
                    modifier = Modifier.testTag("confirm_rename_tag_btn")
                ) {
                    Text("Save Rename")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { tagToRename = null }
                ) {
                    Text(
                        text = "Cancel",
                        color = SepFolTheme.colors.textSecondary
                    )
                }
            }
        )
    }

    // Delete Tag Confirmation Dialog
    if (tagToDelete != null) {
        val targetTag = tagToDelete!!
        AlertDialog(
            onDismissRequest = { tagToDelete = null },
            modifier = Modifier.testTag("delete_tag_dialog"),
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
                    text = "Delete Tag \"$targetTag\"?",
                    color = SepFolTheme.colors.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "This will remove \"$targetTag\" from all cards in your vault. Your cards and study history will not be deleted.",
                    color = SepFolTheme.colors.textSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTag(targetTag)
                        tagToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(RadiusM),
                    modifier = Modifier.testTag("confirm_delete_tag_btn")
                ) {
                    Text("Delete Tag", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { tagToDelete = null }
                ) {
                    Text(
                        text = "Cancel",
                        color = SepFolTheme.colors.textSecondary
                    )
                }
            }
        )
    }
}
