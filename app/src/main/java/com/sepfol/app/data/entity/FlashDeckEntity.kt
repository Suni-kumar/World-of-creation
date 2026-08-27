package com.sepfol.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "flash_decks")
data class FlashDeckEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val paletteIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val lastStudiedAt: Long? = null
)
