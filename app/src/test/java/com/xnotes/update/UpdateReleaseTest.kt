package com.xnotes.update

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class UpdateReleaseTest {
    private val repo = "ziyu59151/xnotes-personal"
    private fun release(code: Int = 75): JSONObject = JSONObject().put("tag_name", "personal-$code")
        .put("assets", JSONArray().put(JSONObject().put("name", "xnotes-personal-$code.apk")
            .put("browser_download_url", "https://github.com/$repo/releases/download/personal-$code/xnotes-personal-$code.apk")
            .put("digest", "sha256:" + "a".repeat(64)).put("size", 1024)))
    private fun parse(json: JSONObject) = UpdateRelease.parse(json.toString(), 74, repo)
    @Test fun acceptsNewStableApkWithIntegrityMetadata() {
        val result = parse(release())!!
        assertEquals(75, result.code)
        assertEquals(1024L, result.size)
        assertEquals("a".repeat(64), result.sha256)
    }
    @Test fun ignoresInstalledOlderAndUnrelatedVersions() {
        assertNull(parse(release(74)))
        assertNull(parse(release(73)))
        assertNull(parse(release().put("tag_name", "v0.9.13")))
        assertNull(parse(release().put("tag_name", "personal-999999999999999999999")))
    }
    @Test fun excludesDraftAndPrerelease() {
        assertNull(parse(release().put("draft", true)))
        assertNull(parse(release().put("prerelease", true)))
    }
    @Test fun rejectsWrongHostRepositoryAndInsecureTransport() {
        for (url in listOf("https://github.com.evil.test/$repo/releases/download/personal-75/xnotes-personal-75.apk",
            "http://github.com/$repo/releases/download/personal-75/xnotes-personal-75.apk",
            "https://github.com/other/repo/releases/download/personal-75/xnotes-personal-75.apk",
            "https://github.com/ziyu59151/xnotes-personal-releases/releases/download/personal-75/xnotes-personal-75.apk")) {
            val json = release()
            json.getJSONArray("assets").getJSONObject(0).put("browser_download_url", url)
            assertNull(parse(json))
        }
    }
    @Test fun rejectsMissingDigestAndOversizedAssets() {
        for ((key, value) in listOf("digest" to "", "digest" to "a".repeat(64), "size" to UpdateRelease.MAX_APK_BYTES + 1, "size" to 0)) {
            val json = release()
            json.getJSONArray("assets").getJSONObject(0).put(key, value)
            assertNull(parse(json))
        }
    }
    @Test fun ignoresMissingAndMismatchedApkAssets() {
        assertNull(parse(release().put("assets", JSONArray())))
        val json = release()
        json.getJSONArray("assets").getJSONObject(0).put("name", "other.apk")
        assertNull(parse(json))
    }
}
