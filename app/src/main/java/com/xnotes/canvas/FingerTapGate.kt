package com.xnotes.canvas

import kotlin.math.hypot

/** A chord must land together, stay still and lift promptly; pen/palm streams never qualify. */
class FingerTapGate(private val slop: Double, private val palmLimit: Double, private val minGap: Double = 0.0, private val maxGap: Double = Double.POSITIVE_INFINITY,
                    private val minFingers: Int = 2, private val maxFingers: Int = 3,
                    private val landingMs: Long = 120, private val durationMs: Long = 180) {
    private var started = 0L
    private var penUntil = Long.MIN_VALUE
    private var rejected = true
    var rejectionReason: String? = null
        private set
    private fun reject(reason: String) {
        rejected = true
        if (rejectionReason == null) rejectionReason = reason
    }
    private var lifting = false
    private val fingers = HashMap<Int, Pair<Double, Double>>()
    private var count = 0

    fun pen(time: Long) { penUntil = time + 160; reject("pen") }
    fun cancel() { reject("cancelled") }
    fun down(time: Long, id: Int, x: Double, y: Double, major: Double, finger: Boolean, first: Boolean) {
        if (first) {
            started = time; fingers.clear(); count = 0; lifting = false
            rejected = time < penUntil
            rejectionReason = if (rejected) "pen_cooldown" else null
        }
        if (!finger) reject("non_finger")
        if (major > palmLimit) reject("palm")
        if (lifting || id in fingers) reject("replacement")
        if (time - started > landingMs) reject("late_landing")
        for ((_, p) in fingers) {
            val gap = hypot(x-p.first,y-p.second)
            if (gap < minGap || gap > maxGap * (if (minFingers != 4 && count >= 2) 2.0 else 1.0)) reject("spacing")
        }
        fingers[id] = x to y
        count++
        if (count > maxFingers) reject("extra_finger")
    }
    fun position(id: Int, x: Double, y: Double, major: Double, finger: Boolean) {
        val p = fingers[id] ?: run { reject("unknown_pointer"); return }
        if (!finger) reject("non_finger")
        if (major > palmLimit) reject("palm")
        if (hypot(x - p.first, y - p.second) > slop) reject("movement")
    }
    fun lifting() { lifting = true }
    fun finish(time: Long): Int {
        if (time - started !in 0..durationMs) reject("duration")
        if (count !in minFingers..maxFingers) reject("finger_count")
        val result = if (!rejected && count in minFingers..maxFingers && time - started in 0..durationMs) count else 0
        rejected = true
        return result
    }
}
