package com.xinistar.launcher.ui

import android.app.Application
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xinistar.launcher.data.AppCategory
import com.xinistar.launcher.data.AppInfo
import com.xinistar.launcher.data.AppRepository
import com.xinistar.launcher.data.DEFAULT_OUTER_OPACITY
import com.xinistar.launcher.data.LauncherSettings
import com.xinistar.launcher.data.SettingsRepository
import com.xinistar.launcher.ui.theme.XinistarColorTheme
import com.xinistar.launcher.util.resolveDefaultDockPackages
import com.xinistar.launcher.util.saveHomeCardImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val MAX_DOCK_SIZE = 5
private const val MAX_FREQUENT = 5

enum class MenuMode { GRID, LIST }

/** Chip kategori di drawer. `category == null` berarti semua aplikasi. */
enum class AppFilter(val label: String, val category: AppCategory?) {
    Semua("Semua", null),
    Produktivitas("Produktivitas", AppCategory.Produktivitas),
    Sosial("Sosial", AppCategory.Sosial),
    Media("Media", AppCategory.Media)
}

data class LauncherUiState(
    val visibleApps: List<AppInfo> = emptyList(),
    val dockApps: List<AppInfo> = emptyList(),
    val frequentApps: List<AppInfo> = emptyList(),
    val totalApps: Int = 0,
    val query: String = "",
    val filter: AppFilter = AppFilter.Semua,
    val menuMode: MenuMode = MenuMode.GRID,
    val useLineIcons: Boolean = true,
    val useWallpaper: Boolean = false,
    val outerOpacity: Float = DEFAULT_OUTER_OPACITY,
    val colorTheme: XinistarColorTheme = XinistarColorTheme.Kuning,
    val customHexColor: String? = null,
    val homeCardImagePath: String? = null,
    val homeCardImage: ImageBitmap? = null,
    val settingsOpen: Boolean = false,
    val contextApp: AppInfo? = null,
    val isContextAppPinned: Boolean = false,
    val isContextAppHidden: Boolean = false,
    /** Posisi aplikasi menu di dock (0-based), atau -1 bila tidak disematkan. */
    val contextDockIndex: Int = -1,
    val isDockFull: Boolean = false
)

