package com.sepfol.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.sepfol.app.data.entity.CustomBadgeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BadgeDao {

    @Query("SELECT * FROM custom_badges ORDER BY name ASC")
    fun getAllBadges(): Flow<List<CustomBadgeEntity>>

    @Query("SELECT * FROM custom_badges WHERE id = :id LIMIT 1")
    fun getBadgeById(id: String): Flow<CustomBadgeEntity?>

    @Query("SELECT * FROM custom_badges WHERE id = :id LIMIT 1")
    suspend fun getBadgeByIdSync(id: String): CustomBadgeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBadge(badge: CustomBadgeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBadges(badges: List<CustomBadgeEntity>)

    @Update
    suspend fun updateBadge(badge: CustomBadgeEntity)

    @Delete
    suspend fun deleteBadge(badge: CustomBadgeEntity)

    @Query("DELETE FROM custom_badges WHERE id = :id")
    suspend fun deleteBadgeById(id: String)
}
