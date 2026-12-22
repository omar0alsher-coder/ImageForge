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

    fun saveMedia(jobId: String, data: ByteArray): File {
        val ext = if (isVideoBytes(data)) "mp4" else "png"
        val f = File(dir, "$jobId.$ext")
        FileOutputStream(f).use { it.write(data) }
        return f
    }

    fun saveToDownloads(file: File): Boolean {
        return try {
            val isVideo = file.extension == "mp4"
            val name = "NudieForge_${System.currentTimeMillis()}.${file.extension}"
            val mime = if (isVideo) "video/mp4" else "image/png"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                    put(MediaStore.MediaColumns.MIME_TYPE, mime)
                    put(MediaStore.MediaColumns.RELATIVE_PATH,
                        if (isVideo) Environment.DIRECTORY_MOVIES
                        else Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = context.contentResolver.insert(
                    if (isVideo) MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    else MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    values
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
        } catch (e: Exception) { false }
    }
}
