package com.xnotes.canvas

import android.view.MotionEvent

/** Track each fingertip, so lifting one finger cannot move the remaining fingers' centroid. */
class FourFingerTap(density: Float) {
    private val gate = FingerTapGate(16.0 * density, 38.0 * density, 12.0 * density, 640.0 * density,
        minFingers = 4, maxFingers = 4, landingMs = 240, durationMs = 500)
    private var claimed = false

    fun track(e: MotionEvent, cancelInteraction: (MotionEvent) -> Unit, onTap: () -> Unit): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_DOWN) claimed = false
        val fingers = (0 until e.pointerCount).all { e.getToolType(it) == MotionEvent.TOOL_TYPE_FINGER }
        if (!fingers) gate.pen(e.eventTime)
        if (e.actionMasked == MotionEvent.ACTION_DOWN || e.actionMasked == MotionEvent.ACTION_POINTER_DOWN) {
            val i = e.actionIndex
            gate.down(e.eventTime, e.getPointerId(i), e.getX(i).toDouble(), e.getY(i).toDouble(),
                e.getTouchMajor(i).toDouble(), fingers, e.actionMasked == MotionEvent.ACTION_DOWN)
            if (!claimed && fingers && e.pointerCount >= 4) {
                claimed = true
                cancelInteraction(e)
            }
        }
        if (e.actionMasked == MotionEvent.ACTION_CANCEL || e.flags and 0x20 != 0) gate.cancel()
        for (i in 0 until e.pointerCount) {
            for (h in 0 until e.historySize) gate.position(e.getPointerId(i),
                e.getHistoricalX(i, h).toDouble(), e.getHistoricalY(i, h).toDouble(),
                e.getHistoricalTouchMajor(i, h).toDouble(), fingers)
            gate.position(e.getPointerId(i), e.getX(i).toDouble(), e.getY(i).toDouble(), e.getTouchMajor(i).toDouble(), fingers)
        }
        if (e.actionMasked == MotionEvent.ACTION_POINTER_UP) gate.lifting()
        val consumed = claimed
        if (e.actionMasked == MotionEvent.ACTION_UP) {
            val result = gate.finish(e.eventTime)
            if (claimed && result == 4) onTap()
            claimed = false
        } else if (e.actionMasked == MotionEvent.ACTION_CANCEL) {
            claimed = false
        }
        return consumed
    }
}
