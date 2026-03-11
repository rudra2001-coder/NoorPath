package com.rudra.noorpath.data.repository

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

class AudioPlaybackRepository(private val context: Context) {

    private val _audioState = MutableStateFlow(AudioPlaybackState())
    val audioState: StateFlow<AudioPlaybackState> = _audioState.asStateFlow()

    private var currentReciter = "ar.alafasy"
    private var isPlaying = false

    companion object {
        val reciters = listOf(
            ReciterInfo("ar.alafasy", "Mishary Rashid Alafasy"),
            ReciterInfo("ar.abdulbasit", "Abdul Basit Abdus Samad"),
            ReciterInfo("ar.husary", "Mahmoud Khalil Al-Husary"),
            ReciterInfo("ar.minshawi", "Mohammed Siddiq Al-Minshawi"),
            ReciterInfo("ar.ayyub", "Abu Bakr al-Shatri")
        )

        private const val BASE_URL = "https://cdn.islamic.network/quran/audio/"
    }

    fun getAyahAudioUrl(reciter: String, surah: Int, ayah: Int): String {
        return "$BASE_URL$reciter/$surah/$ayah.mp3"
    }

    fun getSurahAudioUrl(reciter: String, surah: Int): String {
        return "$BASE_URL$reciter/$surah.mp3"
    }

    fun getAudioFilePath(reciter: String, surah: Int, ayah: Int? = null): String {
        val baseDir = File(context.filesDir, "audio/$reciter")
        return if (ayah != null) {
            File(baseDir, "${surah}_$ayah.mp3").absolutePath
        } else {
            File(baseDir, "$surah.mp3").absolutePath
        }
    }

    fun isAudioDownloaded(reciter: String, surah: Int, ayah: Int? = null): Boolean {
        return File(getAudioFilePath(reciter, surah, ayah)).exists()
    }

    fun downloadAyah() {
        _audioState.value = _audioState.value.copy(
            isLoading = true,
            currentAction = "Downloading ayah..."
        )
    }

    fun playAyah() {
        _audioState.value = _audioState.value.copy(
            isPlaying = true,
            isLoading = false
        )
    }

    fun pauseAudio() {
        _audioState.value = _audioState.value.copy(
            isPlaying = false
        )
    }

    fun stopAudio() {
        _audioState.value = _audioState.value.copy(
            isPlaying = false,
            currentSurah = null,
            currentAyah = null,
            progress = 0f
        )
    }

    fun setCurrentSurah(surahId: Int) {
        _audioState.value = _audioState.value.copy(
            currentSurah = surahId
        )
    }

    fun setCurrentAyah(ayahNumber: Int) {
        _audioState.value = _audioState.value.copy(
            currentAyah = ayahNumber
        )
    }

    fun setProgress(progress: Float) {
        _audioState.value = _audioState.value.copy(
            progress = progress
        )
    }

    fun setReciter(reciter: String) {
        currentReciter = reciter
    }

    fun getCurrentReciter(): String = currentReciter

    suspend fun downloadSurah(reciter: String, surah: Int) {
        _audioState.value = _audioState.value.copy(
            isLoading = true,
            currentAction = "Downloading surah..."
        )
    }

    fun cancelDownload() {
        _audioState.value = _audioState.value.copy(
            isLoading = false,
            currentAction = null
        )
    }

    fun deleteDownloadedAudio(reciter: String, surah: Int) {
        val file = File(context.filesDir, "audio/$reciter/$surah.mp3")
        if (file.exists()) {
            file.delete()
        }
    }

    fun getDownloadedSurahs(reciter: String): List<Int> {
        val dir = File(context.filesDir, "audio/$reciter")
        if (!dir.exists()) return emptyList()
        
        return dir.listFiles()
            ?.filter { it.extension == "mp3" }
            ?.mapNotNull { it.nameWithoutExtension.toIntOrNull() }
            ?: emptyList()
    }
}

data class ReciterInfo(
    val identifier: String,
    val name: String
)

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val currentSurah: Int? = null,
    val currentAyah: Int? = null,
    val progress: Float = 0f,
    val currentAction: String? = null
)
