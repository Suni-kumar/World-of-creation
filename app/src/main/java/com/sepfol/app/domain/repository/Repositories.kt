package com.sepfol.app.domain.repository

import com.sepfol.app.domain.model.CustomBadge
import com.sepfol.app.domain.model.FlashCard
import com.sepfol.app.domain.model.FlashDeck
import com.sepfol.app.domain.model.PdfHighlight
import com.sepfol.app.domain.model.PdfPageNote
import com.sepfol.app.domain.model.VaultItem
import kotlinx.coroutines.flow.Flow

interface VaultRepository {
    fun getFolderContents(parentId: String?): Flow<List<VaultItem>>
    fun getAllFiles(): Flow<List<VaultItem>>
    fun getVaultItemById(id: String): Flow<VaultItem?>
    suspend fun createFolder(name: String, parentId: String? = null): Result<VaultItem>
    suspend fun createMarkdownNote(title: String, content: String, parentId: String? = null): Result<VaultItem>
    suspend fun importFile(
        name: String,
        mimeType: String,
        sizeBytes: Long,
        base64Content: String?,
        parentId: String? = null
    ): Result<VaultItem>
    suspend fun renameVaultItem(id: String, newName: String): Result<Unit>
    suspend fun deleteVaultItems(ids: Set<String>): Result<Unit>
    suspend fun assignBadge(itemId: String, badgeId: String?): Result<Unit>
    suspend fun updateItemTags(itemId: String, tags: List<String>): Result<Unit>
}

interface FlashcardRepository {
    fun getAllDecksWithCards(): Flow<List<FlashDeck>>
    fun getDeckById(deckId: String): Flow<FlashDeck?>
    suspend fun createDeck(name: String, paletteIndex: Int): Result<String>
    suspend fun renameDeck(deckId: String, newName: String): Result<Unit>
    suspend fun duplicateDeck(deckId: String): Result<String>
    suspend fun resetDeckMastery(deckId: String): Result<Unit>
    suspend fun deleteDecks(deckIds: Set<String>): Result<Unit>
    suspend fun addCardToDeck(deckId: String, question: String, answer: String, tags: List<String>): Result<Unit>
    suspend fun updateCard(card: FlashCard): Result<Unit>
    suspend fun deleteCards(cardIds: Set<String>): Result<Unit>
    suspend fun toggleCardMastery(cardId: String, isMastered: Boolean): Result<Unit>
    suspend fun importDeckFromJson(jsonString: String): Result<FlashDeck>
    suspend fun exportDeckToJson(deckId: String): Result<String>
    suspend fun renameGlobalTag(oldTag: String, newTag: String): Result<Unit>
    suspend fun deleteGlobalTag(tag: String): Result<Unit>
}

interface PdfAnnotationRepository {
    fun getHighlights(fileId: String): Flow<List<PdfHighlight>>
    suspend fun addHighlight(highlight: PdfHighlight): Result<Unit>
    suspend fun removeHighlight(highlightId: String): Result<Unit>
    fun getPageNotes(fileId: String): Flow<List<PdfPageNote>>
    suspend fun addOrUpdatePageNote(note: PdfPageNote): Result<Unit>
    suspend fun deletePageNote(noteId: String): Result<Unit>
}

interface BadgeRepository {
    fun getAllBadges(): Flow<List<CustomBadge>>
    fun getBadgeById(id: String): Flow<CustomBadge?>
    suspend fun insertBadge(badge: CustomBadge): Result<Unit>
    suspend fun updateBadge(badge: CustomBadge): Result<Unit>
    suspend fun deleteBadge(badgeId: String): Result<Unit>
}
