package com.sepfol.app.ui.flashcards

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sepfol.app.domain.model.DeckSortBy
import com.sepfol.app.domain.model.FlashDeck
import com.sepfol.app.ui.components.GlassCard
import com.sepfol.app.ui.components.TagPill
import com.sepfol.app.ui.flashcards.components.DeckCard
import com.sepfol.app.ui.flashcards.components.DeckCardSkeleton
import com.sepfol.app.ui.flashcards.dialogs.AiFlashcardGeneratorDialog
import com.sepfol.app.ui.flashcards.dialogs.CreateDeckDialog
import com.sepfol.app.ui.flashcards.dialogs.DeckActionBottomSheet
import com.sepfol.app.ui.flashcards.dialogs.RenameDeckDialog
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.RadiusS
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingL
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXL
import com.sepfol.app.ui.theme.SpacingXS
import com.sepfol.app.ui.theme.SpacingXXS
import com.sepfol.app.ui.viewmodel.FlashcardDashboardSideEffect
import com.sepfol.app.ui.viewmodel.FlashcardsDashboardViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardsScreen(
    viewModel: FlashcardsDashboardViewModel,
    apiKey: String = "",
    onNavigateToStudy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val isDark = SepFolTheme.colors.isDark

    var isSortMenuOpen by remember { mutableStateOf(false) }
    var isOverflowMenuOpen by remember { mutableStateOf(false) }
    var isBatchDeleteConfirmOpen by remember { mutableStateOf(false) }

    // JSON Deck File Picker for Import
    val jsonPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                try {
                    val content = context.contentResolver.openInputStream(uri)?.use { stream ->
                        stream.bufferedReader().readText()
                    }
                    if (!content.isNullOrBlank()) {
                        viewModel.onImportDeck(content)
                    }
                } catch (e: Exception) {
                    snackbarHostState.showSnackbar("Failed to read JSON: ${e.localizedMessage}")
                }
            }
        }
    }

    // Side Effect Collector
    LaunchedEffect(Unit) {
        viewModel.sideEffect.collect { effect ->
            when (effect) {
                is FlashcardDashboardSideEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(
                        message = effect.message,
                        duration = SnackbarDuration.Short
                    )
                }
                is FlashcardDashboardSideEffect.DeckExported -> {
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, effect.jsonString)
                        putExtra(Intent.EXTRA_TITLE, "Export: ${effect.deckName}")
                        type = "application/json"
                    }
                    val shareIntent = Intent.createChooser(sendIntent, "Export ${effect.deckName}")
                    context.startActivity(shareIntent)
                }
                is FlashcardDashboardSideEffect.NavigateToStudy -> {
                    onNavigateToStudy(effect.deckId)
                }
                is FlashcardDashboardSideEffect.TriggerHaptic -> {
                    // haptics
                }
            }
        }
    }

    val isSelectionMode = uiState.selectedDeckIds.isNotEmpty()

    // Unique tags across all decks
    val allUniqueTags = remember(uiState.rawDecks) {
        uiState.rawDecks.flatMap { it.cards.flatMap { c -> c.tags } }
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .map { if (it.startsWith("#")) it else "#$it" }
            .distinct()
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("flashcards_screen"),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Header / Batch Toolbar
            if (isSelectionMode) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.onClearDeckSelection() },
                                modifier = Modifier.testTag("batch_clear_deck_selection_btn")
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear Selection")
                            }
                            Spacer(modifier = Modifier.width(SpacingXS))
                            Text(
                                text = "${uiState.selectedDeckIds.size} Selected",
                                color = SepFolTheme.colors.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.onSelectAllDecks() },
                                modifier = Modifier.testTag("batch_select_all_decks_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SelectAll,
                                    contentDescription = "Select All",
                                    tint = SepFolTheme.colors.primary
                                )
                            }

                            IconButton(
                                onClick = { isBatchDeleteConfirmOpen = true },
                                modifier = Modifier.testTag("batch_delete_decks_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Delete Selected",
                                    tint = Color(0xFFEF4444)
                                )
                            }
                        }
                    }
                }
            } else {
                // Standard Flashcards Workspace Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SpacingM, vertical = SpacingS)
                ) {
                    // Top App & Brand Row with Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(SepFolTheme.colors.primary)
                                )
                                Spacer(modifier = Modifier.width(SpacingXS))
                                Text(
                                    text = "SepFol Flashcards",
                                    color = SepFolTheme.colors.textPrimary,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = "Spaced Repetition & Weak Area Radar",
                                color = SepFolTheme.colors.textSecondary,
                                fontSize = 11.sp
                            )
                        }

                        // Action Bar: AI Gen, + New Deck, Overflow Menu
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(SpacingXS)
                        ) {
                            // AI Flashcard Gen Button
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(SepFolTheme.dimensions.radiusFull))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF6366F1), Color(0xFFA855F7))
                                        )
                                    )
                                    .clickable { viewModel.setAiDeckOpen(true) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("action_ai_gen_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "AI Gen",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // + New Deck Button
                            Button(
                                onClick = { viewModel.setCreateDeckOpen(true) },
                                modifier = Modifier
                                    .height(32.dp)
                                    .testTag("action_new_deck_btn"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SepFolTheme.colors.primary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(SepFolTheme.dimensions.radiusFull),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "Deck",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Overflow Menu for JSON Import
                            Box {
                                IconButton(
                                    onClick = { isOverflowMenuOpen = true },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("flashcards_overflow_menu_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MoreVert,
                                        contentDescription = "More Options",
                                        tint = SepFolTheme.colors.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                DropdownMenu(
                                    expanded = isOverflowMenuOpen,
                                    onDismissRequest = { isOverflowMenuOpen = false }
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Rounded.FileDownload,
                                                    contentDescription = null,
                                                    tint = SepFolTheme.colors.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(SpacingS))
                                                Text("Import Deck (.json)")
                                            }
                                        },
                                        onClick = {
                                            isOverflowMenuOpen = false
                                            jsonPickerLauncher.launch("application/json")
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(SpacingS))

                    // Secondary Tools Row: Tag Matrix Modal CTA & Tag Hub Modal CTA
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(SpacingS)
                    ) {
                        // Tag Matrix (Weak Area Radar) Button
                        val weakCount = uiState.tagAnalytics.weakTagsCount
                        GlassCard(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_tag_matrix_btn"),
                            backgroundColor = if (weakCount > 0) {
                                if (isDark) Color(0x1DEF4444) else Color(0x14EF4444)
                            } else {
                                SepFolTheme.colors.glassFill
                            },
                            borderColor = if (weakCount > 0) Color(0xFFEF4444).copy(alpha = 0.5f) else SepFolTheme.colors.glassBorder,
                            contentPadding = SpacingS,
                            onClick = { viewModel.setTagAnalyticsOpen(true) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.TrackChanges,
                                        contentDescription = null,
                                        tint = if (weakCount > 0) Color(0xFFEF4444) else SepFolTheme.colors.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(SpacingXS))
                                    Text(
                                        text = "Tag Matrix",
                                        color = SepFolTheme.colors.textPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                if (weakCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(SepFolTheme.dimensions.radiusFull))
                                            .background(Color(0xFFEF4444))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "$weakCount Weak",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "${uiState.tagAnalytics.totalUniqueTags} Tags",
                                        color = SepFolTheme.colors.textMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        // Tags Hub Manager Button
                        GlassCard(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_tag_hub_btn"),
                            contentPadding = SpacingS,
                            onClick = { viewModel.setTagHubOpen(true) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalOffer,
                                        contentDescription = null,
                                        tint = SepFolTheme.colors.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(SpacingXS))
                                    Text(
                                        text = "Tag Hub",
                                        color = SepFolTheme.colors.textPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = "Manage",
                                    color = SepFolTheme.colors.primary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(SpacingS))

                    // Search & Sort Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = { viewModel.onSearch(it) },
                            placeholder = {
                                Text(
                                    text = "Search decks, questions, answers, #tags...",
                                    color = SepFolTheme.colors.textMuted,
                                    fontSize = 12.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = SepFolTheme.colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.onSearch("") }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear",
                                            tint = SepFolTheme.colors.textSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("flashcards_search_input"),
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

                        Spacer(modifier = Modifier.width(SpacingS))

                        // Sort Menu Dropdown Button
                        Box {
                            IconButton(
                                onClick = { isSortMenuOpen = true },
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(RadiusM))
                                    .background(SepFolTheme.colors.glassFill)
                                    .testTag("decks_sort_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Sort,
                                    contentDescription = "Sort Decks",
                                    tint = SepFolTheme.colors.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = isSortMenuOpen,
                                onDismissRequest = { isSortMenuOpen = false }
                            ) {
                                DeckSortBy.values().forEach { sortOption ->
                                    val isSelected = uiState.sortBy == sortOption
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = when (sortOption) {
                                                    DeckSortBy.RECENT -> "Recently Studied / Created"
                                                    DeckSortBy.NAME -> "Alphabetical (A-Z)"
                                                    DeckSortBy.MASTERY -> "Highest Mastery %"
                                                    DeckSortBy.CARD_COUNT -> "Most Cards"
                                                },
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) SepFolTheme.colors.primary else SepFolTheme.colors.textPrimary
                                            )
                                        },
                                        onClick = {
                                            viewModel.onSetSort(sortOption)
                                            isSortMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Horizontal Tag Filter Strip
                    if (allUniqueTags.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(SpacingS))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(SpacingXS),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // All Pill
                            val isAllSelected = uiState.selectedTagFilter == null
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(SepFolTheme.dimensions.radiusFull))
                                    .background(
                                        if (isAllSelected) SepFolTheme.colors.primary else SepFolTheme.colors.glassFill
                                    )
                                    .clickable { viewModel.onSelectTagFilter(null) }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .testTag("tag_filter_all")
                            ) {
                                Text(
                                    text = "#All (${uiState.rawDecks.size})",
                                    color = if (isAllSelected) Color.White else SepFolTheme.colors.textSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isAllSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }

                            allUniqueTags.forEach { tag ->
                                TagPill(
                                    tag = tag,
                                    isSelected = uiState.selectedTagFilter == tag,
                                    onTagClick = { viewModel.onSelectTagFilter(tag) }
                                )
                            }
                        }
                    }
                }
            }

            // Main Decks Viewport
            if (uiState.isLoading) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 160.dp),
                    contentPadding = PaddingValues(SpacingM),
                    horizontalArrangement = Arrangement.spacedBy(SpacingM),
                    verticalArrangement = Arrangement.spacedBy(SpacingM),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(6) {
                        DeckCardSkeleton()
                    }
                }
            } else if (uiState.decks.isEmpty()) {
                // Empty State
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(SpacingL),
                    contentAlignment = Alignment.Center
                ) {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("flashcards_empty_state"),
                        contentPadding = SpacingXL
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(SepFolTheme.colors.primary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Style,
                                    contentDescription = null,
                                    tint = SepFolTheme.colors.primary,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(SpacingM))

                            Text(
                                text = if (uiState.searchQuery.isNotBlank() || uiState.selectedTagFilter != null) {
                                    "No Decks Match Your Filters"
                                } else {
                                    "No Flashcard Decks Found"
                                },
                                color = SepFolTheme.colors.textPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(SpacingXS))

                            Text(
                                text = "Create manual cards or synthesize high-yield recall decks from notes using Gemini AI.",
                                color = SepFolTheme.colors.textSecondary,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(SpacingL))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(SpacingM)
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.setCreateDeckOpen(true) },
                                    shape = RoundedCornerShape(RadiusM),
                                    modifier = Modifier.testTag("empty_state_create_deck_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Create Deck")
                                }

                                Button(
                                    onClick = { viewModel.setAiDeckOpen(true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SepFolTheme.colors.primary),
                                    shape = RoundedCornerShape(RadiusM),
                                    modifier = Modifier.testTag("empty_state_ai_gen_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("✨ AI Gen")
                                }
                            }
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 160.dp),
                    contentPadding = PaddingValues(SpacingM),
                    horizontalArrangement = Arrangement.spacedBy(SpacingM),
                    verticalArrangement = Arrangement.spacedBy(SpacingM),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("flashcards_decks_grid")
                ) {
                    items(uiState.decks, key = { it.id }) { deck ->
                        DeckCard(
                            deck = deck,
                            isSelected = uiState.selectedDeckIds.contains(deck.id),
                            isSelectionMode = isSelectionMode,
                            onNavigateToStudy = { onNavigateToStudy(it) },
                            onToggleSelect = { viewModel.onToggleDeckSelection(it) },
                            onActionMenuClick = { viewModel.setDeckActionMenuOpen(true, it) }
                        )
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }

    // Modal: Create Deck Dialog
    if (uiState.isCreateDeckOpen) {
        CreateDeckDialog(
            onDismiss = { viewModel.setCreateDeckOpen(false) },
            onCreateDeck = { name, paletteIndex ->
                viewModel.onCreateDeck(name, paletteIndex)
            }
        )
    }

    // Modal: Rename Deck Dialog
    val targetDeck = uiState.targetDeckForAction
    if (uiState.isRenameDeckOpen && targetDeck != null) {
        RenameDeckDialog(
            deck = targetDeck,
            onDismiss = { viewModel.setRenameDeckOpen(false) },
            onRenameDeck = { deckId, newName ->
                viewModel.onRenameDeck(deckId, newName)
            }
        )
    }

    // Modal: Deck Action Bottom Sheet
    if (uiState.isDeckActionMenuOpen && targetDeck != null) {
        DeckActionBottomSheet(
            deck = targetDeck,
            onDismiss = { viewModel.setDeckActionMenuOpen(false) },
            onRename = { viewModel.setRenameDeckOpen(true, it) },
            onDuplicate = { viewModel.onDuplicateDeck(it.id) },
            onResetMastery = { viewModel.onResetMastery(it.id) },
            onExportJson = { viewModel.onExportDeck(it.id) },
            onDelete = { viewModel.onDeleteSingleDeck(it) }
        )
    }

    // Modal: Tag Analytics (Weak Area Radar) Modal
    if (uiState.isTagAnalyticsOpen) {
        TagAnalyticsModal(
            tagAnalytics = uiState.tagAnalytics,
            onDismiss = { viewModel.setTagAnalyticsOpen(false) },
            onPracticeTag = { tag ->
                viewModel.setTagAnalyticsOpen(false)
                viewModel.onSelectTagFilter(tag)
                // If there's a deck with this tag, navigate to first matching deck
                val targetDeckForTag = uiState.rawDecks.find { d -> d.cards.any { c -> c.tags.any { it.equals(tag, ignoreCase = true) } } }
                if (targetDeckForTag != null) {
                    onNavigateToStudy(targetDeckForTag.id)
                }
            },
            onDrillWeakTags = { weakTags ->
                viewModel.setTagAnalyticsOpen(false)
                val firstWeakTag = weakTags.firstOrNull()
                if (firstWeakTag != null) {
                    viewModel.onSelectTagFilter(firstWeakTag)
                    val targetDeckForWeak = uiState.rawDecks.find { d -> d.cards.any { c -> c.tags.any { it.equals(firstWeakTag, ignoreCase = true) } } }
                    if (targetDeckForWeak != null) {
                        onNavigateToStudy(targetDeckForWeak.id)
                    }
                }
            }
        )
    }

    // Modal: Tag Hub Modal
    if (uiState.isTagHubOpen) {
        TagHubModal(
            tagStats = uiState.tagAnalytics.tagStats,
            onDismiss = { viewModel.setTagHubOpen(false) },
            onRenameTag = { oldTag, newTag ->
                viewModel.onRenameGlobalTag(oldTag, newTag)
            },
            onDeleteTag = { tag ->
                viewModel.onDeleteGlobalTag(tag)
            }
        )
    }

    // Modal: AI Flashcard Generator Dialog
    if (uiState.isAiDeckOpen) {
        AiFlashcardGeneratorDialog(
            apiKey = apiKey,
            onDismiss = { viewModel.setAiDeckOpen(false) },
            onSaveDeck = { deckTitle, paletteIndex, generatedDrafts ->
                val cardTriples = generatedDrafts.map {
                    Triple(it.question, it.answer, it.tags)
                }
                viewModel.onCreateDeckWithCards(
                    name = deckTitle,
                    paletteIndex = paletteIndex,
                    cards = cardTriples
                )
            }
        )
    }

    // Batch Delete Confirmation Dialog
    if (isBatchDeleteConfirmOpen) {
        AlertDialog(
            onDismissRequest = { isBatchDeleteConfirmOpen = false },
            modifier = Modifier.testTag("batch_delete_decks_dialog"),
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
                    text = "Delete ${uiState.selectedDeckIds.size} Deck(s)?",
                    color = SepFolTheme.colors.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "This will permanently delete all selected decks and their flashcards from your vault.",
                    color = SepFolTheme.colors.textSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        isBatchDeleteConfirmOpen = false
                        viewModel.onDeleteSelectedDecks()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(RadiusM),
                    modifier = Modifier.testTag("confirm_batch_delete_decks_btn")
                ) {
                    Text("Delete Decks", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { isBatchDeleteConfirmOpen = false }) {
                    Text("Cancel", color = SepFolTheme.colors.textSecondary)
                }
            }
        )
    }
}
