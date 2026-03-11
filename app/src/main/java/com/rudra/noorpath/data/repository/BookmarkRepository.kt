package com.rudra.noorpath.data.repository

import com.rudra.noorpath.data.dao.BookmarkDao
import com.rudra.noorpath.data.database.entity.BookmarkEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookmarkRepository @Inject constructor(private val bookmarkDao: BookmarkDao) {

    fun getBookmarksByType(type: String): Flow<List<BookmarkEntity>> {
        return bookmarkDao.getBookmarksByType(type)
    }

    suspend fun getLastRead(): BookmarkEntity? {
        return bookmarkDao.getLastRead()
    }

    suspend fun getBookmark(surahId: Int, ayahNumber: Int, type: String): BookmarkEntity? {
        return bookmarkDao.getBookmark(surahId, ayahNumber, type)
    }

    suspend fun saveLastRead(surahId: Int, ayahNumber: Int) {
        bookmarkDao.deleteAllByType("LAST_READ")
        bookmarkDao.insert(
            BookmarkEntity(
                surahId = surahId,
                ayahNumber = ayahNumber,
                type = "LAST_READ"
            )
        )
    }

    suspend fun addFavorite(surahId: Int, ayahNumber: Int, note: String = "") {
        val existing = bookmarkDao.getBookmark(surahId, ayahNumber, "FAVORITE")
        if (existing == null) {
            bookmarkDao.insert(
                BookmarkEntity(
                    surahId = surahId,
                    ayahNumber = ayahNumber,
                    type = "FAVORITE",
                    note = note
                )
            )
        }
    }

    suspend fun removeFavorite(surahId: Int, ayahNumber: Int) {
        bookmarkDao.deleteByAyah(surahId, ayahNumber, "FAVORITE")
    }

    suspend fun addMemorization(surahId: Int, ayahNumber: Int, note: String = "") {
        val existing = bookmarkDao.getBookmark(surahId, ayahNumber, "MEMORIZATION")
        if (existing == null) {
            bookmarkDao.insert(
                BookmarkEntity(
                    surahId = surahId,
                    ayahNumber = ayahNumber,
                    type = "MEMORIZATION",
                    note = note
                )
            )
        }
    }

    suspend fun removeMemorization(surahId: Int, ayahNumber: Int) {
        bookmarkDao.deleteByAyah(surahId, ayahNumber, "MEMORIZATION")
    }

    suspend fun deleteBookmark(bookmark: BookmarkEntity) {
        bookmarkDao.delete(bookmark)
    }
}
