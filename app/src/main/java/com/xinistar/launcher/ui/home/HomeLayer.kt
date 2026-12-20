package com.xinistar.launcher.ui.home

import android.text.format.DateFormat
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xinistar.launcher.R
import com.xinistar.launcher.data.AppInfo
import com.xinistar.launcher.ui.DrawerState
import com.xinistar.launcher.ui.LauncherUiState
import com.xinistar.launcher.ui.components.XinistarDock
import com.xinistar.launcher.ui.icons.Glyph
import com.xinistar.launcher.ui.icons.LineIcon
import com.xinistar.launcher.ui.theme.BatmfaFont
import com.xinistar.launcher.ui.theme.Xinistar
import com.xinistar.launcher.ui.theme.XinistarShape
import com.xinistar.launcher.ui.theme.XinistarType
import com.xinistar.launcher.ui.theme.contrastOn
import com.xinistar.launcher.util.BatteryState
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val TopPanelShape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
private val BottomPanelShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

/**
 * Beranda desain baru:
 * - Panel atas membulat di bawah (opacity dapat diatur lewat "Opacity tampilan luar")
 *   berisi jam besar, tanggal, dan search pill Xinistar.
 * - Area tengah terbuka menampilkan wallpaper dengan pil baterai di kiri dan kartu
 *   gambar galeri di kanan (ketuk untuk pilih gambar, tekan lama untuk hapus).
 * - Panel dock bawah membulat di atas mengikuti warna tema (opacity dapat diatur)
 *   berisi label "Usap ke atas untuk Menu" dan dock glass bergaya iPhone.
 */
@Composable
fun HomeLayer(
    state: LauncherUiState,
    battery: BatteryState,
    drawerState: DrawerState,
    heightPx: Float,
    onSearchClick: () -> Unit,
    onPickCardImage: () -> Unit,
    onClearCardImage: () -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit
) {
    val c = Xinistar.colors
    val panelAlpha = state.outerOpacity.coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val p = drawerState.progress
                alpha = 1f - p
                scaleX = 1f - 0.04f * p
                scaleY = scaleX
            }
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { delta -> drawerState.dragBy(-delta / heightPx) },
                onDragStopped = { velocity -> drawerState.settle(-velocity / heightPx) }
            )
    ) {
        TopHeaderPanel(
            panelColor = c.surfaceContainer.copy(alpha = panelAlpha),
            onSearchClick = onSearchClick
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            BatteryPill(
                battery = battery,
                panelAlpha = panelAlpha,
                onClick = drawerState::open
            )
            PhotoWidgetCard(
                image = state.homeCardImage,
                panelAlpha = panelAlpha,
                onPickImage = onPickCardImage,
                onClearImage = onClearCardImage
            )
        }

        Spacer(Modifier.weight(1f))

        BottomDockPanel(
            state = state,
            themePanelColor = c.primaryContainer,
            panelAlpha = panelAlpha,
            onOpenDrawer = drawerState::open,
            onAppClick = onAppClick,
            onAppLongClick = onAppLongClick
        )
    }
}

