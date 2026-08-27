package com.sepfol.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "custom_badges")
data class CustomBadgeEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val colorHex: String,
    val bgTint: String
)
