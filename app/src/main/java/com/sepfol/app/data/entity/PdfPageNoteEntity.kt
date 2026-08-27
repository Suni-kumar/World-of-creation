package com.sepfol.app.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "pdf_page_notes",
    foreignKeys = [
        ForeignKey(
            entity = VaultItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["fileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["fileId"])
    ]
)
data class PdfPageNoteEntity(
    @PrimaryKey
    val id: String,
    val fileId: String,
    val pageNumber: Int,
    val noteText: String,
    val createdAt: Long = System.currentTimeMillis()
)
