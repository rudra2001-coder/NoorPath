package com.rudra.noorpath.audio

import android.content.Context
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class AudioDownload(
    val surahNumber: Int,
    val reciterId: String,
    val status: DownloadStatus,
    val progress: Float = 0f,
    val error: String? = null
)

enum class DownloadStatus {
    QUEUED,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    FAILED,
    CANCELLED
}

class AudioDownloadManager(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val downloadJobs = mutableMapOf<Int, Job>()
    
    private val _downloadQueue = MutableStateFlow<List<AudioDownload>>(emptyList())
    val downloadQueue: StateFlow<List<AudioDownload>> = _downloadQueue.asStateFlow()

    private val _activeDownloads = MutableStateFlow<Set<Int>>(emptySet())
    val activeDownloads: StateFlow<Set<Int>> = _activeDownloads.asStateFlow()

    companion object {
        private const val BASE_URL = "https://cdn.islamic.network/quran/audio/"
        private const val MAX_PARALLEL_DOWNLOADS = 3
        
        fun getAudioDir(context: Context, reciterId: String): File {
            return File(context.filesDir, "audio/$reciterId").also { it.mkdirs() }
        }
    }

    fun getDownloadedSurahs(reciterId: String): List<Int> {
        val dir = getAudioDir(context, reciterId)
        if (!dir.exists()) return emptyList()
        
        return dir.listFiles()
            ?.filter { it.extension == "mp3" }
            ?.mapNotNull { it.nameWithoutExtension.toIntOrNull() }
            ?.sorted()
            ?: emptyList()
    }

    fun isDownloaded(reciterId: String, surahNumber: Int): Boolean {
        val file = File(getAudioDir(context, reciterId), "$surahNumber.mp3")
        return file.exists() && file.length() > 0
    }

    fun downloadSurah(surahNumber: Int, reciterId: String) {
        if (isDownloaded(reciterId, surahNumber)) return
        
        val download = AudioDownload(
            surahNumber = surahNumber,
            reciterId = reciterId,
            status = DownloadStatus.QUEUED
        )
        
        updateQueue(download)
        
        processQueue()
    }

    fun downloadMultiple(surahNumbers: List<Int>, reciterId: String) {
        surahNumbers.forEach { surah ->
            if (!isDownloaded(reciterId, surah)) {
                val download = AudioDownload(
                    surahNumber = surah,
                    reciterId = reciterId,
                    status = DownloadStatus.QUEUED
                )
                updateQueue(download)
            }
        }
        processQueue()
    }

    fun pauseDownload(surahNumber: Int) {
        downloadJobs[surahNumber]?.cancel()
        downloadJobs.remove(surahNumber)
        
        updateDownloadStatus(surahNumber, DownloadStatus.PAUSED)
    }

    fun cancelDownload(surahNumber: Int) {
        downloadJobs[surahNumber]?.cancel()
        downloadJobs.remove(surahNumber)
        
        updateDownloadStatus(surahNumber, DownloadStatus.CANCELLED)
        removeFromQueue(surahNumber)
    }

    fun cancelAllDownloads() {
        downloadJobs.values.forEach { it.cancel() }
        downloadJobs.clear()
        
        _downloadQueue.value = emptyList()
    }

    fun deleteSurah(reciterId: String, surahNumber: Int) {
        val file = File(getAudioDir(context, reciterId), "$surahNumber.mp3")
        if (file.exists()) {
            file.delete()
        }
    }

    fun deleteAllDownloads(reciterId: String) {
        val dir = getAudioDir(context, reciterId)
        dir.listFiles()?.forEach { it.delete() }
    }

    fun getStorageUsed(reciterId: String): Long {
        val dir = getAudioDir(context, reciterId)
        return dir.listFiles()?.sumOf { it.length() } ?: 0L
    }

    fun getFormattedStorageUsed(reciterId: String): String {
        val bytes = getStorageUsed(reciterId)
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            bytes < 1024 * 1024 * 1024 -> "${bytes / (1024 * 1024)} MB"
            else -> "${bytes / (1024 * 1024 * 1024)} GB"
        }
    }

    private fun processQueue() {
        val activeCount = _activeDownloads.value.size
        if (activeCount >= MAX_PARALLEL_DOWNLOADS) return

        val queued = _downloadQueue.value.filter { it.status == DownloadStatus.QUEUED }
        val toStart = queued.take(MAX_PARALLEL_DOWNLOADS - activeCount)

        toStart.forEach { download ->
            startDownload(download.surahNumber, download.reciterId)
        }
    }

    private fun startDownload(surahNumber: Int, reciterId: String) {
        updateDownloadStatus(surahNumber, DownloadStatus.DOWNLOADING)
        
        val job = scope.launch {
            try {
                val url = "$BASE_URL$reciterId/$surahNumber.mp3"
                val file = File(getAudioDir(context, reciterId), "$surahNumber.mp3")
                
                val connection = URL(url).openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 30000
                connection.readTimeout = 30000
                
                val fileLength = connection.contentLength
                var downloadedLength = 0L
                
                connection.inputStream.use { input ->
                    file.outputStream().use { output ->
                        val buffer = ByteArray(4096)
                        var bytesRead: Int
                        
                        while (input.read(buffer).also { bytesRead = it } != -1) {
                            if (!isActive) {
                                updateDownloadStatus(surahNumber, DownloadStatus.CANCELLED)
                                file.delete()
                                return@launch
                            }
                            
                            output.write(buffer, 0, bytesRead)
                            downloadedLength += bytesRead
                            
                            val progress = if (fileLength > 0) {
                                downloadedLength.toFloat() / fileLength
                            } else 0f
                            
                            updateProgress(surahNumber, progress)
                        }
                    }
                }
                
                updateDownloadStatus(surahNumber, DownloadStatus.COMPLETED)
                
            } catch (e: Exception) {
                updateDownloadError(surahNumber, e.message ?: "Download failed")
            } finally {
                downloadJobs.remove(surahNumber)
                _activeDownloads.value = _activeDownloads.value - surahNumber
                processQueue()
            }
        }
        
        downloadJobs[surahNumber] = job
        _activeDownloads.value = _activeDownloads.value + surahNumber
    }

    private fun updateQueue(download: AudioDownload) {
        val current = _downloadQueue.value.toMutableList()
        val existing = current.indexOfFirst { it.surahNumber == download.surahNumber }
        
        if (existing >= 0) {
            current[existing] = download
        } else {
            current.add(download)
        }
        
        _downloadQueue.value = current
    }

    private fun updateDownloadStatus(surahNumber: Int, status: DownloadStatus) {
        val current = _downloadQueue.value.toMutableList()
        val index = current.indexOfFirst { it.surahNumber == surahNumber }
        
        if (index >= 0) {
            current[index] = current[index].copy(status = status, progress = if (status == DownloadStatus.COMPLETED) 1f else current[index].progress)
            _downloadQueue.value = current
        }
    }

    private fun updateProgress(surahNumber: Int, progress: Float) {
        val current = _downloadQueue.value.toMutableList()
        val index = current.indexOfFirst { it.surahNumber == surahNumber }
        
        if (index >= 0) {
            current[index] = current[index].copy(progress = progress)
            _downloadQueue.value = current
        }
    }

    private fun updateDownloadError(surahNumber: Int, error: String) {
        val current = _downloadQueue.value.toMutableList()
        val index = current.indexOfFirst { it.surahNumber == surahNumber }
        
        if (index >= 0) {
            current[index] = current[index].copy(status = DownloadStatus.FAILED, error = error)
            _downloadQueue.value = current
        }
    }

    private fun removeFromQueue(surahNumber: Int) {
        _downloadQueue.value = _downloadQueue.value.filter { it.surahNumber != surahNumber }
    }

    fun onCleared() {
        scope.cancel()
    }
}
