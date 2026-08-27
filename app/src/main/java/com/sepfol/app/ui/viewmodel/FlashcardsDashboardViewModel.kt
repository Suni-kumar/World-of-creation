package com.sepfol.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sepfol.app.domain.model.DeckSortBy
import com.sepfol.app.domain.model.FlashDeck
import com.sepfol.app.domain.model.TagAnalyticsResult
import com.sepfol.app.domain.repository.FlashcardRepository
import com.sepfol.app.domain.usecase.CalculateTagAnalyticsUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FlashcardsDashboardUiState(
    val decks: List<FlashDeck> = emptyList(),
    val rawDecks: List<FlashDeck> = emptyList(),
    val searchQuery: String = "",
    val sortBy: DeckSortBy = DeckSortBy.RECENT,
    val selectedTagFilter: String? = null,
    val selectedDeckIds: Set<String> = emptySet(),
    val tagAnalytics: TagAnalyticsResult = TagAnalyticsResult(),
    val isLoading: Boolean = false,
    // Modals
    val isCreateDeckOpen: Boolean = false,
    val isAiDeckOpen: Boolean = false,
    val isRenameDeckOpen: Boolean = false,
    val isDeckActionMenuOpen: Boolean = false,
    val isTagAnalyticsOpen: Boolean = false,
    val isTagHubOpen: Boolean = false,
    val targetDeckForAction: FlashDeck? = null
)

sealed interface FlashcardDashboardSideEffect {
    data class ShowSnackbar(val message: String) : FlashcardDashboardSideEffect
    data class DeckExported(val deckName: String, val jsonString: String) : FlashcardDashboardSideEffect
    data class NavigateToStudy(val deckId: String) : FlashcardDashboardSideEffect
    data object TriggerHaptic : FlashcardDashboardSideEffect
}

