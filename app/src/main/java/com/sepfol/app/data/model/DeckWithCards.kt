package com.sepfol.app.data.model

import androidx.room.Embedded
import androidx.room.Relation
import com.sepfol.app.data.entity.FlashCardEntity
import com.sepfol.app.data.entity.FlashDeckEntity
import kotlinx.serialization.Serializable

@Serializable
data class DeckWithCards(
    @Embedded
    val deck: FlashDeckEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "deckId"
    )
    val cards: List<FlashCardEntity> = emptyList()
)
