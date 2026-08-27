package com.sepfol.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sepfol.app.domain.engine.FisherYatesShuffleEngine.fisherYatesShuffle
import com.sepfol.app.domain.model.FlashCard
import com.sepfol.app.domain.model.FlashDeck
import com.sepfol.app.domain.model.MasteryFilter
import com.sepfol.app.domain.repository.FlashcardRepository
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

data class FlashcardRevisionUiState(
    val deckId: String = "",
    val deck: FlashDeck? = null,
    val activeQueue: List<FlashCard> = emptyList(),
    val rawCards: List<FlashCard> = emptyList(),
    val currentIndex: Int = 0,
    val currentCard: FlashCard? = null,
    val isFlipped: Boolean = false,
    val masteryFilter: MasteryFilter = MasteryFilter.ALL,
    val activeTagFilter: String? = null,
    val isShuffled: Boolean = false,
    val shuffledIndices: List<Int> = emptyList(),
    val isSpeaking: Boolean = false,
    val isCardManagerOpen: Boolean = false,
    val isJumpModalOpen: Boolean = false,
    val isAddCardOpen: Boolean = false,
    val cardToEdit: FlashCard? = null,
    val managerSearchQuery: String = "",
    val managerSelectedCardIds: Set<String> = emptySet(),
    val isFinished: Boolean = false,
    val isLoading: Boolean = false
)

sealed interface FlashcardRevisionSideEffect {
    data object HapticFlip : FlashcardRevisionSideEffect
    data object HapticSuccess : FlashcardRevisionSideEffect
    data object ConfettiBurst : FlashcardRevisionSideEffect
    data class SpeakText(val text: String) : FlashcardRevisionSideEffect
    data object StopSpeaking : FlashcardRevisionSideEffect
    data class ShowSnackbar(val message: String) : FlashcardRevisionSideEffect
}

