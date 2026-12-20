package com.xinistar.launcher.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.xinistar.launcher.data.AppInfo
import com.xinistar.launcher.ui.AppFilter
import com.xinistar.launcher.ui.DrawerState
import com.xinistar.launcher.ui.LauncherUiState
import com.xinistar.launcher.ui.MenuMode
import com.xinistar.launcher.ui.components.AppCell
import com.xinistar.launcher.ui.components.AppListRow
import com.xinistar.launcher.ui.components.FrequentAppsGrid
import com.xinistar.launcher.ui.components.SectionLabel
import com.xinistar.launcher.ui.components.XinistarChip
import com.xinistar.launcher.ui.components.XinistarSearchBar
import com.xinistar.launcher.ui.components.xinistarCard
import com.xinistar.launcher.ui.icons.Glyph
import com.xinistar.launcher.ui.icons.LineIcon
import com.xinistar.launcher.ui.theme.Xinistar
import com.xinistar.launcher.ui.theme.XinistarShape
import com.xinistar.launcher.ui.theme.XinistarType
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Menu Aplikasi sesuai desain: judul + tombol setelan, search pill, chip kategori,
 * kartu "Sering Digunakan", lalu grid 4 kolom "Semua Aplikasi" (atau mode Daftar).
 * Meluncur dari bawah mengikuti `drawerState.progress`.
 */
@Composable
fun DrawerLayer(
    state: LauncherUiState,
    drawerState: DrawerState,
    heightPx: Float,
    gridState: LazyGridState,
    listState: LazyListState,
    focusSearch: Boolean,
    onFocusSearchConsumed: () -> Unit,
    onQueryChange: (String) -> Unit,
    onFilterChange: (AppFilter) -> Unit,
    onOpenSettings: () -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit
) {
    val c = Xinistar.colors
    val searchFocus = remember { FocusRequester() }

    LaunchedEffect(focusSearch) {
        if (focusSearch) {
            delay(80) // tunggu field benar-benar terpasang
            runCatching { searchFocus.requestFocus() }
            onFocusSearchConsumed()
        }
    }
    // Ganti kategori / ketik pencarian → kembali ke atas daftar.
    LaunchedEffect(state.filter, state.query) {
        gridState.scrollToItem(0)
        listState.scrollToItem(0)
    }

    // Tarik turun saat daftar sudah di paling atas → drawer ikut turun & menutup.
    val connection = remember(drawerState, heightPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (drawerState.progress < 1f && available.y < 0f) {
                    val before = drawerState.progress
                    drawerState.dragBy(-available.y / heightPx)
                    return Offset(0f, -(drawerState.progress - before) * heightPx)
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && available.y > 0f) {
                    val before = drawerState.progress
                    drawerState.dragBy(-available.y / heightPx)
                    return Offset(0f, -(drawerState.progress - before) * heightPx)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (drawerState.progress < 1f) {
                    drawerState.settle(-available.y / heightPx)
                    return available
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (available.y > 0f) {
                    drawerState.settle(-available.y / heightPx)
                    return available
                }
                return Velocity.Zero
            }
        }
    }

    val showFrequent = state.query.isBlank() && state.filter == AppFilter.Semua && state.frequentApps.isNotEmpty()
    val sectionTitle = if (state.query.isBlank()) "Semua Aplikasi" else "Hasil Pencarian"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset { IntOffset(0, ((1f - drawerState.progress) * heightPx).roundToInt()) }
            .background(c.surface)
            .nestedScroll(connection)
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { delta -> drawerState.dragBy(-delta / heightPx) },
                onDragStopped = { velocity -> drawerState.settle(-velocity / heightPx) }
            )
            .pointerInput(Unit) { detectTapGestures { } } // cegah sentuhan tembus ke Home
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Menu Aplikasi", style = XinistarType.headlineLgMobile, color = c.onSurface)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(XinistarShape.full)
                        .background(c.surfaceContainerHigh)
                        .semantics { contentDescription = "Setelan launcher" }
                        .clickable(onClick = onOpenSettings),
                    contentAlignment = Alignment.Center
                ) { LineIcon(Glyph.Tune, c.onSurface, iconSize = 20.dp) }
            }

            Spacer(Modifier.height(12.dp))
            XinistarSearchBar(
                query = state.query,
                onQueryChange = onQueryChange,
                onSubmit = { state.visibleApps.firstOrNull()?.let(onAppClick) },
                focusRequester = searchFocus
            )

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppFilter.entries.forEach { f ->
                    XinistarChip(label = f.label, selected = state.filter == f, onClick = { onFilterChange(f) })
                }
            }

            Spacer(Modifier.height(16.dp))
            AnimatedContent(
                targetState = state.menuMode,
                modifier = Modifier.weight(1f),
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
                label = "menuMode"
            ) { mode ->
                when (mode) {
                    MenuMode.GRID -> LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        state = gridState,
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        if (showFrequent) {
                            item(key = "frequent", span = { GridItemSpan(maxLineSpan) }) {
                                FrequentCard(state, onAppClick, onAppLongClick)
                            }
                        }
                        item(key = "label", span = { GridItemSpan(maxLineSpan) }) { SectionLabel(sectionTitle) }
                        if (state.visibleApps.isEmpty()) {
                            item(key = "empty", span = { GridItemSpan(maxLineSpan) }) { EmptyState(state.query) }
                        }
                        items(state.visibleApps, key = { it.packageName }, contentType = { "app" }) { app ->
                            AppCell(
                                app = app,
                                useLineIcons = state.useLineIcons,
                                onClick = { onAppClick(app) },
                                onLongClick = { onAppLongClick(app) }
                            )
                        }
                    }

                    MenuMode.LIST -> LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (showFrequent) {
                            item(key = "frequent") {
                                FrequentCard(state, onAppClick, onAppLongClick, Modifier.padding(bottom = 12.dp))
                            }
                        }
                        item(key = "label") { SectionLabel(sectionTitle, Modifier.padding(bottom = 4.dp)) }
                        if (state.visibleApps.isEmpty()) {
                            item(key = "empty") { EmptyState(state.query) }
                        }
                        items(state.visibleApps, key = { it.packageName }, contentType = { "row" }) { app ->
                            AppListRow(
                                app = app,
                                useLineIcons = state.useLineIcons,
                                onClick = { onAppClick(app) },
                                onLongClick = { onAppLongClick(app) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FrequentCard(
    state: LauncherUiState,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().xinistarCard().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionLabel("Sering Digunakan", accent = true)
        FrequentAppsGrid(
            apps = state.frequentApps,
            columns = 4,
            useLineIcons = state.useLineIcons,
            onClick = onAppClick,
            onLongClick = onAppLongClick
        )
    }
}

@Composable
private fun EmptyState(query: String) {
    Text(
        text = if (query.isBlank()) "Belum ada aplikasi di kategori ini." else "Tidak ada aplikasi untuk “${query.trim()}”",
        style = XinistarType.bodyMd,
        color = Xinistar.colors.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp)
    )
}
