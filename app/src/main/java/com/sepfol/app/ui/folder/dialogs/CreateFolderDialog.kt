package com.sepfol.app.ui.folder.dialogs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXS

private val ILLEGAL_CHARS = listOf('/', '\\', ':', '*', '?', '"', '<', '>', '|')

@Composable
fun CreateFolderDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var folderName by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun validate(): Boolean {
        val trimmed = folderName.trim()
        if (trimmed.isEmpty()) {
            errorMessage = "Folder name cannot be empty"
            return false
        }
        if (ILLEGAL_CHARS.any { trimmed.contains(it) }) {
            errorMessage = "Name contains invalid characters (/ \\ : * ? \" < > |)"
            return false
        }
        errorMessage = null
        return true
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("create_folder_dialog"),
        shape = RoundedCornerShape(RadiusL),
        containerColor = SepFolTheme.colors.surface,
        icon = {
            Icon(
                imageVector = Icons.Rounded.CreateNewFolder,
                contentDescription = "Create Folder",
                tint = SepFolTheme.colors.primary,
                modifier = Modifier.padding(top = SpacingS)
            )
        },
        title = {
            Text(
                text = "New Folder",
                color = SepFolTheme.colors.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Enter a name for the new folder:",
                    color = SepFolTheme.colors.textMuted,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(SpacingM))
                OutlinedTextField(
                    value = folderName,
                    onValueChange = {
                        folderName = it
                        if (errorMessage != null) validate()
                    },
                    placeholder = { Text("e.g., Biology Notes", color = SepFolTheme.colors.textMuted) },
                    singleLine = true,
                    isError = errorMessage != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("folder_name_input"),
                    shape = RoundedCornerShape(RadiusM),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SepFolTheme.colors.primary,
                        unfocusedBorderColor = SepFolTheme.colors.glassBorder,
                        focusedTextColor = SepFolTheme.colors.textPrimary,
                        unfocusedTextColor = SepFolTheme.colors.textPrimary,
                        cursorColor = SepFolTheme.colors.primary
                    )
                )
                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(SpacingXS))
                    Text(
                        text = errorMessage ?: "",
                        color = Color(0xFFF43F5E),
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (validate()) {
                        onConfirm(folderName.trim())
                    }
                },
                shape = RoundedCornerShape(RadiusM),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SepFolTheme.colors.primary,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("confirm_create_folder_btn")
            ) {
                Text("Create Folder")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(RadiusM),
                modifier = Modifier.testTag("cancel_create_folder_btn")
            ) {
                Text("Cancel", color = SepFolTheme.colors.textMuted)
            }
        }
    )
}
