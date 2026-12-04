package com.xnotes.core.util

import org.junit.Assert.*
import org.junit.Test

class FavoritePathsTest {
    @Test fun folderMoveAndRenameCarryFavoritesWithinItWithoutTouchingSiblings() {
        assertEquals(listOf("Archive/Work", "Archive/Work/note.xnote", "Workspace/other.xnote"),
            FavoritePaths.relocated(listOf("Work", "Work/note.xnote", "Workspace/other.xnote"), "Work", "Archive/Work"))
    }
    @Test fun movingToTrashRemovesTheItemAndDescendants() {
        assertEquals(listOf("keep.xnote"), FavoritePaths.relocated(listOf("folder", "folder/a.xnote", "keep.xnote"), "folder", ".xnote/trash/folder"))
    }
    @Test fun rejectsUntrustedTraversalPathsAndKeepsUnicodeFolders() {
        for (path in listOf("", "/root", "../secret", "folder/../secret", ".xnote/favorites.json", "a//b")) assertFalse(path, FavoritePaths.valid(path))
        assertTrue(FavoritePaths.valid("课程/物理.xnote"))
    }
}
