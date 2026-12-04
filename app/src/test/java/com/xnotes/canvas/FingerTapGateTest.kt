package com.xnotes.canvas

import org.junit.Assert.assertEquals
import org.junit.Test

class FingerTapGateTest {
    private fun chord(n: Int, extra: (FingerTapGate) -> Unit = {}): Int {
        val gate = FingerTapGate(12.0, 76.0)
        repeat(n) { gate.down(100L + it * 20, it, it * 100.0, 100.0, 12.0, true, it == 0) }
        extra(gate)
        gate.lifting()
        return gate.finish(220)
    }
    @Test fun spreadAndHesitationCannotBecomeUndo() {
        for(gap in listOf(5.0,200.0)) {
            val g=FingerTapGate(12.0,76.0,12.0,72.0)
            g.down(0,0,0.0,0.0,12.0,true,true);g.down(30,1,gap,0.0,12.0,true,false)
            assertEquals(0,g.finish(100))
        }
        val g=FingerTapGate(12.0,76.0,12.0,72.0)
        g.down(0,0,0.0,0.0,12.0,true,true);g.down(30,1,40.0,0.0,12.0,true,false)
        assertEquals(0,g.finish(181))
    }
    @Test fun cleanChords() { assertEquals(2, chord(2)); assertEquals(3, chord(3)); assertEquals(0, chord(1)); assertEquals(0, chord(4)) }
    @Test fun rejectsDriftAndPalm() {
        assertEquals(0, chord(2) { it.position(0, 13.0, 100.0, 12.0, true) })
        assertEquals(0, chord(2) { it.position(0, 0.0, 100.0, 90.0, true) })
        assertEquals(0, chord(2) { it.cancel() })
    }
    @Test fun rejectsPenAndLateFinger() {
        assertEquals(0, chord(2) { it.pen(180) })
        val g = FingerTapGate(12.0, 76.0)
        g.pen(80);g.down(100, 0, 0.0, 0.0, 12.0, true, true);g.down(130, 1, 100.0, 0.0, 12.0, true, false)
        assertEquals(0, g.finish(200))
        g.down(400, 0, 0.0, 0.0, 12.0, true, true);g.down(550, 1, 100.0, 0.0, 12.0, true, false)
        assertEquals(0, g.finish(600))
    }
    @Test fun rejectsLongHoldAndReplacement() {
        val g = FingerTapGate(12.0,76.0)
        g.down(0,0,0.0,0.0,10.0,true,true);g.down(30,1,100.0,0.0,10.0,true,false)
        assertEquals(0,g.finish(301))
        assertEquals(0,chord(2) { it.lifting();it.down(170,2,200.0,100.0,10.0,true,false) })
    }
}
