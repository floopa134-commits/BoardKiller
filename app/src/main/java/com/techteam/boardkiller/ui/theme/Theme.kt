package com.techteam.boardkiller.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import java.io.File

enum class AppTheme { SYSTEM_MATERIAL_YOU, BLACK, WHITE, GRAY, COFFEE, BEIGE, PURPLE }

class ThemeState(val context: Context) {
    private val prefs = context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)

    var theme by mutableStateOf(AppTheme.SYSTEM_MATERIAL_YOU)
    var customFontPath by mutableStateOf<String?>(null)
    var customBgColor by mutableStateOf<Color?>(null)
    var customTextColor by mutableStateOf<Color?>(null)
    var bgImagePath by mutableStateOf<String?>(null)

    init { load() }

    fun load() {
        theme = AppTheme.entries.find { it.name == prefs.getString("theme", "SYSTEM_MATERIAL_YOU") } ?: AppTheme.SYSTEM_MATERIAL_YOU
        customFontPath = prefs.getString("fontPath", null)?.takeIf { File(it).exists() }
        bgImagePath = prefs.getString("bgImagePath", null)?.takeIf { File(it).exists() }
        val bg = prefs.getInt("bgColor", 0)
        if (bg != 0) customBgColor = Color(bg)
        val txt = prefs.getInt("txtColor", 0)
        if (txt != 0) customTextColor = Color(txt)
    }

    fun save() {
        prefs.edit().apply {
            putString("theme", theme.name)
            putString("fontPath", customFontPath)
            putString("bgImagePath", bgImagePath)
            putInt("bgColor", customBgColor?.toArgb() ?: 0)
            putInt("txtColor", customTextColor?.toArgb() ?: 0)
            apply()
        }
    }

    fun getFontFamily(): FontFamily {
        return try {
            if (customFontPath != null && File(customFontPath!!).exists()) {
                FontFamily(Font(File(customFontPath!!)))
            } else {
                FontFamily.Default
            }
        } catch (e: Exception) { FontFamily.Default }
    }
}

val LocalAppFont = staticCompositionLocalOf<FontFamily> { FontFamily.Default }

@Composable
fun BoardKillerTheme(themeState: ThemeState, content: @Composable () -> Unit) {
    val theme = themeState.theme
    val context = LocalContext.current

    var baseBg = when (theme) {
        AppTheme.SYSTEM_MATERIAL_YOU -> if (isSystemInDarkTheme()) Color(0xFF1C1B1F) else Color(0xFFFEF7FF)
        AppTheme.BLACK -> Color(0xFF000000)
        AppTheme.WHITE -> Color(0xFFFFFFFF)
        AppTheme.GRAY -> Color(0xFF263238)
        AppTheme.COFFEE -> Color(0xFFD7CCC8)
        AppTheme.BEIGE -> Color(0xFFF5F0E6)
        AppTheme.PURPLE -> Color(0xFF12002B)
    }
    var basePrimary = when (theme) {
        AppTheme.SYSTEM_MATERIAL_YOU -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) dynamicDarkColorScheme(context).primary else Color(0xFF6200EE)
        AppTheme.BLACK -> Color(0xFF00E5FF)
        AppTheme.WHITE -> Color(0xFF6200EE)
        AppTheme.GRAY -> Color(0xFFB0BEC5)
        AppTheme.COFFEE -> Color(0xFF6F4E37)
        AppTheme.BEIGE -> Color(0xFFD2B48C)
        AppTheme.PURPLE -> Color(0xFFBB86FC)
    }
    var baseOnBg = when (theme) {
        AppTheme.BLACK, AppTheme.PURPLE -> Color.White
        else -> Color.Black
    }

    themeState.customBgColor?.let { baseBg = it }
    themeState.customTextColor?.let { baseOnBg = it }

    val colorScheme = darkColorScheme(
        primary = basePrimary,
        background = baseBg,
        surface = baseBg,
        onPrimary = Color.Black,
        onBackground = baseOnBg,
        onSurface = baseOnBg
    )

    val fontFamily = themeState.getFontFamily()

    CompositionLocalProvider(LocalAppFont provides fontFamily) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}