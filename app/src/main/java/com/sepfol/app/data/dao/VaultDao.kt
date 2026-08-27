package com.sepfol.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.sepfol.app.data.entity.VaultItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultDao {

    @Query(
        """
        SELECT * FROM vault_items 
        WHERE (:parentId IS NULL AND parentId IS NULL) OR (parentId = :parentId)
        ORDER BY isDirectory DESC, name COLLATE NOCASE ASC
        """
    )
    fun getFolderContents(parentId: String?): Flow<List<VaultItemEntity>>

    @Query(
        """
        SELECT * FROM vault_items 
        WHERE (:parentId IS NULL AND parentId IS NULL) OR (parentId = :parentId)
        """
    )
    suspend fun getFolderContentsSync(parentId: String?): List<VaultItemEntity>

    @Query("SELECT * FROM vault_items ORDER BY isDirectory DESC, name COLLATE NOCASE ASC")
    fun getAllItems(): Flow<List<VaultItemEntity>>

    @Query("SELECT * FROM vault_items")
    suspend fun getAllItemsSync(): List<VaultItemEntity>

    @Query("SELECT * FROM vault_items WHERE id = :id LIMIT 1")
    fun getItemById(id: String): Flow<VaultItemEntity?>

    @Query("SELECT * FROM vault_items WHERE id = :id LIMIT 1")
    suspend fun getItemByIdSync(id: String): VaultItemEntity?

    @Query(
        """
        SELECT * FROM vault_items 
        WHERE name LIKE '%' || :query || '%' 
        ORDER BY isDirectory DESC, lastModified DESC
        """
    )
    fun searchItems(query: String): Flow<List<VaultItemEntity>>

    @Query(
        """
        SELECT * FROM vault_items 
        WHERE tags LIKE '%' || :tag || '%' 
        ORDER BY lastModified DESC
        """
    )
    fun getItemsByTag(tag: String): Flow<List<VaultItemEntity>>

    @Query("SELECT * FROM vault_items WHERE badgeId = :badgeId ORDER BY lastModified DESC")
    fun getItemsByBadge(badgeId: String): Flow<List<VaultItemEntity>>

    @Query("SELECT COUNT(*) FROM vault_items WHERE isDirectory = 0")
    fun getFilesCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM vault_items WHERE isDirectory = 1")
    fun getFoldersCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: VaultItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<VaultItemEntity>)

    @Update
    suspend fun updateItem(item: VaultItemEntity)

    @Delete
    suspend fun deleteItem(item: VaultItemEntity)

    @Query("DELETE FROM vault_items WHERE id = :id")
    suspend fun deleteItemById(id: String)

    @Delete
    suspend fun deleteItems(items: List<VaultItemEntity>)
}
