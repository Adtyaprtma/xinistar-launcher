package com.xinistar.launcher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.xinistar.launcher.data.AppInfo
import com.xinistar.launcher.ui.MenuMode
import com.xinistar.launcher.ui.MAX_DOCK_SIZE
import com.xinistar.launcher.ui.icons.Glyph
import com.xinistar.launcher.ui.icons.LineIcon
import com.xinistar.launcher.ui.theme.Xinistar
import com.xinistar.launcher.ui.theme.XinistarColorTheme
import com.xinistar.launcher.ui.theme.XinistarShape
import com.xinistar.launcher.ui.theme.XinistarType
import com.xinistar.launcher.ui.theme.parseHexColor
import kotlin.math.roundToInt

/** Scrim gelap + kartu di tengah. Tap di luar kartu menutup; tap di kartu tidak. */
@Composable
private fun OverlayScrim(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val scrimInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }
    val enter = remember { MutableTransitionState(false).apply { targetState = true } }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(interactionSource = scrimInteraction, indication = null, onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visibleState = enter,
            enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.94f, animationSpec = tween(200))
        ) {
            Column(
                modifier = Modifier
                    .padding(32.dp)
                    .widthIn(max = 340.dp)
                    .fillMaxWidth()
                    .xinistarCard(XinistarShape.lg, Xinistar.colors.surfaceContainerHigh)
                    .clickable(interactionSource = cardInteraction, indication = null, onClick = {})
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                content = { content() }
            )
        }
    }
}

/** Menu tekan lama: Sematkan/Lepas dari Dock, Sembunyikan/Tampilkan, Info Aplikasi. */
@Composable
fun XinistarContextMenu(
    app: AppInfo,
    useLineIcons: Boolean,
    isPinned: Boolean,
    isDockFull: Boolean,
    isHidden: Boolean,
    dockIndex: Int,
    dockCount: Int,
    onDismiss: () -> Unit,
    onTogglePin: () -> Unit,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onToggleHidden: () -> Unit,
    onOpenInfo: () -> Unit
) {
    val c = Xinistar.colors
    OverlayScrim(onDismiss) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppIconTile(app, useLineIcons, container = c.surfaceContainerHighest)
            Text(
                text = app.label,
                style = XinistarType.titleMd,
                color = c.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.outlineVariant))
        Spacer(Modifier.height(8.dp))

        val canPin = isPinned || !isDockFull
        MenuAction(
            glyph = Glyph.Pin,
            text = when {
                isPinned -> "Lepas dari Dock"
                canPin -> "Sematkan ke Dock"
                else -> "Dock penuh (maks. $MAX_DOCK_SIZE)"
            },
            tint = c.primary,
            enabled = canPin,
            onClick = onTogglePin
        )
        if (isPinned) {
            MenuAction(
                glyph = Glyph.ArrowLeft,
                text = "Geser ke kiri",
                tint = c.onSurface,
                enabled = dockIndex > 0,
                onClick = onMoveLeft
            )
            MenuAction(
                glyph = Glyph.ArrowRight,
                text = "Geser ke kanan",
                tint = c.onSurface,
                enabled = dockIndex in 0 until dockCount - 1,
                onClick = onMoveRight
            )
        }
        MenuAction(
            glyph = if (isHidden) Glyph.Eye else Glyph.EyeOff,
            text = if (isHidden) "Tampilkan di Daftar" else "Sembunyikan dari Daftar",
            tint = c.onSurface,
            onClick = onToggleHidden
        )
        MenuAction(glyph = Glyph.Info, text = "Info Aplikasi", tint = c.onSurface, onClick = onOpenInfo)
    }
}

@Composable
private fun MenuAction(
    glyph: Glyph,
    text: String,
    tint: Color,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val alpha = if (enabled) 1f else 0.4f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(XinistarShape.md)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LineIcon(glyph, tint.copy(alpha = alpha), iconSize = 20.dp)
        Text(text, style = XinistarType.bodyMd, color = Xinistar.colors.onSurface.copy(alpha = alpha))
    }
}

