package com.rudra.noorpath.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hadith")
data class HadithEntity(
    @PrimaryKey val id: Int,
    val book: String,
    val chapter: String,
    val hadithText: String,
    val reference: String
)
