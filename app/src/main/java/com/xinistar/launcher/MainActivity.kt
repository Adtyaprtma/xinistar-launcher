package com.xinistar.launcher

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xinistar.launcher.ui.LauncherScreen
import com.xinistar.launcher.ui.LauncherViewModel
import com.xinistar.launcher.ui.theme.XinistarTheme
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applySystemBars(onWallpaper = false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        // Di atas wallpaper (scrim gelap) ikon status/navigasi bar dibuat terang.
        lifecycleScope.launch {
            viewModel.uiState.map { it.useWallpaper }.distinctUntilChanged().collect { applySystemBars(it) }
        }
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            XinistarTheme(colorTheme = state.colorTheme, customHexColor = state.customHexColor) {
                LauncherScreen(viewModel)
            }
        }
    }

    /** Warna polos: ikon bar mengikuti tema sistem. Wallpaper: selalu ikon terang. */
    private fun applySystemBars(onWallpaper: Boolean) {
        val style = if (onWallpaper) SystemBarStyle.dark(Color.TRANSPARENT)
        else SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }

    // launchMode="singleTask": tombol Home saat launcher terbuka masuk lewat sini.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) viewModel.resetToHome()
    }
}
