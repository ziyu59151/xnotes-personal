package com.xnotes.platform

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import com.xnotes.settings.LiveSettings
import com.xnotes.settings.SettingsRepository

/** The app's external-file policy supplements Android grants; it never replaces them. */
object FileAccess {
    fun mode(context: Context): String = LiveSettings.get(SettingsRepository(context)).prefs.fileAccess
    fun externalAllowed(context: Context): Boolean = mode(context) != "none"
    fun own(context: Context, uri: String): Boolean = runCatching {
        val parsed = Uri.parse(uri)
        if (parsed.scheme == "content") return@runCatching parsed.authority in setOf("${context.packageName}.documents", "${context.packageName}.fileprovider")
        if (parsed.scheme != "file") return@runCatching false
        val file = java.io.File(parsed.path ?: return@runCatching false).canonicalFile
        listOfNotNull(context.filesDir, context.cacheDir, context.getExternalFilesDir(null), context.externalCacheDir).any {
            val root = it.canonicalFile
            file == root || file.path.startsWith(root.path + java.io.File.separator)
        }
    }.getOrDefault(false)
    fun allowed(context: Context, uri: String, write: Boolean = false): Boolean {
        if (own(context, uri)) return true
        if (mode(context) == "none") return false
        val parsed = Uri.parse(uri)
        if (mode(context) == "all" && allGranted(context)) return parsed.scheme in setOf("content", "file")
        if (parsed.scheme == "content") return context.checkUriPermission(parsed, android.os.Process.myPid(), android.os.Process.myUid(), (if (write) Intent.FLAG_GRANT_WRITE_URI_PERMISSION else Intent.FLAG_GRANT_READ_URI_PERMISSION)) == android.content.pm.PackageManager.PERMISSION_GRANTED
        return false
    }
    fun openInputStream(context: Context, uri: Uri): java.io.InputStream? {
        if (!allowed(context, uri.toString())) throw SecurityException("External file access denied")
        return context.contentResolver.openInputStream(uri)
    }
    fun openOutputStream(context: Context, uri: Uri, mode: String = "w"): java.io.OutputStream? {
        if (!allowed(context, uri.toString(), write = true)) throw SecurityException("External file access denied")
        return context.contentResolver.openOutputStream(uri, mode)
    }
    fun allGranted(context: Context): Boolean = when {
        Build.VERSION.SDK_INT >= 30 -> Environment.isExternalStorageManager()
        Build.VERSION.SDK_INT <= 28 -> context.checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE) == android.content.pm.PackageManager.PERMISSION_GRANTED
        else -> false
    }
    fun openAllSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= 30) {
            val own = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:${context.packageName}"))
            try { context.startActivity(own) }
            catch (_: android.content.ActivityNotFoundException) { context.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)) }
        } else context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
    }
}
