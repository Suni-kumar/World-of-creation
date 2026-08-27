package com.sepfol.app.ui.folder

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sepfol.app.domain.model.CustomBadge
import com.sepfol.app.domain.model.FolderBreadcrumb
import com.sepfol.app.domain.model.SortBy
import com.sepfol.app.domain.model.SortOrder
import com.sepfol.app.domain.model.VaultItem
import com.sepfol.app.domain.model.ViewLayout
import com.sepfol.app.ui.components.GlassCard
import com.sepfol.app.ui.folder.components.FileItemCard
import com.sepfol.app.ui.folder.components.FolderEmptyState
import com.sepfol.app.ui.folder.components.FolderItemCard
import com.sepfol.app.ui.folder.components.FolderLoadingSkeleton
import com.sepfol.app.ui.folder.dialogs.BadgeSelectorModal
import com.sepfol.app.ui.folder.dialogs.CreateFolderDialog
import com.sepfol.app.ui.folder.dialogs.CreateMarkdownNoteDialog
import com.sepfol.app.ui.folder.dialogs.FileActionBottomSheet
import com.sepfol.app.ui.folder.dialogs.RenameDialog
import com.sepfol.app.ui.folder.dialogs.TagEditorModal
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingL
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXL
import com.sepfol.app.ui.theme.SpacingXS
import com.sepfol.app.ui.viewmodel.FolderUiSideEffect
import com.sepfol.app.ui.viewmodel.FolderViewModel
import com.sepfol.app.util.FileIngestionUtil
import kotlinx.coroutines.launch

