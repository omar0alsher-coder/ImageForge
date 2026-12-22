package com.kingmohammed.imageforge.ui

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.widget.VideoView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import java.io.File

@Composable
fun VideoThumbnail(file: File, modifier: Modifier = Modifier) {
    val bitmap: Bitmap? = remember(file.absolutePath) {
        try {
            val r = MediaMetadataRetriever()
            r.setDataSource(file.absolutePath)
            val frame = r.getFrameAtTime(0)
            r.release()
            frame
        } catch (e: Exception) {
            null
        }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(modifier = modifier.background(Color(0xFF241436)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.VideoFile, null, tint = NeonCyan, modifier = Modifier.size(48.dp))
        }
    }
}

@Composable
fun VideoPlayer(file: File, modifier: Modifier = Modifier, autoPlay: Boolean = false) {
    AndroidView(
        factory = { ctx ->
            VideoView(ctx).apply {
                setVideoPath(file.absolutePath)
                setOnPreparedListener { mp ->
                    mp.isLooping = true
                    if (autoPlay) start()
                }
            }
        },
        modifier = modifier
    )
}
