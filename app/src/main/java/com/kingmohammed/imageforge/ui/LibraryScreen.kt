package com.kingmohammed.imageforge.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.kingmohammed.imageforge.data.ImageRepository
import com.kingmohammed.imageforge.data.NudieClient
import com.kingmohammed.imageforge.data.TokenStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun LibraryScreen(nav: NavController) {
    val context = LocalContext.current
    val store = remember { TokenStore(context) }
    val repo = remember { ImageRepository(context) }
    val client = remember { NudieClient() }
    val scope = rememberCoroutineScope()

    val tokens by store.tokens.collectAsState(initial = emptyList())
    var files by remember { mutableStateOf<List<File>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf<File?>(null) }

    suspend fun loadCache() {
        files = withContext(Dispatchers.IO) {
            repo.dir.listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList()
        }
    }

    suspend fun syncFromApi() {
        val t = tokens.firstOrNull() ?: return
        val jobIds = withContext(Dispatchers.IO) { client.getGalleryIds(t, 50) }
        if (jobIds.isEmpty()) return
        withContext(Dispatchers.IO) {
            val cached = repo.dir.listFiles()?.map { it.nameWithoutExtension }?.toSet() ?: emptySet()
            jobIds.filter { it !in cached }.map { jid ->
                async {
                    try {
                        val media = client.downloadMedia(t, jid)
                        if (media != null) repo.saveMedia(jid, media)
                    } catch (_: Exception) {}
                }
            }.awaitAll()
        }
    }

    LaunchedEffect(Unit) {
        loading = true
        loadCache()
        try { syncFromApi() } catch (_: Exception) {}
        loadCache()
        loading = false
    }

    Box(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(listOf(Obsidian, DeepViolet))
    )) {
        Column(modifier = Modifier.fillMaxSize().systemBarsPadding().padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { nav.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                }
                Text("المكتبة", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))

            if (loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = NeonMagenta)
                }
            } else if (files.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("ما كو صور مولدة بعد", color = Color(0xFFB0A0C0), fontSize = 16.sp)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(files) { file ->
                        val isVid = file.extension == "mp4"
                        Box(modifier = Modifier.aspectRatio(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, NeonMagenta.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                            .clickable { selected = file }) {
                            if (isVid) {
                                VideoThumbnail(file = file, modifier = Modifier.fillMaxSize())
                                Icon(Icons.Default.PlayCircle, null, tint = Color.White,
                                    modifier = Modifier.size(48.dp).align(Alignment.Center))
                            } else {
                                Image(
                                    painter = rememberAsyncImagePainter(file),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selected?.let { file ->
        Dialog(onDismissRequest = { selected = null }) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                if (file.extension == "mp4") {
                    VideoPlayer(file = file, modifier = Modifier.fillMaxSize(), autoPlay = true)
                } else {
                    Image(
                        painter = rememberAsyncImagePainter(file),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                IconButton(
                    onClick = { selected = null },
                    modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(12.dp)
                        .background(Color(0x88000000), RoundedCornerShape(50))
                ) {
                    Icon(Icons.Default.Close, null, tint = Color.White)
                }

                Button(
                    onClick = {
                        scope.launch {
                            withContext(Dispatchers.IO) { repo.saveToDownloads(file) }
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                        .padding(20.dp).fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonMagenta, contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.Download, null)
                    Spacer(Modifier.width(8.dp))
                    Text("تنزيل", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}
