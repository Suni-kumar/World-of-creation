package com.sepfol.app.ui.flashcards.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.domain.model.FlashDeck
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingM

@Composable
fun RenameDeckDialog(
    deck: FlashDeck,
    onDismiss: () -> Unit,
    onRenameDeck: (deckId: String, newName: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var newName by remember(deck) { mutableStateOf(deck.name) }
    val isValid = newName.trim().isNotBlank() && newName.length <= 80

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier.testTag("rename_deck_dialog"),
        shape = RoundedCornerShape(RadiusL),
        containerColor = SepFolTheme.colors.surface,
        icon = {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(RadiusM))
                    .background(SepFolTheme.colors.primary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null,
                    tint = SepFolTheme.colors.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        },
        title = {
            Text(
                text = "Rename Deck",
                color = SepFolTheme.colors.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { if (it.length <= 80) newName = it },
                    label = { Text("Deck Title") },
                    singleLine = true,
                    isError = newName.length > 80,
                    supportingText = {
                        Text(
                            text = "${newName.length}/80",
                            color = SepFolTheme.colors.textMuted,
                            fontSize = 11.sp
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rename_deck_input_field"),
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
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isValid) {
                        onRenameDeck(deck.id, newName.trim())
                    }
                },
                enabled = isValid,
                shape = RoundedCornerShape(RadiusM),
                colors = ButtonDefaults.buttonColors(containerColor = SepFolTheme.colors.primary),
                modifier = Modifier.testTag("confirm_rename_deck_btn")
            ) {
                Text("Rename")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_rename_deck_btn")
            ) {
                Text(
                    text = "Cancel",
                    color = SepFolTheme.colors.textSecondary
                )
            }
        }
    )
}
