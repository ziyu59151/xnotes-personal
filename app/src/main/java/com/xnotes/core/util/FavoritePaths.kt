package com.xnotes.core.util

/** Favorites are relative to the note root and follow a folder together with its descendants. */
object FavoritePaths {
    val lock = Any()
    fun valid(path: String): Boolean = path.isNotBlank() && path.split('/').none { it.isEmpty() || it == "." || it == ".." } && path != ".xnote" && !path.startsWith(".xnote/")
    fun relocated(paths: List<String>, from: String, to: String?): List<String> = paths.mapNotNull { path ->
        when {
            path == from -> to
            path.startsWith("$from/") -> to?.let { it + path.removePrefix(from) }
            else -> path
        }
    }.filter(::valid).distinct()
}
