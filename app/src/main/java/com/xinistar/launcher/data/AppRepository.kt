package com.xinistar.launcher.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.withContext

/** Ukuran bitmap ikon (px). 144px ≈ 48dp@3x: cukup tajam, hemat memori. */
private const val ICON_SIZE_PX = 144

class AppRepository(context: Context) {

    private val context = context.applicationContext
    private val pm: PackageManager = this.context.packageManager

    /** Emit daftar aplikasi sekarang, lalu emit ulang tiap ada install/uninstall/update. */
    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    fun observeApps(): Flow<List<AppInfo>> =
        merge(flowOf(Unit), packageChanges().debounce(400))
            .mapLatest { loadApps() }

    suspend fun loadApps(): List<AppInfo> = withContext(Dispatchers.Default) {
        queryLauncherActivities()
            .asSequence()
            .filter { it.activityInfo.packageName != context.packageName } // kecualikan launcher ini
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val glyph = AppClassifier.glyphFor(pkg)
                AppInfo(
                    packageName = pkg,
                    label = info.loadLabel(pm).toString(),
                    icon = info.loadIcon(pm).toBitmap(ICON_SIZE_PX, ICON_SIZE_PX).asImageBitmap(),
                    glyph = glyph,
                    category = AppClassifier.categoryFor(glyph, info.activityInfo.applicationInfo.category)
                )
            }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER, AppInfo::label))
            .toList()
    }

    @Suppress("DEPRECATION")
    private fun queryLauncherActivities(): List<ResolveInfo> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            pm.queryIntentActivities(intent, 0)
        }
    }

    private fun packageChanges(): Flow<Unit> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                trySend(Unit)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        awaitClose { context.unregisterReceiver(receiver) }
    }
}
