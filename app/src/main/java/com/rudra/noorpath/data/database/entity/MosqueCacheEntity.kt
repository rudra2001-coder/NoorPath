package com.rudra.noorpath.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mosque_cache")
data class MosqueCacheEntity(
    @PrimaryKey val id: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val facilities: String = "",
    val rating: Float? = null,
    val lastUpdated: Long = System.currentTimeMillis()
)
