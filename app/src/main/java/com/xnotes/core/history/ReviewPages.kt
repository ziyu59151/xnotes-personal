package com.xnotes.core.history

import com.xnotes.core.model.CanvasItem
import com.xnotes.core.model.Page

class ReviewPages(private val pages: List<Page>, private val reviewed: Boolean) : Command {
    private val before = pages.map { it.reviewed }
    override fun undo() { pages.forEachIndexed { i, page -> page.reviewed = before[i] } }
    override fun redo() { pages.forEach { it.reviewed = reviewed } }
    override fun touched(locate: (CanvasItem) -> Page?): List<Pair<Page, CanvasItem>> = emptyList()
}
