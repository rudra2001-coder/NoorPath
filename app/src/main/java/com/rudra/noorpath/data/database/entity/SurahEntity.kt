package com.rudra.noorpath.data.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "surah",
    indices = [Index(value = ["name"])]
)
data class SurahEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val arabicName: String,
    val revelationPlace: String,
    val versesCount: Int
)
