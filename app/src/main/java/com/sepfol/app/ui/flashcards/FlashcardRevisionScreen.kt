package com.sepfol.app.ui.flashcards

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sepfol.app.domain.model.MasteryFilter
import com.sepfol.app.ui.components.GlassCard
import com.sepfol.app.ui.flashcards.components.Flashcard3DStage
import com.sepfol.app.ui.flashcards.revision.CardJumpGridModal
import com.sepfol.app.ui.flashcards.revision.CardManagerModal
import com.sepfol.app.ui.flashcards.revision.SpeechSynthesisHelper
import com.sepfol.app.ui.flashcards.revision.rememberSpeechSynthesizer
import com.sepfol.app.ui.flashcards.theme.getDeckPalette
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingL
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXL
import com.sepfol.app.ui.theme.SpacingXS
import com.sepfol.app.ui.viewmodel.FlashcardRevisionSideEffect
import com.sepfol.app.ui.viewmodel.FlashcardRevisionViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardRevisionScreen(
    viewModel: FlashcardRevisionViewModel,
    deckId: String,
    initialTagFilter: String? = null,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val speechSynthesizer = rememberSpeechSynthesizer()

    var confettiParties by remember { mutableStateOf<List<Party>>(emptyList()) }

    // Initialize deck and tag filter
    LaunchedEffect(deckId) {
        viewModel.loadDeck(deckId)
        if (initialTagFilter != null) {
            viewModel.onSetActiveTagFilter(initialTagFilter)
        }
    }

    // Haptic feedback helper
    val triggerHaptic: (Boolean) -> Unit = { isSuccess ->
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    if (isSuccess) {
                        vibrator.vibrate(
                            VibrationEffect.createWaveform(
                                longArrayOf(0, 30, 60, 45),
                                intArrayOf(0, 180, 0, 255),
                                -1
                            )
                        )
                    } else {
                        vibrator.vibrate(VibrationEffect.createOneShot(20, VibrationEffect.DEFAULT_AMPLITUDE))
                    }
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(if (isSuccess) 80 else 20)
                }
            }
        } catch (_: Exception) {}
    }

    // Side Effect Collector
    LaunchedEffect(viewModel) {
        viewModel.sideEffect.collectLatest { effect ->
            when (effect) {
                is FlashcardRevisionSideEffect.HapticFlip -> {
                    triggerHaptic(false)
                }
                is FlashcardRevisionSideEffect.HapticSuccess -> {
                    triggerHaptic(true)
                }
                is FlashcardRevisionSideEffect.ConfettiBurst -> {
                    confettiParties = listOf(
                        Party(
                            speed = 10f,
                            maxSpeed = 35f,
                            damping = 0.9f,
                            spread = 360,
                            colors = listOf(0xFF10B981.toInt(), 0xFF6366F1.toInt(), 0xFFF59E0B.toInt(), 0xFFEC4899.toInt()),
                            emitter = Emitter(duration = 150, TimeUnit.MILLISECONDS).max(80),
                            position = Position.Relative(0.5, 0.4)
                        )
                    )
                }
                is FlashcardRevisionSideEffect.SpeakText -> {
                    speechSynthesizer.speak(effect.text) {
                        viewModel.setSpeakingState(false)
                    }
                }
                is FlashcardRevisionSideEffect.StopSpeaking -> {
                    speechSynthesizer.stop()
                }
                is FlashcardRevisionSideEffect.ShowSnackbar -> {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(effect.message)
                    }
                }
            }
        }
    }

    // Hardware back navigation
    BackHandler {
        speechSynthesizer.stop()
        onBack()
    }

    val palette = remember(uiState.deck?.paletteIndex) {
        getDeckPalette(uiState.deck?.paletteIndex ?: 0)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SepFolTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("flashcard_revision_screen")
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                // TOP BAR: Study Session Controls
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SpacingM, vertical = SpacingS)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left: Back button
                        IconButton(
                            onClick = {
                                speechSynthesizer.stop()
                                onBack()
                            },
                            modifier = Modifier.testTag("revision_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to Decks",
                                tint = SepFolTheme.colors.textPrimary
                            )
                        }

                        // Center: Deck Title & Monospace Pagination
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = uiState.deck?.name ?: "Study Session",
                                color = SepFolTheme.colors.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val totalInQueue = uiState.activeQueue.size
                            val currentPos = if (totalInQueue > 0) uiState.currentIndex + 1 else 0
                            Text(
                                text = "CARD $currentPos OF $totalInQueue",
                                color = palette.primaryColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.sp
                            )
                        }

                        // Right: Actions Row (Shuffle, Audio/TTS, Card Manager, Jump Grid)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Shuffle Toggle
                            IconButton(
                                onClick = { viewModel.onToggleShuffle() },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (uiState.isShuffled) palette.primaryColor.copy(alpha = 0.20f) else Color.Transparent)
                                    .testTag("revision_shuffle_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = "Toggle Shuffle",
                                    tint = if (uiState.isShuffled) palette.primaryColor else SepFolTheme.colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // Speech Audio Toggle
                            IconButton(
                                onClick = {
                                    if (uiState.isSpeaking) viewModel.onStopSpeaking()
                                    else viewModel.onSpeakCurrentCard()
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (uiState.isSpeaking) Color(0xFF10B981).copy(alpha = 0.20f) else Color.Transparent)
                                    .testTag("revision_tts_btn")
                            ) {
                                Icon(
                                    imageVector = if (uiState.isSpeaking) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                    contentDescription = "Read Aloud",
                                    tint = if (uiState.isSpeaking) Color(0xFF10B981) else SepFolTheme.colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // Jump Grid Matrix
                            IconButton(
                                onClick = { viewModel.setJumpModalOpen(true) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("revision_jump_grid_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Numbers,
                                    contentDescription = "Jump to Card",
                                    tint = SepFolTheme.colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // Card Manager Table
                            IconButton(
                                onClick = { viewModel.setCardManagerOpen(true) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("revision_card_manager_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TableChart,
                                    contentDescription = "Card Manager Table",
                                    tint = SepFolTheme.colors.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(SpacingXS))

                    // Queue Progress Bar
                    val totalCards = uiState.rawCards.size
                    val masteredCount = uiState.rawCards.count { it.isMastered }
                    val progress = if (totalCards > 0) masteredCount.toFloat() / totalCards.toFloat() else 0f
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(SepFolTheme.dimensions.radiusFull)),
                        color = Color(0xFF10B981),
                        trackColor = SepFolTheme.colors.glassBorder
                    )

                    Spacer(modifier = Modifier.height(SpacingS))

                    // Filter Strip: 3 Segments & Active Tag Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(SpacingXS)) {
                            FilterChip(
                                selected = uiState.masteryFilter == MasteryFilter.ALL,
                                onClick = { viewModel.onSetMasteryFilter(MasteryFilter.ALL) },
                                label = { Text("All (${uiState.rawCards.size})", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.primaryColor,
                                    selectedLabelColor = Color.White
                                )
                            )
                            FilterChip(
                                selected = uiState.masteryFilter == MasteryFilter.UNMASTERED,
                                onClick = { viewModel.onSetMasteryFilter(MasteryFilter.UNMASTERED) },
                                label = { Text("Pending (${uiState.rawCards.count { !it.isMastered }})", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFF59E0B),
                                    selectedLabelColor = Color.White
                                )
                            )
                            FilterChip(
                                selected = uiState.masteryFilter == MasteryFilter.MASTERED,
                                onClick = { viewModel.onSetMasteryFilter(MasteryFilter.MASTERED) },
                                label = { Text("Mastered ($masteredCount)", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF10B981),
                                    selectedLabelColor = Color.White
                                )
                            )
                        }

                        // Sticky Tag Filter Pill if active
                        if (uiState.activeTagFilter != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(SepFolTheme.dimensions.radiusFull))
                                    .background(palette.primaryColor.copy(alpha = 0.18f))
                                    .border(1.dp, palette.primaryColor.copy(alpha = 0.5f), RoundedCornerShape(SepFolTheme.dimensions.radiusFull))
                                    .clickable { viewModel.onSetActiveTagFilter(null) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "⚡ #${uiState.activeTagFilter}",
                                    color = palette.primaryColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear Tag Filter",
                                    tint = palette.primaryColor,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                // BOTTOM STUDY ACTION DOCK
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SepFolTheme.colors.surface.copy(alpha = 0.95f),
                    shadowElevation = 12.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = SpacingL, vertical = SpacingM),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Previous Card Button
                        IconButton(
                            onClick = { viewModel.onPreviousCard() },
                            enabled = uiState.currentIndex > 0,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SepFolTheme.colors.glassFill)
                                .testTag("revision_prev_card_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Previous Card",
                                tint = if (uiState.currentIndex > 0) SepFolTheme.colors.textPrimary else SepFolTheme.colors.textMuted
                            )
                        }

                        // Flip Card Center Pill (Primary CTA)
                        Button(
                            onClick = { viewModel.onFlipCard() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (uiState.isFlipped) Color(0xFF10B981) else palette.primaryColor
                            ),
                            shape = RoundedCornerShape(SepFolTheme.dimensions.radiusFull),
                            modifier = Modifier
                                .height(48.dp)
                                .weight(1f)
                                .padding(horizontal = SpacingM)
                                .testTag("revision_flip_cta_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flip,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(SpacingS))
                            Text(
                                text = if (uiState.isFlipped) "Show Question" else "Reveal Answer",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        // Mastered Action Button (CheckCircle)
                        val currentCard = uiState.currentCard
                        val isCardMastered = currentCard?.isMastered == true
                        IconButton(
                            onClick = { viewModel.onToggleMastery() },
                            enabled = currentCard != null,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isCardMastered) Color(0xFF10B981).copy(alpha = 0.20f)
                                    else SepFolTheme.colors.glassFill
                                )
                                .border(
                                    width = if (isCardMastered) 1.5.dp else 1.dp,
                                    color = if (isCardMastered) Color(0xFF10B981) else SepFolTheme.colors.glassBorder,
                                    shape = CircleShape
                                )
                                .testTag("revision_toggle_mastery_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Mark Mastered",
                                tint = if (isCardMastered) Color(0xFF10B981) else SepFolTheme.colors.textSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(SpacingXS))

                        // Next Card Button
                        IconButton(
                            onClick = { viewModel.onNextCard() },
                            enabled = uiState.currentIndex < uiState.activeQueue.size - 1,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SepFolTheme.colors.glassFill)
                                .testTag("revision_next_card_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Next Card",
                                tint = if (uiState.currentIndex < uiState.activeQueue.size - 1) SepFolTheme.colors.textPrimary else SepFolTheme.colors.textMuted
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                when {
                    uiState.isLoading -> {
                        CircularProgressIndicator(color = palette.primaryColor)
                    }
                    uiState.activeQueue.isEmpty() -> {
                        // Empty / Finished Queue State
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .testTag("revision_empty_queue_card"),
                            contentPadding = SpacingXL
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF10B981).copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color(0xFF10B981),
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(SpacingM))
                                Text(
                                    text = if (uiState.masteryFilter == MasteryFilter.UNMASTERED) "All Cards Mastered!" else "No Cards in Queue",
                                    style = SepFolTheme.typography.h2,
                                    color = SepFolTheme.colors.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(SpacingS))
                                Text(
                                    text = if (uiState.masteryFilter == MasteryFilter.UNMASTERED)
                                        "Outstanding work! You've mastered all pending cards in this queue."
                                    else
                                        "No flashcards match the current filter. Try selecting 'All Cards' or adding new cards.",
                                    style = SepFolTheme.typography.bodyRegular,
                                    color = SepFolTheme.colors.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(SpacingL))
                                Row(horizontalArrangement = Arrangement.spacedBy(SpacingM)) {
                                    Button(
                                        onClick = { viewModel.onSetMasteryFilter(MasteryFilter.ALL) },
                                        colors = ButtonDefaults.buttonColors(containerColor = palette.primaryColor),
                                        shape = RoundedCornerShape(RadiusM)
                                    ) {
                                        Text("View All Cards", color = Color.White)
                                    }
                                    Button(
                                        onClick = { viewModel.setCardManagerOpen(true) },
                                        colors = ButtonDefaults.buttonColors(containerColor = SepFolTheme.colors.glassFill),
                                        shape = RoundedCornerShape(RadiusM)
                                    ) {
                                        Text("Add Cards", color = SepFolTheme.colors.textPrimary)
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        val card = uiState.currentCard
                        if (card != null) {
                            Flashcard3DStage(
                                card = card,
                                paletteIndex = uiState.deck?.paletteIndex ?: 0,
                                isFlipped = uiState.isFlipped,
                                onFlip = { viewModel.onFlipCard() },
                                onRemoveTag = { tag ->
                                    viewModel.onUpdateCard(card.copy(tags = card.tags - tag))
                                }
                            )
                        }
                    }
                }
            }
        }

        // Konfetti Celebration Particles
        if (confettiParties.isNotEmpty()) {
            KonfettiView(
                modifier = Modifier.fillMaxSize(),
                parties = confettiParties
            )
        }

        // Card Jump Matrix Grid Modal
        if (uiState.isJumpModalOpen) {
            CardJumpGridModal(
                cards = uiState.activeQueue,
                currentIndex = uiState.currentIndex,
                onSelectCard = { index ->
                    viewModel.onJumpToCard(index)
                },
                onDismiss = { viewModel.setJumpModalOpen(false) }
            )
        }

        // Card Manager Table Modal
        if (uiState.isCardManagerOpen) {
            CardManagerModal(
                cards = uiState.rawCards,
                selectedCardIds = uiState.managerSelectedCardIds,
                searchQuery = uiState.managerSearchQuery,
                onSearch = { viewModel.onSearchManager(it) },
                onToggleCardSelection = { viewModel.onToggleCardSelectionInManager(it) },
                onSelectAllCards = { viewModel.onSelectAllCardsInManager(it) },
                onClearSelection = { viewModel.onClearCardSelectionInManager() },
                onAddCard = { q, a, tags -> viewModel.onAddCard(q, a, tags) },
                onUpdateCard = { viewModel.onUpdateCard(it) },
                onDeleteCards = { viewModel.onDeleteCards(it) },
                onToggleMastery = { card ->
                    viewModel.onUpdateCard(card.copy(isMastered = !card.isMastered))
                },
                onDismiss = { viewModel.setCardManagerOpen(false) }
            )
        }
    }
}
