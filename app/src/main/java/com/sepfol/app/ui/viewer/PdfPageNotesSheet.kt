package com.sepfol.app.ui.viewer

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.domain.model.PdfPageNote
import com.sepfol.app.ui.components.GlassCard
import com.sepfol.app.ui.folder.components.formatTimestamp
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
fun PdfPageNotesSheet(
    currentPage: Int,
    notes: List<PdfPageNote>,
    onDismiss: () -> Unit,
    onAddNote: (content: String) -> Unit,
    onDeleteNote: (noteId: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    var noteInputText by remember { mutableStateOf("") }

    val pageSpecificNotes = remember(notes, currentPage) {
        notes.filter { it.pageNumber == currentPage }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SepFolTheme.colors.surface,
        shape = RoundedCornerShape(topStart = RadiusL, topEnd = RadiusL),
        modifier = Modifier.testTag("pdf_page_notes_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SpacingL, vertical = SpacingS)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(RadiusM))
                            .background(Color(0xFFF59E0B).copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NoteAlt,
                            contentDescription = "Notes",
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(SpacingM))
                    Text(
                        text = "Page $currentPage Notes (${pageSpecificNotes.size})",
                        color = SepFolTheme.colors.textPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(SpacingM))

            // Add Note Input
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = noteInputText,
                    onValueChange = { noteInputText = it },
                    placeholder = { Text("Write note for page $currentPage...", color = SepFolTheme.colors.textMuted) },
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("page_note_input"),
                    shape = RoundedCornerShape(RadiusM),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFF59E0B),
                        unfocusedBorderColor = SepFolTheme.colors.glassBorder,
                        focusedTextColor = SepFolTheme.colors.textPrimary,
                        unfocusedTextColor = SepFolTheme.colors.textPrimary
                    )
                )

                Spacer(modifier = Modifier.width(SpacingS))

                Button(
                    onClick = {
                        val text = noteInputText.trim()
                        if (text.isNotBlank()) {
                            onAddNote(text)
                            noteInputText = ""
                        }
                    },
                    shape = RoundedCornerShape(RadiusM),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF59E0B),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("save_page_note_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add note",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(SpacingM))
            HorizontalDivider(color = SepFolTheme.colors.glassBorder)
            Spacer(modifier = Modifier.height(SpacingS))

            // Notes List
            if (pageSpecificNotes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = SpacingXL),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No notes on page $currentPage yet. Add one above.",
                        color = SepFolTheme.colors.textMuted,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(SpacingS),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .testTag("page_notes_list")
                ) {
                    items(pageSpecificNotes, key = { it.id }) { note ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(RadiusM),
                            contentPadding = SpacingM
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = note.noteText,
                                        color = SepFolTheme.colors.textPrimary,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(SpacingXS))
                                    Text(
                                        text = formatTimestamp(note.createdAt),
                                        color = SepFolTheme.colors.textMuted,
                                        fontSize = 11.sp
                                    )
                                }

                                IconButton(
                                    onClick = { onDeleteNote(note.id) },
                                    modifier = Modifier
                                        .size(28.dp)
                                        .testTag("delete_page_note_${note.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Delete Note",
                                        tint = Color(0xFFF43F5E),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(SpacingXL))
        }
    }
}
