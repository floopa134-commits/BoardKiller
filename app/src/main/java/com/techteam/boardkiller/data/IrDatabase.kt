package com.techteam.boardkiller.data

import android.content.Context
import android.util.Log
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Locale

data class IrDevice(
    val brand: String,
    val model: String,
    val category: String,
    val commands: Map<String, String>
)

object IrDatabase {
    private var cachedDevices: List<IrDevice>? = null
    private const val TAG = "IrDatabase"

    fun loadFromAssets(context: Context): List<IrDevice> {
        if (cachedDevices != null) return cachedDevices!!
        val devices = mutableListOf<IrDevice>()
        try {
            // Начинаем обход с корневой папки "ir"
            parseDirectory(context, "ir", devices)
            Log.d(TAG, "УСПЕХ: Найдено ${devices.size} устройств.")
        } catch (e: Exception) {
            Log.e(TAG, "ОШИБКА ПАРСИНГА", e)
        }
        cachedDevices = devices
        return devices
    }

    private fun parseDirectory(context: Context, path: String, devices: MutableList<IrDevice>) {
        try {
            val assetManager = context.assets
            val files = assetManager.list(path) ?: return
            for (fileName in files) {
                val fullPath = if (path.isEmpty()) fileName else "$path/$fileName"
                // Если это папка (нет точки в названии) — заходим внутрь
                if (!fileName.contains(".")) {
                    parseDirectory(context, fullPath, devices)
                } else if (fileName.endsWith(".ir", ignoreCase = true)) {
                    parseIrFile(context, fullPath, devices)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка папки: $path", e)
        }
    }

    private fun parseIrFile(context: Context, filePath: String, devices: MutableList<IrDevice>) {
        try {
            val inputStream = context.assets.open(filePath)
            val reader = BufferedReader(InputStreamReader(inputStream))
            var brand = "Unknown"
            var model = filePath.substringAfterLast("/").removeSuffix(".ir")
            var category = "Other"
            val commands = mutableMapOf<String, String>()
            
            var currentCommand = ""
            var currentProto = ""
            var currentAddr = ""
            var currentCmd = ""

            var line: String?
            while (reader.readLine().also { line = it } != null) {
                val l = line!!.trim()
                if (l.isEmpty() || l.startsWith("#")) continue

                if (l.startsWith("name:")) {
                    brand = l.substringAfter("name:").trim()
                } else if (l.startsWith("type:")) {
                    val type = l.substringAfter("type:").trim().uppercase(Locale.ROOT)
                    if (type.contains("TV")) category = "TV"
                    else if (type.contains("PROJECTOR")) category = "Projector"
                    else if (type.contains("AC")) category = "AC"
                } else if (l.startsWith("protocol:")) {
                    currentProto = l.substringAfter("protocol:").trim()
                } else if (l.startsWith("address:")) {
                    currentAddr = l.substringAfter("address:").trim()
                } else if (l.startsWith("command:")) {
                    currentCmd = l.substringAfter("command:").trim()
                } else if (l.endsWith(":") || l.matches(Regex("^[A-Z0-9_]+"))) {
                    if (currentCommand.isNotEmpty() && currentAddr.isNotEmpty() && currentCmd.isNotEmpty()) {
                        commands[currentCommand] = "$currentProto|$currentAddr|$currentCmd"
                    }
                    currentCommand = l.removeSuffix(":").trim()
                    currentProto = ""
                    currentAddr = ""
                    currentCmd = ""
                }
            }
            if (currentCommand.isNotEmpty() && currentAddr.isNotEmpty() && currentCmd.isNotEmpty()) {
                commands[currentCommand] = "$currentProto|$currentAddr|$currentCmd"
            }

            // Ищем кнопку питания в любом регистре
            val hasPower = commands.keys.any { 
                it.contains("Power", ignoreCase = true) || it.contains("On/Off", ignoreCase = true)
            }
            
            if (hasPower) {
                if (brand == "Unknown") {
                    // Если в файле нет name, берем имя папки (например, TVs/Samsung/xxx.ir -> Samsung)
                    val parts = filePath.split("/")
                    brand = parts.getOrNull(parts.size - 2) ?: "Unknown"
                }
                devices.add(IrDevice(brand, model, category, commands))
            }
            reader.close()
        } catch (e: Exception) {
            Log.e(TAG, "Не прочитан файл: $filePath", e)
        }
    }
}