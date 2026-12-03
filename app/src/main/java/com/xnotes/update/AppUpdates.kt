package com.xnotes.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import androidx.core.content.FileProvider
import com.xnotes.BuildConfig
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/** Process-wide work survives a sidebar collapse and activity recreation. No credentials in the APK. */
object AppUpdates {
    private const val REPOSITORY = "ziyu59151/xnotes-personal-releases"
    data class State(val release: UpdateRelease? = null, val downloading: Boolean = false, val percent: Int = 0, val ready: File? = null)
    private val mutable = MutableStateFlow(State())
    val state = mutable.asStateFlow()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var lastCheck = -1L
    private var checking = false

    fun check(context: Context) {
        val now = SystemClock.elapsedRealtime()
        if (checking || (lastCheck >= 0 && now - lastCheck < 15 * 60 * 1000)) return
        checking = true
        lastCheck = now
        val app = context.applicationContext
        scope.launch {
            try {
                val release = withContext(Dispatchers.IO) {
                    val installed = version(app.packageManager.getPackageInfo(app.packageName, 0))
                    connection("https://api.github.com/repos/$REPOSITORY/releases/latest").let { c ->
                        try {
                            if (c.responseCode == 404) null else {
                                check(c.responseCode == 200)
                                val bytes = c.inputStream.use { input ->
                                    val out = java.io.ByteArrayOutputStream()
                                    val buffer = ByteArray(8192)
                                    while (true) {
                                        val n = input.read(buffer)
                                        if (n < 0) break
                                        check(out.size() + n <= 1024 * 1024)
                                        out.write(buffer, 0, n)
                                    }
                                    out.toByteArray()
                                }
                                check(bytes.size <= 1024 * 1024)
                                UpdateRelease.parse(bytes.toString(Charsets.UTF_8), installed, REPOSITORY)
                            }
                        } finally { c.disconnect() }
                    }
                }
                if (!mutable.value.downloading && mutable.value.ready == null) mutable.value = State(release)
            } catch (e: Exception) {
                // Offline and rate-limited checks leave the workspace usable and the entry hidden.
                android.util.Log.d("xnotes-update", "Update check unavailable: ${e.javaClass.simpleName}: ${e.message}", e)
            } finally { checking = false }
        }
    }

    fun download(context: Context, onError: () -> Unit) {
        val before = mutable.value
        val release = before.release ?: return
        if (before.downloading) return
        val app = context.applicationContext
        mutable.value = before.copy(downloading = true)
        scope.launch {
            try {
                val apk = withContext(Dispatchers.IO) {
                    val dir = File(app.cacheDir, "updates").apply { mkdirs() }
                    val file = File(dir, "update.apk")
                    val part = File(dir, "update.part")
                    try {
                        val digest = MessageDigest.getInstance("SHA-256")
                        val c = connection(release.url)
                        try {
                            check(c.responseCode == 200)
                            check(c.url.protocol == "https")
                            c.inputStream.use { input -> part.outputStream().use { output ->
                                val buffer = ByteArray(64 * 1024)
                                var total = 0L
                                while (true) {
                                    val count = input.read(buffer)
                                    if (count < 0) break
                                    total += count
                                    check(total <= release.size)
                                    digest.update(buffer, 0, count)
                                    output.write(buffer, 0, count)
                                    mutable.value = mutable.value.copy(percent = (total * 100 / release.size).toInt())
                                }
                                check(total == release.size)
                            } }
                        } finally { c.disconnect() }
                        check(digest.digest().joinToString("") { "%02x".format(it) } == release.sha256)
                        verify(app, part, release.code)
                        if (file.exists()) check(file.delete())
                        check(part.renameTo(file))
                        file
                    } finally { part.delete() }
                }
                mutable.value = before.copy(ready = apk)
                install(context)
            } catch (e: Exception) {
                android.util.Log.w("xnotes-update", "Update download failed", e)
                mutable.value = before
                onError()
            }
        }
    }

    fun install(context: Context) {
        val file = mutable.value.ready ?: return
        if (!file.exists()) { mutable.value = mutable.value.copy(ready = null); return }
        if (!context.packageManager.canRequestPackageInstalls()) {
            context.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")))
            return
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        context.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    @Suppress("DEPRECATION")
    private fun verify(context: Context, file: File, expected: Int) {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES
        val apk = checkNotNull(pm.getPackageArchiveInfo(file.path, flags))
        val current = pm.getPackageInfo(context.packageName, flags)
        check(apk.packageName == context.packageName && version(apk) == expected.toLong() && version(apk) > version(current))
        fun signatures(info: PackageInfo): Set<String> {
            val signatures = if (Build.VERSION.SDK_INT >= 28) info.signingInfo?.apkContentsSigners else info.signatures
            return signatures.orEmpty().map { it.toCharsString() }.toSet()
        }
        val expectedSigners = signatures(current)
        check(expectedSigners.isNotEmpty() && signatures(apk) == expectedSigners)
    }

    @Suppress("DEPRECATION")
    private fun version(info: PackageInfo): Long = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()

    private fun connection(url: String): HttpURLConnection = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 15_000
        readTimeout = 30_000
        setRequestProperty("User-Agent", "xnotes-personal/${BuildConfig.VERSION_NAME}")
        setRequestProperty("Accept", "application/vnd.github+json")
    }
}