/** State UI sementara (tidak disimpan permanen). */
private data class LocalUi(
    val query: String = "",
    val filter: AppFilter = AppFilter.Semua,
    val contextPackage: String? = null,
    val settingsOpen: Boolean = false
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)

    private val allApps: StateFlow<List<AppInfo>> =
        AppRepository(application).observeApps()
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val settings: StateFlow<LauncherSettings> =
        settingsRepository.settings
            .stateIn(viewModelScope, SharingStarted.Eagerly, LauncherSettings())

    private val cardImageState = MutableStateFlow<Pair<String?, ImageBitmap?>>(null to null)

    private val local = MutableStateFlow(LocalUi())

    private val _homeEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    /** Dipicu saat tombol Home ditekan ketika launcher sudah terbuka. */
    val homeEvents: SharedFlow<Unit> = _homeEvents.asSharedFlow()

    val uiState: StateFlow<LauncherUiState> =
        combine(allApps, local, settings, cardImageState) { apps, ui, prefs, cachedCard ->
            val byPackage = apps.associateBy { it.packageName }
            val needle = ui.query.trim()
            val dockApps = prefs.dock.mapNotNull(byPackage::get)
            val contextApp = ui.contextPackage?.let(byPackage::get)
            val cardBitmap = if (cachedCard.first == prefs.homeCardImagePath) cachedCard.second else null

            val visible = apps.filter { app ->
                val matchesQuery =
                    if (needle.isEmpty()) app.packageName !in prefs.hidden // tersembunyi: hanya lewat pencarian
                    else app.label.contains(needle, ignoreCase = true)
                val matchesFilter = ui.filter.category == null || app.category == ui.filter.category
                matchesQuery && matchesFilter
            }
            val frequent = prefs.launchCounts.entries
                .sortedByDescending { it.value }
                .mapNotNull { byPackage[it.key] }
                .filter { it.packageName !in prefs.hidden }
                .take(MAX_FREQUENT)

            LauncherUiState(
                visibleApps = visible,
                dockApps = dockApps,
                frequentApps = frequent,
                totalApps = apps.count { it.packageName !in prefs.hidden },
                query = ui.query,
                filter = ui.filter,
                menuMode = runCatching { MenuMode.valueOf(prefs.menuMode) }.getOrDefault(MenuMode.GRID),
                useLineIcons = prefs.useLineIcons,
                useWallpaper = prefs.useWallpaper,
                outerOpacity = prefs.outerOpacity,
                colorTheme = runCatching { XinistarColorTheme.valueOf(prefs.colorTheme) }.getOrDefault(XinistarColorTheme.Kuning),
                customHexColor = prefs.customHexColor,
                homeCardImagePath = prefs.homeCardImagePath,
                homeCardImage = cardBitmap,
                settingsOpen = ui.settingsOpen,
                contextApp = contextApp,
                isContextAppPinned = contextApp != null && dockApps.any { it.packageName == contextApp.packageName },
                isContextAppHidden = contextApp != null && contextApp.packageName in prefs.hidden,
                contextDockIndex = contextApp?.let { app -> dockApps.indexOfFirst { it.packageName == app.packageName } } ?: -1,
                isDockFull = dockApps.size >= MAX_DOCK_SIZE
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LauncherUiState())

    init {
        // Dock awal: aplikasi default perangkat, hanya sekali.
        viewModelScope.launch {
            val installed = allApps.first { it.isNotEmpty() }.mapTo(HashSet()) { it.packageName }
            val defaults = getApplication<Application>().resolveDefaultDockPackages()
                .filter { it in installed }
                .take(MAX_DOCK_SIZE)
            settingsRepository.seedDockIfNeeded(defaults)
        }
        // Muat gambar kartu Home yang tersimpan di penyimpanan internal.
        viewModelScope.launch {
            settings.collect { prefs ->
                val path = prefs.homeCardImagePath
                if (path != cardImageState.value.first) {
                    val bitmap = withContext(Dispatchers.IO) {
                        if (path != null && File(path).exists()) {
                            runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
                        } else null
                    }
                    cardImageState.value = path to bitmap
                }
            }
        }
    }

    fun onQueryChange(value: String) = local.update { it.copy(query = value) }
    fun onFilterChange(filter: AppFilter) = local.update { it.copy(filter = filter) }

    fun showContextMenu(packageName: String) = local.update { it.copy(contextPackage = packageName) }
    fun dismissContextMenu() = local.update { it.copy(contextPackage = null) }

    fun openSettings() = local.update { it.copy(settingsOpen = true) }
    fun closeSettings() = local.update { it.copy(settingsOpen = false) }

    fun setMenuMode(mode: MenuMode) {
        viewModelScope.launch { settingsRepository.updateMenuMode { mode.name } }
    }

    fun setUseLineIcons(value: Boolean) {
        viewModelScope.launch { settingsRepository.setUseLineIcons(value) }
    }

    fun setUseWallpaper(value: Boolean) {
        viewModelScope.launch { settingsRepository.setUseWallpaper(value) }
    }

    fun setOuterOpacity(value: Float) {
        viewModelScope.launch { settingsRepository.setOuterOpacity(value) }
    }

    fun setColorTheme(theme: XinistarColorTheme) {
        viewModelScope.launch { settingsRepository.setColorTheme(theme.name) }
    }

    fun setCustomHexColor(hex: String?) {
        viewModelScope.launch { settingsRepository.setCustomHexColor(hex) }
    }

    fun setHomeCardImage(uri: Uri) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                getApplication<Application>().saveHomeCardImage(uri)
            }
            if (savedPath != null) {
                settingsRepository.setHomeCardImagePath(savedPath)
            }
        }
    }

    fun clearHomeCardImage() {
        viewModelScope.launch {
            val oldPath = settings.value.homeCardImagePath
            settingsRepository.setHomeCardImagePath(null)
            withContext(Dispatchers.IO) {
                oldPath?.let { runCatching { File(it).delete() } }
            }
        }
    }

    fun onAppLaunched(packageName: String) {
        viewModelScope.launch { settingsRepository.recordLaunch(packageName) }
    }

    fun togglePin(packageName: String) {
        val installed = allApps.value.mapTo(HashSet()) { it.packageName }
        viewModelScope.launch {
            settingsRepository.updateDock { current ->
                val valid = current.filter { it in installed } // buang app yang sudah di-uninstall
                when {
                    packageName in valid -> valid - packageName
                    valid.size < MAX_DOCK_SIZE -> valid + packageName
                    else -> valid
                }
            }
        }
        dismissContextMenu()
    }

    /** Menggeser aplikasi di dock satu slot (delta -1 = kiri, +1 = kanan). Menu tetap terbuka. */
    fun moveInDock(packageName: String, delta: Int) {
        val installed = allApps.value.mapTo(HashSet()) { it.packageName }
        viewModelScope.launch {
            settingsRepository.updateDock { current ->
                val valid = current.filter { it in installed }
                val from = valid.indexOf(packageName)
                val to = from + delta
                if (from < 0 || to !in valid.indices) valid
                else valid.toMutableList().also { java.util.Collections.swap(it, from, to) }
            }
        }
    }

    fun toggleHidden(packageName: String) {
        viewModelScope.launch {
            settingsRepository.updateHidden { if (packageName in it) it - packageName else it + packageName }
        }
        dismissContextMenu()
    }

    fun resetToHome() {
        local.value = LocalUi()
        _homeEvents.tryEmit(Unit)
    }
}
