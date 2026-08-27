package com.sepfol.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.sepfol.app.data.entity.FlashCardEntity
import com.sepfol.app.data.entity.FlashDeckEntity
import com.sepfol.app.data.model.DeckWithCards
import kotlinx.coroutines.flow.Flow

@Dao
interface FlashcardDao {

    @Query("SELECT * FROM flash_decks ORDER BY createdAt DESC")
    fun getAllDecks(): Flow<List<FlashDeckEntity>>

    @Query("SELECT * FROM flash_decks WHERE id = :id LIMIT 1")
    fun getDeckById(id: String): Flow<FlashDeckEntity?>

    @Query("SELECT * FROM flash_decks WHERE id = :id LIMIT 1")
    suspend fun getDeckByIdSync(id: String): FlashDeckEntity?

    @Transaction
    @Query("SELECT * FROM flash_decks ORDER BY createdAt DESC")
    fun getDecksWithCards(): Flow<List<DeckWithCards>>

    @Transaction
    @Query("SELECT * FROM flash_decks WHERE id = :deckId LIMIT 1")
    fun getDeckWithCards(deckId: String): Flow<DeckWithCards?>

    @Transaction
    @Query("SELECT * FROM flash_decks WHERE id = :deckId LIMIT 1")
    suspend fun getDeckWithCardsSync(deckId: String): DeckWithCards?

    @Query("SELECT * FROM flash_cards WHERE deckId = :deckId ORDER BY createdAt ASC")
    fun getCardsForDeck(deckId: String): Flow<List<FlashCardEntity>>

    @Query("SELECT * FROM flash_cards WHERE deckId = :deckId ORDER BY createdAt ASC")
    suspend fun getCardsForDeckSync(deckId: String): List<FlashCardEntity>

    @Query("SELECT * FROM flash_cards WHERE deckId = :deckId AND isMastered = :isMastered ORDER BY createdAt ASC")
    fun getCardsForDeckByMastery(deckId: String, isMastered: Boolean): Flow<List<FlashCardEntity>>

    @Query("SELECT * FROM flash_cards ORDER BY createdAt DESC")
    fun getAllCards(): Flow<List<FlashCardEntity>>

    @Query("SELECT * FROM flash_cards ORDER BY createdAt DESC")
    suspend fun getAllCardsSync(): List<FlashCardEntity>

    @Query("SELECT * FROM flash_cards WHERE tags LIKE '%' || :tag || '%' ORDER BY createdAt DESC")
    fun getCardsByTag(tag: String): Flow<List<FlashCardEntity>>

    @Query("SELECT COUNT(*) FROM flash_decks")
    fun getDecksCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM flash_cards")
    fun getTotalCardsCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM flash_cards WHERE isMastered = 1")
    fun getMasteredCardsCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeck(deck: FlashDeckEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDecks(decks: List<FlashDeckEntity>)

    @Update
    suspend fun updateDeck(deck: FlashDeckEntity)

    @Delete
    suspend fun deleteDeck(deck: FlashDeckEntity)

    @Query("DELETE FROM flash_decks WHERE id = :id")
    suspend fun deleteDeckById(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: FlashCardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCards(cards: List<FlashCardEntity>)

    @Update
    suspend fun updateCard(card: FlashCardEntity)

    @Delete
    suspend fun deleteCard(card: FlashCardEntity)

    @Query("DELETE FROM flash_cards WHERE id = :id")
    suspend fun deleteCardById(id: String)

    @Query("UPDATE flash_cards SET isMastered = :isMastered WHERE id = :cardId")
    suspend fun setCardMastered(cardId: String, isMastered: Boolean)

    @Query("UPDATE flash_decks SET lastStudiedAt = :timestamp WHERE id = :deckId")
    suspend fun updateDeckStudiedAt(deckId: String, timestamp: Long)
}