/** Setelan launcher (tombol menu di header drawer): tampilan menu, wallpaper, ikon garis, opacity luar, dan tema warna. */
@Composable
fun XinistarSettingsSheet(
    menuMode: MenuMode,
    useLineIcons: Boolean,
    useWallpaper: Boolean,
    outerOpacity: Float,
    colorTheme: XinistarColorTheme,
    customHexColor: String?,
    onSetMenuMode: (MenuMode) -> Unit,
    onSetUseLineIcons: (Boolean) -> Unit,
    onSetUseWallpaper: (Boolean) -> Unit,
    onSetOuterOpacity: (Float) -> Unit,
    onSetColorTheme: (XinistarColorTheme) -> Unit,
    onSetCustomHexColor: (String?) -> Unit,
    onChangeWallpaper: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = Xinistar.colors
    var showColorPicker by remember { mutableStateOf(false) }
    var hexInput by remember(customHexColor) { mutableStateOf(customHexColor ?: "#F0B418") }
    val previewColor = parseHexColor(hexInput)

    OverlayScrim(onDismiss) {
        Text("Setelan Launcher", style = XinistarType.titleMd, color = c.onSurface, modifier = Modifier.padding(4.dp))
        Spacer(Modifier.height(12.dp))

        SectionLabel("Tampilan menu")
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 4.dp)) {
            XinistarChip("Grid", menuMode == MenuMode.GRID, { onSetMenuMode(MenuMode.GRID) })
            XinistarChip("Daftar", menuMode == MenuMode.LIST, { onSetMenuMode(MenuMode.LIST) })
        }

        Spacer(Modifier.height(16.dp))
        SectionLabel("Latar belakang Home")
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 4.dp)) {
            XinistarChip("Warna polos", !useWallpaper, { onSetUseWallpaper(false) })
            XinistarChip("Wallpaper", useWallpaper, { onSetUseWallpaper(true) })
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(XinistarShape.md)
                .clickable(onClick = onChangeWallpaper)
                .padding(horizontal = 4.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LineIcon(Glyph.Gallery, c.primary, iconSize = 20.dp)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Ganti wallpaper", style = XinistarType.bodyMd, color = c.onSurface)
                Text("Buka pemilih wallpaper sistem", style = XinistarType.labelMd, color = c.onSurfaceVariant)
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Ikon garis Xinistar", style = XinistarType.bodyMd, color = c.onSurface)
                Text(
                    "Ganti ikon aplikasi umum dengan ikon garis minimalis",
                    style = XinistarType.labelMd,
                    color = c.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = useLineIcons,
                onCheckedChange = onSetUseLineIcons,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = c.onPrimaryContainer,
                    checkedTrackColor = c.primaryContainer,
                    uncheckedThumbColor = c.onSurfaceVariant,
                    uncheckedTrackColor = c.surfaceContainerHighest,
                    uncheckedBorderColor = c.outlineVariant
                )
            )
        }

        Spacer(Modifier.height(16.dp))
        SectionLabel("Opacity tampilan luar")
        Spacer(Modifier.height(4.dp))
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
            Slider(
                value = outerOpacity,
                onValueChange = onSetOuterOpacity,
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = c.primary,
                    activeTrackColor = c.primaryContainer,
                    inactiveTrackColor = c.surfaceContainerHighest
                )
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text(
                    text = "${(outerOpacity * 100f).roundToInt()}%",
                    style = XinistarType.monoSm,
                    color = c.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        SectionLabel("Color theme")
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            XinistarChip(
                label = "Ganti warna",
                selected = true,
                onClick = { showColorPicker = !showColorPicker }
            )
            Text(
                text = customHexColor?.uppercase() ?: colorTheme.label,
                style = XinistarType.labelMd,
                color = c.onSurfaceVariant
            )
        }

        if (showColorPicker) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                XinistarColorTheme.entries.forEach { preset ->
                    val selected = customHexColor == null && preset == colorTheme
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(XinistarShape.md)
                            .clickable { onSetColorTheme(preset) }
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(XinistarShape.full)
                                .background(preset.primaryContainer)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) c.onSurface else c.outlineVariant,
                                    shape = XinistarShape.full
                                )
                        )
                        Text(
                            text = preset.label,
                            style = XinistarType.labelSm,
                            color = if (selected) c.onSurface else c.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = "Warna hex kustom",
                style = XinistarType.labelSm,
                color = c.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(XinistarShape.full)
                        .background(previewColor ?: c.surfaceContainerHighest)
                        .border(1.dp, c.outlineVariant, XinistarShape.full)
                )
                BasicTextField(
                    value = hexInput,
                    onValueChange = { if (it.length <= 9) hexInput = it },
                    singleLine = true,
                    textStyle = XinistarType.monoSm.copy(color = c.onSurface),
                    cursorBrush = SolidColor(c.primary),
                    modifier = Modifier
                        .weight(1f)
                        .xinistarCard(XinistarShape.full, c.surfaceContainer)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (hexInput.isEmpty()) {
                                Text("#RRGGBB", style = XinistarType.monoSm, color = c.onSurfaceVariant)
                            }
                            inner()
                        }
                    }
                )
                XinistarChip(
                    label = "Pakai",
                    selected = previewColor != null,
                    onClick = {
                        if (previewColor != null) {
                            val normalized = "#" + hexInput.trim().removePrefix("#").uppercase()
                            onSetCustomHexColor(normalized)
                        }
                    }
                )
            }
            if (hexInput.isNotBlank() && previewColor == null) {
                Text(
                    text = "Format hex tidak valid (contoh: #FF5722)",
                    style = XinistarType.labelSm,
                    color = Color(0xFFD32F2F),
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }
        }
    }
}
