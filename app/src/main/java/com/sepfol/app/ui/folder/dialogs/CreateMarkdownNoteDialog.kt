package com.sepfol.app.ui.folder.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXS

@Composable
fun CreateMarkdownNoteDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, content: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("# New Note\n\nWrite your thoughts or revision material here...\n") }
    var titleError by remember { mutableStateOf<String?>(null) }

    fun validate(): Boolean {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) {
            titleError = "Title cannot be empty"
            return false
        }
        titleError = null
        return true
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .testTag("create_markdown_note_dialog")
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(RadiusL)),
            color = SepFolTheme.colors.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(SpacingM)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = null,
                            tint = Color(0xFFA855F7), // Violet
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(SpacingS))
                        Text(
                            text = "Create Markdown Note",
                            color = SepFolTheme.colors.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_note_dialog_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = SepFolTheme.colors.textMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(SpacingM))

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (titleError != null) validate()
                    },
                    placeholder = { Text("Note Title (e.g. Physics_Ch4_Summary)", color = SepFolTheme.colors.textMuted) },
                    singleLine = true,
                    isError = titleError != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_title_input"),
                    shape = RoundedCornerShape(RadiusM),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFA855F7),
                        unfocusedBorderColor = SepFolTheme.colors.glassBorder,
                        focusedTextColor = SepFolTheme.colors.textPrimary,
                        unfocusedTextColor = SepFolTheme.colors.textPrimary
                    )
                )

                if (titleError != null) {
                    Spacer(modifier = Modifier.height(SpacingXS))
                    Text(
                        text = titleError ?: "",
                        color = Color(0xFFF43F5E),
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(SpacingS))

                // Markdown quick toolbar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(SpacingXS)
                ) {
                    val shortcuts = listOf(
                        "H1" to "# ",
                        "H2" to "## ",
                        "Bold" to "**bold text**",
                        "Italic" to "*italic text*",
                        "List" to "- ",
                        "Task" to "- [ ] ",
                        "Quote" to "> ",
                        "Code" to "```\n\n```"
                    )

                    shortcuts.forEach { (label, insertText) ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                content = if (content.endsWith("\n") || content.isEmpty()) {
                                    content + insertText
                                } else {
                                    content + "\n" + insertText
                                }
                            },
                            label = { Text(label, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SepFolTheme.colors.glassFill,
                                labelColor = SepFolTheme.colors.textPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(SpacingS))

                // Markdown Editor Body
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = { Text("Markdown content...", color = SepFolTheme.colors.textMuted) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("note_content_input"),
                    shape = RoundedCornerShape(RadiusM),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        color = SepFolTheme.colors.textPrimary
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFA855F7),
                        unfocusedBorderColor = SepFolTheme.colors.glassBorder,
                        focusedTextColor = SepFolTheme.colors.textPrimary,
                        unfocusedTextColor = SepFolTheme.colors.textPrimary
                    )
                )

                Spacer(modifier = Modifier.height(SpacingM))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(RadiusM),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = SepFolTheme.colors.textMuted
                        )
                    ) {
                        Text("Cancel")
                    }

                    Spacer(modifier = Modifier.width(SpacingS))

                    Button(
                        onClick = {
                            if (validate()) {
                                val finalTitle = if (title.trim().endsWith(".md", ignoreCase = true)) {
                                    title.trim()
                                } else {
                                    "${title.trim()}.md"
                                }
                                onSave(finalTitle, content)
                            }
                        },
                        shape = RoundedCornerShape(RadiusM),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFA855F7),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("save_note_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Save,
                            contentDescription = "Save",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(SpacingS))
                        Text("Save Note")
                    }
                }
            }
        }
    }
}
