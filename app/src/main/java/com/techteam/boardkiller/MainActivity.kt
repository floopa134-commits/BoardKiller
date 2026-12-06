package com.techteam.boardkiller

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.*
import com.techteam.boardkiller.ui.screen.KillerScreen
import com.techteam.boardkiller.ui.screen.SettingsScreen
import com.techteam.boardkiller.ui.theme.BoardKillerTheme
import com.techteam.boardkiller.ui.theme.ThemeState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeState = remember { ThemeState(applicationContext) }
            var showSettings by remember { mutableStateOf(false) }

            BoardKillerTheme(themeState = themeState) {
                AnimatedContent(
                    targetState = showSettings,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "ScreenTransition"
                ) { isSettings ->
                    if (isSettings) {
                        SettingsScreen(
                            themeState = themeState,
                            onBack = { showSettings = false }
                        )
                    } else {
                        KillerScreen(
                            currentTheme = themeState.theme,
                            onThemeChange = { themeState.theme = it; themeState.save() },
                            onOpenSettings = { showSettings = true }
                        )
                    }
                }
            }
        }
    }
}