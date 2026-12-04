package com.xnotes.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.xnotes.ui.icons.XnotesIcons
import com.xnotes.ui.theme.LocalPalette
import com.xnotes.ui.theme.toComposeColor

@Composable
internal fun PageExportDialog(editor: Editor, indices: List<Int>, close: () -> Unit, share: (List<Int>, Boolean) -> Unit, heading: String? = null) {
    val palette = LocalPalette.current
    val accent = palette.accent.toComposeColor()
    var asPdf by remember { mutableStateOf(true) }
    val picked = remember(indices) { indices.distinct().sorted().filter { it in 0 until editor.pageCount } }
    Dialog(close, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.widthIn(max = 620.dp).fillMaxWidth(.92f).clip(RoundedCornerShape(20.dp)).background(palette.panel.toComposeColor())) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = close) { Text("取消", color = accent) }
                Text(heading ?: if (picked.size == editor.pageCount) "导出所有页面" else if (picked.size == 1) "导出本页" else "导出 ${picked.size} 页",
                    color = palette.text.toComposeColor(), fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Button(onClick = { close(); share(picked, asPdf) }, enabled = picked.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)) { Text("导出") }
            }
            HorizontalDivider(color = palette.border.toComposeColor())
            Row(Modifier.fillMaxWidth().padding(24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                listOf(true to "PDF", false to "图像").forEach { (value, label) ->
                    val selected = asPdf == value
                    val fill = if (selected) if (value) Color(0xFFD84444) else accent else palette.surface.toComposeColor()
                    val ink = if (selected) Color.White else palette.text.toComposeColor()
                    Box(Modifier.weight(1f).height(126.dp).clip(RoundedCornerShape(12.dp)).background(fill)
                        .border(1.dp, if (selected) fill else palette.border.toComposeColor(), RoundedCornerShape(12.dp))
                        .clickable { asPdf = value }.padding(16.dp)) {
                        Text(label, color = ink, fontSize = 18.sp)
                        Icon(if (value) XnotesIcons.pdfFile else XnotesIcons.image, null, tint = ink, modifier = Modifier.align(Alignment.BottomEnd).size(28.dp))
                    }
                }
            }
            Text(if (asPdf) "导出页面外观，便于阅读和打印。" else if (picked.size == 1) "导出为 PNG 图像。" else "每页导出一张 PNG 图像，下一步可分享或保存到本机。",
                color = palette.textDim.toComposeColor(), fontSize = 12.sp, modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 24.dp))
        }
    }
}
