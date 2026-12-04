package com.xnotes.ui

import android.provider.DocumentsContract
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.sp
import com.xnotes.core.model.TemplateMemory
import com.xnotes.core.template.TemplateValues
import com.xnotes.ui.icons.XnotesIcons
import com.xnotes.ui.theme.LocalPalette
import com.xnotes.ui.theme.toComposeColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Document actions live above the tabs; all commands follow the focused split pane. */
@Composable
internal fun DocumentToolbar(
    editor: Editor,
    onHome: () -> Unit,
    onImage: (Int) -> Unit,
    onPhoto: (Int) -> Unit,
    onImport: (Int) -> Unit,
    onShare: (List<Int>, Boolean) -> Unit,
    onSavePdf: (List<Int>) -> Unit,
    onSaveImages: (List<Int>) -> Unit,
    fullscreen: Boolean,
    onFullscreen: () -> Unit,
    onImportTemplate: () -> Unit,
) {
    val palette = LocalPalette.current
    val scope = rememberCoroutineScope()
    var info by remember(editor) { mutableStateOf(false) }
    var sharing by remember(editor) { mutableStateOf(false) }
    var exporting by remember(editor) { mutableStateOf<List<Int>?>(null) }
    var exportTitle by remember(editor) { mutableStateOf("") }
    var adding by remember(editor) { mutableStateOf(false) }
    var more by remember(editor) { mutableStateOf(false) }
    var sub by remember(editor) { mutableStateOf("") }
    var dialog by remember(editor) { mutableStateOf("") }
    var moving by remember(editor) { mutableStateOf(false) }
    var field by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val pages = (0 until editor.pageCount).toList()
    Row(Modifier.fillMaxWidth().height(54.dp).background(palette.accent.toComposeColor()).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        DocumentActionIcon(XnotesIcons.prev, "返回首页", onClick = onHome)
        DocumentActionIcon(XnotesIcons.sidebar, "文档侧边栏", active = editor.sidebarVisible) { editor.toggleSidebar() }
        if (!editor.canvasOpen) {
            DocumentActionIcon(XnotesIcons.search, "搜索文档", active = editor.searchOpen) { editor.toggleSearch() }
            editor.bookmarkVersion
            val marked = editor.bookmarks.any { it.page == editor.pageIndex }
            DocumentBookmarkIcon(marked) { editor.toggleBookmark(editor.pageIndex) }
            Box {
                DocumentActionIcon(XnotesIcons.share, "分享和导出") { sharing = true }
                DropdownMenu(sharing, { sharing = false }) {
                    MenuItem("导出本页", XnotesIcons.exportPage) { sharing = false; exportTitle = "导出本页"; exporting = listOf(editor.pageIndex) }
                    MenuItem("全部导出", XnotesIcons.exportBook) { sharing = false; exportTitle = "导出所有页面"; exporting = pages }
                }
            }
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            var titleWidth by remember { mutableStateOf(0.dp) }
            val titleDensity = LocalDensity.current
            Box(Modifier.onSizeChanged { titleWidth = with(titleDensity) { it.width.toDp() } }) {
            Row(Modifier.clickable { info = true }.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(editor.title, color = palette.onAccent.toComposeColor(), fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 350.dp))
                Icon(XnotesIcons.chevronDown, null, modifier = Modifier.padding(start = 6.dp).size(14.dp), tint = palette.onAccent.toComposeColor())
            }
            DropdownMenu(info, { info = false }, modifier = Modifier.width(360.dp), offset = DpOffset((titleWidth-360.dp)/2,0.dp), inWindow = false) {
                MenuCaption("文档信息")
                if (!editor.canvasOpen) {
                    MenuItem("重命名", XnotesIcons.text) { info = false; field = editor.title; dialog = "rename" }
                    DocumentInfo(editor)
                    MenuDivider()
                    InsertMenuRow(XnotesIcons.folder, "移动到其他文件夹…", color = palette.accent.toComposeColor()) { info = false; moving = true }
                } else MenuCaption("${editor.title} · 画布")
            }
            }
        }
        if (!editor.canvasOpen) {
            DocumentActionIcon(XnotesIcons.undo, "撤销", enabled = editor.canUndo) { editor.undo() }
            DocumentActionIcon(XnotesIcons.redo, "重做", enabled = editor.canRedo) { editor.redo() }
            Box {
                DocumentActionIcon(XnotesIcons.addPage, "添加页面", enabled = !editor.readOnly) { adding = true }
                if (adding) AddDocumentPageMenu(editor, { adding = false }, onImage, onPhoto, onImport)
            }
            Box {
                DocumentActionIcon(XnotesIcons.more, "更多文档工具") { more = true; sub = "" }
                DropdownMenu(more, { if (dialog.isEmpty()) more = false }) {
                    when (sub) {
                        "settings" -> Column(Modifier.width(360.dp).padding(12.dp)) { NotePanel(editor, fullscreen, onFullscreen, onImportTemplate, {}) { more = false } }
                        "template" -> DocumentTemplateChoices(editor, { sub = "" }) { key -> editor.setCurrentPageTemplate(key, TemplateMemory()); sub = "" }
                        else -> {
                            MenuItem("拷贝页面", XnotesIcons.copy) { editor.copyPages(listOf(editor.pageIndex)) }
                            MenuItem("粘贴页面", XnotesIcons.paste) { editor.pastePagesAfter(editor.pageIndex) }
                            MenuItem("旋转", XnotesIcons.rotateRight) { editor.rotatePages(listOf(editor.pageIndex), editor.preferences.pageRotationTurns) }
                            MenuItem("添加到大纲", XnotesIcons.list) { field = "第 ${editor.pageIndex + 1} 页"; dialog = "outline" }
                            MenuItem("更改模板", XnotesIcons.palette, more = true) { sub = "template" }
                            MenuItem("前往指定页面", XnotesIcons.goToPage) { field = "${editor.pageIndex + 1}"; dialog = "goto" }
                            MenuItem("文档显示与设置", XnotesIcons.bookOpen, more = true) { sub = "settings" }
                            MenuDivider()
                            MenuItem("清除页面", XnotesIcons.eraser, danger = true) { editor.erasePages(listOf(editor.pageIndex)) }
                            MenuItem("删除页面…", XnotesIcons.trash, danger = true, enabled = editor.pageCount > 1) { dialog = "delete" }
                        }
                    }
                }
            }
        }
    }
    if (dialog.isNotEmpty()) {
        val capturedPage = remember(dialog) { editor.pageAt(editor.pageIndex) }
        val confirm = {
            when (dialog) {
                "delete" -> capturedPage?.let { editor.permanentlyDeletePage(editor.pageIndexOf(it)) }
                "outline" -> editor.addOutline(field.trim().ifBlank { "第 ${editor.pageIndex + 1} 页" })
                "goto" -> field.toIntOrNull()?.takeIf { it in 1..editor.pageCount }?.let { editor.goToPage(it - 1) }
                "rename" -> if (!busy) {
                    busy = true
                    scope.launch {
                        val ok = withContext(Dispatchers.IO) { editor.renameCurrentDocument(field) }
                        busy = false
                        if (ok) dialog = "" else editor.message = "重命名失败，请检查名称和保存位置"
                    }
                }
            }
            if (dialog != "rename") dialog = ""
        }
        SheetDialog(title = when (dialog) { "delete" -> "删除这一页？"; "rename" -> "重命名文档"; "outline" -> "添加到大纲"; else -> "前往页面（1–${editor.pageCount}）" },
            onDismiss = { if (!busy) dialog = "" },
            text = if (dialog == "delete") "这一页及其内容将被删除，无法撤销。当前撤销记录也会清空。" else null,
            foot = { ConfirmButtons(if (dialog == "delete") "删除" else "确定", { dialog = "" }, enabled = !busy && (dialog != "goto" || field.toIntOrNull() in 1..editor.pageCount), onConfirm = confirm) },
        ) { if (dialog != "delete") DialogField(field, { field = it }, onDone = confirm) }
    }
    exporting?.let { picked -> PageExportDialog(editor, picked, { exporting = null }, onShare, heading = exportTitle) }
    val root = editor.browseRoot
    if (moving && root != null) FolderPickerDialog(editor, root, "首页", "移动文档", "移动到这里", emptyList(), { false }, { dest ->
        moving = false
        val uri = editor.currentUri
        if (uri != null) scope.launch {
            val id = editor.browseDocId(uri)
            val parent = id.substringBeforeLast('/', "")
            val entry = BrowseEntry(editor.displayNameOf(uri) ?: editor.title, uri, false, parentDocId = parent)
            if (editor.moveEntriesInto(root, listOf(entry), dest) == 0) editor.message = "移动失败，原文档已保留"
        }
    }, { moving = false })
}

