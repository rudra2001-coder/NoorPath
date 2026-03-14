package com.rudra.noorpath.data.database.entity

import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ayah",
    indices = [
        Index(value = ["surahId"]),
        Index(value = ["surahId", "ayahNumber"])
    ]
)
data class AyahEntity(
    @PrimaryKey val id: Int,
    val surahId: Int,
    val ayahNumber: Int,
    val arabicText: String,
    val translationEn: String,
    val translationBn: String
)

@Entity(tableName = "ayah_fts")
@Fts4(contentEntity = AyahEntity::class)
data class AyahFtsEntity(
    @PrimaryKey val rowid: Int,
    val arabicText: String,
    val translationEn: String,
    val translationBn: String
)
