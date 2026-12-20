package com.xinistar.launcher.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.xinistar.launcher.data.AppInfo
import com.xinistar.launcher.ui.icons.LineIcon
import com.xinistar.launcher.ui.icons.isAccent
import com.xinistar.launcher.ui.theme.Xinistar
import com.xinistar.launcher.ui.theme.XinistarShape
import com.xinistar.launcher.ui.theme.XinistarType

/**
 * Tile ikon 48dp squircle 16dp, border outline-variant.
 * Ikon garis Xinistar dipakai bila tersedia & diaktifkan; selain itu ikon asli aplikasi.
 */
@Composable
fun AppIconTile(
    app: AppInfo,
    useLineIcons: Boolean,
    modifier: Modifier = Modifier,
    tileSize: Dp = 48.dp,
    container: Color = Xinistar.colors.surfaceContainerHigh
) {
    val c = Xinistar.colors
    val glyph = if (useLineIcons) app.glyph else null
    Box(
        modifier = modifier
            .size(tileSize)
            .clip(XinistarShape.md)
            .background(container)
            .border(1.dp, c.outlineVariant, XinistarShape.md),
        contentAlignment = Alignment.Center
    ) {
        if (glyph != null) {
            LineIcon(glyph, tint = if (glyph.isAccent) c.primary else c.onSurface)
        } else {
            Image(bitmap = app.icon, contentDescription = null, modifier = Modifier.fillMaxSize())
        }
    }
}

/** Tile + label di bawahnya (grid 4 kolom & kartu "Sering Digunakan"). */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppCell(
    app: AppInfo,
    useLineIcons: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = Xinistar.colors.surfaceContainerHigh
) {
    Column(
        modifier = modifier
            .clip(XinistarShape.md)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        AppIconTile(app, useLineIcons, container = container)
        Text(
            text = app.label,
            style = XinistarType.labelSm,
            color = Xinistar.colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp)
        )
    }
}

/** Baris mode Daftar: tile 40dp + nama aplikasi. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppListRow(
    app: AppInfo,
    useLineIcons: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(XinistarShape.md)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIconTile(app, useLineIcons, tileSize = 40.dp)
        Spacer(Modifier.width(12.dp))
        Text(
            text = app.label,
            style = XinistarType.bodyMd,
            color = Xinistar.colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Grid kecil aplikasi (baris demi baris, kolom sama lebar). */
@Composable
fun FrequentAppsGrid(
    apps: List<AppInfo>,
    columns: Int,
    useLineIcons: Boolean,
    onClick: (AppInfo) -> Unit,
    onLongClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        apps.chunked(columns).forEach { rowApps ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                rowApps.forEach { app ->
                    AppCell(
                        app = app,
                        useLineIcons = useLineIcons,
                        onClick = { onClick(app) },
                        onLongClick = { onLongClick(app) },
                        modifier = Modifier.weight(1f),
                        container = Xinistar.colors.surfaceContainerHighest
                    )
                }
                repeat(columns - rowApps.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
