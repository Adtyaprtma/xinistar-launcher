package com.xinistar.launcher.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.MediaStore

/**
 * Mencari paket aplikasi default untuk dock awal (urutan mengikuti desain):
 * Telepon, Pesan, Peramban, Galeri, Kamera. Yang tidak ditemukan dilewati.
 */
@Suppress("DEPRECATION")
fun Context.resolveDefaultDockPackages(): List<String> {
    val intents = listOf(
        Intent(Intent.ACTION_DIAL),
        Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")),
        Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")),
        Intent(Intent.ACTION_VIEW).setType("image/*"),
        Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
    )
    return intents.mapNotNull { intent ->
        val pkg = packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo?.packageName
        // "android" = dialog pemilih aplikasi (belum ada default); bukan aplikasi sebenarnya
        pkg?.takeUnless { it == "android" || it == packageName }
    }.distinct()
}
