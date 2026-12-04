package com.xnotes.core.util
import org.junit.Assert.*
import org.junit.Test
class SplitSnapTest {
    @Test fun slowApproachAndJitterStayLocked() {
        val s=SplitSnap(1f);s.start(.48f,0)
        assertEquals(.5f,s.drag(10f,1000f,100),.0001f)
        assertEquals(.5f,s.drag(12f,1000f,200),.0001f)
        assertEquals(.5f,s.drag(-8f,1000f,300),.0001f)
        assertTrue(s.drag(40f,1000f,600)>.53f)
    }
    @Test fun fastMotionReleasesAndAllThreeStopsCatch() {
        for(t in listOf(1f/3,.5f,2f/3)) {
            val s=SplitSnap(1f);s.start(t-.01f,0);assertEquals(t,s.drag(3f,1000f,100),.0001f)
            assertNotEquals(t,s.drag(15f,1000f,110),.0001f)
        }
    }
}
