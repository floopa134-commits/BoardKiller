package com.techteam.boardkiller.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.techteam.boardkiller.data.IrDatabase
import com.techteam.boardkiller.data.IrDevice
import com.techteam.boardkiller.ir.IrController
import com.techteam.boardkiller.ir.NecEncoder
import com.techteam.boardkiller.ui.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KillerScreen(
    currentTheme: AppTheme,
    onThemeChange: (AppTheme) -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val irController = remember { IrController(context) }
    val coroutineScope = rememberCoroutineScope()
    
    var allDevices by remember { mutableStateOf<List<IrDevice>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var statusMessage by remember { mutableStateOf("Загрузка...") }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val devices = IrDatabase.loadFromAssets(context)
            withContext(Dispatchers.Main) {
                allDevices = devices
                isLoading = false
                statusMessage = if (devices.isEmpty()) "База пуста. Запусти generate_db.py" else "Загружено ${devices.size} устройств"
            }
        }
    }

    val filtered = allDevices.filter { 
        it.brand.contains(searchQuery, ignoreCase = true) || it.model.contains(searchQuery, ignoreCase = true)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0F0C29), Color(0xFF302B63), Color(0xFF24243E))))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 48.dp, start = 24.dp, end = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("BOARD KILLER", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                Text("⚙", color = Color.White, style = MaterialTheme.typography.titleLarge, modifier = Modifier.clickable { onOpenSettings() })
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Поиск (Samsung, BenQ...)", color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth().padding(16.dp).clip(RoundedCornerShape(16.dp)).background(Color(0x22FFFFFF)),
                colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent, cursorColor = Color.White, textColor = Color.White),
                singleLine = true
            )

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Color.White) }
            } else {
                Text(statusMessage, color = Color.LightGray, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered.groupBy { it.brand }.toList()) { (brand, devicesList) ->
                        LiquidGlassCard(
                            brand = brand,
                            modelCount = devicesList.size,
                            onClick = {
                                coroutineScope.launch {
                                    for (device in devicesList) {
                                        val pattern = NecEncoder.fromParsedCommand(device.address, device.command)
                                        if (pattern != null) irController.transmit(38000, pattern)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiquidGlassCard(brand: String, modelCount: Int, onClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(Color(0x33FFFFFF), Color(0x11FFFFFF)))).clickable { onClick() }.padding(20.dp)
    ) {
        Column {
            Text(brand, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
            Text("$modelCount моделей", style = MaterialTheme.typography.bodyMedium, color = Color.LightGray)
        }
    }
}