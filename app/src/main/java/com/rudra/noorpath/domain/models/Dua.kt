package com.rudra.noorpath.domain.models

data class Dua(
    val id: Int,
    val title: String,
    val arabic: String,
    val translation: String,
    val category: String,
    val benefit: String
)