@Composable
private fun TopHeaderPanel(
    panelColor: Color,
    onSearchClick: () -> Unit
) {
    val c = Xinistar.colors
    val context = LocalContext.current
    val locale = Locale.getDefault()
    val is24h = DateFormat.is24HourFormat(context)

    val now by produceState(LocalDateTime.now()) {
        while (true) {
            value = LocalDateTime.now()
            delay(60_000L - System.currentTimeMillis() % 60_000L)
        }
    }
    val timeText = DateTimeFormatter
        .ofPattern(DateFormat.getBestDateTimePattern(locale, if (is24h) "Hm" else "hm").replace("a", "").trim(), locale)
        .format(now)
    val dateText = DateTimeFormatter
        .ofPattern(DateFormat.getBestDateTimePattern(locale, "EEEdMMM"), locale)
        .format(now)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TopPanelShape)
            .background(panelColor)
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = timeText,
                style = XinistarType.displayLgMobile.copy(
                    fontFamily = BatmfaFont,
                    fontSize = 48.sp,
                    lineHeight = 52.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 1.sp
                ),
                color = c.onSurface
            )
            Text(
                text = dateText,
                style = XinistarType.titleMd.copy(fontSize = 15.sp),
                color = c.onSurfaceVariant
            )
        }

        // Pill pencarian dengan wordmark Xinistar di kiri dan ikon cari di kanan.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(XinistarShape.full)
                .background(c.surfaceContainerHighest)
                .clickable(onClick = onSearchClick)
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.xinistar_wordmark),
                contentDescription = "Xinistar Launcher",
                colorFilter = ColorFilter.tint(c.onSurfaceVariant),
                modifier = Modifier.height(16.dp).aspectRatio(2421f / 790f)
            )
            LineIcon(Glyph.Search, c.onSurface, iconSize = 22.dp)
        }
    }
}

@Composable
private fun BatteryPill(
    battery: BatteryState,
    panelAlpha: Float,
    onClick: () -> Unit
) {
    val c = Xinistar.colors
    val pillColor = c.surfaceContainerHigh.copy(alpha = panelAlpha.coerceAtLeast(0.75f))
    Row(
        modifier = Modifier
            .clip(XinistarShape.full)
            .background(pillColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (battery.charging) {
            LineIcon(Glyph.Bolt, c.primary, iconSize = 16.dp)
        }
        Text(
            text = "${battery.percent}%",
            style = XinistarType.monoSm.copy(fontFamily = BatmfaFont, fontSize = 14.sp),
            color = c.onSurface
        )
    }
}

/**
 * Kartu persegi di sebelah kanan pil baterai.
 * Ketuk untuk memilih / mengganti gambar dari galeri; tekan lama untuk menghapus.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PhotoWidgetCard(
    image: ImageBitmap?,
    panelAlpha: Float,
    onPickImage: () -> Unit,
    onClearImage: () -> Unit
) {
    val c = Xinistar.colors
    val borderColor = Color.White.copy(alpha = 0.35f)
    Box(
        modifier = Modifier
            .size(148.dp)
            .clip(XinistarShape.lg)
            .background(c.surfaceContainer.copy(alpha = panelAlpha.coerceAtLeast(0.55f)))
            .border(1.dp, borderColor, XinistarShape.lg)
            .combinedClickable(
                onClick = onPickImage,
                onLongClick = { if (image != null) onClearImage() }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = "Gambar kartu beranda",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(12.dp)
            ) {
                LineIcon(Glyph.Gallery, c.onSurfaceVariant, iconSize = 28.dp)
                Text(
                    text = "Tambah\ngambar",
                    style = XinistarType.labelSm,
                    color = c.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** Panel dock bawah mengikuti warna tema dengan dock frosted glass di dalamnya. */
@Composable
private fun BottomDockPanel(
    state: LauncherUiState,
    themePanelColor: Color,
    panelAlpha: Float,
    onOpenDrawer: () -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit
) {
    val onTheme = contrastOn(themePanelColor)
    val dockContentColor = if (onTheme == Color.White) Color.White else Color(0xFF1A1A1A)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(BottomPanelShape)
            .background(themePanelColor.copy(alpha = panelAlpha))
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 36.dp, height = 4.dp)
                .clip(XinistarShape.full)
                .background(onTheme.copy(alpha = 0.40f))
        )
        Text(
            text = "Usap ke atas untuk Menu",
            style = XinistarType.labelSm,
            color = onTheme.copy(alpha = 0.90f),
            modifier = Modifier.clickable(onClick = onOpenDrawer)
        )
        XinistarDock(
            apps = state.dockApps,
            useLineIcons = state.useLineIcons,
            contentColor = dockContentColor,
            onClick = onAppClick,
            onLongClick = onAppLongClick
        )
    }
}
