package com.xnotes.core.tabs
import org.junit.Assert.*
import org.junit.Test
class EqualTabWidthsTest {
    private val layout = StripLayout(0f, 0f, 0f, 120f, 320f)
    @Test fun splitWidthsFollowTheDocumentRatio() {
        val units=listOf(listOf(1L,2L))
        val w=layout.equalWidths(units,900f,1L to 2L,1f/3)
        assertEquals(300f,w[1L]!!,.01f);assertEquals(600f,w[2L]!!,.01f)
        assertEquals(900f,layout.place(units,w).trackW,.01f)
    }
    @Test fun fillsEntireRowRegardlessOfTitlesAndSplit() {
        val units = listOf(listOf(1L), listOf(2L, 3L))
        val widths = layout.equalWidths(units, 900f)
        assertEquals(setOf(300f), widths.values.toSet())
        assertEquals(900f, layout.place(units, widths).trackW, .01f)
    }
    @Test fun manyTabsKeepReadableWidthAndOverflow() {
        val units = (1L..10L).map { listOf(it) }
        val widths = layout.equalWidths(units, 600f)
        assertEquals(setOf(120f), widths.values.toSet())
        assertEquals(1200f, layout.place(units,widths).trackW,.01f)
        assertTrue(layout.equalWidths(emptyList(),600f).isEmpty())
    }
}
