package com.techteam.boardkiller.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.techteam.boardkiller.ui.theme.LocalAppFont
import kotlinx.coroutines.launch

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
    var searchQuery by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("Загрузка базы...") }
    var isSending by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        try {
            irController.initUsb()
            allDevices = IrDatabase.loadFromAssets(context)
            statusMessage = "Загружено ${allDevices.size} устройств"
        } catch (e: Exception) {
            statusMessage = "Ошибка базы: ${e.message}"
        }
    }

    val filteredDevices = allDevices.filter {
        it.brand.contains(searchQuery, ignoreCase = true) || 
        it.model.contains(searchQuery, ignoreCase = true)
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize().padding(bottom = 100.dp)) {
            // Верхняя панель
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("BOARD KILLER", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("⚙", style = MaterialTheme.typography.titleLarge, modifier = Modifier.clickable { onOpenSettings() })
            }

            // Поиск
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Поиск (Samsung, BenQ...)") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                singleLine = true
            )

            Text(statusMessage, modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onBackground)

            // Список устройств
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(filteredDevices) { device ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        onClick = {
                            if (isSending) return@Card
                            isSending = true
                            statusMessage = "Отправка ${device.brand}..."
                            coroutineScope.launch {
                                val powerCmd = device.commands["Power"] ?: device.commands["POWER"]
                                if (powerCmd != null) {
                                    val pattern = NecEncoder.fromParsedCommand(powerCmd)
                                    if (pattern != null && irController.transmit(38000, pattern)) {
                                        statusMessage = "Успешно: ${device.brand}"
                                    } else {
                                        statusMessage = "Ошибка формата: ${device.brand}"
                                    }
                                }
                                isSending = false
                            }
                        }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(device.brand, fontWeight = FontWeight.Bold)
                            Text("${device.model} (${device.category})", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}