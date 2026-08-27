package com.sepfol.app.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "vault_items",
    indices = [
        Index(value = ["parentId"]),
        Index(value = ["name"]),
        Index(value = ["badgeId"])
    ]
)
data class VaultItemEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val isDirectory: Boolean,
    val parentId: String? = null,
    val sizeBytes: Long = 0L,
    val lastModified: Long = System.currentTimeMillis(),
    val mimeType: String? = null,
    val extension: String? = null,
    val tags: List<String> = emptyList(),
    val badgeId: String? = null,
    val contentData: String? = null
)
