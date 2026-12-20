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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.xinistar.launcher.data.AppInfo
import com.xinistar.launcher.ui.MAX_DOCK_SIZE
import com.xinistar.launcher.ui.icons.LineIcon
import com.xinistar.launcher.ui.theme.XinistarShape

/**
 * Dock bergaya glass / frosted (seperti iPhone):
 * lapisan putih transparan lembut + border highlight kaca.
 */
@Composable
fun XinistarDock(
    apps: List<AppInfo>,
    useLineIcons: Boolean,
    contentColor: Color = Color.White,
    onClick: (AppInfo) -> Unit,
    onLongClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val isLightContent = contentColor == Color.White
    val glassFill = Brush.verticalGradient(
        if (isLightContent) {
            listOf(
                Color.White.copy(alpha = 0.24f),
                Color.White.copy(alpha = 0.12f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.42f),
                Color.White.copy(alpha = 0.22f)
            )
        }
    )
    val glassBorder = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (isLightContent) 0.58f else 0.72f),
            Color.White.copy(alpha = if (isLightContent) 0.16f else 0.26f)
        )
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(XinistarShape.full)
            .background(glassFill)
            .border(1.2.dp, glassBorder, XinistarShape.full)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(MAX_DOCK_SIZE) { index ->
            DockSlot(
                app = apps.getOrNull(index),
                highlighted = index == MAX_DOCK_SIZE / 2,
                useLineIcons = useLineIcons,
                contentColor = contentColor,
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
    contentColor: Color,
    onClick: (AppInfo) -> Unit,
    onLongClick: (AppInfo) -> Unit
) {
    val shape = if (highlighted) XinistarShape.full else XinistarShape.md
    var slot = Modifier.size(44.dp).clip(shape)
    if (highlighted) {
        slot = slot
            .background(Color.White.copy(alpha = 0.16f))
            .border(1.dp, Color.White.copy(alpha = 0.55f), shape)
    }
    if (app != null) {
        slot = slot.combinedClickable(onClick = { onClick(app) }, onLongClick = { onLongClick(app) })
    }
    Box(modifier = slot, contentAlignment = Alignment.Center) {
        if (app == null) return@Box
        val glyph = if (useLineIcons) app.glyph else null
        if (glyph != null) {
            LineIcon(glyph, tint = contentColor)
        } else {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                modifier = Modifier.size(32.dp).clip(XinistarShape.sm)
            )
        }
    }
}
