package com.xnotes.core.history

import com.xnotes.core.FakeTextMeasurer
import com.xnotes.core.model.Page
import com.xnotes.core.model.deepCopy
import org.junit.Assert.*
import org.junit.Test

class ReviewPagesTest {
    @Test fun mixedReviewedStatesRestoreOnUndoAndFollowCopies() {
        val a=Page(10.0,20.0)
        val b=Page(10.0,20.0).apply { reviewed=true }
        val command=ReviewPages(listOf(a,b),true)
        command.redo();assertTrue(a.reviewed);assertTrue(b.reviewed)
        assertTrue(a.deepCopy(FakeTextMeasurer()).reviewed)
        command.undo();assertFalse(a.reviewed);assertTrue(b.reviewed)
        command.redo();assertTrue(a.reviewed)
    }
}
