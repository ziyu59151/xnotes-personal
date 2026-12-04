package com.xnotes.ui

import com.xnotes.ui.theme.LocalPalette
import com.xnotes.ui.theme.toComposeColor
import com.xnotes.ui.icons.XnotesIcons

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xnotes.R
import com.xnotes.platform.FileAccess

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FileAccessPreferences(editor: Editor, onChanged: () -> Unit) {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(FileAccess.allGranted(context)) }
    var changing by remember { mutableStateOf(false) }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) granted = FileAccess.allGranted(context)
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    val mode = editor.preferences.fileAccess
    fun change(next: String) {
        if (changing) return
        changing = true
        editor.changeFileAccess(next) { success ->
            changing = false; onChanged()
            if (success && next != "all" && FileAccess.allGranted(context)) FileAccess.openAllSettings(context)
        }
    }
    val allSettings = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        granted = FileAccess.allGranted(context)
        if (granted) change("all")
    }
    val legacy = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        granted = FileAccess.allGranted(context)
        if (granted) change("all")
    }
    PreferenceLabel(stringResource(R.string.file_access_title))
    Text(stringResource(R.string.file_access_help), color = LocalPalette.current.textDim.toComposeColor(), fontSize = 12.sp)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("none" to R.string.file_access_none, "selected" to R.string.file_access_selected, "all" to R.string.file_access_all).forEach { (value, label) ->
            Chip(stringResource(label), (if (mode == "all" && !granted) "selected" else mode) == value) {
                if (!changing) {
                    if (value != "all") change(value)
                    else when {
                        granted -> change("all")
                        Build.VERSION.SDK_INT >= 30 -> {
                            val intent = android.content.Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                android.net.Uri.parse("package:${context.packageName}"))
                            try { allSettings.launch(intent) }
                            catch (_: android.content.ActivityNotFoundException) {
                                allSettings.launch(android.content.Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
                            }
                        }
                        Build.VERSION.SDK_INT <= 28 -> legacy.launch(arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE, android.Manifest.permission.WRITE_EXTERNAL_STORAGE))
                        else -> editor.message = context.getString(R.string.file_access_android10)
                    }
                }
            }
        }
    }
    if (granted && mode != "all") {
        Text(stringResource(R.string.file_access_os_still_granted), color = LocalPalette.current.textDim.toComposeColor(), fontSize = 12.sp)
        SheetButton(stringResource(R.string.file_access_system), Modifier.fillMaxWidth()) { FileAccess.openAllSettings(context) }
    }
}
