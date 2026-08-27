package com.sepfol.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sepfol.app.domain.model.FolderBreadcrumb
import com.sepfol.app.domain.model.SortBy
import com.sepfol.app.domain.model.SortOrder
import com.sepfol.app.domain.model.VaultItem
import com.sepfol.app.domain.model.ViewLayout
import com.sepfol.app.domain.repository.VaultRepository
import com.sepfol.app.domain.usecase.FileSortAndFilterUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FolderUiState(
    val currentFolderId: String? = null,
    val folderPath: List<FolderBreadcrumb> = listOf(FolderBreadcrumb(null, "Vault Root")),
    val items: List<VaultItem> = emptyList(),
    val rawItems: List<VaultItem> = emptyList(),
    val searchQuery: String = "",
    val sortBy: SortBy = SortBy.NAME,
    val sortOrder: SortOrder = SortOrder.ASC,
    val viewLayout: ViewLayout = ViewLayout.GRID,
    val selectedItemIds: Set<String> = emptySet(),
    val filterTag: String? = null,
    val filterBadgeId: String? = null,
    val isLoading: Boolean = false,
    // Modals
    val isCreateFolderOpen: Boolean = false,
    val isCreateNoteOpen: Boolean = false,
    val isRenameOpen: Boolean = false,
    val isActionMenuOpen: Boolean = false,
    val isBadgeSelectorOpen: Boolean = false,
    val isTagEditorOpen: Boolean = false,
    val activeViewerItem: VaultItem? = null,
    val itemForAction: VaultItem? = null
)

sealed interface FolderUiSideEffect {
    data class ShowSnackbar(val message: String) : FolderUiSideEffect
    data object TriggerHaptic : FolderUiSideEffect
    data class OpenViewer(val item: VaultItem) : FolderUiSideEffect
}

