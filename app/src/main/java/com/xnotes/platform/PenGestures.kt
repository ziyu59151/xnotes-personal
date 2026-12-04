package com.xnotes.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow

/**
 * The stylus gestures that reach the app as a broadcast rather than as input.
 *
 * A pen's side button arrives in the touch stream or as a key event, and [com.xnotes.canvas.StylusButtonLatch]
 * reads both. Some pens instead put a touch sensor on the barrel, and their vendor service relays a
 * tap of it over Bluetooth and then as a broadcast: OPPO's Pencil and IPeManager are the one of
 * those this app knows, sending `com.oplus.ipemanager.action.PENCIL_DOUBLE_CLICK`, a broadcast whose
 * receiver must hold `com.oplus.ipemanager.permission.receiver.DOUBLE_CLICK` (a normal permission,
 * so declaring it in the manifest is enough to be granted it).
 *
 * Nothing here knows what a tap should do: the receiver only says one happened, so the editor can
 * run it through the same action list its other taps use.
 */
object PenGestures {

    /**
     * One emission per double tap, and no replay: a receiver can fire while no editor is composed,
     * and that tap must not arm an eraser the next time a note is opened.
     */
    private val _doubleTaps = MutableSharedFlow<Unit>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    val doubleTaps = _doubleTaps

    internal fun onDoubleTap() {
        _doubleTaps.tryEmit(Unit)
    }
}

/** Registered only while the editor is visible; a manifest receiver misses vendor implicit broadcasts. */
class OplusPenReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_PENCIL_DOUBLE_CLICK) return
        Log.i(TAG, "OPPO Pencil double tap")
        PenGestures.onDoubleTap()
    }

    companion object {
        const val ACTION_PENCIL_DOUBLE_CLICK = "com.oplus.ipemanager.action.PENCIL_DOUBLE_CLICK"
        private const val TAG = "xnotes-pen"
    }
}
