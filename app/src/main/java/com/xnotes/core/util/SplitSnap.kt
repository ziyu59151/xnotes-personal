package com.xnotes.core.util

import kotlin.math.abs

/** Slow entry catches a stop; hysteresis tolerates jitter but deliberate travel or speed releases it. */
class SplitSnap(private val density: Float) {
    private var raw = 0f
    private var lastTime = 0L
    private var locked: Float? = null
    fun start(ratio: Float, time: Long) { raw=ratio;lastTime=time;locked=null }
    fun drag(deltaPx: Float, extentPx: Float, time: Long): Float {
        if (extentPx<=0) return raw
        val dt=(time-lastTime).coerceAtLeast(1);lastTime=time
        val speed=abs(deltaPx)/density*1000/dt
        raw=(raw+deltaPx/extentPx).coerceIn(.18f,.82f)
        val fast=speed>650f
        locked?.let { target ->
            if (!fast && abs(raw-target)*extentPx<=30*density) return target
            locked=null
        }
        if (!fast && speed<220f) {
            val target=listOf(1f/3,.5f,2f/3).minBy { abs(raw-it) }
            if (abs(raw-target)*extentPx<=14*density) { locked=target;return target }
        }
        return raw
    }
}
