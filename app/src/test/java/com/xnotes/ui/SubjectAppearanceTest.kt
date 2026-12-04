package com.xnotes.ui

import com.xnotes.core.model.Rgba
import org.junit.Assert.*
import org.junit.Test

class SubjectAppearanceTest {
    @Test fun sidebarAndCoverUseCustomColorBeforeStableFallback() {
        val entry = BrowseEntry("Physics", "subject", true, isSubject = true)
        assertEquals(subjectDot("Physics"), subjectColor(entry))
        val chosen = Rgba(198, 93, 85)
        assertEquals(chosen, subjectColor(entry.copy(color = chosen)))
        assertEquals(chosen, subjectColor(entry.copy(name = "Renamed", color = chosen)))
    }
}
