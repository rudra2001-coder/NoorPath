package com.rudra.noorpath.data.repository

import com.rudra.noorpath.data.dao.AyahDao
import com.rudra.noorpath.data.database.entity.AyahEntity
import com.rudra.noorpath.data.database.entity.AyahFtsEntity
import com.rudra.noorpath.domain.models.Ayah
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AyahRepository @Inject constructor(
    private val ayahDao: AyahDao
) {
    fun getAyahsBySurah(surahId: Int): Flow<List<Ayah>> = ayahDao.getAyahsBySurah(surahId).map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun getAyahsBySurahList(surahId: Int): List<Ayah> = 
        ayahDao.getAyahsBySurahList(surahId).map { it.toDomain() }

    suspend fun getAyahById(id: Int): Ayah? = ayahDao.getAyahById(id)?.toDomain()

    suspend fun getAyahByNumber(surahId: Int, ayahNumber: Int): Ayah? = 
        ayahDao.getAyahByNumber(surahId, ayahNumber)?.toDomain()

    suspend fun searchAyahs(query: String, limit: Int = 100): List<Ayah> = 
        ayahDao.searchAyahs(query, limit).map { it.toDomain() }

    fun searchAyahsFlow(query: String): Flow<List<Ayah>> = 
        ayahDao.searchAyahsFtsFlow(query).map { entities -> 
            entities.map { it.toDomain() } 
        }

    suspend fun getAyahsByTopic(topic: String): List<Ayah> = 
        ayahDao.getAyahsByTopic(0, topic).map { it.toDomain() }

    suspend fun insertAll(ayahs: List<Ayah>) {
        ayahDao.insertAll(ayahs.map { it.toEntity() })
    }

    suspend fun insertAllWithFts(ayahs: List<Ayah>) {
        ayahDao.insertAll(ayahs.map { it.toEntity() })
        val ftsEntities = ayahs.mapIndexed { index, ayah ->
            AyahFtsEntity(
                rowid = ayah.id,
                arabicText = ayah.arabicText,
                translationEn = ayah.translationEn,
                translationBn = ayah.translationBn
            )
        }
        ayahDao.insertAllFts(ftsEntities)
    }

    suspend fun getCount(): Int = ayahDao.getCount()

    private fun AyahEntity.toDomain() = Ayah(
        id = id,
        surahId = surahId,
        ayahNumber = ayahNumber,
        arabicText = arabicText,
        translationEn = translationEn,
        translationBn = translationBn
    )

    private fun Ayah.toEntity() = AyahEntity(
        id = id,
        surahId = surahId,
        ayahNumber = ayahNumber,
        arabicText = arabicText,
        translationEn = translationEn,
        translationBn = translationBn
    )
}
