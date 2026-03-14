package com.rudra.noorpath.data.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bookmark",
    indices = [
        Index(value = ["surahId", "ayahNumber"]),
        Index(value = ["type"])
    ]
)
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val surahId: Int,
    val ayahNumber: Int,
    val type: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

enum class BookmarkType {
    LAST_READ,
    FAVORITE,
    MEMORIZATION
}
