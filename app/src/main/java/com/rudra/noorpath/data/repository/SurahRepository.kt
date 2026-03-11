package com.rudra.noorpath.data.repository

import com.rudra.noorpath.data.dao.SurahDao
import com.rudra.noorpath.data.database.entity.SurahEntity
import com.rudra.noorpath.domain.models.Surah
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SurahRepository @Inject constructor(
    private val surahDao: SurahDao
) {
    fun getAllSurah(): Flow<List<Surah>> = surahDao.getAllSurah().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun getSurahById(id: Int): Surah? = surahDao.getSurahById(id)?.toDomain()

    suspend fun insertAll(surahs: List<Surah>) {
        surahDao.insertAll(surahs.map { it.toEntity() })
    }

    suspend fun getCount(): Int = surahDao.getCount()

    private fun SurahEntity.toDomain() = Surah(
        id = id,
        name = name,
        arabicName = arabicName,
        revelationPlace = revelationPlace,
        versesCount = versesCount
    )

    private fun Surah.toEntity() = SurahEntity(
        id = id,
        name = name,
        arabicName = arabicName,
        revelationPlace = revelationPlace,
        versesCount = versesCount
    )
}
