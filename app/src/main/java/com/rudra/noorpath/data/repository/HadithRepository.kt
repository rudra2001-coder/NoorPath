package com.rudra.noorpath.data.repository

import com.rudra.noorpath.data.dao.HadithDao
import com.rudra.noorpath.data.database.entity.HadithEntity
import com.rudra.noorpath.domain.models.Hadith
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HadithRepository @Inject constructor(
    private val hadithDao: HadithDao
) {
    suspend fun getAllHadith(): List<Hadith> = hadithDao.getAllHadith().map { it.toDomain() }

    suspend fun getHadithByBook(book: String): List<Hadith> = hadithDao.getHadithByBook(book).map { it.toDomain() }

    suspend fun getRandomHadith(): Hadith? = hadithDao.getRandomHadith()?.toDomain()

    suspend fun insertAll(hadiths: List<Hadith>) {
        hadithDao.insertAll(hadiths.map { it.toEntity() })
    }

    suspend fun getCount(): Int = hadithDao.getCount()

    private fun HadithEntity.toDomain() = Hadith(
        id = id,
        book = book,
        chapter = chapter,
        hadithText = hadithText,
        reference = reference
    )

    private fun Hadith.toEntity() = HadithEntity(
        id = id,
        book = book,
        chapter = chapter,
        hadithText = hadithText,
        reference = reference
    )
}
