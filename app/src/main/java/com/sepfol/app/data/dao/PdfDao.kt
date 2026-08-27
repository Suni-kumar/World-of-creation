package com.sepfol.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.sepfol.app.data.entity.PdfHighlightEntity
import com.sepfol.app.data.entity.PdfPageNoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PdfDao {

    @Query("SELECT * FROM pdf_highlights WHERE fileId = :fileId ORDER BY pageNumber ASC")
    fun getHighlightsForFile(fileId: String): Flow<List<PdfHighlightEntity>>

    @Query("SELECT * FROM pdf_highlights WHERE fileId = :fileId AND pageNumber = :pageNumber")
    fun getHighlightsForPage(fileId: String, pageNumber: Int): Flow<List<PdfHighlightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlight(highlight: PdfHighlightEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlights(highlights: List<PdfHighlightEntity>)

    @Delete
    suspend fun deleteHighlight(highlight: PdfHighlightEntity)

    @Query("DELETE FROM pdf_highlights WHERE id = :id")
    suspend fun deleteHighlightById(id: String)

    @Query("DELETE FROM pdf_highlights WHERE fileId = :fileId")
    suspend fun deleteHighlightsForFile(fileId: String)

    @Query("SELECT * FROM pdf_page_notes WHERE fileId = :fileId ORDER BY pageNumber ASC, createdAt ASC")
    fun getNotesForFile(fileId: String): Flow<List<PdfPageNoteEntity>>

    @Query("SELECT * FROM pdf_page_notes WHERE fileId = :fileId AND pageNumber = :pageNumber ORDER BY createdAt ASC")
    fun getNotesForPage(fileId: String, pageNumber: Int): Flow<List<PdfPageNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: PdfPageNoteEntity)

    @Update
    suspend fun updateNote(note: PdfPageNoteEntity)

    @Delete
    suspend fun deleteNote(note: PdfPageNoteEntity)

    @Query("DELETE FROM pdf_page_notes WHERE id = :id")
    suspend fun deleteNoteById(id: String)

    @Query("DELETE FROM pdf_page_notes WHERE fileId = :fileId")
    suspend fun deleteNotesForFile(fileId: String)
}
