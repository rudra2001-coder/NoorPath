package com.rudra.noorpath.translation

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.ZipInputStream

data class TranslationPack(
    val id: String,
    val name: String,
    val language: String,
    val size: String,
    val downloadUrl: String
)

data class TranslationDownloadState(
    val isDownloading: Boolean = false,
    val progress: Float = 0f,
    val currentPack: String = ""
)

object TranslationManager {

    val availableTranslations = listOf(
        TranslationPack(
            id = "en_sahih",
            name = "Saheeh International",
            language = "English",
            size = "2.5 MB",
            downloadUrl = "https://github.com/noorpath/translations/raw/main/en_sahih.zip"
        ),
        TranslationPack(
            id = "bn_bengali",
            name = "Bengali Translation",
            language = "Bangla",
            size = "2.3 MB",
            downloadUrl = "https://github.com/noorpath/translations/raw/main/bn_bengali.zip"
        ),
        TranslationPack(
            id = "ur_urdu",
            name = "Urdu Translation",
            language = "Urdu",
            size = "2.8 MB",
            downloadUrl = "https://github.com/noorpath/translations/raw/main/ur_urdu.zip"
        ),
        TranslationPack(
            id = "id_indonesian",
            name = "Indonesian Translation",
            language = "Indonesian",
            size = "2.1 MB",
            downloadUrl = "https://github.com/noorpath/translations/raw/main/id_indonesian.zip"
        ),
        TranslationPack(
            id = "tr_turkish",
            name = "Turkish Translation",
            language = "Turkish",
            size = "2.4 MB",
            downloadUrl = "https://github.com/noorpath/translations/raw/main/tr_turkish.zip"
        ),
        TranslationPack(
            id = "es_spanish",
            name = "Spanish Translation",
            language = "Spanish",
            size = "2.2 MB",
            downloadUrl = "https://github.com/noorpath/translations/raw/main/es_spanish.zip"
        ),
        TranslationPack(
            id = "fr_french",
            name = "French Translation",
            language = "French",
            size = "2.3 MB",
            downloadUrl = "https://github.com/noorpath/translations/raw/main/fr_french.zip"
        ),
        TranslationPack(
            id = "de_german",
            name = "German Translation",
            language = "German",
            size = "2.4 MB",
            downloadUrl = "https://github.com/noorpath/translations/raw/main/de_german.zip"
        )
    )

    private fun getTranslationDir(context: Context): File {
        return File(context.filesDir, "translations").also { it.mkdirs() }
    }

    fun isTranslationDownloaded(packId: String): Boolean {
        return false
    }

    suspend fun downloadTranslation(
        context: Context,
        pack: TranslationPack,
        onProgress: (Float) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val dir = getTranslationDir(context)
            val tempFile = File(dir, "${pack.id}.zip")
            
            val url = URL(pack.downloadUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 30000
            connection.readTimeout = 30000
            
            val fileLength = connection.contentLength
            var downloadedLength = 0L
            
            connection.inputStream.use { input ->
                tempFile.outputStream().use { output ->
                    val buffer = ByteArray(4096)
                    var bytesRead: Int
                    
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                        downloadedLength += bytesRead
                        
                        if (fileLength > 0) {
                            onProgress(downloadedLength.toFloat() / fileLength)
                        }
                    }
                }
            }
            
            unzipTranslation(tempFile, File(dir, pack.id))
            tempFile.delete()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun unzipTranslation(zipFile: File, destDir: File) {
        destDir.mkdirs()
        
        ZipInputStream(zipFile.inputStream()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val file = File(destDir, entry.name)
                
                if (entry.isDirectory) {
                    file.mkdirs()
                } else {
                    file.parentFile?.mkdirs()
                    file.outputStream().use { fos ->
                        zis.copyTo(fos)
                    }
                }
                
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
    }

    fun deleteTranslation(packId: String) {
    }

    fun getDownloadedTranslations(): List<String> {
        return emptyList()
    }
}
