package com.sepfol.app.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream

data class IngestedFileInfo(
    val name: String,
    val mimeType: String,
    val sizeBytes: Long,
    val base64Content: String?
)

object FileIngestionUtil {

    suspend fun processUri(context: Context, uri: Uri): IngestedFileInfo? = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            var name = "imported_file_${System.currentTimeMillis()}"
            var size: Long = 0L

            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIndex != -1) {
                        name = cursor.getString(nameIndex) ?: name
                    }
                    if (sizeIndex != -1) {
                        size = cursor.getLong(sizeIndex)
                    }
                }
            }

            val mimeType = contentResolver.getType(uri) ?: when {
                name.endsWith(".pdf", ignoreCase = true) -> "application/pdf"
                name.endsWith(".md", ignoreCase = true) -> "text/markdown"
                name.endsWith(".txt", ignoreCase = true) -> "text/plain"
                name.endsWith(".png", ignoreCase = true) -> "image/png"
                name.endsWith(".jpg", ignoreCase = true) || name.endsWith(".jpeg", ignoreCase = true) -> "image/jpeg"
                else -> "application/octet-stream"
            }

            val base64 = contentResolver.openInputStream(uri)?.use { inputStream ->
                // For files <= 10MB, encode to base64 so they can be stored/viewed offline
                if (size <= 10 * 1024 * 1024) {
                    val bytes = inputStream.readBytes()
                    if (size == 0L) size = bytes.size.toLong()
                    Base64.encodeToString(bytes, Base64.NO_WRAP)
                } else {
                    null
                }
            }

            IngestedFileInfo(
                name = name,
                mimeType = mimeType,
                sizeBytes = size,
                base64Content = base64
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
