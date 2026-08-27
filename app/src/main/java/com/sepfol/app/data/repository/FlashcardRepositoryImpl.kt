package com.sepfol.app.data.repository

import com.sepfol.app.data.dao.FlashcardDao
import com.sepfol.app.data.entity.FlashCardEntity
import com.sepfol.app.data.entity.FlashDeckEntity
import com.sepfol.app.domain.model.FlashCard
import com.sepfol.app.domain.model.FlashDeck
import com.sepfol.app.domain.model.toDomain
import com.sepfol.app.domain.model.toEntity
import com.sepfol.app.domain.repository.FlashcardRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.util.UUID

class FlashcardRepositoryImpl(
    private val flashcardDao: FlashcardDao
) : FlashcardRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        isLenient = true
    }

    override fun getAllDecksWithCards(): Flow<List<FlashDeck>> {
        return flashcardDao.getDecksWithCards()
            .map { list -> list.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)
    }

    override fun getDeckById(deckId: String): Flow<FlashDeck?> {
        return flashcardDao.getDeckWithCards(deckId)
            .map { it?.toDomain() }
            .flowOn(Dispatchers.IO)
    }

    override suspend fun createDeck(name: String, paletteIndex: Int): Result<String> = withContext(Dispatchers.IO) {
        try {
            val sanitizedName = name.trim().ifEmpty { "New Recall Deck" }
            val deckId = UUID.randomUUID().toString()
            val entity = FlashDeckEntity(
                id = deckId,
                name = sanitizedName,
                paletteIndex = paletteIndex.coerceIn(0, 5),
                createdAt = System.currentTimeMillis(),
                lastStudiedAt = null
            )
            flashcardDao.insertDeck(entity)
            Result.success(deckId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun renameDeck(deckId: String, newName: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val existing = flashcardDao.getDeckByIdSync(deckId)
                ?: return@withContext Result.failure(IllegalArgumentException("Deck not found: $deckId"))
            val cleanName = newName.trim().ifEmpty { existing.name }
            flashcardDao.updateDeck(existing.copy(name = cleanName))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun duplicateDeck(deckId: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val deckWithCards = flashcardDao.getDeckWithCardsSync(deckId)
                ?: return@withContext Result.failure(IllegalArgumentException("Deck not found: $deckId"))

            val newDeckId = UUID.randomUUID().toString()
            val newDeck = FlashDeckEntity(
                id = newDeckId,
                name = "${deckWithCards.deck.name} (Copy)",
                paletteIndex = deckWithCards.deck.paletteIndex,
                createdAt = System.currentTimeMillis(),
                lastStudiedAt = null
            )
            flashcardDao.insertDeck(newDeck)

            val duplicatedCards = deckWithCards.cards.map { card ->
                FlashCardEntity(
                    id = UUID.randomUUID().toString(),
                    deckId = newDeckId,
                    question = card.question,
                    answer = card.answer,
                    isMastered = false,
                    tags = card.tags,
                    createdAt = System.currentTimeMillis()
                )
            }
            if (duplicatedCards.isNotEmpty()) {
                flashcardDao.insertCards(duplicatedCards)
            }

            Result.success(newDeckId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun resetDeckMastery(deckId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cards = flashcardDao.getCardsForDeckSync(deckId)
            val resetCards = cards.map { it.copy(isMastered = false) }
            if (resetCards.isNotEmpty()) {
                flashcardDao.insertCards(resetCards)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteDecks(deckIds: Set<String>): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            for (id in deckIds) {
                flashcardDao.deleteDeckById(id)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addCardToDeck(
        deckId: String,
        question: String,
        answer: String,
        tags: List<String>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val formattedTags = tags.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            val card = FlashCardEntity(
                id = UUID.randomUUID().toString(),
                deckId = deckId,
                question = question.trim(),
                answer = answer.trim(),
                isMastered = false,
                tags = formattedTags,
                createdAt = System.currentTimeMillis()
            )
            flashcardDao.insertCard(card)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateCard(card: FlashCard): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val formattedTags = card.tags.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            flashcardDao.updateCard(card.copy(tags = formattedTags).toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteCards(cardIds: Set<String>): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            for (id in cardIds) {
                flashcardDao.deleteCardById(id)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun toggleCardMastery(cardId: String, isMastered: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            flashcardDao.setCardMastered(cardId, isMastered)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun importDeckFromJson(jsonString: String): Result<FlashDeck> = withContext(Dispatchers.IO) {
        try {
            val parsedDeck = json.decodeFromString<FlashDeck>(jsonString)
            val newDeckId = UUID.randomUUID().toString()
            val deckEntity = FlashDeckEntity(
                id = newDeckId,
                name = parsedDeck.name.ifEmpty { "Imported Deck" },
                paletteIndex = parsedDeck.paletteIndex.coerceIn(0, 5),
                createdAt = System.currentTimeMillis(),
                lastStudiedAt = null
            )
            flashcardDao.insertDeck(deckEntity)

            val newCards = parsedDeck.cards.map { card ->
                FlashCardEntity(
                    id = UUID.randomUUID().toString(),
                    deckId = newDeckId,
                    question = card.question,
                    answer = card.answer,
                    isMastered = false,
                    tags = card.tags,
                    createdAt = System.currentTimeMillis()
                )
            }
            if (newCards.isNotEmpty()) {
                flashcardDao.insertCards(newCards)
            }

            Result.success(deckEntity.toDomain(newCards.map { it.toDomain() }))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun exportDeckToJson(deckId: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val deckWithCards = flashcardDao.getDeckWithCardsSync(deckId)
                ?: return@withContext Result.failure(IllegalArgumentException("Deck not found: $deckId"))

            val domainDeck = deckWithCards.toDomain()
            val exportedString = json.encodeToString(domainDeck)
            Result.success(exportedString)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun renameGlobalTag(oldTag: String, newTag: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val allCards = flashcardDao.getAllCardsSync()
            val cleanOld = oldTag.trim().lowercase()
            val cleanNew = newTag.trim()
            if (cleanOld.isEmpty() || cleanNew.isEmpty()) {
                return@withContext Result.success(Unit)
            }

            val cardsToUpdate = mutableListOf<FlashCardEntity>()
            for (card in allCards) {
                var modified = false
                val updatedTags = card.tags.map { t ->
                    if (t.trim().lowercase() == cleanOld) {
                        modified = true
                        cleanNew
                    } else {
                        t
                    }
                }.distinct()

                if (modified) {
                    cardsToUpdate.add(card.copy(tags = updatedTags))
                }
            }

            if (cardsToUpdate.isNotEmpty()) {
                flashcardDao.insertCards(cardsToUpdate)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteGlobalTag(tag: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val allCards = flashcardDao.getAllCardsSync()
            val cleanTag = tag.trim().lowercase()
            if (cleanTag.isEmpty()) {
                return@withContext Result.success(Unit)
            }

            val cardsToUpdate = mutableListOf<FlashCardEntity>()
            for (card in allCards) {
                if (card.tags.any { it.trim().lowercase() == cleanTag }) {
                    val filteredTags = card.tags.filterNot { it.trim().lowercase() == cleanTag }
                    cardsToUpdate.add(card.copy(tags = filteredTags))
                }
            }

            if (cardsToUpdate.isNotEmpty()) {
                flashcardDao.insertCards(cardsToUpdate)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
