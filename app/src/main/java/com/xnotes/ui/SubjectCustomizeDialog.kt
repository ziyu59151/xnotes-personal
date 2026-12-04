package com.xnotes.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.xnotes.ui.theme.LocalPalette
import com.xnotes.ui.theme.toComposeColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun SubjectCustomizeDialog(editor: Editor, entry: BrowseEntry, close: () -> Unit, changed: () -> Unit) {
    var name by remember { mutableStateOf(entry.name) }
    var color by remember { mutableStateOf(subjectColor(entry)) }
    var custom by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val palette = LocalPalette.current
    if (custom) ColorPickerPopup(color, editor.hostRecentColors, { custom = false }) { color = it; custom = false }
    SheetDialog("自定义主题", { if (!busy) close() }, width = 400.dp,
        foot = { ConfirmButtons("保存", { if (!busy) close() }, enabled = !busy && name.trim().isNotEmpty(), onConfirm = {
            busy = true
            scope.launch {
                val root = editor.browseRoot
                val next = name.trim()
                val renamed = next == entry.name || withContext(Dispatchers.IO) { editor.renameDocument(entry.documentUri, next) }
                val saved = renamed && root != null && withContext(Dispatchers.IO) { editor.setItemColor(root, entry.parentDocId, next, color) }
                busy = false
                if (saved) { changed(); close() }
                else if (renamed && next != entry.name) { changed(); close(); editor.message = "名称已保存，颜色保存失败，请重新打开主题设置" }
                else { changed(); error = if (!renamed) "名称无法保存，请检查是否重名" else "颜色保存失败，请重试" }
            }
        }) }) {
        OutlinedTextField(name, { name = it }, label = { Text("主题名称") }, singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
        Text("主题颜色", color = palette.text.toComposeColor())
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            (SUBJECT_DOTS + listOf(color).filter { it !in SUBJECT_DOTS }).forEach { preset ->
                Box(Modifier.size(32.dp).clip(CircleShape).background(preset.toComposeColor())
                    .border(if (preset == color) 3.dp else 0.dp, palette.text.toComposeColor(), CircleShape)
                    .semantics { contentDescription = "主题颜色 ${com.xnotes.core.model.Rgba.toHex(preset)}" }
                    .clickable(enabled = !busy) { color = preset }, contentAlignment = Alignment.Center) { }
            }
        }
        TextButton(onClick = { custom = true }, enabled = !busy) { Text("自定义颜色…") }
        error?.let { Text(it, color = palette.danger.toComposeColor()) }
    }
}
