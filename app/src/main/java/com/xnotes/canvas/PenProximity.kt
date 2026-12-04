package com.xnotes.canvas

/** Pen proximity protects small hand contacts too; a blocked contact never wakes up mid-gesture. */
class PenProximity(private val releaseDelayMs: Long = 600) {
    private var hovering = false
    private var protectedUntil = Long.MIN_VALUE
    var lastContact = Long.MIN_VALUE
        private set

    fun hover(time: Long, present: Boolean) {
        hovering = present
        protectedUntil = time + releaseDelayMs
    }

    fun contact(time: Long) {
        lastContact = time
        protectedUntil = time + releaseDelayMs
    }

    fun protects(time: Long): Boolean = hovering || time < protectedUntil
    fun allowsFingerPair(time: Long): Boolean = lastContact == Long.MIN_VALUE || time - lastContact >= 120
    fun clear() { hovering = false; protectedUntil = Long.MIN_VALUE; lastContact = Long.MIN_VALUE }
}
