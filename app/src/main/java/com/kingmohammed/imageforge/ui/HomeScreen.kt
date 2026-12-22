package com.kingmohammed.imageforge.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.kingmohammed.imageforge.data.GeminiClient
import com.kingmohammed.imageforge.data.ImageRepository
import com.kingmohammed.imageforge.data.TokenStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun HomeScreen(nav: NavController) {
    val context = LocalContext.current
    val store = remember { TokenStore(context) }
    val repo = remember { ImageRepository(context) }
    val client = remember { GeminiClient() }
    val scope = rememberCoroutineScope()

    val tokens by store.tokens.collectAsState(initial = emptyList())
    val gallery by store.gallery.collectAsState(initial = emptyList())

    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var prompt by remember { mutableStateOf("") }
    var generating by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0f) }
    var statusText by remember { mutableStateOf("") }
    var resultFile by remember { mutableStateOf<File?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var gemCount by remember { mutableStateOf(0) }

    LaunchedEffect(tokens) {
        gemCount = withContext(Dispatchers.IO) {
            tokens.sumOf { client.tokenBalance(it) }
        }
    }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> if (uri != null) selectedUri = uri }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Obsidian, DeepViolet, Color(0xFF0A0518))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // ===== عداد الجواهر =====
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(GoldGlow.copy(alpha = 0.25f), NeonMagenta.copy(alpha = 0.25f))
                            )
                        )
                        .border(1.dp, GoldGlow.copy(alpha = 0.6f), RoundedCornerShape(50))
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = GoldGlow,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "$gemCount",
                            color = GoldGlow,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }
            }

            // ===== العنوان =====
            Text(
                "ImageForge",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.5.sp
            )

            // ===== مربع رفع الصورة =====
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(NeonMagenta.copy(alpha = 0.15f), NeonCyan.copy(alpha = 0.15f))
                        )
                    )
                    .border(1.5.dp, NeonMagenta.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                    .clickable { picker.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.AddAPhoto,
                        contentDescription = null,
                        tint = NeonMagenta,
                        modifier = Modifier.size(42.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("ارفع صورة مرجعية", color = Color.White, fontWeight = FontWeight.Medium)
                }
            }

            // ===== معاينة الصورة المرفوعة =====
            AnimatedVisibility(visible = selectedUri != null) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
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

                    // وصف المظهر
                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("وصف المظهر — حجم الثدي، الوضعية، الإضاءة...") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonMagenta,
                            unfocusedBorderColor = NeonCyan.copy(alpha = 0.5f),
                            focusedLabelColor = NeonMagenta,
                            unfocusedLabelColor = Color(0xFFB0A0C0)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )

                    // زر التوليد
                    Button(
                        onClick = {
                            if (tokens.isEmpty()) {
                                errorMsg = "أضف توكن من الإعدادات أولاً"
                                return@Button
                            }
                            if (prompt.isBlank()) {
                                errorMsg = "اكتب وصف المظهر"
                                return@Button
                            }
                            generating = true
                            progress = 0f
                            errorMsg = null
                            resultFile = null

                            scope.launch {
                                // مرحلة الرفع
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

                                val fullPrompt = "Generate a high-resolution image based on this reference. Manifestation: $prompt"
                                try {
                                    val b64 = withContext(Dispatchers.IO) {
                                        client.generateImage(tokens, fullPrompt)
                                    }
                                    val f = withContext(Dispatchers.IO) {
                                        repo.saveBase64ToAppDir(b64)
                                    }
                                    resultFile = f
                                    progress = 1f
                                    statusText = "تم!"

                                    // حفظ في المعرض
                                    val newGallery = gallery + f.absolutePath
                                    store.saveGallery(newGallery)

                                    // تحديث العداد
                                    gemCount = withContext(Dispatchers.IO) {
                                        tokens.sumOf { client.tokenBalance(it) }
                                    }
                                } catch (e: Exception) {
                                    errorMsg = "فشل التوليد: ${e.message}"
                                } finally {
                                    generating = false
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        shape = RoundedCornerShape(18.dp),
                        enabled = !generating,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonMagenta,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            if (generating) "جاري التوليد..." else "توليد الصورة",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                    }
                }
            }

            // ===== شريط التقدم =====
            AnimatedVisibility(visible = generating || progress > 0f) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = NeonMagenta,
                        trackColor = Color(0xFF2A1A3E)
                    )
                    Text(
                        statusText,
                        color = NeonCyan,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // ===== رسالة خطأ =====
            AnimatedVisibility(visible = errorMsg != null) {
                Text(
                    errorMsg ?: "",
                    color = Color(0xFFFF5252),
                    fontSize = 14.sp
                )
            }

            // ===== نتيجة التوليد =====
            AnimatedVisibility(visible = resultFile != null) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "النتيجة",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .border(2.dp, NeonMagenta.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(resultFile),
                            contentDescription = "result",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                scope.launch {
                                    withContext(Dispatchers.IO) {
                                        repo.saveToDownloads(resultFile!!)
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyan,
                                contentColor = Obsidian
                            )
                        ) {
                            Icon(Icons.Default.Download, null)
                            Spacer(Modifier.width(6.dp))
                            Text("تنزيل", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { nav.navigate("library") },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, NeonMagenta)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, null, tint = NeonMagenta)
                            Spacer(Modifier.width(6.dp))
                            Text("المعرض", color = NeonMagenta, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}
