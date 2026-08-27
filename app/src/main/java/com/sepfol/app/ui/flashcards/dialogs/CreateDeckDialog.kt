package com.sepfol.app.ui.flashcards.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CreateNewFolder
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.ui.flashcards.theme.DECK_PALETTES
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingL
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXS

@Composable
fun CreateDeckDialog(
    onDismiss: () -> Unit,
    onCreateDeck: (name: String, paletteIndex: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var deckName by remember { mutableStateOf("") }
    var selectedPaletteIndex by remember { mutableIntStateOf(0) }
    val isValid = deckName.trim().isNotBlank() && deckName.length <= 80

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier.testTag("create_deck_dialog"),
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
                    imageVector = Icons.Rounded.CreateNewFolder,
                    contentDescription = null,
                    tint = SepFolTheme.colors.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        title = {
            Text(
                text = "Create Flashcard Deck",
                color = SepFolTheme.colors.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Organize your study cards by subject, exam, or topic.",
                    color = SepFolTheme.colors.textSecondary,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(SpacingM))

                OutlinedTextField(
                    value = deckName,
                    onValueChange = { if (it.length <= 80) deckName = it },
                    label = { Text("Deck Title") },
                    placeholder = { Text("e.g. Neuroanatomy, Cell Bio...") },
                    singleLine = true,
                    isError = deckName.length > 80,
                    supportingText = {
                        Text(
                            text = "${deckName.length}/80",
                            color = SepFolTheme.colors.textMuted,
                            fontSize = 11.sp
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_deck_title_input"),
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

                Text(
                    text = "Theme Palette Accent",
                    color = SepFolTheme.colors.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(SpacingS))

                // 6 Circular Color Swatches
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DECK_PALETTES.forEach { palette ->
                        val isSelected = selectedPaletteIndex == palette.id
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(palette.primaryColor, palette.secondaryColor)
                                    )
                                )
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) Color.White else Color(0x33FFFFFF),
                                    shape = CircleShape
                                )
                                .clickable { selectedPaletteIndex = palette.id }
                                .testTag("palette_swatch_${palette.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isValid) {
                        onCreateDeck(deckName.trim(), selectedPaletteIndex)
                    }
                },
                enabled = isValid,
                shape = RoundedCornerShape(RadiusM),
                colors = ButtonDefaults.buttonColors(containerColor = SepFolTheme.colors.primary),
                modifier = Modifier.testTag("confirm_create_deck_btn")
            ) {
                Text("Create Deck")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_create_deck_btn")
            ) {
                Text(
                    text = "Cancel",
                    color = SepFolTheme.colors.textSecondary
                )
            }
        }
    )
}
