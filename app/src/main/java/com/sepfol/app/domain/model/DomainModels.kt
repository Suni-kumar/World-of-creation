package com.sepfol.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class VaultItem(
    val id: String,
    val name: String,
    val isDirectory: Boolean,
    val parentId: String? = null,
    val sizeBytes: Long = 0L,
    val lastModified: Long = System.currentTimeMillis(),
    val mimeType: String = if (isDirectory) "inode/directory" else "text/plain",
    val extension: String = "",
    val tags: List<String> = emptyList(),
    val badgeId: String? = null,
    val contentData: String? = null
)

@Serializable
data class FlashDeck(
    val id: String,
    val name: String,
    val paletteIndex: Int = 0,
    val cards: List<FlashCard> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val lastStudiedAt: Long? = null
) {
    val totalCardsCount: Int get() = cards.size
    val masteredCardsCount: Int get() = cards.count { it.isMastered }
    val masteryPercentage: Int
        get() = if (cards.isNotEmpty()) {
            Math.round((masteredCardsCount.toDouble() / cards.size) * 100).toInt()
        } else 0
}

@Serializable
data class FlashCard(
    val id: String,
    val deckId: String,
    val question: String,
    val answer: String,
    val isMastered: Boolean = false,
    val tags: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class CustomBadge(
    val id: String,
    val name: String,
    val colorHex: String,
    val bgTint: String
)

@Serializable
data class PdfHighlight(
    val id: String,
    val fileId: String,
    val pageNumber: Int,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val color: String = "#FFE600"
)

@Serializable
data class PdfPageNote(
    val id: String,
    val fileId: String,
    val pageNumber: Int,
    val noteText: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class TagMasteryStat(
    val tagName: String,
    val totalCards: Int,
    val masteredCards: Int,
    val masteryPercentage: Int,
    val isWeakArea: Boolean
)

@Serializable
data class TagAnalyticsResult(
    val tagStats: List<TagMasteryStat> = emptyList(),
    val totalUniqueTags: Int = 0,
    val weakTagsCount: Int = 0,
    val overallMasteryPercentage: Int = 0
)

data class FolderBreadcrumb(
    val id: String?,
    val name: String
)

data class PdfSearchResult(
    val pageNumber: Int,
    val snippet: String,
    val matchIndex: Int
)

enum class SortBy {
    NAME,
    DATE,
    SIZE,
    TYPE
}

enum class SortOrder {
    ASC,
    DESC
}

enum class ViewLayout {
    GRID,
    LIST
}

enum class DeckSortBy {
    RECENT,
    NAME,
    MASTERY,
    CARD_COUNT
}

enum class MasteryFilter {
    ALL,
    UNMASTERED,
    MASTERED
}

enum class TimerMode {
    STOPWATCH,
    POMODORO
}
