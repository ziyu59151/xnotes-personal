package com.xnotes.canvas

import com.xnotes.core.tools.ToolConfig
import org.junit.Assert.*
import org.junit.Test

class PenProximityTest {
    @Test fun hoverKeepsSmallHandContactsProtectedWithoutAContactSizeThreshold() {
        val p = PenProximity()
        p.hover(100, true)
        assertTrue(p.protects(9000))
        p.hover(9000, false)
        assertTrue(p.protects(9599))
        assertFalse(p.protects(9600))
    }

    @Test fun repeatedPenLiftsRenewProtectionAndFreshFingerPairsHaveAShortQuietPeriod() {
        val p = PenProximity()
        p.contact(100)
        assertFalse(p.allowsFingerPair(219))
        assertTrue(p.allowsFingerPair(220))
        p.contact(400)
        assertTrue(p.protects(999))
        assertFalse(p.protects(1000))
    }

    @Test fun leavingTheWindowCannotLeaveAStaleHoverLock() {
        val p = PenProximity()
        p.hover(100, true); p.contact(150); p.clear()
        assertFalse(p.protects(151))
        assertTrue(p.allowsFingerPair(151))
    }

    @Test fun hoverNibTracksWidthAndZoomWithoutInventingHoverPressure() {
        val scaled = ToolConfig(baseWidth = 20.0, pressureEnabled = false)
        assertEquals(10.0, HoverNib.radius(scaled, 1.0), 1e-9)
        assertEquals(30.0, HoverNib.radius(scaled, 3.0), 1e-9)
        assertEquals(10.0, HoverNib.radius(scaled.copy(scale = false), 3.0), 1e-9)
    }
}
