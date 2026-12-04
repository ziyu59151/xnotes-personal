package com.xnotes.canvas

import kotlin.math.hypot

/** A chord must land together, stay still and lift promptly; pen/palm streams never qualify. */
class FingerTapGate(private val slop: Double, private val palmLimit: Double, private val minGap: Double = 0.0, private val maxGap: Double = Double.POSITIVE_INFINITY) {
    private var started = 0L
    private var penUntil = Long.MIN_VALUE
    private var rejected = true
    private var lifting = false
    private val fingers = HashMap<Int, Pair<Double, Double>>()
    private var count = 0

    fun pen(time: Long) { penUntil = time + 160; rejected = true }
    fun cancel() { rejected = true }
    fun down(time: Long, id: Int, x: Double, y: Double, major: Double, finger: Boolean, first: Boolean) {
        if (first) {
            started = time; fingers.clear(); count = 0; lifting = false
            rejected = time < penUntil
        }
        if (!finger || major > palmLimit || lifting || time - started > 120 || id in fingers) rejected = true
        for ((_, p) in fingers) {
            val gap = hypot(x-p.first,y-p.second)
            if (gap < minGap || gap > maxGap * (if (count >= 2) 2.0 else 1.0)) rejected = true
        }
        fingers[id] = x to y
        count++
        if (count > 3) rejected = true
    }
    fun position(id: Int, x: Double, y: Double, major: Double, finger: Boolean) {
        val p = fingers[id] ?: run { rejected = true; return }
        if (!finger || major > palmLimit || hypot(x - p.first, y - p.second) > slop) rejected = true
    }
    fun lifting() { lifting = true }
    fun finish(time: Long): Int {
        val result = if (!rejected && count in 2..3 && time - started in 0..180) count else 0
        rejected = true
        return result
    }
}
