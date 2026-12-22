package com.kingmohammed.imageforge.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.kingmohammed.imageforge.data.TokenStore
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(nav: NavController) {
    val context = LocalContext.current
    val store = remember { TokenStore(context) }
    val scope = rememberCoroutineScope()

    val existing by store.tokens.collectAsState(initial = emptyList())
    var fields by remember { mutableStateOf(List(5) { "" }) }
    var saved by remember { mutableStateOf(false) }

    LaunchedEffect(existing) {
        if (existing.isNotEmpty()) {
            fields = List(5) { i -> existing.getOrElse(i) { "" } }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(listOf(Obsidian, DeepViolet))
    )) {
        Column(
            modifier = Modifier.fillMaxSize().systemBarsPadding()
                .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { nav.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                }
                Text("الإعدادات", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            }

            Text("توكنات الحساب (حتى 5)", color = NeonCyan, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text("الصق التوكن بصيغة vixie_token=eyJ... أو الـ JWT مباشرة",
                color = Color(0xFFB0A0C0), fontSize = 12.sp)

            fields.forEachIndexed { i, v ->
                OutlinedTextField(
                    value = v,
                    onValueChange = { new ->
                        fields = fields.toMutableList().also { it[i] = new }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("التوكن ${i + 1}") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonMagenta,
                        unfocusedBorderColor = NeonCyan.copy(alpha = 0.4f),
                        focusedLabelColor = NeonMagenta,
                        unfocusedLabelColor = Color(0xFFB0A0C0)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )
            }

            Button(
                onClick = {
                    scope.launch {
                        store.saveTokens(fields.filter { it.isNotBlank() })
                        saved = true
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonMagenta, contentColor = Color.White
                )
            ) {
                Icon(Icons.Default.Save, null)
                Spacer(Modifier.width(8.dp))
                Text("حفظ التوكنات", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            if (saved) {
                Text("✅ تم الحفظ", color = Color(0xFF69F0AE), fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}
