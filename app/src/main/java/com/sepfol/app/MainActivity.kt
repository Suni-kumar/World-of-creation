package com.sepfol.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sepfol.app.data.db.SepFolDatabase
import com.sepfol.app.data.preferences.AppPreferencesRepository
import com.sepfol.app.data.preferences.LiquidColor
import com.sepfol.app.data.preferences.SepFolTheme as ThemeEnum
import com.sepfol.app.data.preferences.ThemeMode
import com.sepfol.app.data.preferences.WorkspaceType
import com.sepfol.app.data.repository.BadgeRepositoryImpl
import com.sepfol.app.data.repository.FlashcardRepositoryImpl
import com.sepfol.app.data.repository.PdfAnnotationRepositoryImpl
import com.sepfol.app.data.repository.VaultRepositoryImpl
import com.sepfol.app.domain.model.CustomBadge
import com.sepfol.app.domain.model.TimerMode
import com.sepfol.app.domain.model.VaultItem
import com.sepfol.app.domain.repository.BadgeRepository
import com.sepfol.app.domain.repository.FlashcardRepository
import com.sepfol.app.domain.repository.PdfAnnotationRepository
import com.sepfol.app.domain.repository.VaultRepository
import com.sepfol.app.ui.components.FloatingTimerWidget
import com.sepfol.app.ui.components.GlassCard
import com.sepfol.app.ui.components.WorkspaceDock
import com.sepfol.app.ui.flashcards.FlashcardRevisionScreen
import com.sepfol.app.ui.flashcards.FlashcardsScreen
import com.sepfol.app.ui.folder.FolderScreen
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingL
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXL
import com.sepfol.app.ui.theme.SpacingXS
import com.sepfol.app.ui.viewer.InternalImageViewerScreen
import com.sepfol.app.ui.viewer.InternalPdfViewerScreen
import com.sepfol.app.ui.viewer.MarkdownNoteViewerScreen
import com.sepfol.app.ui.viewmodel.FlashcardRevisionViewModel
import com.sepfol.app.ui.viewmodel.FlashcardsDashboardViewModel
import com.sepfol.app.ui.viewmodel.FolderViewModel
import com.sepfol.app.ui.viewmodel.InternalPdfViewerViewModel
import com.sepfol.app.ui.viewmodel.MainAppViewModel
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {

    private lateinit var database: SepFolDatabase
    private lateinit var prefsRepo: AppPreferencesRepository
    private lateinit var vaultRepo: VaultRepository
    private lateinit var flashcardRepo: FlashcardRepository
    private lateinit var badgeRepo: BadgeRepository
    private lateinit var pdfRepo: PdfAnnotationRepository

    private lateinit var mainAppViewModel: MainAppViewModel
    private lateinit var folderViewModel: FolderViewModel
    private lateinit var flashcardsViewModel: FlashcardsDashboardViewModel
    private lateinit var flashcardRevisionViewModel: FlashcardRevisionViewModel
    private lateinit var pdfViewerViewModel: InternalPdfViewerViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        database = SepFolDatabase.getInstance(this)
        prefsRepo = AppPreferencesRepository(this)
        vaultRepo = VaultRepositoryImpl(database.vaultDao())
        flashcardRepo = FlashcardRepositoryImpl(database.flashcardDao())
        badgeRepo = BadgeRepositoryImpl(database.badgeDao())
        pdfRepo = PdfAnnotationRepositoryImpl(database.pdfDao())

        mainAppViewModel = MainAppViewModel(prefsRepo)
        folderViewModel = FolderViewModel(vaultRepo)
        flashcardsViewModel = FlashcardsDashboardViewModel(flashcardRepo)
        flashcardRevisionViewModel = FlashcardRevisionViewModel(flashcardRepo)
        pdfViewerViewModel = InternalPdfViewerViewModel(vaultRepo, pdfRepo)

        setContent {
            val mainState by mainAppViewModel.uiState.collectAsStateWithLifecycle()
            val customBadges by badgeRepo.getAllBadges().collectAsStateWithLifecycle(initialValue = emptyList())

            SepFolTheme(
                theme = mainState.currentTheme,
                liquidColor = mainState.liquidGlassColor,
                themeMode = mainState.themeMode
            ) {
                MainContainerScreen(
                    mainViewModel = mainAppViewModel,
                    folderViewModel = folderViewModel,
                    flashcardsViewModel = flashcardsViewModel,
                    revisionViewModel = flashcardRevisionViewModel,
                    pdfViewerViewModel = pdfViewerViewModel,
                    vaultRepo = vaultRepo,
                    badges = customBadges
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainerScreen(
    mainViewModel: MainAppViewModel,
    folderViewModel: FolderViewModel,
    flashcardsViewModel: FlashcardsDashboardViewModel,
    revisionViewModel: FlashcardRevisionViewModel,
    pdfViewerViewModel: InternalPdfViewerViewModel,
    vaultRepo: VaultRepository,
    badges: List<CustomBadge>
) {
    val mainState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeViewerFile by remember { mutableStateOf<VaultItem?>(null) }
    var activeStudyDeckId by remember { mutableStateOf<String?>(null) }
    var activeStudyTagFilter by remember { mutableStateOf<String?>(null) }
    var isSettingsOpen by remember { mutableStateOf(false) }
    var isFloatingTimerVisible by remember { mutableStateOf(false) }

    // Back handling for active screens
    BackHandler(enabled = activeViewerFile != null || activeStudyDeckId != null) {
        if (activeViewerFile != null) {
            activeViewerFile = null
        } else if (activeStudyDeckId != null) {
            activeStudyDeckId = null
            activeStudyTagFilter = null
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(SepFolTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("main_container_screen"),
        containerColor = SepFolTheme.colors.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (activeViewerFile == null && activeStudyDeckId == null) {
                // Top Global Bar: App Identity, Live Study Focus Timer Pill, and Design Settings Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SpacingM, vertical = SpacingS),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { isSettingsOpen = true }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(SepFolTheme.colors.liquidGlow)
                        )
                        Spacer(modifier = Modifier.width(SpacingS))
                        Text(
                            text = "SepFol OS",
                            style = SepFolTheme.typography.displayBold,
                            color = SepFolTheme.colors.textPrimary,
                            fontSize = 18.sp
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(SpacingS)
                    ) {
                        // Study Timer Pill
                        val minutes = mainState.timerElapsedSeconds / 60
                        val seconds = mainState.timerElapsedSeconds % 60
                        val timeStr = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(SepFolTheme.dimensions.radiusFull))
                                .background(
                                    if (mainState.isTimerRunning) SepFolTheme.colors.primary.copy(alpha = 0.20f)
                                    else SepFolTheme.colors.glassFill
                                )
                                .clickable {
                                    isFloatingTimerVisible = !isFloatingTimerVisible
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("study_timer_pill"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (mainState.isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Toggle Timer",
                                    tint = if (mainState.isTimerRunning) SepFolTheme.colors.primary else SepFolTheme.colors.textSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = timeStr,
                                    color = if (mainState.isTimerRunning) SepFolTheme.colors.primary else SepFolTheme.colors.textSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Theme & Settings Palette Button
                        IconButton(
                            onClick = { isSettingsOpen = true },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("open_settings_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = "Theme & Settings",
                                tint = SepFolTheme.colors.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (activeViewerFile == null && activeStudyDeckId == null) {
                WorkspaceDock(
                    activeWorkspace = mainState.activeWorkspace,
                    onSelectWorkspace = { mainViewModel.setActiveWorkspace(it) }
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val currentFile = activeViewerFile
            val currentStudyDeckId = activeStudyDeckId

            when {
                currentFile != null -> {
                    // Active In-App File Viewers
                    val lowerName = currentFile.name.lowercase()
                    when {
                        lowerName.endsWith(".md") || currentFile.mimeType.contains("markdown") || currentFile.mimeType.contains("text") -> {
                            MarkdownNoteViewerScreen(
                                item = currentFile,
                                onClose = { activeViewerFile = null },
                                onSave = { newContent ->
                                    coroutineScope.launch {
                                        vaultRepo.createMarkdownNote(
                                            title = currentFile.name,
                                            content = newContent,
                                            parentId = currentFile.parentId
                                        )
                                        activeViewerFile = null
                                    }
                                }
                            )
                        }
                        lowerName.endsWith(".pdf") || currentFile.mimeType.contains("pdf") -> {
                            InternalPdfViewerScreen(
                                vaultItem = currentFile,
                                viewModel = pdfViewerViewModel,
                                onClose = { activeViewerFile = null }
                            )
                        }
                        lowerName.endsWith(".png") || lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || currentFile.mimeType.contains("image") -> {
                            InternalImageViewerScreen(
                                item = currentFile,
                                onClose = { activeViewerFile = null }
                            )
                        }
                        else -> {
                            MarkdownNoteViewerScreen(
                                item = currentFile,
                                onClose = { activeViewerFile = null },
                                onSave = { activeViewerFile = null }
                            )
                        }
                    }
                }
                currentStudyDeckId != null -> {
                    // Active Recall 3D Study Engine Screen
                    FlashcardRevisionScreen(
                        viewModel = revisionViewModel,
                        deckId = currentStudyDeckId,
                        initialTagFilter = activeStudyTagFilter,
                        onBack = {
                            activeStudyDeckId = null
                            activeStudyTagFilter = null
                        }
                    )
                }
                else -> {
                    // Root Workspace Switcher
                    Crossfade(
                        targetState = mainState.activeWorkspace,
                        label = "workspace_crossfade"
                    ) { workspace ->
                        when (workspace) {
                            WorkspaceType.FILES -> {
                                FolderScreen(
                                    viewModel = folderViewModel,
                                    badges = badges,
                                    onOpenFile = { fileItem ->
                                        activeViewerFile = fileItem
                                    }
                                )
                            }
                            WorkspaceType.FLASHCARDS -> {
                                FlashcardsScreen(
                                    viewModel = flashcardsViewModel,
                                    apiKey = mainState.geminiApiKey,
                                    onNavigateToStudy = { deckId ->
                                        activeStudyDeckId = deckId
                                        activeStudyTagFilter = null
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Floating Study Focus Timer Widget
            if (isFloatingTimerVisible) {
                FloatingTimerWidget(
                    isTimerRunning = mainState.isTimerRunning,
                    elapsedSeconds = mainState.timerElapsedSeconds,
                    timerMode = mainState.timerMode,
                    targetSeconds = mainState.timerTargetSeconds,
                    onToggleTimer = { mainViewModel.toggleTimer() },
                    onResetTimer = { mainViewModel.resetTimer() },
                    onSetMode = { mainViewModel.setTimerMode(it) },
                    onClose = { isFloatingTimerVisible = false },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 80.dp, end = SpacingM)
                )
            }
        }
    }

    // Design System Customizer & Settings Bottom Sheet
    if (isSettingsOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var tempApiKey by remember { mutableStateOf(mainState.geminiApiKey) }

        ModalBottomSheet(
            onDismissRequest = { isSettingsOpen = false },
            sheetState = sheetState,
            containerColor = SepFolTheme.colors.surface,
            shape = RoundedCornerShape(topStart = RadiusL, topEnd = RadiusL)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SpacingL)
                    .padding(bottom = SpacingXL)
            ) {
                Text(
                    text = "SepFol Settings & Theming",
                    style = SepFolTheme.typography.h2,
                    color = SepFolTheme.colors.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(SpacingM))

                // Gemini API Key Input
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = SpacingM
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = null,
                                tint = SepFolTheme.colors.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(SpacingS))
                            Text(
                                text = "Gemini AI API Key",
                                color = SepFolTheme.colors.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(SpacingXS))
                        Text(
                            text = "Used for AI Flashcard generation and synthesis from notes.",
                            color = SepFolTheme.colors.textSecondary,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(SpacingS))
                        OutlinedTextField(
                            value = tempApiKey,
                            onValueChange = { tempApiKey = it },
                            placeholder = { Text("AIzaSy...", color = SepFolTheme.colors.textMuted) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_api_key_input"),
                            shape = RoundedCornerShape(RadiusM),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SepFolTheme.colors.primary,
                                unfocusedBorderColor = SepFolTheme.colors.glassBorder,
                                focusedTextColor = SepFolTheme.colors.textPrimary,
                                unfocusedTextColor = SepFolTheme.colors.textPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(SpacingS))
                        Button(
                            onClick = { mainViewModel.setGeminiApiKey(tempApiKey) },
                            colors = ButtonDefaults.buttonColors(containerColor = SepFolTheme.colors.primary),
                            shape = RoundedCornerShape(RadiusM),
                            modifier = Modifier
                                .align(Alignment.End)
                                .testTag("save_api_key_btn")
                        ) {
                            Text("Save Key", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(SpacingM))

                // Theme Mode (Dark / Light)
                Text(
                    text = "Theme Mode",
                    color = SepFolTheme.colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(SpacingXS))
                Row(horizontalArrangement = Arrangement.spacedBy(SpacingS)) {
                    ThemeMode.values().forEach { mode ->
                        FilterChip(
                            selected = mainState.themeMode == mode,
                            onClick = { mainViewModel.setThemeMode(mode) },
                            label = { Text(mode.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SepFolTheme.colors.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(SpacingM))

                // Theme Palettes
                Text(
                    text = "Primary Color Palette",
                    color = SepFolTheme.colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(SpacingXS))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(SpacingS)) {
                    items(ThemeEnum.values()) { themeOption ->
                        FilterChip(
                            selected = mainState.currentTheme == themeOption,
                            onClick = { mainViewModel.setTheme(themeOption) },
                            label = { Text(themeOption.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SepFolTheme.colors.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(SpacingM))

                // Liquid Glow Accent
                Text(
                    text = "Liquid Glow Accent",
                    color = SepFolTheme.colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(SpacingXS))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(SpacingS)) {
                    items(LiquidColor.values()) { colorOption ->
                        FilterChip(
                            selected = mainState.liquidGlassColor == colorOption,
                            onClick = { mainViewModel.setLiquidGlassColor(colorOption) },
                            label = { Text(colorOption.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SepFolTheme.colors.liquidGlow,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }
    }
}
