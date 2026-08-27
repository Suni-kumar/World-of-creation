package com.sepfol.app.ui.flashcards.revision

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.domain.model.FlashCard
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CardManagerModal(
    cards: List<FlashCard>,
    selectedCardIds: Set<String>,
    searchQuery: String,
    onSearch: (String) -> Unit,
    onToggleCardSelection: (String) -> Unit,
    onSelectAllCards: (List<String>) -> Unit,
    onClearSelection: () -> Unit,
    onAddCard: (question: String, answer: String, tags: List<String>) -> Unit,
    onUpdateCard: (FlashCard) -> Unit,
    onDeleteCards: (Set<String>) -> Unit,
    onToggleMastery: (FlashCard) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isAddingNewCard by remember { mutableStateOf(false) }
    var newQuestion by remember { mutableStateOf("") }
    var newAnswer by remember { mutableStateOf("") }
    var newTagsInput by remember { mutableStateOf("") }

    var editingCard by remember { mutableStateOf<FlashCard?>(null) }
    var editQuestion by remember { mutableStateOf("") }
    var editAnswer by remember { mutableStateOf("") }
    var editTagsInput by remember { mutableStateOf("") }

    var isBulkTagDialogOpen by remember { mutableStateOf(false) }
    var bulkTagInput by remember { mutableStateOf("") }

    var isDeleteConfirmOpen by remember { mutableStateOf(false) }

    val filteredCards = remember(cards, searchQuery) {
        if (searchQuery.isBlank()) cards
        else {
            val query = searchQuery.trim().lowercase()
            cards.filter {
                it.question.lowercase().contains(query) ||
                it.answer.lowercase().contains(query) ||
                it.tags.any { t -> t.lowercase().contains(query) }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SepFolTheme.colors.surface,
        shape = RoundedCornerShape(topStart = RadiusL, topEnd = RadiusL),
        modifier = Modifier
            .fillMaxSize()
            .testTag("card_manager_modal")
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SpacingL, vertical = SpacingS)
                ) {
                    // Header Title Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(SepFolTheme.colors.primary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TableChart,
                                    contentDescription = null,
                                    tint = SepFolTheme.colors.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(SpacingS))
                            Column {
                                Text(
                                    text = "Card Manager",
                                    color = SepFolTheme.colors.textPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${filteredCards.size} Cards in Deck",
                                    color = SepFolTheme.colors.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_card_manager_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = SepFolTheme.colors.textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(SpacingS))

                    // Search and Action Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearch,
                            placeholder = { Text("Filter cards...", color = SepFolTheme.colors.textMuted, fontSize = 12.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = SepFolTheme.colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("manager_search_input"),
                            shape = RoundedCornerShape(RadiusM),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SepFolTheme.colors.primary,
                                unfocusedBorderColor = SepFolTheme.colors.glassBorder,
                                focusedTextColor = SepFolTheme.colors.textPrimary,
                                unfocusedTextColor = SepFolTheme.colors.textPrimary
                            )
                        )

                        Spacer(modifier = Modifier.width(SpacingS))

                        Button(
                            onClick = { isAddingNewCard = !isAddingNewCard },
                            colors = ButtonDefaults.buttonColors(containerColor = SepFolTheme.colors.primary),
                            shape = RoundedCornerShape(RadiusM),
                            modifier = Modifier.testTag("toggle_add_card_form_btn")
                        ) {
                            Icon(
                                imageVector = if (isAddingNewCard) Icons.Rounded.Close else Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isAddingNewCard) "Cancel" else "Add Card", fontSize = 12.sp)
                        }
                    }

                    // Batch Selection Toolbar (if cards selected)
                    if (selectedCardIds.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(SpacingS))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = SepFolTheme.colors.primary.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(RadiusM)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = SpacingM, vertical = SpacingXS),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${selectedCardIds.size} Selected",
                                        color = SepFolTheme.colors.primary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(SpacingS))
                                    TextButton(onClick = { onSelectAllCards(filteredCards.map { it.id }) }) {
                                        Text("Select All", fontSize = 11.sp, color = SepFolTheme.colors.primary)
                                    }
                                    TextButton(onClick = onClearSelection) {
                                        Text("Clear", fontSize = 11.sp, color = SepFolTheme.colors.textSecondary)
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { isBulkTagDialogOpen = true },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalOffer,
                                            contentDescription = "Bulk Tag",
                                            tint = SepFolTheme.colors.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { isDeleteConfirmOpen = true },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Delete Selected",
                                            tint = Color(0xFFEF4444),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(horizontal = SpacingL, vertical = SpacingS),
                verticalArrangement = Arrangement.spacedBy(SpacingS)
            ) {
                // Add Card Collapsible Form
                if (isAddingNewCard) {
                    item {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("add_card_form_card"),
                            borderColor = SepFolTheme.colors.primary.copy(alpha = 0.5f),
                            contentPadding = SpacingM
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Create New Card",
                                    color = SepFolTheme.colors.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(SpacingS))
                                OutlinedTextField(
                                    value = newQuestion,
                                    onValueChange = { newQuestion = it },
                                    label = { Text("Question / Concept") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(RadiusM)
                                )
                                Spacer(modifier = Modifier.height(SpacingS))
                                OutlinedTextField(
                                    value = newAnswer,
                                    onValueChange = { newAnswer = it },
                                    label = { Text("Answer / Explanation") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(RadiusM)
                                )
                                Spacer(modifier = Modifier.height(SpacingS))
                                OutlinedTextField(
                                    value = newTagsInput,
                                    onValueChange = { newTagsInput = it },
                                    label = { Text("Tags (comma separated, e.g. formulas, exam)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(RadiusM)
                                )
                                Spacer(modifier = Modifier.height(SpacingM))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Button(
                                        onClick = {
                                            if (newQuestion.isNotBlank() && newAnswer.isNotBlank()) {
                                                val tags = newTagsInput
                                                    .split(",")
                                                    .map { it.trim().removePrefix("#") }
                                                    .filter { it.isNotBlank() }
                                                onAddCard(newQuestion.trim(), newAnswer.trim(), tags)
                                                newQuestion = ""
                                                newAnswer = ""
                                                newTagsInput = ""
                                                isAddingNewCard = false
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SepFolTheme.colors.primary),
                                        shape = RoundedCornerShape(RadiusM),
                                        modifier = Modifier.testTag("submit_new_card_btn")
                                    ) {
                                        Text("Save Card", color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }

                // Card List Items
                items(filteredCards, key = { it.id }) { card ->
                    val isSelected = selectedCardIds.contains(card.id)
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("manager_card_row_${card.id}"),
                        backgroundColor = if (isSelected) SepFolTheme.colors.primary.copy(alpha = 0.10f) else SepFolTheme.colors.glassFill,
                        borderColor = if (isSelected) SepFolTheme.colors.primary else SepFolTheme.colors.glassBorder,
                        contentPadding = SpacingM
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = { onToggleCardSelection(card.id) },
                                        colors = CheckboxDefaults.colors(checkedColor = SepFolTheme.colors.primary)
                                    )
                                    Spacer(modifier = Modifier.width(SpacingXS))
                                    Text(
                                        text = card.question,
                                        color = SepFolTheme.colors.textPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Mastery Toggle
                                    IconButton(
                                        onClick = { onToggleMastery(card) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Toggle Mastery",
                                            tint = if (card.isMastered) Color(0xFF10B981) else SepFolTheme.colors.textMuted,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    // Edit Card Button
                                    IconButton(
                                        onClick = {
                                            editingCard = card
                                            editQuestion = card.question
                                            editAnswer = card.answer
                                            editTagsInput = card.tags.joinToString(", ")
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Edit Card",
                                            tint = SepFolTheme.colors.textSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(SpacingXS))

                            Text(
                                text = card.answer,
                                color = SepFolTheme.colors.textSecondary,
                                fontSize = 12.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(start = 36.dp)
                            )

                            if (card.tags.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(SpacingS))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(start = 36.dp)
                                ) {
                                    card.tags.forEach { tag ->
                                        TagPill(tag = tag)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(60.dp))
                }
            }
        }
    }

    // Edit Card Dialog
    val cardBeingEdited = editingCard
    if (cardBeingEdited != null) {
        AlertDialog(
            onDismissRequest = { editingCard = null },
            modifier = Modifier.testTag("edit_card_dialog"),
            containerColor = SepFolTheme.colors.surface,
            shape = RoundedCornerShape(RadiusL),
            title = {
                Text("Edit Flashcard", color = SepFolTheme.colors.textPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = editQuestion,
                        onValueChange = { editQuestion = it },
                        label = { Text("Question") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(RadiusM)
                    )
                    Spacer(modifier = Modifier.height(SpacingS))
                    OutlinedTextField(
                        value = editAnswer,
                        onValueChange = { editAnswer = it },
                        label = { Text("Answer") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(RadiusM)
                    )
                    Spacer(modifier = Modifier.height(SpacingS))
                    OutlinedTextField(
                        value = editTagsInput,
                        onValueChange = { editTagsInput = it },
                        label = { Text("Tags (comma separated)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(RadiusM)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val tags = editTagsInput
                            .split(",")
                            .map { it.trim().removePrefix("#") }
                            .filter { it.isNotBlank() }
                        onUpdateCard(
                            cardBeingEdited.copy(
                                question = editQuestion.trim(),
                                answer = editAnswer.trim(),
                                tags = tags
                            )
                        )
                        editingCard = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SepFolTheme.colors.primary),
                    shape = RoundedCornerShape(RadiusM)
                ) {
                    Text("Save Changes", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingCard = null }) {
                    Text("Cancel", color = SepFolTheme.colors.textSecondary)
                }
            }
        )
    }

    // Bulk Add Tag Dialog
    if (isBulkTagDialogOpen) {
        AlertDialog(
            onDismissRequest = { isBulkTagDialogOpen = false },
            containerColor = SepFolTheme.colors.surface,
            shape = RoundedCornerShape(RadiusL),
            title = { Text("Add Tag to Selected Cards", color = SepFolTheme.colors.textPrimary) },
            text = {
                OutlinedTextField(
                    value = bulkTagInput,
                    onValueChange = { bulkTagInput = it },
                    placeholder = { Text("e.g. Exam2026") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(RadiusM)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanTag = bulkTagInput.trim().removePrefix("#")
                        if (cleanTag.isNotBlank()) {
                            cards.filter { selectedCardIds.contains(it.id) }.forEach { card ->
                                if (!card.tags.contains(cleanTag)) {
                                    onUpdateCard(card.copy(tags = card.tags + cleanTag))
                                }
                            }
                            isBulkTagDialogOpen = false
                            bulkTagInput = ""
                            onClearSelection()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SepFolTheme.colors.primary),
                    shape = RoundedCornerShape(RadiusM)
                ) {
                    Text("Apply Tag", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { isBulkTagDialogOpen = false }) {
                    Text("Cancel", color = SepFolTheme.colors.textSecondary)
                }
            }
        )
    }

    // Batch Delete Confirmation
    if (isDeleteConfirmOpen) {
        AlertDialog(
            onDismissRequest = { isDeleteConfirmOpen = false },
            containerColor = SepFolTheme.colors.surface,
            shape = RoundedCornerShape(RadiusL),
            title = { Text("Delete ${selectedCardIds.size} Card(s)?", color = SepFolTheme.colors.textPrimary) },
            text = { Text("This will permanently remove the selected cards from the deck.", color = SepFolTheme.colors.textSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        isDeleteConfirmOpen = false
                        onDeleteCards(selectedCardIds)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(RadiusM)
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { isDeleteConfirmOpen = false }) {
                    Text("Cancel", color = SepFolTheme.colors.textSecondary)
                }
            }
        )
    }
}
