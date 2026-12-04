package com.xnotes.platform

import org.junit.Test
import org.junit.Assert.*
import java.io.File
import java.io.FileNotFoundException
import java.nio.file.Files

class AppStoragePathsTest {
    @Test fun permitsOnlyIdsWithinOwnedRoot() {
        val dir = Files.createTempDirectory("xnotes-owned").toFile()
        try {
            assertEquals(dir.canonicalFile, AppStoragePaths.resolve(dir, "root"))
            assertEquals(File(dir, "folder/note.xnote").canonicalFile, AppStoragePaths.resolve(dir, "root/folder/note.xnote"))
            for (id in listOf("other/a", "root/../../secrets", "root/../${dir.name}-sibling/file")) {
                try { AppStoragePaths.resolve(dir, id); fail("Accepted $id") } catch (_: FileNotFoundException) { }
            }
            val outside = Files.createTempDirectory("xnotes-outside").toFile()
            try {
                Files.createSymbolicLink(File(dir, "link").toPath(), outside.toPath())
                try { AppStoragePaths.resolve(dir, "root/link/secret"); fail("Followed external symlink") } catch (_: FileNotFoundException) { }
            } finally { outside.deleteRecursively() }
        } finally { dir.deleteRecursively() }
    }
    @Test fun rejectsNamesThatCouldEscapeOrReplaceTheRoot() {
        for (name in listOf("", ".", "..", "../secret", "/etc/passwd", "a/b", "a\\b")) {
            try { AppStoragePaths.validateName(name); fail("Accepted $name") } catch (_: FileNotFoundException) { }
        }
        AppStoragePaths.validateName("lecture.xnote")
    }
}
