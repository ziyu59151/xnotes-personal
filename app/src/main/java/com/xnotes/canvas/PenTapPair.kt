package com.xnotes.canvas

import com.xnotes.core.history.Command
import kotlin.math.hypot

/** Only two stationary, nearby tip contacts in one editing session form a shortcut. */
class PenTapPair(private val density: Float) {
    var longInterval: Boolean = false
        set(value) { if (field != value) cancel(); field = value }
    class Match(val before: Command?, val edits: List<Command>, val redoBefore: List<Command>)
    private class Tap(val owner: Any, val tool: String, val time: Long, val x: Double, val y: Double, val before: Command?, val redoBefore: List<Command>, var after: Command? = null, var up: Long = 0)
    private var active: Tap? = null
    private var first: Tap? = null
    fun cancel() { active = null; first = null }
    fun down(owner: Any, tool: String, time: Long, x: Double, y: Double, before: Command?, redoBefore: List<Command> = emptyList()) {
        active = Tap(owner,tool,time,x,y,before,redoBefore)
    }
    fun move(x: Double,y: Double) {
        val t=active ?: return
        if (hypot(x-t.x,y-t.y)>3*density) cancel()
    }
    fun up(time: Long,x: Double,y: Double,after: Command?): Match? {
        move(x,y)
        val t=active ?: return null
        active=null
        if (time-t.time !in 0..100) { first=null;return null }
        t.after=after;t.up=time
        val old=first
        if (old!=null && old.owner===t.owner && old.tool==t.tool && t.time-old.up in 0..(if (longInterval) 300L else 180L) && time-old.time<=(if (longInterval) 440L else 320L) && hypot(t.x-old.x,t.y-old.y)<=8*density && old.after===t.before) {
            first=null
            val edits=listOfNotNull(old.after.takeIf { it!==old.before },t.after.takeIf { it!==t.before })
            return Match(old.before,edits,old.redoBefore)
        }
        first=t
        return null
    }
}
