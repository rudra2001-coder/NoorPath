package com.rudra.noorpath.data.repository

import com.rudra.noorpath.data.dao.DuaDao
import com.rudra.noorpath.data.database.entity.DuaEntity
import com.rudra.noorpath.domain.models.Dua
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DuaRepository @Inject constructor(
    private val duaDao: DuaDao
) {
    fun getAllDua(): Flow<List<Dua>> = duaDao.getAllDua().map { entities ->
        entities.map { it.toDomain() }
    }

    fun getDuaByCategory(category: String): Flow<List<Dua>> = duaDao.getDuaByCategory(category).map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun insertAll(duas: List<Dua>) {
        duaDao.insertAll(duas.map { it.toEntity() })
    }

    suspend fun getCount(): Int = duaDao.getCount()

    private fun DuaEntity.toDomain() = Dua(
        id = id,
        title = title,
        arabic = arabic,
        translation = translation,
        category = category,
        benefit = benefit
    )

    private fun Dua.toEntity() = DuaEntity(
        id = id,
        title = title,
        arabic = arabic,
        translation = translation,
        category = category,
        benefit = benefit
    )
}
