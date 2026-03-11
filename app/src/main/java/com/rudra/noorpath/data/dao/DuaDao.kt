package com.rudra.noorpath.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rudra.noorpath.data.database.entity.DuaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DuaDao {
    @Query("SELECT * FROM dua ORDER BY id ASC")
    fun getAllDua(): Flow<List<DuaEntity>>

    @Query("SELECT * FROM dua WHERE category = :category ORDER BY id ASC")
    fun getDuaByCategory(category: String): Flow<List<DuaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(duas: List<DuaEntity>)

    @Query("SELECT COUNT(*) FROM dua")
    suspend fun getCount(): Int
}
