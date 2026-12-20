package com.xinistar.launcher.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xinistar.launcher.data.AppInfo
import com.xinistar.launcher.ui.components.XinistarContextMenu
import com.xinistar.launcher.ui.components.XinistarSettingsSheet
import com.xinistar.launcher.ui.home.DrawerLayer
import com.xinistar.launcher.ui.home.HomeLayer
import com.xinistar.launcher.ui.theme.Xinistar
import com.xinistar.launcher.util.launchApp
import com.xinistar.launcher.util.openAppInfo
import com.xinistar.launcher.util.rememberBatteryState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.xinistar.launcher.util.openWallpaperPicker

private val WallpaperScrim = Brush.verticalGradient(
    listOf(
        Color.Black.copy(alpha = 0.30f),
        Color.Black.copy(alpha = 0.10f),
        Color.Black.copy(alpha = 0.45f)
    )
)

@Composable
fun LauncherScreen(viewModel: LauncherViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val battery by rememberBatteryState()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current

    val drawerState = rememberDrawerState()
    val gridState = rememberLazyGridState()
    val listState = rememberLazyListState()
    // Berubah hanya saat melewati 0 → tidak ada recomposition per frame saat drag.
    val drawerVisible by remember { derivedStateOf { drawerState.progress > 0f } }
    var focusSearch by remember { mutableStateOf(false) }

    val cardImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.setHomeCardImage(uri)
        }
    }

    val openApp: (AppInfo) -> Unit = { app ->
        focusManager.clearFocus()
        if (context.launchApp(app.packageName)) {
            viewModel.onAppLaunched(app.packageName)
            drawerState.close()
        } else {
            Toast.makeText(context, "Tidak dapat membuka ${app.label}", Toast.LENGTH_SHORT).show()
        }
    }
    val showMenu: (AppInfo) -> Unit = { app ->
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        viewModel.showContextMenu(app.packageName)
    }

    // Drawer tertutup penuh → reset pencarian, filter, dan posisi scroll.
    LaunchedEffect(drawerVisible) {
        if (!drawerVisible) {
            focusManager.clearFocus()
            viewModel.onQueryChange("")
            viewModel.onFilterChange(AppFilter.Semua)
            gridState.scrollToItem(0)
            listState.scrollToItem(0)
        }
    }

    // Tombol Home saat launcher sudah terbuka → tutup drawer.
    LaunchedEffect(viewModel) {
        viewModel.homeEvents.collect {
            focusManager.clearFocus()
            drawerState.close()
        }
    }

    // Launcher tidak boleh tertutup oleh Back.
    BackHandler {
        when {
            state.contextApp != null -> viewModel.dismissContextMenu()
            state.settingsOpen -> viewModel.closeSettings()
            state.query.isNotEmpty() -> viewModel.onQueryChange("")
            drawerVisible -> {
                focusManager.clearFocus()
                drawerState.close()
            }
        }
    }

    // Wallpaper sistem terlihat lewat jendela transparan; scrim gelap menjaga keterbacaan teks Home.
    val rootBackground =
        if (state.useWallpaper) Modifier.background(WallpaperScrim)
        else Modifier.background(Xinistar.colors.surface)

    BoxWithConstraints(Modifier.fillMaxSize().then(rootBackground)) {
        val heightPx = with(LocalDensity.current) { maxHeight.toPx() }

        HomeLayer(
            state = state,
            battery = battery,
            drawerState = drawerState,
            heightPx = heightPx,
            onSearchClick = {
                focusSearch = true
                drawerState.open()
            },
            onPickCardImage = {
                cardImagePicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onClearCardImage = {
                viewModel.clearHomeCardImage()
                Toast.makeText(context, "Gambar kartu dihapus", Toast.LENGTH_SHORT).show()
            },
            onAppClick = openApp,
            onAppLongClick = showMenu
        )

        if (drawerVisible) {
            DrawerLayer(
                state = state,
                drawerState = drawerState,
                heightPx = heightPx,
                gridState = gridState,
                listState = listState,
                focusSearch = focusSearch,
                onFocusSearchConsumed = { focusSearch = false },
                onQueryChange = viewModel::onQueryChange,
                onFilterChange = viewModel::onFilterChange,
                onOpenSettings = viewModel::openSettings,
                onAppClick = openApp,
                onAppLongClick = showMenu
            )
        }

        if (state.settingsOpen) {
            XinistarSettingsSheet(
                menuMode = state.menuMode,
                useLineIcons = state.useLineIcons,
                useWallpaper = state.useWallpaper,
                outerOpacity = state.outerOpacity,
                colorTheme = state.colorTheme,
                customHexColor = state.customHexColor,
                onSetMenuMode = viewModel::setMenuMode,
                onSetUseLineIcons = viewModel::setUseLineIcons,
                onSetUseWallpaper = viewModel::setUseWallpaper,
                onSetOuterOpacity = viewModel::setOuterOpacity,
                onSetColorTheme = viewModel::setColorTheme,
                onSetCustomHexColor = viewModel::setCustomHexColor,
                onChangeWallpaper = {
                    if (!context.openWallpaperPicker()) {
                        Toast.makeText(context, "Pemilih wallpaper tidak tersedia", Toast.LENGTH_SHORT).show()
                    }
                },
                onDismiss = viewModel::closeSettings
            )
        }

        state.contextApp?.let { app ->
            XinistarContextMenu(
                app = app,
                useLineIcons = state.useLineIcons,
                isPinned = state.isContextAppPinned,
                isDockFull = state.isDockFull,
                isHidden = state.isContextAppHidden,
                dockIndex = state.contextDockIndex,
                dockCount = state.dockApps.size,
                onDismiss = viewModel::dismissContextMenu,
                onTogglePin = { viewModel.togglePin(app.packageName) },
                onMoveLeft = { viewModel.moveInDock(app.packageName, -1) },
                onMoveRight = { viewModel.moveInDock(app.packageName, 1) },
                onToggleHidden = { viewModel.toggleHidden(app.packageName) },
                onOpenInfo = {
                    viewModel.dismissContextMenu()
                    context.openAppInfo(app.packageName)
                }
            )
        }
    }
}
