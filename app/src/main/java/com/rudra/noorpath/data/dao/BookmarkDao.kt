package com.rudra.noorpath.data.dao

import androidx.room.*
import com.rudra.noorpath.data.database.entity.BookmarkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmark WHERE type = :type ORDER BY createdAt DESC")
    fun getBookmarksByType(type: String): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmark WHERE type = 'LAST_READ' ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLastRead(): BookmarkEntity?

    @Query("SELECT * FROM bookmark WHERE surahId = :surahId AND ayahNumber = :ayahNumber AND type = :type")
    suspend fun getBookmark(surahId: Int, ayahNumber: Int, type: String): BookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookmark: BookmarkEntity)

    @Delete
    suspend fun delete(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmark WHERE surahId = :surahId AND ayahNumber = :ayahNumber AND type = :type")
    suspend fun deleteByAyah(surahId: Int, ayahNumber: Int, type: String)

    @Query("DELETE FROM bookmark WHERE type = :type")
    suspend fun deleteAllByType(type: String)
}
