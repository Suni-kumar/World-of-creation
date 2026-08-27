package com.sepfol.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sepfol.app.data.db.SepFolDatabase
import com.sepfol.app.data.entity.CustomBadgeEntity
import com.sepfol.app.data.entity.FlashCardEntity
import com.sepfol.app.data.entity.FlashDeckEntity
import com.sepfol.app.data.entity.VaultItemEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SepFolArchitectureTest {

    private lateinit var db: SepFolDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, SepFolDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun testVaultItemInsertionAndTagQuery() = runBlocking {
        val item = VaultItemEntity(
            id = "test_item_1",
            name = "Pharmacology_Notes.md",
            isDirectory = false,
            parentId = null,
            sizeBytes = 1024L,
            mimeType = "text/markdown",
            extension = "md",
            tags = listOf("#Pharma", "#HighYield"),
            badgeId = "badge_exam",
            contentData = "Test pharmacology markdown content"
        )
        db.vaultDao().insertItem(item)

        val retrieved = db.vaultDao().getItemById("test_item_1").first()
        assertNotNull(retrieved)
        assertEquals("Pharmacology_Notes.md", retrieved?.name)
        assertEquals(listOf("#Pharma", "#HighYield"), retrieved?.tags)

        val byTag = db.vaultDao().getItemsByTag("#Pharma").first()
        assertEquals(1, byTag.size)
        assertEquals("test_item_1", byTag[0].id)
    }

    @Test
    fun testFlashcardCascadeDeletionAndMastery() = runBlocking {
        val deck = FlashDeckEntity(
            id = "deck_test",
            name = "Neurology Recall",
            paletteIndex = 1
        )
        db.flashcardDao().insertDeck(deck)

        val card1 = FlashCardEntity(
            id = "card_test_1",
            deckId = "deck_test",
            question = "What is the function of the basal ganglia?",
            answer = "Motor control, procedural learning, and action selection.",
            isMastered = false,
            tags = listOf("#Neuro")
        )
        val card2 = FlashCardEntity(
            id = "card_test_2",
            deckId = "deck_test",
            question = "Which neurotransmitter is depleted in Parkinson's disease?",
            answer = "Dopamine in the substantia nigra pars compacta.",
            isMastered = true,
            tags = listOf("#Neuro", "#Pharma")
        )
        db.flashcardDao().insertCards(listOf(card1, card2))

        val deckWithCards = db.flashcardDao().getDeckWithCards("deck_test").first()
        assertNotNull(deckWithCards)
        assertEquals(2, deckWithCards?.cards?.size)

        val mastered = db.flashcardDao().getCardsForDeckByMastery("deck_test", isMastered = true).first()
        assertEquals(1, mastered.size)
        assertEquals("card_test_2", mastered[0].id)

        // Test cascade deletion
        db.flashcardDao().deleteDeckById("deck_test")
        val remainingCards = db.flashcardDao().getAllCards().first()
        assertTrue(remainingCards.isEmpty())
    }

    @Test
    fun testBadgeDaoOperations() = runBlocking {
        val badge = CustomBadgeEntity(
            id = "badge_exam",
            name = "Exam 2026",
            colorHex = "#8B5CF6",
            bgTint = "#338B5CF6"
        )
        db.badgeDao().insertBadge(badge)

        val retrievedBadge = db.badgeDao().getBadgeById("badge_exam").first()
        assertNotNull(retrievedBadge)
        assertEquals("Exam 2026", retrievedBadge?.name)
    }
}
