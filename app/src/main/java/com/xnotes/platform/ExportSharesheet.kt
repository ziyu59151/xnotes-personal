package com.xnotes.platform

import android.content.Context
import android.content.Intent
import com.xnotes.ExportSaveActivity

/** The system lists matching apps; the explicit extra target also offers local saving. */
object ExportSharesheet {
    fun open(context: Context, send: Intent, title: String) {
        if (!FileAccess.externalAllowed(context)) {
            android.widget.Toast.makeText(context, "外部文件访问已关闭，可在偏好设置中调整", android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        val save = Intent(context, ExportSaveActivity::class.java).apply {
            action = send.action
            type = send.type
            putExtras(send)
            clipData = send.clipData
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, title).apply {
            putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(save))
        })
    }
}
