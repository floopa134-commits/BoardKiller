package com.techteam.boardkiller.data

import android.content.Context
import android.util.Log
import org.json.JSONArray

data class IrDevice(
    val brand: String,
    val model: String,
    val category: String,
    val protocol: String,
    val address: String,
    val command: String
)

object IrDatabase {
    private var cachedDevices: List<IrDevice>? = null
    private const val TAG = "IrDatabase"

    fun loadFromAssets(context: Context): List<IrDevice> {
        if (cachedDevices != null) return cachedDevices!!
        val devices = mutableListOf<IrDevice>()
        
        try {
            val jsonString = context.assets.open("ir_database.json").bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonString)
            
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                devices.add(
                    IrDevice(
                        brand = obj.getString("brand"),
                        model = obj.getString("model"),
                        category = obj.getString("category"),
                        protocol = obj.getString("protocol"),
                        address = obj.getString("address"),
                        command = obj.getString("command")
                    )
                )
            }
            Log.d(TAG, "Загружено ${devices.size} устройств из JSON.")
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка загрузки JSON", e)
        }
        
        cachedDevices = devices
        return devices
    }
}