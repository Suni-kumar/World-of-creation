package com.sepfol.app.data.repository

import com.sepfol.app.data.dao.VaultDao
import com.sepfol.app.data.entity.VaultItemEntity
import com.sepfol.app.domain.model.VaultItem
import com.sepfol.app.domain.model.toDomain
import com.sepfol.app.domain.model.toEntity
import com.sepfol.app.domain.repository.VaultRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

class VaultRepositoryImpl(
    private val vaultDao: VaultDao
) : VaultRepository {

    override fun getFolderContents(parentId: String?): Flow<List<VaultItem>> {
        return vaultDao.getFolderContents(parentId)
            .map { list -> list.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)
    }

    override fun getAllFiles(): Flow<List<VaultItem>> {
        return vaultDao.getAllItems()
            .map { list -> list.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)
    }

    override fun getVaultItemById(id: String): Flow<VaultItem?> {
        return vaultDao.getItemById(id)
            .map { it?.toDomain() }
            .flowOn(Dispatchers.IO)
    }

    override suspend fun createFolder(name: String, parentId: String?): Result<VaultItem> = withContext(Dispatchers.IO) {
        try {
            val sanitizedName = name.trim().ifEmpty { "New Folder" }
            val entity = VaultItemEntity(
                id = UUID.randomUUID().toString(),
                name = sanitizedName,
                isDirectory = true,
                parentId = parentId,
                sizeBytes = 0L,
                lastModified = System.currentTimeMillis(),
                mimeType = "inode/directory",
                extension = "",
                tags = emptyList(),
                badgeId = null,
                contentData = null
            )
            vaultDao.insertItem(entity)
            Result.success(entity.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createMarkdownNote(
        title: String,
        content: String,
        parentId: String?
    ): Result<VaultItem> = withContext(Dispatchers.IO) {
        try {
            val baseName = title.trim().ifEmpty { "Untitled Note" }
            val fullName = if (baseName.endsWith(".md", ignoreCase = true)) baseName else "$baseName.md"
            val entity = VaultItemEntity(
                id = UUID.randomUUID().toString(),
                name = fullName,
                isDirectory = false,
                parentId = parentId,
                sizeBytes = content.toByteArray(Charsets.UTF_8).size.toLong(),
                lastModified = System.currentTimeMillis(),
                mimeType = "text/markdown",
                extension = "md",
                tags = emptyList(),
                badgeId = null,
                contentData = content
            )
            vaultDao.insertItem(entity)
            Result.success(entity.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun importFile(
        name: String,
        mimeType: String,
        sizeBytes: Long,
        base64Content: String?,
        parentId: String?
    ): Result<VaultItem> = withContext(Dispatchers.IO) {
        try {
            val trimmedName = name.trim().ifEmpty { "Imported_${System.currentTimeMillis()}" }
            val extension = if (trimmedName.contains(".")) trimmedName.substringAfterLast(".").lowercase() else ""
            val entity = VaultItemEntity(
                id = UUID.randomUUID().toString(),
                name = trimmedName,
                isDirectory = false,
                parentId = parentId,
                sizeBytes = sizeBytes,
                lastModified = System.currentTimeMillis(),
                mimeType = mimeType.ifEmpty { "application/octet-stream" },
                extension = extension,
                tags = emptyList(),
                badgeId = null,
                contentData = base64Content
            )
            vaultDao.insertItem(entity)
            Result.success(entity.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun renameVaultItem(id: String, newName: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val existing = vaultDao.getItemByIdSync(id) ?: return@withContext Result.failure(IllegalArgumentException("Item not found: $id"))
            val cleanName = newName.trim().ifEmpty { existing.name }
            val ext = if (!existing.isDirectory && cleanName.contains(".")) {
                cleanName.substringAfterLast(".").lowercase()
            } else {
                existing.extension
            }
            val updated = existing.copy(
                name = cleanName,
                extension = ext,
                lastModified = System.currentTimeMillis()
            )
            vaultDao.updateItem(updated)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteVaultItems(ids: Set<String>): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            for (id in ids) {
                // Delete children recursively if folder
                deleteItemAndChildren(id)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun deleteItemAndChildren(id: String) {
        val directChildren = vaultDao.getFolderContentsSync(id)
        for (child in directChildren) {
            if (child.isDirectory) {
                deleteItemAndChildren(child.id)
            } else {
                vaultDao.deleteItemById(child.id)
            }
        }
        vaultDao.deleteItemById(id)
    }

    override suspend fun assignBadge(itemId: String, badgeId: String?): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val existing = vaultDao.getItemByIdSync(itemId) ?: return@withContext Result.failure(IllegalArgumentException("Item not found: $itemId"))
            vaultDao.updateItem(existing.copy(badgeId = badgeId, lastModified = System.currentTimeMillis()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateItemTags(itemId: String, tags: List<String>): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val existing = vaultDao.getItemByIdSync(itemId) ?: return@withContext Result.failure(IllegalArgumentException("Item not found: $itemId"))
            val formattedTags = tags.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            vaultDao.updateItem(existing.copy(tags = formattedTags, lastModified = System.currentTimeMillis()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