@OptIn(ExperimentalCoroutinesApi::class)
class FolderViewModel(
    private val vaultRepository: VaultRepository,
    private val sortAndFilterUseCase: FileSortAndFilterUseCase = FileSortAndFilterUseCase()
) : ViewModel() {

    private val _currentFolderId = MutableStateFlow<String?>(null)
    private val _folderPath = MutableStateFlow<List<FolderBreadcrumb>>(listOf(FolderBreadcrumb(null, "Vault Root")))
    private val _searchQuery = MutableStateFlow("")
    private val _sortBy = MutableStateFlow(SortBy.NAME)
    private val _sortOrder = MutableStateFlow(SortOrder.ASC)
    private val _viewLayout = MutableStateFlow(ViewLayout.GRID)
    private val _selectedItemIds = MutableStateFlow<Set<String>>(emptySet())
    private val _filterTag = MutableStateFlow<String?>(null)
    private val _filterBadgeId = MutableStateFlow<String?>(null)

    // Modal and interaction states
    private val _isCreateFolderOpen = MutableStateFlow(false)
    private val _isCreateNoteOpen = MutableStateFlow(false)
    private val _isRenameOpen = MutableStateFlow(false)
    private val _isActionMenuOpen = MutableStateFlow(false)
    private val _isBadgeSelectorOpen = MutableStateFlow(false)
    private val _isTagEditorOpen = MutableStateFlow(false)
    private val _activeViewerItem = MutableStateFlow<VaultItem?>(null)
    private val _itemForAction = MutableStateFlow<VaultItem?>(null)

    private val _sideEffect = Channel<FolderUiSideEffect>(Channel.BUFFERED)
    val sideEffect: Flow<FolderUiSideEffect> = _sideEffect.receiveAsFlow()

    private val rawContentsFlow = _currentFolderId.flatMapLatest { folderId ->
        vaultRepository.getFolderContents(folderId)
    }

    val uiState: StateFlow<FolderUiState> = combine(
        _currentFolderId,
        _folderPath,
        rawContentsFlow,
        _searchQuery,
        _sortBy,
        _sortOrder,
        _viewLayout,
        _selectedItemIds,
        _filterTag,
        _filterBadgeId
    ) { args: Array<Any?> ->
        val folderId = args[0] as String?
        @Suppress("UNCHECKED_CAST")
        val path = args[1] as List<FolderBreadcrumb>
        @Suppress("UNCHECKED_CAST")
        val rawItems = args[2] as List<VaultItem>
        val query = args[3] as String
        val sort = args[4] as SortBy
        val order = args[5] as SortOrder
        val layout = args[6] as ViewLayout
        @Suppress("UNCHECKED_CAST")
        val selected = args[7] as Set<String>
        val tag = args[8] as String?
        val badge = args[9] as String?

        val filtered = sortAndFilterUseCase(
            items = rawItems,
            searchQuery = query,
            filterTag = tag,
            filterBadgeId = badge,
            sortBy = sort,
            sortOrder = order
        )
        FolderUiState(
            currentFolderId = folderId,
            folderPath = path,
            items = filtered,
            rawItems = rawItems,
            searchQuery = query,
            sortBy = sort,
            sortOrder = order,
            viewLayout = layout,
            selectedItemIds = selected,
            filterTag = tag,
            filterBadgeId = badge,
            isLoading = false,
            isCreateFolderOpen = _isCreateFolderOpen.value,
            isCreateNoteOpen = _isCreateNoteOpen.value,
            isRenameOpen = _isRenameOpen.value,
            isActionMenuOpen = _isActionMenuOpen.value,
            isBadgeSelectorOpen = _isBadgeSelectorOpen.value,
            isTagEditorOpen = _isTagEditorOpen.value,
            activeViewerItem = _activeViewerItem.value,
            itemForAction = _itemForAction.value
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FolderUiState(isLoading = true)
    )

    fun onNavigateToFolder(folder: VaultItem) {
        if (!folder.isDirectory) return
        val currentBreadcrumbs = _folderPath.value
        _folderPath.value = currentBreadcrumbs + FolderBreadcrumb(folder.id, folder.name)
        _currentFolderId.value = folder.id
        _selectedItemIds.value = emptySet()
    }

    fun onNavigateToBreadcrumb(breadcrumb: FolderBreadcrumb) {
        val currentBreadcrumbs = _folderPath.value
        val index = currentBreadcrumbs.indexOfFirst { it.id == breadcrumb.id }
        if (index != -1) {
            _folderPath.value = currentBreadcrumbs.subList(0, index + 1)
            _currentFolderId.value = breadcrumb.id
            _selectedItemIds.value = emptySet()
        }
    }

    fun onNavigateUp() {
        val currentBreadcrumbs = _folderPath.value
        if (currentBreadcrumbs.size > 1) {
            val newBreadcrumbs = currentBreadcrumbs.dropLast(1)
            _folderPath.value = newBreadcrumbs
            _currentFolderId.value = newBreadcrumbs.last().id
            _selectedItemIds.value = emptySet()
        }
    }

    fun onSearch(query: String) {
        _searchQuery.value = query
    }

    fun onSetSort(sortBy: SortBy) {
        if (_sortBy.value == sortBy) {
            onToggleSortOrder()
        } else {
            _sortBy.value = sortBy
            _sortOrder.value = SortOrder.ASC
        }
    }

    fun onToggleSortOrder() {
        _sortOrder.value = if (_sortOrder.value == SortOrder.ASC) SortOrder.DESC else SortOrder.ASC
    }

    fun onSetViewLayout(layout: ViewLayout) {
        _viewLayout.value = layout
    }

    fun onSetFilterTag(tag: String?) {
        _filterTag.value = if (_filterTag.value == tag) null else tag
    }

    fun onSetFilterBadge(badgeId: String?) {
        _filterBadgeId.value = if (_filterBadgeId.value == badgeId) null else badgeId
    }

    fun onToggleSelection(id: String) {
        _selectedItemIds.update { set ->
            if (set.contains(id)) set - id else set + id
        }
    }

    fun onSelectAll() {
        val currentItems = uiState.value.items.map { it.id }.toSet()
        _selectedItemIds.value = currentItems
    }

    fun onClearSelection() {
        _selectedItemIds.value = emptySet()
    }

    fun onCreateFolder(name: String) {
        viewModelScope.launch {
            val result = vaultRepository.createFolder(name, _currentFolderId.value)
            result.onSuccess {
                _isCreateFolderOpen.value = false
                _sideEffect.send(FolderUiSideEffect.ShowSnackbar("Folder '${it.name}' created"))
            }.onFailure {
                _sideEffect.send(FolderUiSideEffect.ShowSnackbar("Failed to create folder: ${it.localizedMessage}"))
            }
        }
    }

    fun onCreateNote(title: String, content: String) {
        viewModelScope.launch {
            val result = vaultRepository.createMarkdownNote(title, content, _currentFolderId.value)
            result.onSuccess {
                _isCreateNoteOpen.value = false
                _sideEffect.send(FolderUiSideEffect.ShowSnackbar("Note '${it.name}' saved"))
            }.onFailure {
                _sideEffect.send(FolderUiSideEffect.ShowSnackbar("Failed to save note: ${it.localizedMessage}"))
            }
        }
    }

    fun onImportFile(name: String, mimeType: String, sizeBytes: Long, base64Content: String?) {
        viewModelScope.launch {
            val result = vaultRepository.importFile(name, mimeType, sizeBytes, base64Content, _currentFolderId.value)
            result.onSuccess {
                _sideEffect.send(FolderUiSideEffect.ShowSnackbar("Imported '${it.name}'"))
            }.onFailure {
                _sideEffect.send(FolderUiSideEffect.ShowSnackbar("Failed to import file: ${it.localizedMessage}"))
            }
        }
    }

    fun onRenameItem(id: String, newName: String) {
        viewModelScope.launch {
            val result = vaultRepository.renameVaultItem(id, newName)
            result.onSuccess {
                _isRenameOpen.value = false
                _itemForAction.value = null
                _sideEffect.send(FolderUiSideEffect.ShowSnackbar("Item renamed"))
            }.onFailure {
                _sideEffect.send(FolderUiSideEffect.ShowSnackbar("Rename failed: ${it.localizedMessage}"))
            }
        }
    }

    fun onDeleteSelected() {
        val selected = _selectedItemIds.value
        if (selected.isEmpty()) return
        viewModelScope.launch {
            val count = selected.size
            val result = vaultRepository.deleteVaultItems(selected)
            result.onSuccess {
                _selectedItemIds.value = emptySet()
                _sideEffect.send(FolderUiSideEffect.ShowSnackbar("Deleted $count item(s)"))
            }.onFailure {
                _sideEffect.send(FolderUiSideEffect.ShowSnackbar("Delete failed: ${it.localizedMessage}"))
            }
        }
    }

    fun onDeleteSingleItem(item: VaultItem) {
        viewModelScope.launch {
            val result = vaultRepository.deleteVaultItems(setOf(item.id))
            result.onSuccess {
                _isActionMenuOpen.value = false
                _itemForAction.value = null
                _sideEffect.send(FolderUiSideEffect.ShowSnackbar("Deleted '${item.name}'"))
            }.onFailure {
                _sideEffect.send(FolderUiSideEffect.ShowSnackbar("Delete failed: ${it.localizedMessage}"))
            }
        }
    }

    fun onAssignBadge(badgeId: String?) {
        val targetItem = _itemForAction.value ?: return
        viewModelScope.launch {
            val result = vaultRepository.assignBadge(targetItem.id, badgeId)
            result.onSuccess {
                _isBadgeSelectorOpen.value = false
                _itemForAction.value = null
                _sideEffect.send(FolderUiSideEffect.ShowSnackbar("Badge updated"))
            }.onFailure {
                _sideEffect.send(FolderUiSideEffect.ShowSnackbar("Failed to assign badge: ${it.localizedMessage}"))
            }
        }
    }

    fun onUpdateTags(tags: List<String>) {
        val targetItem = _itemForAction.value ?: return
        viewModelScope.launch {
            val result = vaultRepository.updateItemTags(targetItem.id, tags)
            result.onSuccess {
                _isTagEditorOpen.value = false
                _itemForAction.value = null
                _sideEffect.send(FolderUiSideEffect.ShowSnackbar("Tags updated"))
            }.onFailure {
                _sideEffect.send(FolderUiSideEffect.ShowSnackbar("Failed to update tags: ${it.localizedMessage}"))
            }
        }
    }

    fun setCreateFolderOpen(open: Boolean) { _isCreateFolderOpen.value = open }
    fun setCreateNoteOpen(open: Boolean) { _isCreateNoteOpen.value = open }
    fun setRenameOpen(open: Boolean, item: VaultItem? = null) {
        _itemForAction.value = item
        _isRenameOpen.value = open
    }
    fun setActionMenuOpen(open: Boolean, item: VaultItem? = null) {
        _itemForAction.value = item
        _isActionMenuOpen.value = open
    }
    fun setBadgeSelectorOpen(open: Boolean, item: VaultItem? = null) {
        _itemForAction.value = item
        _isBadgeSelectorOpen.value = open
    }
    fun setTagEditorOpen(open: Boolean, item: VaultItem? = null) {
        _itemForAction.value = item
        _isTagEditorOpen.value = open
    }
    fun openViewer(item: VaultItem) {
        _activeViewerItem.value = item
    }
    fun closeViewer() {
        _activeViewerItem.value = null
    }
}
