package com.sepfol.app.ui.viewer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Preview
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.domain.model.VaultItem
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingL
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXS

@Composable
fun MarkdownNoteViewerScreen(
    item: VaultItem,
    onClose: () -> Unit,
    onSave: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var content by remember { mutableStateOf(item.contentData ?: "# ${item.name}\n\nStart writing notes here...\n") }
    var isEditMode by remember { mutableStateOf(false) }

    val wordCount = remember(content) {
        content.split("\\s+".toRegex()).filter { it.isNotBlank() }.size
    }
    val charCount = remember(content) { content.length }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("markdown_note_viewer_screen"),
        containerColor = SepFolTheme.colors.background,
        topBar = {
            Surface(
                color = SepFolTheme.colors.surface,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SpacingM, vertical = SpacingS),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("close_note_viewer_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = SepFolTheme.colors.textPrimary
                            )
                        }

                        Spacer(modifier = Modifier.width(SpacingS))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                color = SepFolTheme.colors.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$wordCount words • $charCount characters",
                                color = SepFolTheme.colors.textMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Toggle Edit/Preview
                        IconButton(
                            onClick = { isEditMode = !isEditMode },
                            modifier = Modifier.testTag("toggle_mode_btn")
                        ) {
                            Icon(
                                imageVector = if (isEditMode) Icons.Rounded.Preview else Icons.Rounded.Edit,
                                contentDescription = if (isEditMode) "Preview" else "Edit",
                                tint = Color(0xFFA855F7)
                            )
                        }

                        // Save Button
                        if (isEditMode) {
                            IconButton(
                                onClick = {
                                    onSave(content)
                                    isEditMode = false
                                },
                                modifier = Modifier.testTag("save_note_changes_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Save,
                                    contentDescription = "Save",
                                    tint = SepFolTheme.colors.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(SpacingM)
        ) {
            if (isEditMode) {
                // Quick Markdown Formatting bar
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

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("note_edit_area"),
                    shape = RoundedCornerShape(RadiusM),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        color = SepFolTheme.colors.textPrimary
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFA855F7),
                        unfocusedBorderColor = SepFolTheme.colors.glassBorder,
                        focusedTextColor = SepFolTheme.colors.textPrimary,
                        unfocusedTextColor = SepFolTheme.colors.textPrimary
                    )
                )
            } else {
                // Rendered Preview mode
                Surface(
                    shape = RoundedCornerShape(RadiusL),
                    color = SepFolTheme.colors.surface,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("note_preview_area")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(SpacingL)
                    ) {
                        val lines = content.lines()
                        lines.forEach { line ->
                            when {
                                line.startsWith("# ") -> {
                                    Text(
                                        text = line.removePrefix("# "),
                                        color = SepFolTheme.colors.textPrimary,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(top = SpacingM, bottom = SpacingXS)
                                    )
                                }
                                line.startsWith("## ") -> {
                                    Text(
                                        text = line.removePrefix("## "),
                                        color = SepFolTheme.colors.textPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(top = SpacingS, bottom = SpacingXS)
                                    )
                                }
                                line.startsWith("### ") -> {
                                    Text(
                                        text = line.removePrefix("### "),
                                        color = SepFolTheme.colors.textPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(top = SpacingXS, bottom = 2.dp)
                                    )
                                }
                                line.startsWith("- ") -> {
                                    Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                        Text("• ", color = Color(0xFFA855F7), fontWeight = FontWeight.Bold)
                                        Text(line.removePrefix("- "), color = SepFolTheme.colors.textPrimary, fontSize = 14.sp)
                                    }
                                }
                                line.startsWith("- [ ] ") -> {
                                    Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                        Text("☐ ", color = SepFolTheme.colors.textMuted)
                                        Text(line.removePrefix("- [ ] "), color = SepFolTheme.colors.textPrimary, fontSize = 14.sp)
                                    }
                                }
                                line.startsWith("- [x] ") -> {
                                    Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                        Text("☑ ", color = Color(0xFF10B981))
                                        Text(line.removePrefix("- [x] "), color = SepFolTheme.colors.textMuted, fontSize = 14.sp)
                                    }
                                }
                                line.isBlank() -> {
                                    Spacer(modifier = Modifier.height(SpacingS))
                                }
                                else -> {
                                    Text(
                                        text = line,
                                        color = SepFolTheme.colors.textPrimary,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp,
                                        modifier = Modifier.padding(vertical = 2.dp)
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
