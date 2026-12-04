package com.xnotes.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.xnotes.ui.icons.XnotesIcons
import com.xnotes.ui.theme.LocalPalette
import com.xnotes.ui.theme.toComposeColor

@Composable
internal fun PageSelectionDialog(editor: Editor, close: () -> Unit, share: (List<Int>, Boolean) -> Unit) {
    val palette = LocalPalette.current
    val accent = palette.accent.toComposeColor()
    val pages = remember(editor.contentVersion) { editor.pagesSnapshot() }
    val selected = editor.selectedPageIndices()
    var rotate by remember { mutableStateOf(false) }
    var move by remember { mutableStateOf(false) }
    var movePosition by remember { mutableStateOf(false) }
    var position by remember { mutableStateOf("1") }
    var extracting by remember { mutableStateOf<List<Int>?>(null) }
    var exporting by remember { mutableStateOf<List<Int>?>(null) }
    var deleting by remember { mutableStateOf<List<com.xnotes.core.model.Page>?>(null) }
    val allReviewed = selected.isNotEmpty() && selected.all { editor.pageAt(it)?.reviewed == true }
    @Composable fun Action(label: String, icon: ImageVector, enabled: Boolean = selected.isNotEmpty(), danger: Boolean = false, click: () -> Unit) {
        val tint = if (danger) palette.danger.toComposeColor() else accent
        Column(Modifier.widthIn(min = 80.dp).clip(RoundedCornerShape(8.dp)).clickable(enabled = enabled, onClick = click).padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, label, tint = tint.copy(alpha = if (enabled) 1f else .3f), modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(6.dp))
            Text(label, color = tint.copy(alpha = if (enabled) 1f else .3f), fontSize = 12.sp)
        }
    }
    Dialog(close, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.widthIn(max = 960.dp).fillMaxWidth(.94f).fillMaxHeight(.86f).clip(RoundedCornerShape(20.dp)).background(palette.panel.toComposeColor())) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { if (selected.size == pages.size) editor.clearPageSelection() else editor.selectAllPages() }) { Text(if (selected.size == pages.size) "全不选" else "全选", color = accent) }
                Text("选择页面 · 已选 ${selected.size} 页", color = palette.text.toComposeColor(), modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                TextButton(onClick = close) { Text("完成", color = accent) }
            }
            HorizontalDivider(color = palette.border.toComposeColor())
            Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Action("拷贝", XnotesIcons.copy) { editor.copyPages(selected); editor.message = "已拷贝 ${selected.size} 页" }
                Box {
                    Action("旋转", XnotesIcons.rotateRight) { rotate = true }
                    DropdownMenu(rotate, { rotate = false }) {
                        listOf("顺时针 90°" to 1, "逆时针 90°" to 3, "旋转 180°" to 2).forEach { (name, turns) ->
                            MenuItem(name, XnotesIcons.rotateRight) { rotate = false; editor.rotatePages(selected, turns) }
                        }
                    }
                }
                Action("导出", XnotesIcons.exportBook) { exporting = selected }
                Action(if (allReviewed) "标记为未查看" else "标记为已查看", XnotesIcons.check) { editor.markPagesReviewed(selected, !allReviewed) }
                Box {
                    Action("移动", XnotesIcons.moveToFolder) { move = true }
                    DropdownMenu(move, { move = false }) {
                        MenuItem("移动到本文档位置…", XnotesIcons.pages) { move = false; position = "1"; movePosition = true }
                        MenuItem("移动到新文档…", XnotesIcons.file, enabled = selected.size < pages.size) { move = false; extracting = selected }
                    }
                }
                Action("废纸篓", XnotesIcons.trash, enabled = selected.isNotEmpty() && selected.size < pages.size, danger = true) { deleting = selected.mapNotNull(editor::pageAt) }
            }
            HorizontalDivider(color = palette.border.toComposeColor())
            LazyVerticalGrid(GridCells.Adaptive(140.dp), Modifier.fillMaxWidth().weight(1f), contentPadding = PaddingValues(24.dp), horizontalArrangement = Arrangement.spacedBy(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                itemsIndexed(pages, key = { _, page -> page.uid }) { index, page ->
                    val bitmap by produceState<ImageBitmap?>(editor.cachedPageThumbnail(page), page, editor.thumbnailVersion, editor.contentVersion) { value = editor.pageThumbnail(page, 300) }
                    val picked = editor.isPageSelected(page)
                    Column(Modifier.clickable { editor.togglePageSelection(index) }, horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.fillMaxWidth().aspectRatio(1f/editor.pageAspectRatio(page)).border(if (picked) 2.dp else 1.dp, if (picked) accent else palette.border.toComposeColor()).background(palette.paper.toComposeColor())
                            .semantics { contentDescription = "选择第 ${index + 1} 页" }) {
                            bitmap?.let { Image(it, null, modifier = Modifier.fillMaxSize()) }
                            Box(Modifier.align(Alignment.BottomCenter).padding(6.dp).size(25.dp).clip(CircleShape).background(if (picked) accent else palette.panel.toComposeColor()).border(1.dp, accent, CircleShape), contentAlignment = Alignment.Center) {
                                if (picked) Icon(XnotesIcons.check, null, tint = Color.White, modifier = Modifier.size(17.dp))
                            }
                        }
                        Text("${index + 1}${if (page.reviewed) " · 已查看" else ""}", color = palette.text.toComposeColor(), fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
        }
    }
    exporting?.let { PageExportDialog(editor, it, { exporting = null }, share) }
    extracting?.let { ExtractDialog(editor, it, true) { extracting = null } }
    if (movePosition) SheetDialog("移动到页面之前", { movePosition = false }, text = "输入 1–${editor.pageCount + 1}；最后一个位置代表文档末尾。",
        foot = { ConfirmButtons("移动", { movePosition = false }, enabled = position.toIntOrNull() in 1..editor.pageCount+1, onConfirm = {
            editor.movePages(editor.selectedPagesInOrder(), position.toInt()-1); movePosition = false
        }) }) { DialogField(position, { position = it }) }
    deleting?.let { targets -> SheetDialog("移除 ${targets.size} 页？", { deleting = null }, text = "所选页面将从文档中移除，可通过撤销恢复。文档至少保留一页。",
        foot = { ConfirmButtons("移除", { deleting = null }, onConfirm = { editor.deletePages(targets.map(editor::pageIndexOf)); deleting = null }) }) }
}
