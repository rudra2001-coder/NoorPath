package com.rudra.noorpath.data.repository

import com.rudra.noorpath.data.dao.AyahDao
import com.rudra.noorpath.data.database.entity.AyahEntity
import com.rudra.noorpath.domain.models.Ayah
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioRepository @Inject constructor(
    private val ayahDao: AyahDao
) {
    fun getAyahsBySurah(surahId: Int): Flow<List<Ayah>> = ayahDao.getAyahsBySurah(surahId).map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun getAyahById(id: Int): Ayah? = ayahDao.getAyahById(id)?.toDomain()

    suspend fun insertAll(ayahs: List<Ayah>) {
        ayahDao.insertAll(ayahs.map { it.toEntity() })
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
