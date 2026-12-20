package com.xinistar.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.xinistar.launcher.ui.icons.Glyph
import com.xinistar.launcher.ui.icons.LineIcon
import com.xinistar.launcher.ui.theme.Xinistar
import com.xinistar.launcher.ui.theme.XinistarShape
import com.xinistar.launcher.ui.theme.XinistarType

/** Kartu Xinistar: warna solid + border 1dp outline-variant + sudut membulat. */
@Composable
fun Modifier.xinistarCard(
    shape: Shape = XinistarShape.lg,
    color: Color = Xinistar.colors.surfaceContainer
): Modifier = this
    .clip(shape)
    .background(color)
    .border(1.dp, Xinistar.colors.outlineVariant, shape)

@Composable
fun XinistarChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = Xinistar.colors
    val base = modifier.clip(XinistarShape.full)
    Box(
        modifier = (if (selected) base.background(c.primaryContainer)
        else base.background(c.surfaceContainerHigh).border(1.dp, c.outlineVariant, XinistarShape.full))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = XinistarType.labelMd,
            color = if (selected) c.onPrimaryContainer else c.onSurfaceVariant
        )
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier, accent: Boolean = false) {
    val c = Xinistar.colors
    Text(
        text = text,
        style = XinistarType.labelSm,
        color = if (accent) c.primary else c.onSurfaceVariant,
        modifier = modifier.padding(horizontal = 4.dp)
    )
}

/** Search bar pil: surface-container-high + border, ikon cari + input + tombol hapus. */
@Composable
fun XinistarSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    val c = Xinistar.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .xinistarCard(XinistarShape.full, c.surfaceContainerHigh)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LineIcon(Glyph.Search, c.onSurfaceVariant, iconSize = 20.dp)
        Spacer(Modifier.width(8.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = XinistarType.bodyMd.copy(color = c.onSurface),
            cursorBrush = SolidColor(c.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
            modifier = Modifier.weight(1f).focusRequester(focusRequester),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text("Cari aplikasi...", style = XinistarType.bodyMd, color = c.onSurfaceVariant)
                    }
                    inner()
                }
            }
        )
        if (query.isNotEmpty()) {
            Box(
                Modifier.clip(XinistarShape.full).clickable { onQueryChange("") }.padding(2.dp)
            ) { LineIcon(Glyph.Close, c.onSurfaceVariant, iconSize = 18.dp) }
        }
    }
}
