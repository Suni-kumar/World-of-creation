package com.sepfol.app.ui.folder.dialogs

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.domain.model.VaultItem
import com.sepfol.app.ui.components.TagPill
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXS

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagEditorModal(
    item: VaultItem,
    onDismiss: () -> Unit,
    onSaveTags: (List<String>) -> Unit
) {
    val tagsList = remember { mutableStateListOf<String>().apply { addAll(item.tags) } }
    var newTagInput by remember { mutableStateOf("") }

    fun addTag() {
        val trimmed = newTagInput.trim().replace(" ", "_")
        if (trimmed.isNotBlank()) {
            val formatted = if (trimmed.startsWith("#")) trimmed else "#$trimmed"
            if (!tagsList.contains(formatted)) {
                tagsList.add(formatted)
            }
            newTagInput = ""
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("tag_editor_modal"),
        shape = RoundedCornerShape(RadiusL),
        containerColor = SepFolTheme.colors.surface,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Label,
                contentDescription = "Tags",
                tint = Color(0xFF38BDF8),
                modifier = Modifier.padding(top = SpacingS)
            )
        },
        title = {
            Text(
                text = "Edit Smart Tags",
                color = SepFolTheme.colors.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Manage tags attached to '${item.name}':",
                    color = SepFolTheme.colors.textMuted,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(SpacingM))

                // Input + Add button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newTagInput,
                        onValueChange = { newTagInput = it },
                        placeholder = { Text("e.g. #Physics, #Exam", color = SepFolTheme.colors.textMuted) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("new_tag_input"),
                        shape = RoundedCornerShape(RadiusM),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF38BDF8),
                            unfocusedBorderColor = SepFolTheme.colors.glassBorder,
                            focusedTextColor = SepFolTheme.colors.textPrimary,
                            unfocusedTextColor = SepFolTheme.colors.textPrimary
                        )
                    )

                    Spacer(modifier = Modifier.width(SpacingS))

                    IconButton(
                        onClick = { addTag() },
                        modifier = Modifier.testTag("add_tag_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add tag",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(SpacingM))

                // Tags flow display
                if (tagsList.isEmpty()) {
                    Text(
                        text = "No tags attached yet. Type above to add.",
                        color = SepFolTheme.colors.textMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = SpacingS)
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(SpacingS),
                        verticalArrangement = Arrangement.spacedBy(SpacingS),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        tagsList.forEach { tag ->
                            TagPill(
                                tag = tag,
                                onRemoveClick = {
                                    tagsList.remove(tag)
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveTags(tagsList.toList()) },
                shape = RoundedCornerShape(RadiusM),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF38BDF8),
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("save_tags_btn")
            ) {
                Text("Save Tags")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(RadiusM),
                modifier = Modifier.testTag("cancel_tags_btn")
            ) {
                Text("Cancel", color = SepFolTheme.colors.textMuted)
            }
        }
    )
}
