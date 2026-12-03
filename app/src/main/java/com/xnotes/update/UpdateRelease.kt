package com.xnotes.update

import org.json.JSONObject
import java.net.URI

/** Only our stable channel and its exact APK asset may trigger an update. */
data class UpdateRelease(val code: Int, val url: String, val sha256: String, val size: Long) {
    companion object {
        fun parse(json: String, installed: Long, repository: String): UpdateRelease? {
            val release = JSONObject(json)
            if (release.optBoolean("draft") || release.optBoolean("prerelease")) return null
            val tag = release.optString("tag_name")
            val code = Regex("personal-([1-9][0-9]*)").matchEntire(tag)?.groupValues?.get(1)?.toIntOrNull() ?: return null
            if (code <= installed) return null
            val assets = release.optJSONArray("assets") ?: return null
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                if (asset.optString("name") != "xnotes-personal-$code.apk") continue
                val url = asset.optString("browser_download_url")
                val uri = URI(url)
                if (uri.scheme != "https" || uri.host != "github.com" || uri.userInfo != null || uri.port != -1 ||
                    uri.rawPath != "/$repository/releases/download/$tag/xnotes-personal-$code.apk" || uri.query != null || uri.fragment != null) continue
                val rawDigest = asset.optString("digest")
                if (!rawDigest.startsWith("sha256:")) continue
                val digest = rawDigest.removePrefix("sha256:").lowercase()
                val size = asset.optLong("size")
                if (!Regex("[0-9a-f]{64}").matches(digest) || size !in 1..MAX_APK_BYTES) continue
                return UpdateRelease(code, url, digest, size)
            }
            return null
        }
        const val MAX_APK_BYTES = 250L * 1024 * 1024
    }
}
