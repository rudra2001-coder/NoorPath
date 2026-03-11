package com.rudra.noorpath.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dua")
data class DuaEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val arabic: String,
    val translation: String,
    val category: String,
    val benefit: String
)
