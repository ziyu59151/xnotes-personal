package com.xnotes.canvas

import org.junit.Assert.assertEquals
import org.junit.Test

class FingerTapGateTest {
    private fun four() = FingerTapGate(16.0, 38.0, 12.0, 640.0,
        minFingers = 4, maxFingers = 4, landingMs = 240, durationMs = 500)

    @Test fun fourParallelFingersMayLiftOneAtATime() {
        for (vertical in listOf(false, true)) {
            val g = four()
            repeat(4) { i -> g.down(i * 60L, i, if (vertical) 100.0 else i * 140.0,
                if (vertical) i * 140.0 else 100.0, 14.0, true, i == 0) }
            repeat(3) { lifted ->
                g.lifting()
                for (i in lifted + 1..3) g.position(i, if (vertical) 100.0 else i * 140.0,
                    if (vertical) i * 140.0 else 100.0, 14.0, true)
            }
            assertEquals(4, g.finish(460))
        }
    }

    @Test fun fourFingerSlideCannotHideBehindAStationaryCentroid() {
        val g = four()
        repeat(4) { i -> g.down(i * 20L, i, i * 60.0, 0.0, 14.0, true, i == 0) }
        g.position(0, -20.0, 0.0, 14.0, true)
        g.position(3, 200.0, 0.0, 14.0, true)
        assertEquals(0, g.finish(200))
    }

    @Test fun fourFingerGateRejectsPalmCancellationExtraFingerAndLongHold() {
        for (mode in 0..5) {
            val g = four()
            repeat(4) { i -> g.down(i * 40L, i, i * 80.0, 0.0, if (mode == 0) 50.0 else 14.0, true, i == 0) }
            when (mode) {
                1 -> g.cancel()
                2 -> g.down(150, 4, 320.0, 0.0, 14.0, true, false)
                3 -> g.pen(150)
                4 -> { g.lifting(); g.down(150, 4, 320.0, 0.0, 14.0, true, false) }
            }
            assertEquals(0, g.finish(if (mode == 5) 501 else 240))
        }
    }

    @Test fun fourFingerGateRejectsSlowLandingAndExcessiveSpread() {
        for (mode in 0..1) {
            val g = four()
            repeat(4) { i -> g.down(i * (if (mode == 0) 90L else 30L), i,
                i * (if (mode == 1) 250.0 else 60.0), 0.0, 14.0, true, i == 0) }
            assertEquals(0, g.finish(280))
        }
    }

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
