package com.xinistar.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(name = "launcher_settings")

const val DEFAULT_MENU_MODE = "GRID"
const val DEFAULT_OUTER_OPACITY = 1f
const val DEFAULT_COLOR_THEME = "Kuning"

/** Pengaturan yang disimpan permanen. Menu mode disimpan sebagai nama enum (String). */
data class LauncherSettings(
    val dock: List<String> = emptyList(),
    val menuMode: String = DEFAULT_MENU_MODE,
    val hidden: Set<String> = emptySet(),
    val useLineIcons: Boolean = true,
    val useWallpaper: Boolean = false,
    val outerOpacity: Float = DEFAULT_OUTER_OPACITY,
    val colorTheme: String = DEFAULT_COLOR_THEME,
    val customHexColor: String? = null,
    val homeCardImagePath: String? = null,
    val launchCounts: Map<String, Int> = emptyMap()
)

/**
 * Persistensi berbasis DataStore. Semua update memakai transform di dalam `edit { }`
 * sehingga atomik (aman untuk tap beruntun) tanpa membaca state lama dari luar.
 */
class SettingsRepository(context: Context) {

    private val store = context.applicationContext.launcherDataStore

    val settings: Flow<LauncherSettings> = store.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs ->
            LauncherSettings(
                dock = prefs.readDock(),
                menuMode = prefs[MENU_MODE] ?: DEFAULT_MENU_MODE,
                hidden = prefs[HIDDEN] ?: emptySet(),
                useLineIcons = prefs[LINE_ICONS] ?: true,
                useWallpaper = prefs[USE_WALLPAPER] ?: false,
                outerOpacity = (prefs[OUTER_OPACITY] ?: DEFAULT_OUTER_OPACITY).coerceIn(0f, 1f),
                colorTheme = prefs[COLOR_THEME] ?: DEFAULT_COLOR_THEME,
                customHexColor = prefs[CUSTOM_HEX_COLOR],
                homeCardImagePath = prefs[HOME_CARD_IMAGE_PATH],
                launchCounts = prefs.readCounts()
            )
        }

    suspend fun updateDock(transform: (List<String>) -> List<String>) {
        store.edit { prefs -> prefs[DOCK] = transform(prefs.readDock()).joinToString(SEPARATOR) }
    }

    suspend fun updateHidden(transform: (Set<String>) -> Set<String>) {
        store.edit { prefs -> prefs[HIDDEN] = transform(prefs[HIDDEN] ?: emptySet()) }
    }

    suspend fun updateMenuMode(transform: (String) -> String) {
        store.edit { prefs -> prefs[MENU_MODE] = transform(prefs[MENU_MODE] ?: DEFAULT_MENU_MODE) }
    }

    suspend fun setUseLineIcons(value: Boolean) {
        store.edit { prefs -> prefs[LINE_ICONS] = value }
    }

    suspend fun setUseWallpaper(value: Boolean) {
        store.edit { prefs -> prefs[USE_WALLPAPER] = value }
    }

    suspend fun setOuterOpacity(value: Float) {
        store.edit { prefs -> prefs[OUTER_OPACITY] = value.coerceIn(0f, 1f) }
    }

    suspend fun setColorTheme(themeName: String) {
        store.edit { prefs ->
            prefs[COLOR_THEME] = themeName
            prefs.remove(CUSTOM_HEX_COLOR)
        }
    }

    suspend fun setCustomHexColor(hex: String?) {
        store.edit { prefs ->
            if (hex.isNullOrBlank()) prefs.remove(CUSTOM_HEX_COLOR)
            else prefs[CUSTOM_HEX_COLOR] = hex.trim()
        }
    }

    suspend fun setHomeCardImagePath(path: String?) {
        store.edit { prefs ->
            if (path.isNullOrBlank()) prefs.remove(HOME_CARD_IMAGE_PATH)
            else prefs[HOME_CARD_IMAGE_PATH] = path
        }
    }

    /** Menambah hitungan peluncuran untuk daftar "Sering Digunakan". Hanya menyimpan [MAX_TRACKED] teratas. */
    suspend fun recordLaunch(packageName: String) {
        store.edit { prefs ->
            val counts = prefs.readCounts().toMutableMap()
            counts[packageName] = (counts[packageName] ?: 0) + 1
            prefs[LAUNCH_COUNTS] = counts.entries
                .sortedByDescending { it.value }
                .take(MAX_TRACKED)
                .joinToString(SEPARATOR) { "${it.key}=${it.value}" }
        }
    }

    /** Mengisi dock dengan aplikasi default hanya sekali (pemakaian pertama). */
    suspend fun seedDockIfNeeded(candidates: List<String>) {
        store.edit { prefs ->
            if (prefs[DOCK_SEEDED] != true) {
                prefs[DOCK] = candidates.joinToString(SEPARATOR)
                prefs[DOCK_SEEDED] = true
            }
        }
    }

    private fun Preferences.readDock(): List<String> =
        this[DOCK]?.split(SEPARATOR)?.filter { it.isNotEmpty() } ?: emptyList()

    private fun Preferences.readCounts(): Map<String, Int> =
        this[LAUNCH_COUNTS]?.split(SEPARATOR)?.mapNotNull { entry ->
            val i = entry.lastIndexOf('=')
            val count = entry.substring(i + 1).toIntOrNull()
            if (i > 0 && count != null) entry.substring(0, i) to count else null
        }?.toMap() ?: emptyMap()

    private companion object {
        const val SEPARATOR = ","  // nama paket Android tidak pernah memuat koma
        const val MAX_TRACKED = 40
        val DOCK = stringPreferencesKey("dock")
        val DOCK_SEEDED = booleanPreferencesKey("dock_seeded")
        val MENU_MODE = stringPreferencesKey("menu_mode")
        val HIDDEN = stringSetPreferencesKey("hidden")
        val LINE_ICONS = booleanPreferencesKey("line_icons")
        val USE_WALLPAPER = booleanPreferencesKey("use_wallpaper")
        val OUTER_OPACITY = floatPreferencesKey("outer_opacity")
        val COLOR_THEME = stringPreferencesKey("color_theme")
        val CUSTOM_HEX_COLOR = stringPreferencesKey("custom_hex_color")
        val HOME_CARD_IMAGE_PATH = stringPreferencesKey("home_card_image_path")
        val LAUNCH_COUNTS = stringPreferencesKey("launch_counts")
    }
}
