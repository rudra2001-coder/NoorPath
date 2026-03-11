package com.rudra.noorpath.domain.models

data class Surah(
    val id: Int,
    val name: String,
    val arabicName: String,
    val revelationPlace: String,
    val versesCount: Int
)
