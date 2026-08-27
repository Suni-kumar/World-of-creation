package com.sepfol.app.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "flash_cards",
    foreignKeys = [
        ForeignKey(
            entity = FlashDeckEntity::class,
            parentColumns = ["id"],
            childColumns = ["deckId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["deckId"])
    ]
)
data class FlashCardEntity(
    @PrimaryKey
    val id: String,
    val deckId: String,
    val question: String,
    val answer: String,
    val isMastered: Boolean = false,
    val tags: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)
