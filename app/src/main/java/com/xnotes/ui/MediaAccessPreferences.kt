package com.xnotes.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.xnotes.settings.Preferences
import com.xnotes.ui.theme.LocalPalette
import com.xnotes.ui.theme.toComposeColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MediaAccessPreferences(prefs: Preferences, update: (Preferences) -> Unit) {
    val context = LocalContext.current
    val palette = LocalPalette.current
    val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES else Manifest.permission.READ_EXTERNAL_STORAGE
    var broadGranted by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) broadGranted = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        broadGranted = result[permission] == true
        update(prefs.copy(imageAccess = if (broadGranted) "all" else "selected"))
    }
    PreferenceLabel("图像访问权限")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("none" to "完全不准访问", "selected" to "访问选择的图片", "all" to "允许所有图片").forEach { (value, label) ->
            Chip(label, (if (prefs.imageAccess == "all" && !broadGranted) "selected" else prefs.imageAccess) == value) {
                if (value != "all") update(prefs.copy(imageAccess = value))
                else if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) update(prefs.copy(imageAccess = value))
                else request.launch(if (Build.VERSION.SDK_INT >= 34) arrayOf(permission, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) else arrayOf(permission))
            }
        }
    }
    Text("使用系统选择器，仅访问你选中的图片。允许所有图片仍需系统授权；关闭后不再读取外部图片，已插入的图片保留。系统授权可在应用权限中撤销。", color = palette.textDim.toComposeColor(), fontSize = 12.sp)
    PreferenceLabel("相机访问权限")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Chip("不允许", !prefs.cameraAccess) { update(prefs.copy(cameraAccess = false)) }
        Chip("允许", prefs.cameraAccess) { update(prefs.copy(cameraAccess = true)) }
    }
    Text("首次拍照时另行请求 Android 相机权限。", color = palette.textDim.toComposeColor(), fontSize = 12.sp)
}
