package com.rudra.noorpath.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.toArgb
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import com.rudra.noorpath.domain.models.Ayah

object AyahImageGenerator {

    data class ShareConfig(
        val backgroundColor: Color = Color(0xFF1A237E),
        val textColor: Color = Color.White,
        val accentColor: Color = Color(0xFFFFD700),
        val fontSizeArabic: Float = 32f,
        val fontSizeTranslation: Float = 18f,
        val fontSizeReference: Float = 14f,
        val padding: Float = 48f,
        val showBorder: Boolean = true,
        val borderColor: Color = Color(0xFFFFD700)
    )

    fun generateShareImage(
        context: Context,
        ayah: Ayah,
        surahName: String,
        surahNameArabic: String,
        config: ShareConfig = ShareConfig()
    ): Intent {
        val bitmap = createAyahImage(ayah, surahName, surahNameArabic, config)
        val file = saveBitmapToCache(context, bitmap)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        return Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "﴾ ${ayah.arabicText} ﴿\n\n$surahNameArabic - $surahName\n${ayah.translationEn}\n\nShared via NoorPath")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun createAyahImage(
        ayah: Ayah,
        surahName: String,
        surahNameArabic: String,
        config: ShareConfig
    ): Bitmap {
        val width = 1080
        val height = 1920
        
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        drawBackground(canvas, width, height, config)
        
        val padding = config.padding.toInt()
        val contentWidth = width - (padding * 2)

        var currentY = padding.toFloat() + 200f

        currentY = drawSurahName(canvas, surahNameArabic, surahName, width, padding, currentY, config)
        
        currentY += 80f
        
        currentY = drawArabicText(canvas, ayah.arabicText, width, padding, currentY, contentWidth, config)
        
        currentY += 60f
        
        drawTranslation(canvas, ayah.translationEn, width, padding, currentY, contentWidth, config)
        
        drawFooter(canvas, width, height, config)

        return bitmap
    }

    private fun drawBackground(canvas: Canvas, width: Int, height: Int, config: ShareConfig) {
        val paint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    config.backgroundColor.toArgb(),
                    config.backgroundColor.copy(alpha = 0.8f).toArgb(),
                    AndroidColor.parseColor("#0D1B2A")
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        if (config.showBorder) {
            val borderPaint = Paint().apply {
                color = config.borderColor.toArgb()
                style = Paint.Style.STROKE
                strokeWidth = 8f
            }
            canvas.drawRect(24f, 24f, width - 24f, height - 24f, borderPaint)
        }
    }

    private fun drawSurahName(
        canvas: Canvas,
        surahNameArabic: String,
        surahName: String,
        width: Int,
        padding: Int,
        startY: Float,
        config: ShareConfig
    ): Float {
        var y = startY
        
        val arabicPaint = Paint().apply {
            color = config.accentColor.toArgb()
            textSize = 48f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText(surahNameArabic, width / 2f, y, arabicPaint)
        y += 60f

        val englishPaint = Paint().apply {
            color = config.textColor.copy(alpha = 0.7f).toArgb()
            textSize = 24f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(surahName, width / 2f, y, englishPaint)
        
        return y + 20f
    }

    private fun drawArabicText(
        canvas: Canvas,
        text: String,
        width: Int,
        padding: Int,
        startY: Float,
        contentWidth: Int,
        config: ShareConfig
    ): Float {
        val paint = Paint().apply {
            color = config.textColor.toArgb()
            textSize = config.fontSizeArabic
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create("sans", Typeface.NORMAL)
            isAntiAlias = true
        }

        val lines = wrapText(text, paint, contentWidth.toFloat())
        var y = startY
        
        lines.forEach { line ->
            canvas.drawText(line, width / 2f, y, paint)
            y += config.fontSizeArabic + 16f
        }
        
        return y
    }

    private fun drawTranslation(
        canvas: Canvas,
        text: String,
        width: Int,
        padding: Int,
        startY: Float,
        contentWidth: Int,
        config: ShareConfig
    ): Float {
        val paint = Paint().apply {
            color = config.textColor.copy(alpha = 0.85f).toArgb()
            textSize = config.fontSizeTranslation
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }

        val lines = wrapText(text, paint, contentWidth.toFloat() * 0.9f)
        var y = startY
        
        lines.forEach { line ->
            canvas.drawText(line, width / 2f, y, paint)
            y += config.fontSizeTranslation + 10f
        }
        
        return y
    }

    private fun drawFooter(canvas: Canvas, width: Int, height: Int, config: ShareConfig) {
        val paint = Paint().apply {
            color = config.accentColor.copy(alpha = 0.6f).toArgb()
            textSize = config.fontSizeReference
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(" NoorPath ", width / 2f, height - 60f, paint)
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var currentLine = StringBuilder()

        words.forEach { word ->
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(testLine) <= maxWidth) {
                currentLine = StringBuilder(testLine)
            } else {
                if (currentLine.isNotEmpty()) {
                    lines.add(currentLine.toString())
                }
                currentLine = StringBuilder(word)
            }
        }
        if (currentLine.isNotEmpty()) {
            lines.add(currentLine.toString())
        }
        return lines
    }

    private fun saveBitmapToCache(context: Context, bitmap: Bitmap): File {
        val file = File(context.cacheDir, "ayah_share_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return file
    }
}

@Composable
fun ShareAyahButton(
    ayah: Ayah,
    surahName: String,
    surahNameArabic: String,
    onShare: (Intent) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    
    androidx.compose.material3.IconButton(
        onClick = {
            val shareIntent = AyahImageGenerator.generateShareImage(
                context = context,
                ayah = ayah,
                surahName = surahName,
                surahNameArabic = surahNameArabic
            )
            onShare(shareIntent)
        }
    ) {
        Icon(
            imageVector = Icons.Default.Share,
            contentDescription = "Share Ayah",
            tint = MaterialTheme.colorScheme.primary
        )
    }
}
