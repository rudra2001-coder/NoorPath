package com.rudra.noorpath.domain.models

data class Ayah(
    val id: Int,
    val surahId: Int,
    val ayahNumber: Int,
    val arabicText: String,
    val translationEn: String,
    val translationBn: String
)
