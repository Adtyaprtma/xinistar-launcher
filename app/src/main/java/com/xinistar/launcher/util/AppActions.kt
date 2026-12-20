package com.xinistar.launcher.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.Settings
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

/** Meluncurkan aplikasi via getLaunchIntentForPackage. Return false jika gagal. */
fun Context.launchApp(packageName: String): Boolean {
    val intent = packageManager.getLaunchIntentForPackage(packageName) ?: return false
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
    return try {
        startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}

/** Membuka halaman App Info sistem. */
fun Context.openAppInfo(packageName: String): Boolean {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        .setData(Uri.fromParts("package", packageName, null))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return try {
        startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}

/** Membuka pemilih wallpaper sistem (tanpa izin akses foto). */
fun Context.openWallpaperPicker(): Boolean {
    val intent = Intent.createChooser(Intent(Intent.ACTION_SET_WALLPAPER), "Pilih wallpaper")
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return try {
        startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}

/**
 * Menyalin dan memperkecil gambar dari galeri ke penyimpanan internal aplikasi
 * sehingga kartu gambar di Home tetap tampil setelah restart tanpa izin storage.
 */
fun Context.saveHomeCardImage(uri: Uri, maxSizePx: Int = 720): String? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    val longest = max(bounds.outWidth, bounds.outHeight)
    var sample = 1
    while (longest / sample > maxSizePx * 2) sample *= 2

    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
    val raw = contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
        ?: return null
    val scale = if (max(raw.width, raw.height) > maxSizePx) maxSizePx.toFloat() / max(raw.width, raw.height) else 1f
    val bitmap = if (scale < 1f) {
        Bitmap.createScaledBitmap(raw, (raw.width * scale).toInt(), (raw.height * scale).toInt(), true)
            .also { if (it != raw) raw.recycle() }
    } else raw

    val outFile = File(filesDir, "home_card_${System.currentTimeMillis()}.jpg")
    filesDir.listFiles { f -> f.name.startsWith("home_card_") && f.name.endsWith(".jpg") }
        ?.forEach { it.delete() }
    FileOutputStream(outFile).use { out -> bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out) }
    bitmap.recycle()
    outFile.absolutePath
}.getOrNull()
