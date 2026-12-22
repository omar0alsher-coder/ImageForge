package com.kingmohammed.imageforge.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import java.io.File
import java.io.FileOutputStream

class ImageRepository(private val context: Context) {

    private val dir: File by lazy {
        File(context.filesDir, "generated").apply { mkdirs() }
    }

    fun saveBase64ToAppDir(b64: String): File {
        val bytes = Base64.decode(b64, Base64.DEFAULT)
        val f = File(dir, "img_${System.currentTimeMillis()}.png")
        FileOutputStream(f).use { it.write(bytes) }
        return f
    }

    fun decodeFile(file: File): Bitmap? = BitmapFactory.decodeFile(file.absolutePath)

    // حفظ في مجلد التنزيلات
    fun saveToDownloads(file: File): Boolean {
        return try {
            val name = "ImageForge_${System.currentTimeMillis()}.png"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, name)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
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
