package com.sepfol.app.data.repository

import com.sepfol.app.data.dao.BadgeDao
import com.sepfol.app.domain.model.CustomBadge
import com.sepfol.app.domain.model.toDomain
import com.sepfol.app.domain.model.toEntity
import com.sepfol.app.domain.repository.BadgeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class BadgeRepositoryImpl(
    private val badgeDao: BadgeDao
) : BadgeRepository {

    override fun getAllBadges(): Flow<List<CustomBadge>> {
        return badgeDao.getAllBadges()
            .map { list -> list.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)
    }

    override fun getBadgeById(id: String): Flow<CustomBadge?> {
        return badgeDao.getBadgeById(id)
            .map { it?.toDomain() }
            .flowOn(Dispatchers.IO)
    }

    override suspend fun insertBadge(badge: CustomBadge): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            badgeDao.insertBadge(badge.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateBadge(badge: CustomBadge): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            badgeDao.updateBadge(badge.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteBadge(badgeId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            badgeDao.deleteBadgeById(badgeId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
