package com.sepfol.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sepfol.app.domain.model.PdfHighlight
import com.sepfol.app.domain.model.PdfPageNote
import com.sepfol.app.domain.model.PdfSearchResult
import com.sepfol.app.domain.model.VaultItem
import com.sepfol.app.domain.repository.PdfAnnotationRepository
import com.sepfol.app.domain.repository.VaultRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class PdfViewerUiState(
    val fileItem: VaultItem? = null,
    val currentPage: Int = 1,
    val totalPageCount: Int = 1,
    val zoomScale: Float = 1.0f,
    val isAnnotationMode: Boolean = false,
    val activeColorHex: String = "#FFE600",
    val highlights: List<PdfHighlight> = emptyList(),
    val pageNotes: List<PdfPageNote> = emptyList(),
    val searchKeyword: String = "",
    val searchResults: List<PdfSearchResult> = emptyList(),
    val isNotesSheetOpen: Boolean = false,
    val isLoading: Boolean = false
)

sealed interface PdfViewerSideEffect {
    data class PageChanged(val page: Int) : PdfViewerSideEffect
    data object HighlightAdded : PdfViewerSideEffect
    data object NoteSaved : PdfViewerSideEffect
    data class ShowSnackbar(val message: String) : PdfViewerSideEffect
}

@OptIn(ExperimentalCoroutinesApi::class)
class InternalPdfViewerViewModel(
    private val vaultRepository: VaultRepository,
    private val pdfRepository: PdfAnnotationRepository
) : ViewModel() {

    private val _fileItem = MutableStateFlow<VaultItem?>(null)
    private val _currentPage = MutableStateFlow(1)
    private val _totalPageCount = MutableStateFlow(1)
    private val _zoomScale = MutableStateFlow(1.0f)
    private val _isAnnotationMode = MutableStateFlow(false)
    private val _activeColorHex = MutableStateFlow("#FFE600")
    private val _searchKeyword = MutableStateFlow("")
    private val _isNotesSheetOpen = MutableStateFlow(false)

    private val _sideEffect = Channel<PdfViewerSideEffect>(Channel.BUFFERED)
    val sideEffect: Flow<PdfViewerSideEffect> = _sideEffect.receiveAsFlow()

    private val fileIdFlow = _fileItem

    private val highlightsStream = fileIdFlow.flatMapLatest { item ->
        if (item != null) pdfRepository.getHighlights(item.id) else flowOf(emptyList())
    }

    private val notesStream = fileIdFlow.flatMapLatest { item ->
        if (item != null) pdfRepository.getPageNotes(item.id) else flowOf(emptyList())
    }

    val uiState: StateFlow<PdfViewerUiState> = combine(
        _fileItem,
        _currentPage,
        _totalPageCount,
        _zoomScale,
        _isAnnotationMode,
        _activeColorHex,
        highlightsStream,
        notesStream,
        _searchKeyword,
        _isNotesSheetOpen
    ) { params ->
        val fileItem = params[0] as VaultItem?
        val page = params[1] as Int
        val totalPages = params[2] as Int
        val zoom = params[3] as Float
        val annotMode = params[4] as Boolean
        val colorHex = params[5] as String
        @Suppress("UNCHECKED_CAST")
        val highlights = params[6] as List<PdfHighlight>
        @Suppress("UNCHECKED_CAST")
        val notes = params[7] as List<PdfPageNote>
        val search = params[8] as String
        val isNotesOpen = params[9] as Boolean

        val searchResults = if (search.isNotBlank() && fileItem?.contentData != null) {
            val content = fileItem.contentData
            val matches = mutableListOf<PdfSearchResult>()
            val lines = content.lines()
            lines.forEachIndexed { index, line ->
                if (line.contains(search, ignoreCase = true)) {
                    matches.add(
                        PdfSearchResult(
                            pageNumber = (index / 40) + 1,
                            snippet = line.trim(),
                            matchIndex = index
                        )
                    )
                }
            }
            matches
        } else {
            emptyList()
        }

        PdfViewerUiState(
            fileItem = fileItem,
            currentPage = page,
            totalPageCount = totalPages,
            zoomScale = zoom,
            isAnnotationMode = annotMode,
            activeColorHex = colorHex,
            highlights = highlights,
            pageNotes = notes,
            searchKeyword = search,
            searchResults = searchResults,
            isNotesSheetOpen = isNotesOpen,
            isLoading = fileItem == null
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PdfViewerUiState(isLoading = true)
    )

    fun loadFile(file: VaultItem) {
        _fileItem.value = file
        _currentPage.value = 1
        _zoomScale.value = 1.0f
        // Estimate page count for markdown/text if available
        val lineCount = file.contentData?.lines()?.size ?: 1
        val estimatedPages = (lineCount / 40).coerceAtLeast(1)
        _totalPageCount.value = estimatedPages
    }

    fun setTotalPageCount(count: Int) {
        _totalPageCount.value = count.coerceAtLeast(1)
    }

    fun onPageChange(page: Int) {
        val maxPages = _totalPageCount.value
        val clamped = page.coerceIn(1, maxPages)
        _currentPage.value = clamped
        viewModelScope.launch {
            _sideEffect.send(PdfViewerSideEffect.PageChanged(clamped))
        }
    }

    fun onNextPage() {
        if (_currentPage.value < _totalPageCount.value) {
            onPageChange(_currentPage.value + 1)
        }
    }

    fun onPreviousPage() {
        if (_currentPage.value > 1) {
            onPageChange(_currentPage.value - 1)
        }
    }

    fun onZoomChange(scale: Float) {
        _zoomScale.value = scale.coerceIn(0.5f, 3.0f)
    }

    fun onZoomIn() {
        onZoomChange(_zoomScale.value + 0.25f)
    }

    fun onZoomOut() {
        onZoomChange(_zoomScale.value - 0.25f)
    }

    fun onResetZoom() {
        _zoomScale.value = 1.0f
    }

    fun onToggleAnnotationMode() {
        _isAnnotationMode.value = !_isAnnotationMode.value
    }

    fun onSelectColor(hex: String) {
        _activeColorHex.value = hex
    }

    fun onAddHighlight(page: Int, x: Float, y: Float, width: Float, height: Float) {
        val file = _fileItem.value ?: return
        viewModelScope.launch {
            val highlight = PdfHighlight(
                id = UUID.randomUUID().toString(),
                fileId = file.id,
                pageNumber = page,
                x = x,
                y = y,
                width = width,
                height = height,
                color = _activeColorHex.value
            )
            val result = pdfRepository.addHighlight(highlight)
            result.onSuccess {
                _sideEffect.send(PdfViewerSideEffect.HighlightAdded)
            }.onFailure {
                _sideEffect.send(PdfViewerSideEffect.ShowSnackbar("Failed to add highlight: ${it.localizedMessage}"))
            }
        }
    }

    fun onDeleteHighlight(highlightId: String) {
        viewModelScope.launch {
            val result = pdfRepository.removeHighlight(highlightId)
            result.onSuccess {
                _sideEffect.send(PdfViewerSideEffect.ShowSnackbar("Highlight removed"))
            }.onFailure {
                _sideEffect.send(PdfViewerSideEffect.ShowSnackbar("Failed to remove highlight: ${it.localizedMessage}"))
            }
        }
    }

    fun onSavePageNote(page: Int, noteText: String) {
        val file = _fileItem.value ?: return
        if (noteText.isBlank()) return
        viewModelScope.launch {
            val note = PdfPageNote(
                id = UUID.randomUUID().toString(),
                fileId = file.id,
                pageNumber = page,
                noteText = noteText.trim(),
                createdAt = System.currentTimeMillis()
            )
            val result = pdfRepository.addOrUpdatePageNote(note)
            result.onSuccess {
                _sideEffect.send(PdfViewerSideEffect.NoteSaved)
                _sideEffect.send(PdfViewerSideEffect.ShowSnackbar("Page note saved"))
            }.onFailure {
                _sideEffect.send(PdfViewerSideEffect.ShowSnackbar("Failed to save note: ${it.localizedMessage}"))
            }
        }
    }

    fun onDeletePageNote(noteId: String) {
        viewModelScope.launch {
            val result = pdfRepository.deletePageNote(noteId)
            result.onSuccess {
                _sideEffect.send(PdfViewerSideEffect.ShowSnackbar("Note deleted"))
            }.onFailure {
                _sideEffect.send(PdfViewerSideEffect.ShowSnackbar("Failed to delete note: ${it.localizedMessage}"))
            }
        }
    }

    fun onSearch(keyword: String) {
        _searchKeyword.value = keyword
    }

    fun setNotesSheetOpen(open: Boolean) {
        _isNotesSheetOpen.value = open
    }
}