@Composable
fun FolderScreen(
    viewModel: FolderViewModel,
    badges: List<CustomBadge>,
    onOpenFile: (VaultItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var isSearchExpanded by remember { mutableStateOf(false) }
    var isSortMenuOpen by remember { mutableStateOf(false) }
    var isFabMenuExpanded by remember { mutableStateOf(false) }
    var isBatchDeleteConfirmOpen by remember { mutableStateOf(false) }
    var singleItemToDelete by remember { mutableStateOf<VaultItem?>(null) }

    // File picker launcher for native document / media ingestion
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            coroutineScope.launch {
                var importedCount = 0
                for (uri in uris) {
                    val info = FileIngestionUtil.processUri(context, uri)
                    if (info != null) {
                        viewModel.onImportFile(
                            name = info.name,
                            mimeType = info.mimeType,
                            sizeBytes = info.sizeBytes,
                            base64Content = info.base64Content
                        )
                        importedCount++
                    }
                }
                if (importedCount > 0) {
                    snackbarHostState.showSnackbar("Successfully imported $importedCount file(s)")
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.sideEffect.collect { effect ->
            when (effect) {
                is FolderUiSideEffect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(
                        message = effect.message,
                        duration = SnackbarDuration.Short
                    )
                }
                is FolderUiSideEffect.OpenViewer -> {
                    onOpenFile(effect.item)
                }
                is FolderUiSideEffect.TriggerHaptic -> {
                    // haptics
                }
            }
        }
    }

    val isSelectionMode = uiState.selectedItemIds.isNotEmpty()
    val folders = remember(uiState.items) { uiState.items.filter { it.isDirectory } }
    val files = remember(uiState.items) { uiState.items.filter { !it.isDirectory } }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("folder_screen"),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Color.Transparent,
        floatingActionButton = {
            if (!isSelectionMode) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(SpacingM)
                ) {
                    AnimatedVisibility(
                        visible = isFabMenuExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(SpacingS)
                        ) {
                            // Quick Action: Import Files
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.End
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(RadiusM),
                                    color = SepFolTheme.colors.surface,
                                    shadowElevation = 4.dp
                                ) {
                                    Text(
                                        text = "Import Files",
                                        color = SepFolTheme.colors.textPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = SpacingM, vertical = SpacingXS)
                                    )
                                }
                                Spacer(modifier = Modifier.width(SpacingS))
                                SmallFloatingActionButton(
                                    onClick = {
                                        isFabMenuExpanded = false
                                        filePickerLauncher.launch(arrayOf("*/*"))
                                    },
                                    containerColor = SepFolTheme.colors.surface,
                                    contentColor = Color(0xFF10B981),
                                    modifier = Modifier.testTag("fab_import_files")
                                ) {
                                    Icon(Icons.Rounded.UploadFile, contentDescription = "Import Files")
                                }
                            }

                            // Quick Action: Create Markdown Note
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.End
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(RadiusM),
                                    color = SepFolTheme.colors.surface,
                                    shadowElevation = 4.dp
                                ) {
                                    Text(
                                        text = "New Note",
                                        color = SepFolTheme.colors.textPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = SpacingM, vertical = SpacingXS)
                                    )
                                }
                                Spacer(modifier = Modifier.width(SpacingS))
                                SmallFloatingActionButton(
                                    onClick = {
                                        isFabMenuExpanded = false
                                        viewModel.setCreateNoteOpen(true)
                                    },
                                    containerColor = SepFolTheme.colors.surface,
                                    contentColor = Color(0xFFA855F7),
                                    modifier = Modifier.testTag("fab_create_note")
                                ) {
                                    Icon(Icons.Rounded.EditNote, contentDescription = "New Note")
                                }
                            }

                            // Quick Action: Create Folder
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.End
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(RadiusM),
                                    color = SepFolTheme.colors.surface,
                                    shadowElevation = 4.dp
                                ) {
                                    Text(
                                        text = "New Folder",
                                        color = SepFolTheme.colors.textPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = SpacingM, vertical = SpacingXS)
                                    )
                                }
                                Spacer(modifier = Modifier.width(SpacingS))
                                SmallFloatingActionButton(
                                    onClick = {
                                        isFabMenuExpanded = false
                                        viewModel.setCreateFolderOpen(true)
                                    },
                                    containerColor = SepFolTheme.colors.surface,
                                    contentColor = Color(0xFF38BDF8),
                                    modifier = Modifier.testTag("fab_create_folder")
                                ) {
                                    Icon(Icons.Rounded.CreateNewFolder, contentDescription = "New Folder")
                                }
                            }
                        }
                    }

                    FloatingActionButton(
                        onClick = { isFabMenuExpanded = !isFabMenuExpanded },
                        containerColor = SepFolTheme.colors.primary,
                        contentColor = Color.White,
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                        shape = CircleShape,
                        modifier = Modifier.testTag("folder_main_fab")
                    ) {
                        Icon(
                            imageVector = if (isFabMenuExpanded) Icons.Rounded.Close else Icons.Rounded.Add,
                            contentDescription = "Quick Actions",
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Header / Breadcrumb / Selection Toolbar
            if (isSelectionMode) {
                // Batch action toolbar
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
                                onClick = { viewModel.onClearSelection() },
                                modifier = Modifier.testTag("batch_clear_selection_btn")
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear Selection")
                            }
                            Spacer(modifier = Modifier.width(SpacingXS))
                            Text(
                                text = "${uiState.selectedItemIds.size} Selected",
                                color = SepFolTheme.colors.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.onSelectAll() },
                                modifier = Modifier.testTag("batch_select_all_btn")
                            ) {
                                Icon(Icons.Rounded.SelectAll, contentDescription = "Select All", tint = SepFolTheme.colors.primary)
                            }

                            IconButton(
                                onClick = { isBatchDeleteConfirmOpen = true },
                                modifier = Modifier.testTag("batch_delete_btn")
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Batch Delete", tint = Color(0xFFF43F5E))
                            }
                        }
                    }
                }
            } else {
                // Standard Top Bar with Breadcrumbs & Actions
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SpacingM, vertical = SpacingS)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Breadcrumb Trail
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (uiState.folderPath.size > 1) {
                                IconButton(
                                    onClick = { viewModel.onNavigateUp() },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("navigate_up_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Navigate Up",
                                        tint = SepFolTheme.colors.textPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(SpacingXS))
                            }

                            uiState.folderPath.forEachIndexed { index, crumb ->
                                val isLast = index == uiState.folderPath.lastIndex
                                Text(
                                    text = crumb.name,
                                    color = if (isLast) SepFolTheme.colors.textPrimary else SepFolTheme.colors.textMuted,
                                    fontSize = 15.sp,
                                    fontWeight = if (isLast) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier
                                        .testTag("breadcrumb_${crumb.id ?: "root"}")
                                        .clip(RoundedCornerShape(RadiusM))
                                        .clickable { viewModel.onNavigateToBreadcrumb(crumb) }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                )

                                if (!isLast) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = SepFolTheme.colors.textMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        // Action Icons: Search, Sort, Layout
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(SpacingXS)
                        ) {
                            IconButton(
                                onClick = { isSearchExpanded = !isSearchExpanded },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("toggle_search_btn")
                            ) {
                                Icon(
                                    imageVector = if (isSearchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                                    contentDescription = "Search",
                                    tint = SepFolTheme.colors.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Sort Menu
                            Box {
                                IconButton(
                                    onClick = { isSortMenuOpen = true },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("sort_menu_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Sort,
                                        contentDescription = "Sort",
                                        tint = SepFolTheme.colors.textPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                DropdownMenu(
                                    expanded = isSortMenuOpen,
                                    onDismissRequest = { isSortMenuOpen = false }
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Name")
                                                if (uiState.sortBy == SortBy.NAME) {
                                                    Icon(
                                                        imageVector = if (uiState.sortOrder == SortOrder.ASC) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp),
                                                        tint = SepFolTheme.colors.primary
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            viewModel.onSetSort(SortBy.NAME)
                                            isSortMenuOpen = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Date Modified")
                                                if (uiState.sortBy == SortBy.DATE) {
                                                    Icon(
                                                        imageVector = if (uiState.sortOrder == SortOrder.ASC) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp),
                                                        tint = SepFolTheme.colors.primary
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            viewModel.onSetSort(SortBy.DATE)
                                            isSortMenuOpen = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Size")
                                                if (uiState.sortBy == SortBy.SIZE) {
                                                    Icon(
                                                        imageVector = if (uiState.sortOrder == SortOrder.ASC) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp),
                                                        tint = SepFolTheme.colors.primary
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            viewModel.onSetSort(SortBy.SIZE)
                                            isSortMenuOpen = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Type")
                                                if (uiState.sortBy == SortBy.TYPE) {
                                                    Icon(
                                                        imageVector = if (uiState.sortOrder == SortOrder.ASC) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp),
                                                        tint = SepFolTheme.colors.primary
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            viewModel.onSetSort(SortBy.TYPE)
                                            isSortMenuOpen = false
                                        }
                                    )
                                }
                            }

                            // Layout Mode Switch (Grid <-> List)
                            IconButton(
                                onClick = {
                                    val nextLayout = if (uiState.viewLayout == ViewLayout.GRID) ViewLayout.LIST else ViewLayout.GRID
                                    viewModel.onSetViewLayout(nextLayout)
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("toggle_layout_btn")
                            ) {
                                Icon(
                                    imageVector = if (uiState.viewLayout == ViewLayout.GRID) Icons.Rounded.ViewList else Icons.Rounded.GridView,
                                    contentDescription = "Toggle Layout",
                                    tint = SepFolTheme.colors.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Expandable Search Input
                    AnimatedVisibility(
                        visible = isSearchExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = { viewModel.onSearch(it) },
                            placeholder = { Text("Search files, folders, or #tags...", color = SepFolTheme.colors.textMuted) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = SepFolTheme.colors.textMuted)
                            },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.onSearch("") }) {
                                        Icon(Icons.Rounded.Clear, contentDescription = "Clear Search", tint = SepFolTheme.colors.textMuted)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(RadiusM),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SepFolTheme.colors.primary,
                                unfocusedBorderColor = SepFolTheme.colors.glassBorder,
                                focusedTextColor = SepFolTheme.colors.textPrimary,
                                unfocusedTextColor = SepFolTheme.colors.textPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = SpacingS)
                                .testTag("vault_search_input")
                        )
                    }
                }
            }

            // Main Content Area
            if (uiState.isLoading) {
                FolderLoadingSkeleton(isGrid = uiState.viewLayout == ViewLayout.GRID)
            } else if (uiState.items.isEmpty()) {
                FolderEmptyState(
                    onUploadClick = { filePickerLauncher.launch(arrayOf("*/*")) },
                    onCreateNoteClick = { viewModel.setCreateNoteOpen(true) },
                    modifier = Modifier.padding(top = SpacingXL)
                )
            } else {
                Crossfade(targetState = uiState.viewLayout, label = "layout_crossfade") { layout ->
                    if (layout == ViewLayout.GRID) {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 150.dp),
                            contentPadding = PaddingValues(SpacingM),
                            horizontalArrangement = Arrangement.spacedBy(SpacingM),
                            verticalArrangement = Arrangement.spacedBy(SpacingM),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("folder_grid_view")
                        ) {
                            if (folders.isNotEmpty()) {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    Text(
                                        text = "Folders (${folders.size})",
                                        color = SepFolTheme.colors.textMuted,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(vertical = SpacingXS)
                                    )
                                }

                                items(folders, key = { it.id }) { folder ->
                                    val badge = badges.firstOrNull { it.id == folder.badgeId }
                                    FolderItemCard(
                                        folder = folder,
                                        isSelected = uiState.selectedItemIds.contains(folder.id),
                                        isSelectionMode = isSelectionMode,
                                        badge = badge,
                                        isGrid = true,
                                        onNavigate = { viewModel.onNavigateToFolder(it) },
                                        onToggleSelect = { viewModel.onToggleSelection(it) },
                                        onOpenActionMenu = { viewModel.setActionMenuOpen(true, it) }
                                    )
                                }
                            }

                            if (files.isNotEmpty()) {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    Text(
                                        text = "Files (${files.size})",
                                        color = SepFolTheme.colors.textMuted,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(top = SpacingM, bottom = SpacingXS)
                                    )
                                }

                                items(files, key = { it.id }) { file ->
                                    val badge = badges.firstOrNull { it.id == file.badgeId }
                                    FileItemCard(
                                        item = file,
                                        isSelected = uiState.selectedItemIds.contains(file.id),
                                        isSelectionMode = isSelectionMode,
                                        badge = badge,
                                        isGrid = true,
                                        onOpenFile = { onOpenFile(it) },
                                        onToggleSelect = { viewModel.onToggleSelection(it) },
                                        onOpenActionMenu = { viewModel.setActionMenuOpen(true, it) },
                                        onTagClick = { viewModel.onSetFilterTag(it) }
                                    )
                                }
                            }

                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Spacer(modifier = Modifier.height(80.dp))
                            }
                        }
                    } else {
                        // List Layout
                        LazyColumn(
                            contentPadding = PaddingValues(SpacingM),
                            verticalArrangement = Arrangement.spacedBy(SpacingS),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("folder_list_view")
                        ) {
                            if (folders.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Folders (${folders.size})",
                                        color = SepFolTheme.colors.textMuted,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(vertical = SpacingXS)
                                    )
                                }

                                items(folders, key = { it.id }) { folder ->
                                    val badge = badges.firstOrNull { it.id == folder.badgeId }
                                    FolderItemCard(
                                        folder = folder,
                                        isSelected = uiState.selectedItemIds.contains(folder.id),
                                        isSelectionMode = isSelectionMode,
                                        badge = badge,
                                        isGrid = false,
                                        onNavigate = { viewModel.onNavigateToFolder(it) },
                                        onToggleSelect = { viewModel.onToggleSelection(it) },
                                        onOpenActionMenu = { viewModel.setActionMenuOpen(true, it) }
                                    )
                                }
                            }

                            if (files.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Files (${files.size})",
                                        color = SepFolTheme.colors.textMuted,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(top = SpacingM, bottom = SpacingXS)
                                    )
                                }

                                items(files, key = { it.id }) { file ->
                                    val badge = badges.firstOrNull { it.id == file.badgeId }
                                    FileItemCard(
                                        item = file,
                                        isSelected = uiState.selectedItemIds.contains(file.id),
                                        isSelectionMode = isSelectionMode,
                                        badge = badge,
                                        isGrid = false,
                                        onOpenFile = { onOpenFile(it) },
                                        onToggleSelect = { viewModel.onToggleSelection(it) },
                                        onOpenActionMenu = { viewModel.setActionMenuOpen(true, it) },
                                        onTagClick = { viewModel.onSetFilterTag(it) }
                                    )
                                }
                            }

                            item {
                                Spacer(modifier = Modifier.height(80.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal: Create Folder Dialog
    if (uiState.isCreateFolderOpen) {
        CreateFolderDialog(
            onDismiss = { viewModel.setCreateFolderOpen(false) },
            onConfirm = { folderName -> viewModel.onCreateFolder(folderName) }
        )
    }

    // Modal: Create Markdown Note Dialog
    if (uiState.isCreateNoteOpen) {
        CreateMarkdownNoteDialog(
            onDismiss = { viewModel.setCreateNoteOpen(false) },
            onSave = { title, content -> viewModel.onCreateNote(title, content) }
        )
    }

    // Modal: Rename Dialog
    val itemForAction = uiState.itemForAction
    if (uiState.isRenameOpen && itemForAction != null) {
        RenameDialog(
            item = itemForAction,
            onDismiss = { viewModel.setRenameOpen(false) },
            onConfirm = { newName -> viewModel.onRenameItem(itemForAction.id, newName) }
        )
    }

    // Modal: Contextual Action Bottom Sheet
    if (uiState.isActionMenuOpen && itemForAction != null) {
        FileActionBottomSheet(
            item = itemForAction,
            onDismiss = { viewModel.setActionMenuOpen(false) },
            onRename = { viewModel.setRenameOpen(true, itemForAction) },
            onAssignBadge = { viewModel.setBadgeSelectorOpen(true, itemForAction) },
            onEditTags = { viewModel.setTagEditorOpen(true, itemForAction) },
            onShare = {
                val sendIntent: Intent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, "Shared from SepFol Vault: ${itemForAction.name}\n${itemForAction.contentData ?: ""}")
                    type = "text/plain"
                }
                val shareIntent = Intent.createChooser(sendIntent, "Share ${itemForAction.name}")
                context.startActivity(shareIntent)
            },
            onDelete = {
                singleItemToDelete = itemForAction
            }
        )
    }

    // Modal: Badge Selector
    if (uiState.isBadgeSelectorOpen && itemForAction != null) {
        BadgeSelectorModal(
            item = itemForAction,
            badges = badges,
            onDismiss = { viewModel.setBadgeSelectorOpen(false) },
            onSelectBadge = { badgeId -> viewModel.onAssignBadge(badgeId) }
        )
    }

    // Modal: Tag Editor
    if (uiState.isTagEditorOpen && itemForAction != null) {
        TagEditorModal(
            item = itemForAction,
            onDismiss = { viewModel.setTagEditorOpen(false) },
            onSaveTags = { tags -> viewModel.onUpdateTags(tags) }
        )
    }

    // Dialog: Single Item Delete Confirmation
    singleItemToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { singleItemToDelete = null },
            modifier = Modifier.testTag("single_delete_dialog"),
            shape = RoundedCornerShape(RadiusL),
            containerColor = SepFolTheme.colors.surface,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Delete",
                    tint = Color(0xFFF43F5E),
                    modifier = Modifier.padding(top = SpacingS)
                )
            },
            title = {
                Text(
                    text = "Delete ${if (item.isDirectory) "Folder" else "File"}?",
                    color = SepFolTheme.colors.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete '${item.name}'? This action cannot be undone.",
                    color = SepFolTheme.colors.textMuted,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.onDeleteSingleItem(item)
                        singleItemToDelete = null
                    },
                    shape = RoundedCornerShape(RadiusM),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF43F5E),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_single_delete_btn")
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { singleItemToDelete = null },
                    shape = RoundedCornerShape(RadiusM)
                ) {
                    Text("Cancel", color = SepFolTheme.colors.textMuted)
                }
            }
        )
    }

    // Dialog: Batch Delete Confirmation
    if (isBatchDeleteConfirmOpen) {
        AlertDialog(
            onDismissRequest = { isBatchDeleteConfirmOpen = false },
            modifier = Modifier.testTag("batch_delete_dialog"),
            shape = RoundedCornerShape(RadiusL),
            containerColor = SepFolTheme.colors.surface,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Delete",
                    tint = Color(0xFFF43F5E),
                    modifier = Modifier.padding(top = SpacingS)
                )
            },
            title = {
                Text(
                    text = "Delete ${uiState.selectedItemIds.size} Items?",
                    color = SepFolTheme.colors.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to permanently remove the selected items and their sub-contents?",
                    color = SepFolTheme.colors.textMuted,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.onDeleteSelected()
                        isBatchDeleteConfirmOpen = false
                    },
                    shape = RoundedCornerShape(RadiusM),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF43F5E),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_batch_delete_btn")
                ) {
                    Text("Delete Selected")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { isBatchDeleteConfirmOpen = false },
                    shape = RoundedCornerShape(RadiusM)
                ) {
                    Text("Cancel", color = SepFolTheme.colors.textMuted)
                }
            }
        )
    }
}
