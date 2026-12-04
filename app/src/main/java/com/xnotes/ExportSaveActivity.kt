package com.xnotes

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.IntentCompat
import androidx.lifecycle.lifecycleScope
import com.xnotes.platform.FileAccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** An explicit sharesheet target; accepts only this app's already-rendered export files. */
class ExportSaveActivity : ComponentActivity() {
    private fun sources(): List<Uri> = if (intent.action == Intent.ACTION_SEND_MULTIPLE)
        IntentCompat.getParcelableArrayListExtra(intent, Intent.EXTRA_STREAM, Uri::class.java).orEmpty()
    else listOfNotNull(IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java))

    private fun name(uri: Uri): String = contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
        if (it.moveToFirst()) it.getString(0) else null
    }?.substringAfterLast('/') ?: "export"

    private val picker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val destination = result.data?.data
        if (result.resultCode != Activity.RESULT_OK || destination == null || !FileAccess.externalAllowed(this)) { finish(); return@registerForActivityResult }
        lifecycleScope.launch {
            val ok = withContext(Dispatchers.IO) {
                val created = mutableListOf<Uri>()
                runCatching {
                    val files = sources()
                    if (files.size == 1) {
                        contentResolver.openInputStream(files.single())!!.use { source ->
                            contentResolver.openOutputStream(destination, "wt")!!.use { source.copyTo(it) }
                        }
                    } else {
                        val parent = DocumentsContract.buildDocumentUriUsingTree(destination, DocumentsContract.getTreeDocumentId(destination))
                        files.forEach { uri ->
                            val target = DocumentsContract.createDocument(contentResolver, parent, intent.type ?: "application/octet-stream", name(uri)) ?: error("Cannot create export")
                            created += target
                            contentResolver.openInputStream(uri)!!.use { source -> contentResolver.openOutputStream(target, "wt")!!.use { source.copyTo(it) } }
                        }
                    }
                }.onFailure {
                    created.forEach { runCatching { DocumentsContract.deleteDocument(contentResolver, it) } }
                }.isSuccess
            }
            Toast.makeText(this@ExportSaveActivity, if (ok) "已保存到本机文件" else "保存失败，请重试", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val files = sources()
        if (!FileAccess.externalAllowed(this) || files.isEmpty() || files.any { it.scheme != "content" || it.authority != "$packageName.fileprovider" }) { finish(); return }
        if (savedInstanceState == null) {
            if (files.size == 1) picker.launch(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = intent.type ?: "application/octet-stream"
                putExtra(Intent.EXTRA_TITLE, name(files.single()))
            }) else picker.launch(Intent(Intent.ACTION_OPEN_DOCUMENT_TREE))
        }
    }
}
