package com.xinistar.launcher.ui.home

import android.text.format.DateFormat
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.xinistar.launcher.R
import com.xinistar.launcher.data.AppInfo
import com.xinistar.launcher.ui.DrawerState
import com.xinistar.launcher.ui.LauncherUiState
import com.xinistar.launcher.ui.components.FrequentAppsGrid
import com.xinistar.launcher.ui.components.XinistarDock
import com.xinistar.launcher.ui.components.xinistarCard
import com.xinistar.launcher.ui.icons.Glyph
import com.xinistar.launcher.ui.icons.LineIcon
import com.xinistar.launcher.ui.theme.Xinistar
import com.xinistar.launcher.ui.theme.XinistarShape
import com.xinistar.launcher.ui.theme.XinistarType
import com.xinistar.launcher.util.BatteryState
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.ui.graphics.Color
import com.xinistar.launcher.ui.theme.DarkXinistarColors

/**
 * Beranda sesuai desain: blok hero amber (jam + tanggal + "Xinistar Cari"), grid 2 widget
 * (baterai + pil jumlah aplikasi | sering digunakan), label "Usap ke atas", dan dock pil.
 * Swipe ke atas di mana saja membuka drawer.
 */
@Composable
fun HomeLayer(
    state: LauncherUiState,
    battery: BatteryState,
    drawerState: DrawerState,
    heightPx: Float,
    onSearchClick: () -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit
) {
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
            .systemBarsPadding()
            .padding(bottom = 16.dp)
    ) {
        Hero(
            onSearchClick = onSearchClick,
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(232.dp)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                BatteryCard(battery, Modifier.weight(1f).fillMaxWidth())
                AppsPill(state.totalApps, onClick = drawerState::open)
            }
            FrequentCard(
                state = state,
                onAppClick = onAppClick,
                onAppLongClick = onAppLongClick,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        Spacer(Modifier.weight(1f))

        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Wordmark Xinistar (PNG hitam transparan) diwarnai mengikuti tema.
                Image(
                    painter = painterResource(R.drawable.xinistar_wordmark),
                    contentDescription = "Xinistar Launcher",
                    colorFilter = ColorFilter.tint(if (state.useWallpaper) Color.White else Xinistar.colors.onSurfaceVariant),
                    modifier = Modifier.height(14.dp).aspectRatio(2421f / 790f)
                )
                Text(
                    "Usap ke atas untuk Menu",
                    style = XinistarType.labelSm,
                    // Di atas wallpaper selalu pakai aksen terang agar terbaca pada scrim gelap.
                    color = if (state.useWallpaper) DarkXinistarColors.primary else Xinistar.colors.primary,
                    modifier = Modifier.clickable(onClick = drawerState::open)
                )
            }
            XinistarDock(
                apps = state.dockApps,
                useLineIcons = state.useLineIcons,
                onClick = onAppClick,
                onLongClick = onAppLongClick
            )
        }
    }
}

@Composable
private fun Hero(onSearchClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = Xinistar.colors
    val context = LocalContext.current
    val locale = Locale.getDefault()
    val is24h = DateFormat.is24HourFormat(context)

    // Diperbarui tepat di pergantian menit.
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
        modifier = modifier
            .fillMaxWidth()
            .clip(XinistarShape.xl)
            .background(c.primaryContainer)
            .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(timeText, style = XinistarType.displayLgMobile, color = c.onPrimaryContainer)
            Text(dateText, style = XinistarType.labelLg, color = c.onPrimaryContainer)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Xinistar Cari", style = XinistarType.titleMd, color = c.onPrimaryContainer)
            Row(
                modifier = Modifier
                    .clip(XinistarShape.full)
                    .background(c.surface)
                    .clickable(onClick = onSearchClick)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                LineIcon(Glyph.Search, c.onSurface, iconSize = 18.dp)
                Text("Telusuri", style = XinistarType.labelMd, color = c.onSurface)
            }
        }
    }
}

@Composable
private fun BatteryCard(battery: BatteryState, modifier: Modifier = Modifier) {
    val c = Xinistar.colors
    Column(
        modifier = modifier.xinistarCard().padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        LineIcon(Glyph.Bolt, c.primary, iconSize = 28.dp)
        Text("${battery.percent}%", style = XinistarType.displayMdMobile, color = c.onSurface)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(if (battery.charging) "Mengisi daya" else "Baterai", style = XinistarType.titleMd, color = c.onSurface)
            Text(
                if (battery.charging) "Terhubung ke daya" else "Tidak mengisi",
                style = XinistarType.labelMd,
                color = c.onSurfaceVariant
            )
        }
        Box(
            Modifier.fillMaxWidth().height(4.dp).clip(XinistarShape.full).background(c.surfaceContainerHighest)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(battery.percent.coerceIn(0, 100) / 100f)
                    .fillMaxHeight()
                    .clip(XinistarShape.full)
                    .background(c.primaryContainer)
            )
        }
    }
}

@Composable
private fun AppsPill(totalApps: Int, onClick: () -> Unit) {
    val c = Xinistar.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .xinistarCard(XinistarShape.full, c.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            LineIcon(Glyph.Apps, c.primary, iconSize = 18.dp)
            Text("$totalApps", style = XinistarType.monoSm, color = c.onSurface)
        }
        Text("Aplikasi", style = XinistarType.labelSm, color = c.onSurfaceVariant)
    }
}

@Composable
private fun FrequentCard(
    state: LauncherUiState,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = Xinistar.colors
    Column(
        modifier = modifier.xinistarCard().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Sering Digunakan",
            style = XinistarType.labelSm,
            color = c.primary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        if (state.frequentApps.isEmpty()) {
            Text(
                "Aplikasi yang sering kamu buka akan muncul di sini.",
                style = XinistarType.labelMd,
                color = c.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        } else {
            FrequentAppsGrid(
                apps = state.frequentApps,
                columns = 2,
                useLineIcons = state.useLineIcons,
                onClick = onAppClick,
                onLongClick = onAppLongClick
            )
        }
    }
}
