package com.xnotes.canvas

import android.view.MotionEvent
import com.xnotes.core.geometry.Pt

/** Runs before drawing's finger-disable policy, while retaining pen and Android palm rejection. */
class MultiFingerTap(density: Float = 1f) {
    private val taps = FingerTapGate(minOf(8.0 * density, PinchGate.SLOP), 38.0 * density, 12.0 * density, 112.0 * density)
    private val pinch = PinchGate()
    private var lifting = false

    fun tapEndedBy(e: MotionEvent): Int {
        if ((0 until e.pointerCount).any { e.getToolType(it) == MotionEvent.TOOL_TYPE_STYLUS || e.getToolType(it) == MotionEvent.TOOL_TYPE_ERASER }) {
            taps.pen(e.eventTime)
            return 0
        }
        // FLAG_CANCELED accompanies individual palm pointers on Android 13+.
        if (e.actionMasked == MotionEvent.ACTION_CANCEL || e.flags and 0x20 != 0) { taps.cancel(); return 0 }
        if (e.actionMasked == MotionEvent.ACTION_DOWN) lifting = false
        if (e.actionMasked == MotionEvent.ACTION_DOWN || e.actionMasked == MotionEvent.ACTION_POINTER_DOWN) {
            val i = e.actionIndex
            taps.down(e.eventTime, e.getPointerId(i), e.getX(i).toDouble(), e.getY(i).toDouble(), e.getTouchMajor(i).toDouble(), e.getToolType(i) == MotionEvent.TOOL_TYPE_FINGER, e.actionMasked == MotionEvent.ACTION_DOWN)
            if (e.pointerCount == 2) pinch.start(at(e, 0), at(e, 1))
        }
        for (i in 0 until e.pointerCount) taps.position(e.getPointerId(i), e.getX(i).toDouble(), e.getY(i).toDouble(), e.getTouchMajor(i).toDouble(), e.getToolType(i) == MotionEvent.TOOL_TYPE_FINGER)
        if (!lifting && e.pointerCount >= 2 && pinch.passes(at(e, 0), at(e, 1))) taps.cancel()
        if (e.actionMasked == MotionEvent.ACTION_POINTER_UP) { lifting = true; taps.lifting() }
        val result = if (e.actionMasked == MotionEvent.ACTION_UP) taps.finish(e.eventTime) else 0
        return result
    }
    private fun at(e: MotionEvent, i: Int) = Pt(e.getX(i).toDouble(), e.getY(i).toDouble())
}
