package com.sepfol.app.domain.usecase

import com.sepfol.app.domain.model.SortBy
import com.sepfol.app.domain.model.SortOrder
import com.sepfol.app.domain.model.VaultItem

class FileSortAndFilterUseCase {

    operator fun invoke(
        items: List<VaultItem>,
        searchQuery: String = "",
        filterTag: String? = null,
        filterBadgeId: String? = null,
        sortBy: SortBy = SortBy.NAME,
        sortOrder: SortOrder = SortOrder.ASC
    ): List<VaultItem> {
        val trimmedQuery = searchQuery.trim().lowercase()

        val filtered = items.filter { item ->
            val matchesQuery = if (trimmedQuery.isEmpty()) {
                true
            } else {
                item.name.lowercase().contains(trimmedQuery) ||
                        item.tags.any { it.lowercase().contains(trimmedQuery) } ||
                        (item.extension.lowercase().contains(trimmedQuery))
            }

            val matchesTag = if (filterTag.isNullOrBlank()) {
                true
            } else {
                val cleanTag = filterTag.trim().lowercase()
                item.tags.any { it.trim().lowercase() == cleanTag }
            }

            val matchesBadge = if (filterBadgeId.isNullOrBlank()) {
                true
            } else {
                item.badgeId == filterBadgeId
            }

            matchesQuery && matchesTag && matchesBadge
        }

        // Pinned Folder Rule: Folders always stay on top
        val folders = filtered.filter { it.isDirectory }
        val files = filtered.filter { !it.isDirectory }

        val sortedFolders = sortItemList(folders, sortBy, sortOrder)
        val sortedFiles = sortItemList(files, sortBy, sortOrder)

        return sortedFolders + sortedFiles
    }

    private fun sortItemList(
        items: List<VaultItem>,
        sortBy: SortBy,
        sortOrder: SortOrder
    ): List<VaultItem> {
        val comparator = when (sortBy) {
            SortBy.NAME -> compareBy<VaultItem> { it.name.lowercase() }
            SortBy.DATE -> compareBy<VaultItem> { it.lastModified }
            SortBy.SIZE -> compareBy<VaultItem> { it.sizeBytes }
            SortBy.TYPE -> compareBy<VaultItem> { it.extension.lowercase() }.thenBy { it.name.lowercase() }
        }

        return if (sortOrder == SortOrder.ASC) {
            items.sortedWith(comparator)
        } else {
            items.sortedWith(comparator.reversed())
        }
    }
}