@Composable
private fun DocumentInfo(editor: Editor) {
    val context = LocalContext.current
    val uri = editor.currentUri
    val info by produceState("", uri, editor.title, editor.contentVersion) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                uri ?: return@runCatching "尚未保存"
                val u = android.net.Uri.parse(uri)
                val modified = context.contentResolver.query(u, arrayOf(DocumentsContract.Document.COLUMN_LAST_MODIFIED), null, null, null)?.use { if (it.moveToFirst()) it.getLong(0) else 0L } ?: 0L
                val path = editor.browseRoot?.let { root -> editor.browseDocId(uri).removePrefix(editor.browseRootDocId(root)).trimStart('/') } ?: uri
                "位置：首页/${path}\n修改时间：${if (modified > 0) java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date(modified)) else "尚未保存"}"
            }.getOrDefault("暂时无法读取文档信息")
        }
    }
    Text(info, color = LocalPalette.current.textDim.toComposeColor(), fontSize = 12.sp, modifier = Modifier.widthIn(max = 360.dp).padding(16.dp))
}

@Composable
private fun AddDocumentPageMenu(editor: Editor, close: () -> Unit, image: (Int) -> Unit, photo: (Int) -> Unit, pdf: (Int) -> Unit) {
    var placement by remember { mutableIntStateOf(1) }
    var all by remember { mutableStateOf(false) }
    fun after() = when (placement) { 0 -> editor.pageIndex - 1; 2 -> editor.pageCount - 1; else -> editor.pageIndex }
    DropdownMenu(true, close) {
        if (all) DocumentTemplateChoices(editor, { all = false }) { val at=after();close();editor.addTemplatedPage(at,it) }
        else {
            MenuCaption("插入位置")
            Row(Modifier.width(360.dp).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("此页之前", "此页之后", "文档末尾").forEachIndexed { i, text -> Chip(text, placement == i) { placement = i } }
            }
            MenuCaption("页面模板")
            Row(Modifier.width(360.dp).horizontalScroll(rememberScrollState()).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TemplateChoiceTile(editor, com.xnotes.core.model.PageTemplates.NONE, false) { val at=after();close();editor.addTemplatedPage(at,com.xnotes.core.model.PageTemplates.NONE) }
                editor.templateChoices().take(8).forEach { entry -> TemplateChoiceTile(editor, entry.key, false) { val at=after();close();editor.addTemplatedPage(at,entry.key) } }
            }
            MenuItem("查看所有模板", XnotesIcons.palette, more = true) { all = true }
            MenuDivider()
            MenuItem("图像", XnotesIcons.image) { val at = after(); close(); image(at) }
            MenuItem("拍照", XnotesIcons.camera) { val at = after(); close(); photo(at) }
            MenuItem("导入 PDF", XnotesIcons.paperclip) { val at = after(); close(); pdf(at) }
        }
    }
}

