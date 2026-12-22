package com.kingmohammed.imageforge.data

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream

class ImageRepository(private val context: Context) {

    val dir: File by lazy {
        File(context.filesDir, "generated").apply { mkdirs() }
    }

    fun isVideoBytes(data: ByteArray): Boolean {
        if (data.size < 12) return false
        if (data[4] == 'f'.code.toByte() && data[5] == 't'.code.toByte() &&
            data[6] == 'y'.code.toByte() && data[7] == 'p'.code.toByte()) return true
        if (data[0] == 0x1A.toByte() && data[1] == 0x45.toByte() &&
            data[2] == 0xDF.toByte() && data[3] == 0xA3.toByte()) return true
        return false
    }

    fun detectImageExt(data: ByteArray): String {
        if (data.size >= 4) {
            if (data[0] == 0xFF.toByte() && data[1] == 0xD8.toByte()) return "jpg"
            if (data[0] == 0x89.toByte() && data[1] == 0x50.toByte() &&
                data[2] == 0x4E.toByte() && data[3] == 0x47.toByte()) return "png"
        }
        if (data.size >= 12 &&
            data[0] == 'R'.code.toByte() && data[1] == 'I'.code.toByte() &&
            data[2] == 'F'.code.toByte() && data[3] == 'F'.code.toByte() &&
            data[8] == 'W'.code.toByte() && data[9] == 'E'.code.toByte() &&
            data[10] == 'B'.code.toByte() && data[11] == 'P'.code.toByte()) return "webp"
        return "png"
    }

    fun saveMedia(jobId: String, data: ByteArray): File {
        val ext = detectImageExt(data)
        val f = File(dir, "$jobId.$ext")
        FileOutputStream(f).use { it.write(data) }
        return f
    }

    fun saveToDownloads(file: File): Boolean {
        return try {
            val ext = file.extension.lowercase()
            val mime = when (ext) {
                "jpg", "jpeg" -> "image/jpeg"
                "webp" -> "image/webp"
                else -> "image/png"
            }
            val name = "ImageForge_${System.currentTimeMillis()}.$ext"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                    put(MediaStore.MediaColumns.MIME_TYPE, mime)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = context.contentResolver.insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values
                ) ?: return false
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    file.inputStream().use { it.copyTo(out) }
                }
                true
            } else {
                val dest = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    name
                )
                file.inputStream().use { input ->
                    dest.outputStream().use { input.copyTo(it) }
                }
                true
            }
        } catch (e: Exception) {
            false
        }
    }
}
