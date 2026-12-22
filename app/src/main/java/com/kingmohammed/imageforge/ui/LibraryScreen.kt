package com.kingmohammed.imageforge.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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
            repo.dir.listFiles()
                ?.filter { it.extension.lowercase() in setOf("png", "jpg", "jpeg", "webp") }
                ?.sortedByDescending { it.lastModified() } ?: emptyList()
        }
    }

    suspend fun syncFromApi() {
        if (tokens.isEmpty()) return
        withContext(Dispatchers.IO) {
            val cached = repo.dir.listFiles()?.map { it.nameWithoutExtension }?.toSet() ?: emptySet()
            val toFetch = mutableListOf<Pair<String, String>>()
            for (tok in tokens) {
                try {
                    val ids = client.getGalleryIds(tok, 100)
                    for (jid in ids) {
                        if (jid !in cached) toFetch.add(tok to jid)
                    }
                } catch (_: Exception) {}
            }
            toFetch.distinctBy { it.second }.map { (tok, jid) ->
                async {
                    try {
                        val media = client.downloadMedia(tok, jid)
                        if (media != null && !repo.isVideoBytes(media)) {
                            repo.saveMedia(jid, media)
                        }
                    } catch (_: Exception) {}
                }
            }.awaitAll()
        }
    }

    suspend fun refresh() {
        loading = true
        loadCache()
        try { syncFromApi() } catch (_: Exception) {}
        loadCache()
        loading = false
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                scope.launch { refresh() }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(listOf(Obsidian, DeepViolet))
    )) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "المكتبة",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { scope.launch { refresh() } }) {
                    Icon(Icons.Default.Refresh, null, tint = NeonCyan)
                }
            }

            Spacer(Modifier.height(16.dp))

            if (loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = NeonMagenta)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "جاري تحميل الصور...",
                            color = NeonCyan,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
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
                    items(files, key = { it.absolutePath }) { file ->
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .border(1.dp, NeonMagenta.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                                .clickable { selected = file }
                        ) {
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

    selected?.let { file ->
        Dialog(onDismissRequest = { selected = null }) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                Image(
                    painter = rememberAsyncImagePainter(file),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )

                IconButton(
                    onClick = { selected = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(12.dp)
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
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(20.dp)
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonMagenta,
                        contentColor = Color.White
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
