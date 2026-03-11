package com.rudra.noorpath.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rudra.noorpath.data.database.entity.HadithEntity

@Dao
interface HadithDao {
    @Query("SELECT * FROM hadith ORDER BY id ASC")
    suspend fun getAllHadith(): List<HadithEntity>

    @Query("SELECT * FROM hadith WHERE book = :book ORDER BY id ASC")
    suspend fun getHadithByBook(book: String): List<HadithEntity>

    @Query("SELECT * FROM hadith ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomHadith(): HadithEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(hadiths: List<HadithEntity>)

    @Query("SELECT COUNT(*) FROM hadith")
    suspend fun getCount(): Int
}
