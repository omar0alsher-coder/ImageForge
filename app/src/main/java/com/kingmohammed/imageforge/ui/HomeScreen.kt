package com.kingmohammed.imageforge.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import com.kingmohammed.imageforge.data.ImageRepository
import com.kingmohammed.imageforge.data.NudieClient
import com.kingmohammed.imageforge.data.TokenStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class StyleOption(val id: String, val label: String, val imageUrl: String)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(nav: NavController) {
    val context = LocalContext.current
    val store = remember { TokenStore(context) }
    val repo = remember { ImageRepository(context) }
    val client = remember { NudieClient() }
    val scope = rememberCoroutineScope()

    val tokens by store.tokens.collectAsState(initial = emptyList())

    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var styleId by remember { mutableStateOf("nude") }
    var breastSize by remember { mutableStateOf("default") }
    var pubicHair by remember { mutableStateOf("no") }
    var generating by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }
    var statusText by remember { mutableStateOf("") }
    var resultFile by remember { mutableStateOf<File?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var gemCount by remember { mutableStateOf(0) }
    var showPreview by remember { mutableStateOf(false) }

    LaunchedEffect(tokens) {
        gemCount = withContext(Dispatchers.IO) {
            tokens.sumOf { client.getUserCredits(it) }
        }
    }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> if (uri != null) selectedUri = uri }

    val styles = listOf(
        StyleOption("office", "مكتب", "https://images.unsplash.com/photo-1483985988355-763728e1935b?w=400&q=80"),
        StyleOption("clubwear", "سهرة", "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?w=400&q=80"),
        StyleOption("cocktail", "كوكتيل", "https://images.unsplash.com/photo-1515372039744-b8f02a3ae446?w=400&q=80"),
        StyleOption("evening", "مسائية", "https://images.unsplash.com/photo-1566174053879-31528523f8ae?w=400&q=80"),
        StyleOption("swimsuit", "سباحة", "https://images.unsplash.com/photo-1519046904884-53103b34b206?w=400&q=80"),
        StyleOption("bikini", "بكيني", "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=400&q=80"),
        StyleOption("lingerie", "لانجري", "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?w=400&q=80"),
        StyleOption("wet-tshirt", "تيشيرت مبلول", "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400&q=80"),
        StyleOption("cheerleader", "تشجيع", "https://images.unsplash.com/photo-1546519638-68e109498ffc?w=400&q=80"),
        StyleOption("nude", "عاري", "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=400&q=80")
    )
    val breastSizes = listOf(
        "default" to "Default", "small" to "Small",
        "medium" to "Medium", "large" to "Large", "huge" to "Huge"
    )
    val hairs = listOf("no" to "No", "yes" to "Yes")

    Box(
        modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Obsidian, DeepViolet, Color(0xFF0A0518)))
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(GoldGlow.copy(alpha = 0.25f), NeonMagenta.copy(alpha = 0.25f))
                            )
                        )
                        .border(1.dp, GoldGlow.copy(alpha = 0.6f), RoundedCornerShape(50))
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, tint = GoldGlow, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("$gemCount", color = GoldGlow, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }

            Text("ImageForge", color = Color.White, fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)

            Box(
                modifier = Modifier.fillMaxWidth().height(150.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(listOf(
                            NeonMagenta.copy(alpha = 0.15f), NeonCyan.copy(alpha = 0.15f)
                        ))
                    )
                    .border(1.5.dp, NeonMagenta.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                    .clickable { picker.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.AddAPhoto, null, tint = NeonMagenta, modifier = Modifier.size(42.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("ارفع صورة مرجعية", color = Color.White, fontWeight = FontWeight.Medium)
                }
            }

            if (selectedUri != null) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(220.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                ) {
                    Image(
                        painter = rememberAsyncImagePainter(selectedUri),
                        contentDescription = "preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                StyleImageRow("الستايل", styles, styleId) { styleId = it }
                PickerRow("حجم الصدر", breastSizes, breastSize) { breastSize = it }
                PickerRow("شعر العانة", hairs, pubicHair) { pubicHair = it }

                Button(
                    onClick = {
                        if (tokens.isEmpty()) {
                            errorMsg = "أضف كوكيز/توكن من الإعدادات"
                            return@Button
                        }
                        generating = true
                        progress = 0f
                        errorMsg = null
                        resultFile = null

                        scope.launch {
                            val apiDeferred = async(Dispatchers.IO) {
                                val bytes = context.contentResolver
                                    .openInputStream(selectedUri!!)?.readBytes()
                                    ?: throw RuntimeException("cannot read image")

                                var usedToken: String? = null
                                var jobId: String? = null
                                var lastErr = "no tokens"
                                for (tok in tokens) {
                                    val (jid, err) = client.submitTransform(
                                        tok, bytes, styleId, breastSize, pubicHair, "photo"
                                    )
                                    if (jid != null) {
                                        usedToken = tok
                                        jobId = jid
                                        break
                                    }
                                    lastErr = err ?: "unknown"
                                }
                                if (jobId == null || usedToken == null) {
                                    throw RuntimeException("submit: $lastErr")
                                }

                                val (ok, err) = client.pollStatus(usedToken, jobId)
                                if (!ok) throw RuntimeException("poll: $err")

                                var media = client.downloadMedia(usedToken, jobId)
                                if (media == null) {
                                    Thread.sleep(2000)
                                    media = client.downloadMedia(usedToken, jobId)
                                }
                                if (media == null) throw RuntimeException("download failed")

                                Triple(media, jobId, usedToken)
                            }

                            try {
                                for (p in 1..50) {
                                    progress = p / 100f
                                    statusText = "جاري رفع الصورة ${p * 2}%"
                                    delay(40)
                                }
                                statusText = "جاري العمل..."
                                for (p in 51..90) {
                                    progress = p / 100f
                                    delay(40)
                                }
                                statusText = "جاري الانتهاء..."
                                for (p in 91..99) {
                                    progress = p / 100f
                                    delay(50)
                                }

                                val (media, jobId, _) = apiDeferred.await()
                                val f = repo.saveMedia(jobId, media)
                                resultFile = f
                                progress = 1f
                                statusText = "تم!"

                                gemCount = withContext(Dispatchers.IO) {
                                    tokens.sumOf { client.getUserCredits(it) }
                                }
                            } catch (e: Exception) {
                                errorMsg = "فشل: ${e.message}"
                                progress = 0f
                            } finally {
                                generating = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                    shape = RoundedCornerShape(18.dp),
                    enabled = !generating,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonMagenta, contentColor = Color.White
                    )
                ) {
                    Text(if (generating) "جاري التوليد..." else "توليد الصورة",
                        fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
            }

            if (generating || progress > 0f) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                        color = NeonMagenta,
                        trackColor = Color(0xFF2A1A3E)
                    )
                    Text(statusText, color = NeonCyan, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            }

            if (errorMsg != null) {
                Text(errorMsg!!, color = Color(0xFFFF5252), fontSize = 14.sp)
            }

            if (resultFile != null) {
                Text("النتيجة", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)

                Box(
                    modifier = Modifier.fillMaxWidth().height(320.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(2.dp, NeonMagenta.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
                        .clickable { showPreview = true }
                ) {
                    Image(
                        painter = rememberAsyncImagePainter(resultFile),
                        contentDescription = "result",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            scope.launch {
                                withContext(Dispatchers.IO) {
                                    repo.saveToDownloads(resultFile!!)
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan, contentColor = Obsidian
                        )
                    ) {
                        Icon(Icons.Default.Download, null)
                        Spacer(Modifier.width(6.dp))
                        Text("تنزيل", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { showPreview = true },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, NeonMagenta)
                    ) {
                        Icon(Icons.Default.Visibility, null, tint = NeonMagenta)
                        Spacer(Modifier.width(6.dp))
                        Text("معاينة", color = NeonMagenta, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }

    if (showPreview && resultFile != null) {
        Dialog(onDismissRequest = { showPreview = false }) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                Image(
                    painter = rememberAsyncImagePainter(resultFile),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = { showPreview = false },
                    modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(12.dp)
                        .background(Color(0x88000000), RoundedCornerShape(50))
                ) {
                    Icon(Icons.Default.Close, null, tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun StyleImageRow(
    label: String,
    options: List<StyleOption>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column {
        Text(label, color = NeonCyan, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(options) { opt ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(96.dp).clickable { onSelect(opt.id) }
                ) {
                    Box(
                        modifier = Modifier.size(96.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF241436))
                            .border(
                                width = if (selected == opt.id) 2.dp else 1.dp,
                                color = if (selected == opt.id) NeonMagenta else Color(0x33FFFFFF),
                                shape = RoundedCornerShape(18.dp)
                            )
                    ) {
                        AsyncImage(
                            model = opt.imageUrl,
                            contentDescription = opt.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (selected == opt.id) {
                            Box(
                                modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp)
                                    .size(20.dp).clip(RoundedCornerShape(50))
                                    .background(NeonMagenta),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        opt.label,
                        color = if (selected == opt.id) NeonMagenta else Color(0xFFD0C4E0),
                        fontSize = 11.sp,
                        fontWeight = if (selected == opt.id) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PickerRow(
    label: String,
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column {
        Text(label, color = NeonCyan, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            options.forEach { (value, display) ->
                FilterChip(
                    selected = selected == value,
                    onClick = { onSelect(value) },
                    label = { Text(display, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonMagenta,
                        selectedLabelColor = Color.White,
                        containerColor = Color(0xFF241436),
                        labelColor = Color(0xFFD0C4E0)
                    )
                )
            }
        }
    }
}
