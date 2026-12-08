package com.danami.ui

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.danami.ui.ui.screen.LauncherHomeScreen
import com.danami.ui.ui.theme.DanamiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        clearActivityTransitions()
        super.onCreate(savedInstanceState)
        setContent {
            DanamiTheme {
                LauncherHomeScreen(isHomeLauncher = isHomeIntent())
            }
        }
    }

    override fun onResume() {
        super.onResume()
        clearActivityTransitions()
    }

    private fun isHomeIntent(): Boolean {
        return intent?.categories?.contains(Intent.CATEGORY_HOME) == true ||
                intent?.hasCategory(Intent.CATEGORY_HOME) == true
    }

    @Suppress("DEPRECATION")
    private fun clearActivityTransitions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0)
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } else {
            overridePendingTransition(0, 0)
        }
    }
}
