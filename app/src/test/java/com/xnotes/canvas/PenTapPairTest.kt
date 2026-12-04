package com.xnotes.canvas
import com.xnotes.core.history.*
import com.xnotes.core.model.CanvasItem
import com.xnotes.core.model.Page
import org.junit.Assert.*
import org.junit.Test
class PenTapPairTest {
    private class Edit : Command {
        var value=1
        override fun undo(){value--}
        override fun redo(){value++}
        override fun touched(locate:(CanvasItem)->Page?)= emptyList<Pair<Page,CanvasItem>>()
    }
    private fun tap(g:PenTapPair,owner:Any,t:Long,x:Double,before:Command?,after:Command?,duration:Long=40):PenTapPair.Match? {
        g.down(owner,"pen",t,x,100.0,before);return g.up(t+duration,x,100.0,after)
    }
    @Test fun longerIntervalAcceptsSlowerPairWithoutRelaxingContactOrDistance() {
        val owner=Any();val short=PenTapPair(1f);val long=PenTapPair(1f).apply { longInterval=true }
        tap(short,owner,100,100.0,null,null);assertNull(tap(short,owner,390,100.0,null,null))
        tap(long,owner,100,100.0,null,null);assertNotNull(tap(long,owner,390,100.0,null,null))
        tap(long,owner,1000,100.0,null,null);assertNull(tap(long,owner,1290,110.0,null,null))
        long.cancel();tap(long,owner,2000,100.0,null,null,120);assertNull(tap(long,owner,2290,100.0,null,null))
        long.cancel();tap(long,owner,3000,100.0,null,null);long.longInterval=false;assertNull(tap(long,owner,3100,100.0,null,null))
    }
    @Test fun recognizedShortcutPreservesTheEarlierRedoBranch() {
        val h=History();val owner=Any();val older=Edit();val redo=Edit();val a=Edit();val b=Edit();val g=PenTapPair(1f)
        h.push(older);h.push(redo);h.undo()
        g.down(owner,"pen",100,100.0,100.0,h.nextUndo,h.redoCheckpoint());h.push(a);g.up(140,100.0,100.0,h.nextUndo)
        g.down(owner,"pen",200,100.0,100.0,h.nextUndo,h.redoCheckpoint());h.push(b);val m=g.up(240,100.0,100.0,h.nextUndo)!!
        assertTrue(h.discardExactTail(m.before,m.edits,m.redoBefore));assertSame(older,h.nextUndo);assertSame(redo,h.nextRedo)
        h.redo();assertEquals(1,redo.value)
    }
    @Test fun nearQuickTapsDiscardOnlyTheirExactEdits() {
        val g=PenTapPair(1f);val owner=Any();val h=History();val older=Edit();val a=Edit();val b=Edit()
        h.push(older);h.push(a);assertNull(tap(g,owner,100,100.0,older,a))
        h.push(b);val match=tap(g,owner,220,104.0,a,b)!!
        assertTrue(h.discardExactTail(match.before,match.edits));assertSame(older,h.nextUndo)
        assertEquals(1,older.value);assertEquals(0,a.value);assertEquals(0,b.value);assertFalse(h.canRedo)
    }
    @Test fun distantSlowOrMovingContactsCannotToggle() {
        val owner=Any()
        for (variant in 0..2) {
            val g=PenTapPair(1f);tap(g,owner,100,100.0,null,null)
            val m=when(variant){0->tap(g,owner,220,120.0,null,null);1->tap(g,owner,400,100.0,null,null);else->{g.down(owner,"pen",220,100.0,100.0,null);g.move(104.0,100.0);g.up(260,100.0,100.0,null)}}
            assertNull(m)
        }
        val g=PenTapPair(1f);tap(g,owner,100,100.0,null,null,101);assertNull(tap(g,owner,220,100.0,null,null))
    }
    @Test fun interveningEditsAndDocumentsNeverMatch() {
        val g=PenTapPair(1f);val owner=Any();val a=Edit();val other=Edit()
        tap(g,owner,100,100.0,null,a);assertNull(tap(g,owner,220,100.0,other,other))
        assertNull(tap(g,Any(),300,100.0,other,other))
        val h=History();h.push(a);h.push(other)
        assertFalse(h.discardExactTail(null,listOf(a)));assertEquals(1,a.value);assertEquals(1,other.value)
    }
    @Test fun canceledAndDifferentToolsDoNotPair() {
        val g=PenTapPair(1f);val o=Any();tap(g,o,100,100.0,null,null);g.cancel()
        assertNull(tap(g,o,200,100.0,null,null));g.down(o,"eraser",300,100.0,100.0,null)
        assertNull(g.up(340,100.0,100.0,null))
    }
}
