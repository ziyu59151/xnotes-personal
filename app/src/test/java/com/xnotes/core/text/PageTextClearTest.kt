package com.xnotes.core.text

import com.xnotes.core.FakeTextMeasurer
import org.junit.Assert.*
import org.junit.Test

class PageTextClearTest {
    @Test fun nonAdjacentPagesKeepInterveningTextAndUndoRestoresAll() {
        val text = (0..499).joinToString(" ") { "word$it" }
        val para = Paragraph(mutableListOf(Run(text, CharStyle.DEFAULT)))
        val flow = TextFlow().apply { paragraphs.add(para) }
        val frame = FlowLayout(FakeTextMeasurer()).layout(flow, List(20) { PageBox(300.0, 150.0) }, 150)
        assertTrue(frame.pages.size >= 3)
        val selected = setOf(0,2)
        val erased = BooleanArray(text.length)
        frame.lines.filter { it.first in selected }.forEach { (_, line) ->
            for (i in line.startChar until line.endChar) erased[i] = true
        }
        val expected = text.filterIndexed { i, _ -> !erased[i] }
        val command = clearPageText(flow,frame,selected)!!
        assertEquals(expected, flow.paragraphs.single().plainText())
        command.undo();assertEquals(text,flow.paragraphs.single().plainText())
        command.redo();assertEquals(expected,flow.paragraphs.single().plainText())
    }
    @Test fun noSelectedPagesLeavesTextAlone() {
        val p=Paragraph(mutableListOf(Run("Keep me",CharStyle.DEFAULT)))
        val f=TextFlow().apply { paragraphs.add(p) }
        val frame=FlowLayout(FakeTextMeasurer()).layout(f,listOf(PageBox(300.0,300.0)),150)
        assertNull(clearPageText(f,frame,emptySet()))
        assertEquals("Keep me",p.plainText())
    }
}
