package com.xnotes.ui

import com.xnotes.ui.theme.LocalPalette
import com.xnotes.ui.theme.toComposeColor
import com.xnotes.ui.icons.XnotesIcons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xnotes.R

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun DocumentCreateTile(page: Boolean, enabled: Boolean, onDoubleClick: () -> Unit, menu: @Composable (() -> Unit) -> Unit) {
    val palette = LocalPalette.current
    var open by remember { mutableStateOf(false) }
    Box {
        Column(Modifier.fillMaxWidth().combinedClickable(enabled = enabled, onClick = { open = true }, onDoubleClick = onDoubleClick), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().aspectRatio(if (page) 100f / 141f else 1f).padding(8.dp), contentAlignment = Alignment.Center) {
                val color = palette.accent.toComposeColor()
                Canvas(Modifier.fillMaxSize()) {
                    drawRoundRect(color.copy(alpha = 0.6f), Offset(1.dp.toPx(), 1.dp.toPx()), Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                        CornerRadius(10.dp.toPx()), style = Stroke(1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))))
                }
                Icon(XnotesIcons.plus, stringResource(R.string.create_new), tint = color, modifier = Modifier.size(30.dp))
            }
            Text(stringResource(R.string.create_new), color = palette.accent.toComposeColor(), fontSize = 13.5.sp, modifier = Modifier.padding(top = 7.dp, bottom = 24.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) { menu { open = false } }
    }
}
