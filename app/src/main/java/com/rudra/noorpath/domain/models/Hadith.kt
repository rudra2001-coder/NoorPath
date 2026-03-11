package com.rudra.noorpath.domain.models

data class Hadith(
    val id: Int,
    val book: String,
    val chapter: String,
    val hadithText: String,
    val reference: String
)