class FlashcardsDashboardViewModel(
    private val flashcardRepository: FlashcardRepository,
    private val calculateTagAnalyticsUseCase: CalculateTagAnalyticsUseCase = CalculateTagAnalyticsUseCase()
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _sortBy = MutableStateFlow(DeckSortBy.RECENT)
    private val _selectedTagFilter = MutableStateFlow<String?>(null)
    private val _selectedDeckIds = MutableStateFlow<Set<String>>(emptySet())

    private val _isCreateDeckOpen = MutableStateFlow(false)
    private val _isAiDeckOpen = MutableStateFlow(false)
    private val _isRenameDeckOpen = MutableStateFlow(false)
    private val _isDeckActionMenuOpen = MutableStateFlow(false)
    private val _isTagAnalyticsOpen = MutableStateFlow(false)
    private val _isTagHubOpen = MutableStateFlow(false)
    private val _targetDeckForAction = MutableStateFlow<FlashDeck?>(null)

    private val _sideEffect = Channel<FlashcardDashboardSideEffect>(Channel.BUFFERED)
    val sideEffect: Flow<FlashcardDashboardSideEffect> = _sideEffect.receiveAsFlow()

    private val decksStream = flashcardRepository.getAllDecksWithCards()

    val uiState: StateFlow<FlashcardsDashboardUiState> = combine(
        decksStream,
        _searchQuery,
        _sortBy,
        _selectedTagFilter,
        _selectedDeckIds
    ) { rawDecks, query, sort, tagFilter, selectedIds ->
        val tagAnalytics = calculateTagAnalyticsUseCase(rawDecks)

        val filteredDecks = rawDecks.filter { deck ->
            val matchesQuery = if (query.isBlank()) true else {
                val q = query.trim().lowercase()
                deck.name.lowercase().contains(q) ||
                        deck.cards.any { card ->
                            card.question.lowercase().contains(q) ||
                                    card.answer.lowercase().contains(q) ||
                                    card.tags.any { it.lowercase().contains(q) }
                        }
            }

            val matchesTag = if (tagFilter.isNullOrBlank()) true else {
                val cleanTag = tagFilter.trim().lowercase()
                deck.cards.any { card -> card.tags.any { it.trim().lowercase() == cleanTag } }
            }

            matchesQuery && matchesTag
        }

        val sortedDecks = when (sort) {
            DeckSortBy.RECENT -> filteredDecks.sortedByDescending { it.lastStudiedAt ?: it.createdAt }
            DeckSortBy.NAME -> filteredDecks.sortedBy { it.name.lowercase() }
            DeckSortBy.MASTERY -> filteredDecks.sortedByDescending { it.masteryPercentage }
            DeckSortBy.CARD_COUNT -> filteredDecks.sortedByDescending { it.totalCardsCount }
        }

        FlashcardsDashboardUiState(
            decks = sortedDecks,
            rawDecks = rawDecks,
            searchQuery = query,
            sortBy = sort,
            selectedTagFilter = tagFilter,
            selectedDeckIds = selectedIds,
            tagAnalytics = tagAnalytics,
            isLoading = false,
            isCreateDeckOpen = _isCreateDeckOpen.value,
            isAiDeckOpen = _isAiDeckOpen.value,
            isRenameDeckOpen = _isRenameDeckOpen.value,
            isDeckActionMenuOpen = _isDeckActionMenuOpen.value,
            isTagAnalyticsOpen = _isTagAnalyticsOpen.value,
            isTagHubOpen = _isTagHubOpen.value,
            targetDeckForAction = _targetDeckForAction.value
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FlashcardsDashboardUiState(isLoading = true)
    )

    fun onSearch(query: String) {
        _searchQuery.value = query
    }

    fun onSetSort(sortBy: DeckSortBy) {
        _sortBy.value = sortBy
    }

    fun onSelectTagFilter(tag: String?) {
        _selectedTagFilter.value = if (_selectedTagFilter.value == tag) null else tag
    }

    fun onToggleDeckSelection(deckId: String) {
        _selectedDeckIds.update { set ->
            if (set.contains(deckId)) set - deckId else set + deckId
        }
    }

    fun onSelectAllDecks() {
        _selectedDeckIds.value = uiState.value.decks.map { it.id }.toSet()
    }

    fun onClearDeckSelection() {
        _selectedDeckIds.value = emptySet()
    }

    fun onCreateDeck(name: String, paletteIndex: Int = 0) {
        viewModelScope.launch {
            val result = flashcardRepository.createDeck(name, paletteIndex)
            result.onSuccess { deckId ->
                _isCreateDeckOpen.value = false
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Deck '$name' created"))
            }.onFailure {
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Failed to create deck: ${it.localizedMessage}"))
            }
        }
    }

    fun onCreateDeckWithCards(
        name: String,
        paletteIndex: Int = 0,
        cards: List<Triple<String, String, List<String>>>
    ) {
        viewModelScope.launch {
            val result = flashcardRepository.createDeck(name, paletteIndex)
            result.onSuccess { deckId ->
                for (card in cards) {
                    flashcardRepository.addCardToDeck(
                        deckId = deckId,
                        question = card.first,
                        answer = card.second,
                        tags = card.third
                    )
                }
                _isAiDeckOpen.value = false
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Deck '$name' created with ${cards.size} card(s)"))
            }.onFailure {
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Failed to create deck: ${it.localizedMessage}"))
            }
        }
    }

    fun onRenameDeck(deckId: String, newName: String) {
        viewModelScope.launch {
            val result = flashcardRepository.renameDeck(deckId, newName)
            result.onSuccess {
                _isRenameDeckOpen.value = false
                _targetDeckForAction.value = null
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Deck renamed"))
            }.onFailure {
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Rename failed: ${it.localizedMessage}"))
            }
        }
    }

    fun onDuplicateDeck(deckId: String) {
        viewModelScope.launch {
            val result = flashcardRepository.duplicateDeck(deckId)
            result.onSuccess { newDeckId ->
                _isDeckActionMenuOpen.value = false
                _targetDeckForAction.value = null
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Deck duplicated successfully"))
            }.onFailure {
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Duplicate failed: ${it.localizedMessage}"))
            }
        }
    }

    fun onResetMastery(deckId: String) {
        viewModelScope.launch {
            val result = flashcardRepository.resetDeckMastery(deckId)
            result.onSuccess {
                _isDeckActionMenuOpen.value = false
                _targetDeckForAction.value = null
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Mastery reset for all cards in deck"))
            }.onFailure {
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Reset failed: ${it.localizedMessage}"))
            }
        }
    }

    fun onDeleteSelectedDecks() {
        val selected = _selectedDeckIds.value
        if (selected.isEmpty()) return
        viewModelScope.launch {
            val count = selected.size
            val result = flashcardRepository.deleteDecks(selected)
            result.onSuccess {
                _selectedDeckIds.value = emptySet()
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Deleted $count deck(s)"))
            }.onFailure {
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Delete failed: ${it.localizedMessage}"))
            }
        }
    }

    fun onDeleteSingleDeck(deck: FlashDeck) {
        viewModelScope.launch {
            val result = flashcardRepository.deleteDecks(setOf(deck.id))
            result.onSuccess {
                _isDeckActionMenuOpen.value = false
                _targetDeckForAction.value = null
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Deleted deck '${deck.name}'"))
            }.onFailure {
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Delete failed: ${it.localizedMessage}"))
            }
        }
    }

    fun onExportDeck(deckId: String) {
        viewModelScope.launch {
            val targetDeck = uiState.value.rawDecks.find { it.id == deckId }
            val result = flashcardRepository.exportDeckToJson(deckId)
            result.onSuccess { jsonString ->
                _isDeckActionMenuOpen.value = false
                _sideEffect.send(
                    FlashcardDashboardSideEffect.DeckExported(
                        deckName = targetDeck?.name ?: "Deck",
                        jsonString = jsonString
                    )
                )
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Deck exported to JSON"))
            }.onFailure {
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Export failed: ${it.localizedMessage}"))
            }
        }
    }

    fun onImportDeck(jsonString: String) {
        viewModelScope.launch {
            val result = flashcardRepository.importDeckFromJson(jsonString)
            result.onSuccess { importedDeck ->
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Imported deck '${importedDeck.name}' with ${importedDeck.cards.size} card(s)"))
            }.onFailure {
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Import failed: ${it.localizedMessage}"))
            }
        }
    }

    fun onRenameGlobalTag(oldTag: String, newTag: String) {
        viewModelScope.launch {
            val result = flashcardRepository.renameGlobalTag(oldTag, newTag)
            result.onSuccess {
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Renamed tag '$oldTag' to '$newTag' across all cards"))
            }.onFailure {
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Failed to rename tag: ${it.localizedMessage}"))
            }
        }
    }

    fun onDeleteGlobalTag(tag: String) {
        viewModelScope.launch {
            val result = flashcardRepository.deleteGlobalTag(tag)
            result.onSuccess {
                if (_selectedTagFilter.value == tag) {
                    _selectedTagFilter.value = null
                }
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Removed tag '$tag' from all cards"))
            }.onFailure {
                _sideEffect.send(FlashcardDashboardSideEffect.ShowSnackbar("Failed to delete tag: ${it.localizedMessage}"))
            }
        }
    }

    fun setCreateDeckOpen(open: Boolean) { _isCreateDeckOpen.value = open }
    fun setAiDeckOpen(open: Boolean) { _isAiDeckOpen.value = open }
    fun setRenameDeckOpen(open: Boolean, deck: FlashDeck? = null) {
        _targetDeckForAction.value = deck
        _isRenameDeckOpen.value = open
    }
    fun setDeckActionMenuOpen(open: Boolean, deck: FlashDeck? = null) {
        _targetDeckForAction.value = deck
        _isDeckActionMenuOpen.value = open
    }
    fun setTagAnalyticsOpen(open: Boolean) { _isTagAnalyticsOpen.value = open }
    fun setTagHubOpen(open: Boolean) { _isTagHubOpen.value = open }
}
