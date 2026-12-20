package com.xinistar.launcher.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.xinistar.launcher.data.AppInfo
import com.xinistar.launcher.ui.MAX_DOCK_SIZE
import com.xinistar.launcher.ui.icons.LineIcon
import com.xinistar.launcher.ui.icons.isAccent
import com.xinistar.launcher.ui.theme.Xinistar
import com.xinistar.launcher.ui.theme.XinistarShape

/** Dock pil melayang: 5 slot 44dp; slot tengah memakai cincin aksen kuning seperti desain. */
@Composable
fun XinistarDock(
    apps: List<AppInfo>,
    useLineIcons: Boolean,
    onClick: (AppInfo) -> Unit,
    onLongClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = Xinistar.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .xinistarCard(XinistarShape.full, c.surfaceContainerHigh)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(MAX_DOCK_SIZE) { index ->
            DockSlot(
                app = apps.getOrNull(index),
                highlighted = index == MAX_DOCK_SIZE / 2,
                useLineIcons = useLineIcons,
                onClick = onClick,
                onLongClick = onLongClick
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DockSlot(
    app: AppInfo?,
    highlighted: Boolean,
    useLineIcons: Boolean,
    onClick: (AppInfo) -> Unit,
    onLongClick: (AppInfo) -> Unit
) {
    val c = Xinistar.colors
    val shape = if (highlighted) XinistarShape.full else XinistarShape.md
    var slot = Modifier.size(44.dp).clip(shape)
    if (highlighted) {
        slot = slot.background(c.surfaceContainer).border(1.dp, c.primary, shape)
    }
    if (app != null) {
        slot = slot.combinedClickable(onClick = { onClick(app) }, onLongClick = { onLongClick(app) })
    }
    Box(modifier = slot, contentAlignment = Alignment.Center) {
        if (app == null) return@Box
        val glyph = if (useLineIcons) app.glyph else null
        if (glyph != null) {
            LineIcon(glyph, tint = if (highlighted || glyph.isAccent) c.primary else c.onSurface)
        } else {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                modifier = Modifier.size(32.dp).clip(XinistarShape.sm)
            )
        }
    }
}
