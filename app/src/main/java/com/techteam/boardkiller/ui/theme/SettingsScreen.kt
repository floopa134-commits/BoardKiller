package com.techteam.boardkiller.ui.screen

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techteam.boardkiller.ui.theme.AppTheme
import com.techteam.boardkiller.ui.theme.ThemeState
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    themeState: ThemeState,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var showFontPicker by remember { mutableStateOf(false) }
    var showBgColorPicker by remember { mutableStateOf(false) }
    var showTextColorPicker by remember { mutableStateOf(false) }

    // Выбор шрифта
    val fontPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            val destFile = File(context.filesDir, "custom_font.ttf")
            context.contentResolver.openInputStream(it)?.use { input ->
                destFile.outputStream().use { output -> input.copyTo(output) }
            }
            themeState.customFontPath = destFile.absolutePath
            themeState.save()
        }
    }

    // Выбор фото на фон
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            val destFile = File(context.filesDir, "bg_image.jpg")
            context.contentResolver.openInputStream(it)?.use { input ->
                destFile.outputStream().use { output -> input.copyTo(output) }
            }
            themeState.bgImagePath = destFile.absolutePath
            themeState.save()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Настройки") },
                navigationIcon = { IconButton(onClick = onBack) { Text("←", fontSize = 24.sp) } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- ТЕМЫ ---
            item { Text("Тема оформления", style = MaterialTheme.typography.titleLarge) }
            items(AppTheme.entries) { theme ->
                Card(
                    onClick = { themeState.theme = theme; themeState.save() },
                    colors = CardDefaults.cardColors(
                        containerColor = if (themeState.theme == theme) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(theme.name, modifier = Modifier.padding(16.dp))
                }
            }

            // --- ШРИФТ ---
            item { Text("Кастомный шрифт", style = MaterialTheme.typography.titleLarge) }
            item {
                Button(onClick = { fontPicker.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/x-font-opentype", "*/*")) }) {
                    Text("Загрузить шрифт (.ttf, .otf, .ttc)")
                }
            }
            if (themeState.customFontPath != null) {
                item {
                    Text("Шрифт: ${File(themeState.customFontPath!!).name}", color = MaterialTheme.colorScheme.primary)
                    TextButton(onClick = { themeState.customFontPath = null; themeState.save() }) {
                        Text("Сбросить шрифт")
                    }
                }
            }

            // --- ЦВЕТА ---
            item { Text("Цвет фона", style = MaterialTheme.typography.titleLarge) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { showBgColorPicker = true }) { Text("Выбрать цвет") }
                    Button(onClick = { imagePicker.launch("image/*") }) { Text("Загрузить фото") }
                }
            }
            if (themeState.bgImagePath != null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .background(Brush.horizontalGradient(listOf(Color.Gray, Color.DarkGray)))
                    ) {
                        Text("Фото на фоне установлено", modifier = Modifier.align(Alignment.Center), color = Color.White)
                        TextButton(onClick = { themeState.bgImagePath = null; themeState.save() }) {
                            Text("Убрать фото")
                        }
                    }
                }
            }

            item { Text("Цвет текста", style = MaterialTheme.typography.titleLarge) }
            item {
                Button(onClick = { showTextColorPicker = true }) { Text("Выбрать цвет текста") }
            }
        }
    }

    // --- ДИАЛОГИ ВЫБОРА ЦВЕТА ---
    if (showBgColorPicker) {
        ColorPickerDialog(onSelect = { color ->
            themeState.customBgColor = color
            themeState.bgImagePath = null // Сбрасываем фото, если выбрали цвет
            themeState.save()
            showBgColorPicker = false
        }, onDismiss = { showBgColorPicker = false })
    }

    if (showTextColorPicker) {
        ColorPickerDialog(onSelect = { color ->
            themeState.customTextColor = color
            themeState.save()
            showTextColorPicker = false
        }, onDismiss = { showTextColorPicker = false })
    }
}

@Composable
fun ColorPickerDialog(onSelect: (Color) -> Unit, onDismiss: () -> Unit) {
    val presetColors = listOf(
        Color.Red, Color.Blue, Color.Green, Color.Yellow, Color.Cyan, Color.Magenta,
        Color(0xFFBB86FC), Color(0xFF00E5FF), Color(0xFFFF4081), Color.White, Color.Black, Color.Gray
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Выберите цвет") },
        text = {
            Column {
                // Сетка готовых цветов
                presetColors.chunked(4).forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        row.forEach { color ->
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(color)
                                    .clickable { onSelect(color) }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                // Пользовательский цвет (RGB ползунки)
                // Для простоты используем пресеты. Если нужен HEX-ввод, нужно городить TextField.
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}