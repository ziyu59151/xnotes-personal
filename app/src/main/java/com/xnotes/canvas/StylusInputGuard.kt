package com.xnotes.canvas

import android.view.InputDevice
import android.view.MotionEvent
import kotlin.math.hypot

/** Isolate pen strokes from a resting hand, while allowing a deliberate fresh two-finger gesture. */
class StylusInputGuard(
    private val density: Float,
    private val cancel: (MotionEvent) -> Unit,
    private val deliver: (MotionEvent) -> Boolean,
) {
    var enabled = true
    private val proximity = PenProximity()
    private var penId = -1
    private var penDownTime = 0L
    private var handTail = false
    private var fingerPassed = false
    private var blocked = false
    private var intentionalPair = false
    private var firstFinger: MotionEvent? = null
    private var firstMoved = false
    private val penProperties = arrayOf(MotionEvent.PointerProperties())
    private val penCoords = arrayOf(MotionEvent.PointerCoords())

    private fun forgetFirst() { firstFinger?.recycle(); firstFinger = null }
    private fun resetFingers() {
        forgetFirst(); fingerPassed = false; blocked = false; intentionalPair = false; firstMoved = false
    }
    fun reset() { resetFingers(); penId = -1; handTail = false; proximity.clear() }

    fun hover(e: MotionEvent) {
        val type = e.getToolType(0)
        if (type != MotionEvent.TOOL_TYPE_STYLUS && type != MotionEvent.TOOL_TYPE_ERASER &&
            !(type == MotionEvent.TOOL_TYPE_UNKNOWN && e.actionMasked == MotionEvent.ACTION_HOVER_EXIT)) return
        proximity.hover(e.eventTime, e.actionMasked != MotionEvent.ACTION_HOVER_EXIT)
        if (enabled && e.actionMasked != MotionEvent.ACTION_HOVER_EXIT && fingerPassed && !intentionalPair) {
            cancel(e); fingerPassed = false; blocked = true; forgetFirst()
        }
    }

    fun touch(e: MotionEvent): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_CANCEL) {
            resetFingers(); penId = -1; handTail = false
            return deliver(e)
        }
        if (e.actionMasked == MotionEvent.ACTION_DOWN) { resetFingers(); handTail = false; penId = -1 }
        val arriving = e.actionMasked == MotionEvent.ACTION_DOWN || e.actionMasked == MotionEvent.ACTION_POINTER_DOWN
        val i = e.actionIndex
        val type = e.getToolType(i)
        if (arriving && (type == MotionEvent.TOOL_TYPE_STYLUS || type == MotionEvent.TOOL_TYPE_ERASER)) {
            if (fingerPassed || penId >= 0) cancel(e)
            resetFingers()
            penId = e.getPointerId(i); penDownTime = e.eventTime
        }
        if (penId >= 0) {
            val index = e.findPointerIndex(penId)
            if (index < 0) { cancel(e); penId = -1; handTail = true; return true }
            proximity.contact(e.eventTime)
            // Another finger joining/leaving must not end or restart the pen's stroke.
            if ((e.actionMasked == MotionEvent.ACTION_POINTER_DOWN || e.actionMasked == MotionEvent.ACTION_POINTER_UP) && e.actionIndex != index) return true
            val cancelledLift = (e.actionMasked == MotionEvent.ACTION_UP || e.actionMasked == MotionEvent.ACTION_POINTER_UP) && e.flags and 0x20 != 0
            val single = e.pointerCount == 1 && e.downTime == penDownTime && !cancelledLift
            val pen = if (single) e else singlePen(e, index)
            try {
                if (cancelledLift) pen.action = MotionEvent.ACTION_CANCEL
                val ended = pen.actionMasked == MotionEvent.ACTION_UP || pen.actionMasked == MotionEvent.ACTION_CANCEL
                val result = deliver(pen)
                if (ended) { penId = -1; handTail = e.pointerCount > 1 }
                return result
            } finally { if (!single) pen.recycle() }
        }
        if (handTail) { if (e.actionMasked == MotionEvent.ACTION_UP) handTail = false; return true }
        if (!enabled || e.isFromSource(InputDevice.SOURCE_MOUSE)) return deliver(e)
        if (e.actionMasked == MotionEvent.ACTION_DOWN) {
            blocked = proximity.protects(e.eventTime)
            if (blocked) firstFinger = MotionEvent.obtain(e)
        }
        if (blocked) {
            val first = firstFinger
            if (first != null) {
                val index = e.findPointerIndex(first.getPointerId(0))
                if (index < 0 || hypot(e.getX(index) - first.x.toDouble(), e.getY(index) - first.y.toDouble()) > 8.0 * density) firstMoved = true
                if (!firstMoved && e.actionMasked == MotionEvent.ACTION_POINTER_DOWN && validPair(e, first)) {
                    deliver(first); forgetFirst(); blocked = false; intentionalPair = true; fingerPassed = true
                    return deliver(e)
                }
            }
            if (e.actionMasked == MotionEvent.ACTION_UP) resetFingers()
            return true
        }
        fingerPassed = true
        val result = deliver(e)
        if (e.actionMasked == MotionEvent.ACTION_UP) resetFingers()
        return result
    }

    private fun singlePen(e: MotionEvent, index: Int): MotionEvent {
        e.getPointerProperties(index, penProperties[0])
        val history = if (e.actionMasked == MotionEvent.ACTION_MOVE) e.historySize else 0
        if (history > 0) e.getHistoricalPointerCoords(index, 0, penCoords[0]) else e.getPointerCoords(index, penCoords[0])
        val action = when (e.actionMasked) {
            MotionEvent.ACTION_POINTER_DOWN -> MotionEvent.ACTION_DOWN
            MotionEvent.ACTION_POINTER_UP -> MotionEvent.ACTION_UP
            else -> e.actionMasked
        }
        val firstTime = if (history > 0) e.getHistoricalEventTime(0) else e.eventTime
        val pen = MotionEvent.obtain(penDownTime, firstTime, action, 1, penProperties, penCoords,
            e.metaState, e.buttonState, e.xPrecision, e.yPrecision, e.deviceId, e.edgeFlags, e.source, e.flags)
        for (h in 1 until history) {
            e.getHistoricalPointerCoords(index, h, penCoords[0])
            pen.addBatch(e.getHistoricalEventTime(h), penCoords, e.metaState)
        }
        if (history > 0) {
            e.getPointerCoords(index, penCoords[0]); pen.addBatch(e.eventTime, penCoords, e.metaState)
        }
        return pen
    }

    private fun validPair(e: MotionEvent, first: MotionEvent): Boolean {
        if (e.pointerCount != 2 || e.eventTime - first.eventTime !in 0..120 || !proximity.allowsFingerPair(e.eventTime)) return false
        for (i in 0..1) if (e.getToolType(i) != MotionEvent.TOOL_TYPE_FINGER || e.getTouchMajor(i) > 38 * density) return false
        val gap = hypot((e.getX(0) - e.getX(1)).toDouble(), (e.getY(0) - e.getY(1)).toDouble())
        // A wide pair can pinch; the separate tap recognizer still requires a compact undo chord.
        return gap in 12.0 * density..480.0 * density
    }
}
