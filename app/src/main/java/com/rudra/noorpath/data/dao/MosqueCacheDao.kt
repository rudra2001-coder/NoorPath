package com.rudra.noorpath.data.dao

import androidx.room.*
import com.rudra.noorpath.data.database.entity.MosqueCacheEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MosqueCacheDao {
    @Query("SELECT * FROM mosque_cache WHERE lastUpdated > :cutoffTime ORDER BY name ASC")
    suspend fun getRecentMosques(cutoffTime: Long): List<MosqueCacheEntity>

    @Query("SELECT * FROM mosque_cache ORDER BY name ASC")
    fun getAllMosques(): Flow<List<MosqueCacheEntity>>

    @Query("SELECT * FROM mosque_cache WHERE id = :id")
    suspend fun getMosqueById(id: String): MosqueCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(mosques: List<MosqueCacheEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(mosque: MosqueCacheEntity)

    @Delete
    suspend fun delete(mosque: MosqueCacheEntity)

    @Query("DELETE FROM mosque_cache")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM mosque_cache")
    suspend fun getCount(): Int

    @Query("DELETE FROM mosque_cache WHERE lastUpdated < :cutoffTime")
    suspend fun deleteOldEntries(cutoffTime: Long)
}
