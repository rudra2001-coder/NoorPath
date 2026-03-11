package com.rudra.noorpath.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "surah")
data class SurahEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val arabicName: String,
    val revelationPlace: String,
    val versesCount: Int
)
