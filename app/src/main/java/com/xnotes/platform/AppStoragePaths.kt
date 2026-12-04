package com.xnotes.platform

import java.io.File
import java.io.FileNotFoundException

internal object AppStoragePaths {
    fun resolve(base: File, id: String): File {
        if (id != "root" && !id.startsWith("root/")) throw FileNotFoundException("Invalid document id")
        val root = base.canonicalFile
        val file = if (id == "root") root else File(root, id.removePrefix("root/")).canonicalFile
        if (file != root && !file.path.startsWith(root.path + File.separator)) throw FileNotFoundException("Outside app storage")
        return file
    }
    fun validateName(name: String) {
        if (name.isBlank() || name in setOf(".", "..") || '/' in name || '\\' in name) throw FileNotFoundException("Invalid filename")
    }
}