class FlashcardRevisionViewModel(
    private val flashcardRepository: FlashcardRepository
) : ViewModel() {

    private val _deckId = MutableStateFlow<String>("")
    private val _currentIndex = MutableStateFlow(0)
    private val _isFlipped = MutableStateFlow(false)
    private val _masteryFilter = MutableStateFlow(MasteryFilter.ALL)
    private val _activeTagFilter = MutableStateFlow<String?>(null)
    private val _isShuffled = MutableStateFlow(false)
    private val _isSpeaking = MutableStateFlow(false)

    private val _isCardManagerOpen = MutableStateFlow(false)
    private val _isJumpModalOpen = MutableStateFlow(false)
    private val _isAddCardOpen = MutableStateFlow(false)
    private val _cardToEdit = MutableStateFlow<FlashCard?>(null)
    private val _managerSearchQuery = MutableStateFlow("")
    private val _managerSelectedCardIds = MutableStateFlow<Set<String>>(emptySet())

    private val _sideEffect = Channel<FlashcardRevisionSideEffect>(Channel.BUFFERED)
    val sideEffect: Flow<FlashcardRevisionSideEffect> = _sideEffect.receiveAsFlow()

    private val deckFlow = MutableStateFlow<FlashDeck?>(null)

    fun loadDeck(deckId: String) {
        _deckId.value = deckId
        viewModelScope.launch {
            flashcardRepository.getDeckById(deckId).collect { deck ->
                deckFlow.value = deck
            }
        }
    }

    val uiState: StateFlow<FlashcardRevisionUiState> = combine(
        deckFlow,
        _currentIndex,
        _isFlipped,
        _masteryFilter,
        _activeTagFilter,
        _isShuffled,
        _isSpeaking,
        _isCardManagerOpen,
        _isJumpModalOpen,
        _managerSearchQuery,
        _managerSelectedCardIds
    ) { params ->
        val deck = params[0] as FlashDeck?
        val index = params[1] as Int
        val isFlipped = params[2] as Boolean
        val masteryFilter = params[3] as MasteryFilter
        val tagFilter = params[4] as String?
        val isShuffled = params[5] as Boolean
        val isSpeaking = params[6] as Boolean
        val isCardManagerOpen = params[7] as Boolean
        val isJumpModalOpen = params[8] as Boolean
        val managerQuery = params[9] as String
        @Suppress("UNCHECKED_CAST")
        val managerSelected = params[10] as Set<String>

        val allCards = deck?.cards ?: emptyList()

        val filteredCards = allCards.filter { card ->
            val matchesMastery = when (masteryFilter) {
                MasteryFilter.ALL -> true
                MasteryFilter.UNMASTERED -> !card.isMastered
                MasteryFilter.MASTERED -> card.isMastered
            }

            val matchesTag = if (tagFilter.isNullOrBlank()) true else {
                val clean = tagFilter.trim().lowercase()
                card.tags.any { it.trim().lowercase() == clean }
            }

            matchesMastery && matchesTag
        }

        val activeQueue = if (isShuffled) {
            filteredCards.fisherYatesShuffle()
        } else {
            filteredCards
        }

        val clampedIndex = if (activeQueue.isEmpty()) 0 else index.coerceIn(0, activeQueue.size - 1)
        val currentCard = if (activeQueue.isNotEmpty() && clampedIndex < activeQueue.size) {
            activeQueue[clampedIndex]
        } else null

        val isFinished = activeQueue.isNotEmpty() && clampedIndex >= activeQueue.size - 1 && currentCard?.isMastered == true

        FlashcardRevisionUiState(
            deckId = deck?.id ?: _deckId.value,
            deck = deck,
            activeQueue = activeQueue,
            rawCards = allCards,
            currentIndex = clampedIndex,
            currentCard = currentCard,
            isFlipped = isFlipped,
            masteryFilter = masteryFilter,
            activeTagFilter = tagFilter,
            isShuffled = isShuffled,
            isSpeaking = isSpeaking,
            isCardManagerOpen = isCardManagerOpen,
            isJumpModalOpen = isJumpModalOpen,
            isAddCardOpen = _isAddCardOpen.value,
            cardToEdit = _cardToEdit.value,
            managerSearchQuery = managerQuery,
            managerSelectedCardIds = managerSelected,
            isFinished = isFinished,
            isLoading = deck == null
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FlashcardRevisionUiState(isLoading = true)
    )

    fun onFlipCard() {
        viewModelScope.launch {
            _isFlipped.value = !_isFlipped.value
            _sideEffect.send(FlashcardRevisionSideEffect.HapticFlip)
        }
    }

    fun onToggleMastery() {
        val currentCard = uiState.value.currentCard ?: return
        val newMastery = !currentCard.isMastered

        viewModelScope.launch {
            flashcardRepository.toggleCardMastery(currentCard.id, newMastery)
            if (newMastery) {
                _sideEffect.send(FlashcardRevisionSideEffect.HapticSuccess)
                _sideEffect.send(FlashcardRevisionSideEffect.ConfettiBurst)
            }

            // Advance if not at end of queue
            val queueSize = uiState.value.activeQueue.size
            if (_currentIndex.value < queueSize - 1) {
                onNextCard()
            }
        }
    }

    fun onNextCard() {
        viewModelScope.launch {
            stopSpeaking()
            _isFlipped.value = false
            val queueSize = uiState.value.activeQueue.size
            if (_currentIndex.value < queueSize - 1) {
                _currentIndex.value = _currentIndex.value + 1
            }
        }
    }

    fun onPreviousCard() {
        viewModelScope.launch {
            stopSpeaking()
            _isFlipped.value = false
            if (_currentIndex.value > 0) {
                _currentIndex.value = _currentIndex.value - 1
            }
        }
    }

    fun onJumpToCard(index: Int) {
        viewModelScope.launch {
            stopSpeaking()
            _isFlipped.value = false
            val queueSize = uiState.value.activeQueue.size
            if (queueSize > 0) {
                _currentIndex.value = index.coerceIn(0, queueSize - 1)
            }
            _isJumpModalOpen.value = false
        }
    }

    fun onSetMasteryFilter(filter: MasteryFilter) {
        stopSpeaking()
        _isFlipped.value = false
        _masteryFilter.value = filter
        _currentIndex.value = 0
    }

    fun onSetActiveTagFilter(tag: String?) {
        stopSpeaking()
        _isFlipped.value = false
        _activeTagFilter.value = if (_activeTagFilter.value == tag) null else tag
        _currentIndex.value = 0
    }

    fun onToggleShuffle() {
        stopSpeaking()
        _isFlipped.value = false
        _isShuffled.value = !_isShuffled.value
        _currentIndex.value = 0
    }

    fun onRestartStudy() {
        stopSpeaking()
        _isFlipped.value = false
        _currentIndex.value = 0
    }

    fun onSpeakCurrentCard() {
        val currentCard = uiState.value.currentCard ?: return
        val textToSpeak = if (uiState.value.isFlipped) currentCard.answer else currentCard.question
        viewModelScope.launch {
            _isSpeaking.value = true
            _sideEffect.send(FlashcardRevisionSideEffect.SpeakText(textToSpeak))
        }
    }

    fun onStopSpeaking() {
        stopSpeaking()
    }

    private fun stopSpeaking() {
        if (_isSpeaking.value) {
            _isSpeaking.value = false
            viewModelScope.launch {
                _sideEffect.send(FlashcardRevisionSideEffect.StopSpeaking)
            }
        }
    }

    fun setSpeakingState(speaking: Boolean) {
        _isSpeaking.value = speaking
    }

    fun onAddCard(question: String, answer: String, tags: List<String>) {
        val deckId = _deckId.value
        if (deckId.isBlank()) return
        viewModelScope.launch {
            val result = flashcardRepository.addCardToDeck(deckId, question, answer, tags)
            result.onSuccess {
                _isAddCardOpen.value = false
                _sideEffect.send(FlashcardRevisionSideEffect.ShowSnackbar("Card added"))
            }.onFailure {
                _sideEffect.send(FlashcardRevisionSideEffect.ShowSnackbar("Failed to add card: ${it.localizedMessage}"))
            }
        }
    }

    fun onUpdateCard(card: FlashCard) {
        viewModelScope.launch {
            val result = flashcardRepository.updateCard(card)
            result.onSuccess {
                _cardToEdit.value = null
                _sideEffect.send(FlashcardRevisionSideEffect.ShowSnackbar("Card updated"))
            }.onFailure {
                _sideEffect.send(FlashcardRevisionSideEffect.ShowSnackbar("Update failed: ${it.localizedMessage}"))
            }
        }
    }

    fun onDeleteCards(cardIds: Set<String>) {
        if (cardIds.isEmpty()) return
        viewModelScope.launch {
            val count = cardIds.size
            val result = flashcardRepository.deleteCards(cardIds)
            result.onSuccess {
                _managerSelectedCardIds.value = emptySet()
                _sideEffect.send(FlashcardRevisionSideEffect.ShowSnackbar("Deleted $count card(s)"))
            }.onFailure {
                _sideEffect.send(FlashcardRevisionSideEffect.ShowSnackbar("Delete failed: ${it.localizedMessage}"))
            }
        }
    }

    fun onToggleCardSelectionInManager(cardId: String) {
        _managerSelectedCardIds.update { set ->
            if (set.contains(cardId)) set - cardId else set + cardId
        }
    }

    fun onSelectAllCardsInManager(cardIds: List<String>) {
        _managerSelectedCardIds.value = cardIds.toSet()
    }

    fun onClearCardSelectionInManager() {
        _managerSelectedCardIds.value = emptySet()
    }

    fun onSearchManager(query: String) {
        _managerSearchQuery.value = query
    }

    fun setCardManagerOpen(open: Boolean) { _isCardManagerOpen.value = open }
    fun setJumpModalOpen(open: Boolean) { _isJumpModalOpen.value = open }
    fun setAddCardOpen(open: Boolean) { _isAddCardOpen.value = open }
    fun setCardToEdit(card: FlashCard?) { _cardToEdit.value = card }
}
