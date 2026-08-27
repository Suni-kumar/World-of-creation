package com.sepfol.app.data.repository

import com.sepfol.app.data.dao.PdfDao
import com.sepfol.app.domain.model.PdfHighlight
import com.sepfol.app.domain.model.PdfPageNote
import com.sepfol.app.domain.model.toDomain
import com.sepfol.app.domain.model.toEntity
import com.sepfol.app.domain.repository.PdfAnnotationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class PdfAnnotationRepositoryImpl(
    private val pdfDao: PdfDao
) : PdfAnnotationRepository {

    override fun getHighlights(fileId: String): Flow<List<PdfHighlight>> {
        return pdfDao.getHighlightsForFile(fileId)
            .map { list -> list.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)
    }

    override suspend fun addHighlight(highlight: PdfHighlight): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            pdfDao.insertHighlight(highlight.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removeHighlight(highlightId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            pdfDao.deleteHighlightById(highlightId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getPageNotes(fileId: String): Flow<List<PdfPageNote>> {
        return pdfDao.getNotesForFile(fileId)
            .map { list -> list.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)
    }

    override suspend fun addOrUpdatePageNote(note: PdfPageNote): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            pdfDao.insertNote(note.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deletePageNote(noteId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            pdfDao.deleteNoteById(noteId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
