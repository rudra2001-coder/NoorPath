package com.rudra.noorpath.data.dao

import androidx.room.*
import com.rudra.noorpath.data.database.entity.AyahEntity
import com.rudra.noorpath.data.database.entity.AyahFtsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AyahDao {
    @Query("SELECT * FROM ayah WHERE surahId = :surahId ORDER BY ayahNumber ASC")
    fun getAyahsBySurah(surahId: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayah WHERE surahId = :surahId ORDER BY ayahNumber ASC")
    suspend fun getAyahsBySurahList(surahId: Int): List<AyahEntity>

    @Query("SELECT * FROM ayah WHERE id = :id")
    suspend fun getAyahById(id: Int): AyahEntity?

    @Query("SELECT * FROM ayah WHERE surahId = :surahId AND ayahNumber = :ayahNumber")
    suspend fun getAyahByNumber(surahId: Int, ayahNumber: Int): AyahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(ayahs: List<AyahEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllFts(ayahs: List<AyahFtsEntity>)

    @Query("SELECT COUNT(*) FROM ayah")
    suspend fun getCount(): Int

    @Query("""
        SELECT ayah.* FROM ayah 
        JOIN ayah_fts ON ayah.rowid = ayah_fts.rowid
        WHERE ayah_fts MATCH :query
        ORDER BY CAST(surahId AS INTEGER), CAST(ayahNumber AS INTEGER)
        LIMIT :limit
    """)
    suspend fun searchAyahsFts(query: String, limit: Int = 100): List<AyahEntity>

    @Query("""
        SELECT ayah.* FROM ayah 
        JOIN ayah_fts ON ayah.rowid = ayah_fts.rowid
        WHERE ayah_fts MATCH :query
        ORDER BY CAST(surahId AS INTEGER), CAST(ayahNumber AS INTEGER)
    """)
    fun searchAyahsFtsFlow(query: String): Flow<List<AyahEntity>>

    @Query("""
        SELECT * FROM ayah 
        WHERE arabicText LIKE '%' || :query || '%' 
           OR translationEn LIKE '%' || :query || '%'
           OR translationBn LIKE '%' || :query || '%'
        ORDER BY surahId, ayahNumber
        LIMIT :limit
    """)
    suspend fun searchAyahsBasic(query: String, limit: Int = 100): List<AyahEntity>

    @Query("SELECT * FROM ayah WHERE surahId = :surahId AND (translationEn LIKE '%' || :topic || '%' OR translationBn LIKE '%' || :topic || '%')")
    suspend fun getAyahsByTopic(surahId: Int, topic: String): List<AyahEntity>

    suspend fun searchAyahs(query: String, limit: Int = 100): List<AyahEntity> {
        return try {
            val ftsQuery = query.trim()
                .split(" ")
                .filter { it.isNotBlank() }
                .joinToString(" ") { "$it*" }
            
            if (ftsQuery.isNotBlank()) {
                searchAyahsFts(ftsQuery, limit)
            } else {
                searchAyahsBasic(query, limit)
            }
        } catch (e: Exception) {
            searchAyahsBasic(query, limit)
        }
    }
}