@Composable
private fun DocumentTemplateChoices(editor: Editor, back: () -> Unit, pick: (String?) -> Unit) {
    MenuBack("所有模板", back)
    Column(Modifier.width(360.dp)) {
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TemplateChoiceTile(editor, com.xnotes.core.model.PageTemplates.NONE, false) { pick(com.xnotes.core.model.PageTemplates.NONE) }
            editor.templateChoices().forEach { entry -> TemplateChoiceTile(editor, entry.key, false) { pick(entry.key) } }
        }
    }
}

@Composable
private fun TemplateChoiceTile(editor: Editor, key: String?, selected: Boolean, pick: () -> Unit) {
    val entry = key?.let { editor.templateChoices().firstOrNull { e -> e.key == it } }
    val p = LocalPalette.current
    Column(Modifier.width(80.dp).clickable(onClick = pick).background(if (selected) p.surfaceHi.toComposeColor() else androidx.compose.ui.graphics.Color.Transparent).padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (entry != null) TemplatePreview(entry.template, entry.key, editor.currentPageMm, p.text, p.accent, p.paper, TemplateValues.DEFAULTS, 60.dp)
        else Box(Modifier.size(60.dp, 84.dp).background(p.paper.toComposeColor()), contentAlignment = Alignment.Center) { Text(if (key == null) "默认" else "空白", fontSize = 12.sp) }
        Text(entry?.template?.name ?: if (key == null) "跟随文档" else "空白", maxLines = 2, fontSize = 11.sp, color = p.text.toComposeColor())
    }
}

@Composable
private fun DocumentActionIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, active: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    ToolbarIcon(icon,label,active,enabled,foreground = LocalPalette.current.onAccent.toComposeColor(),onClick = onClick)
}

@Composable
private fun DocumentBookmarkIcon(marked: Boolean, click: () -> Unit) {
    val bar=LocalBar.current
    val label=if(marked) "移除本页书签" else "将本页加入书签"
    Tooltip(label) {
        Box(Modifier.size(bar.button).clickable(onClick=click),contentAlignment=Alignment.Center) {
            if(marked) Icon(XnotesIcons.bookmarkFilled,null,tint=androidx.compose.ui.graphics.Color(0xFFB3261E),modifier=Modifier.size(bar.icon))
            Icon(XnotesIcons.bookmark,label,tint=LocalPalette.current.onAccent.toComposeColor(),modifier=Modifier.size(bar.icon))
        }
    }
}
