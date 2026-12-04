package com.xnotes.core.stroke

import com.xnotes.core.geometry.Pt
import com.xnotes.core.shapes.ShapeKind
import kotlin.math.*

/** A pen-down shape edit. All geometry is transient until the owning gesture receives UP.
 * Distances and speeds for magnets are in screen dp, independent of page zoom/density. */
class HeldShapeDrag(
    private val initial: RecognizedShape,
    private val closure: Pt,
    private val dpPerUnit: Double,
    timeMs: Long,
) {
    private data class Target(val key: Int, val point: Pt, val size: Double, val priority: Int = 0)
    private var previous = closure
    private var previousTime = timeMs
    private var locked: Int? = null
    private var releasedAt = Long.MIN_VALUE / 2
    private val scale = dpPerUnit.coerceAtLeast(1e-6)
    private val center = (initial.start + initial.end) / 2.0
    private val vertices = initial.vertices ?: if (initial.kind == ShapeKind.RECTANGLE) listOf(
        initial.start, Pt(initial.end.x, initial.start.y), initial.end, Pt(initial.start.x, initial.end.y),
    ) else emptyList()
    private val corner = vertices.indices.minByOrNull { vertices[it].distanceTo(closure) } ?: 0
    private val edge = vertices.indices.minByOrNull {
        closure.distanceTo(onSegment(closure, vertices[it], vertices[(it + 1) % vertices.size]))
    } ?: 0
    private val cornerHandle = vertices.isEmpty() || vertices[corner].distanceTo(closure) <=
        max(10.0 / scale, vertices.indices.minOf { vertices[it].distanceTo(vertices[(it + 1) % vertices.size]) } * .18)
    private val rectangle = vertices.size == 4 && vertices.indices.all {
        val a = (vertices[(it + 1) % 4] - vertices[it]).normalized()
        val b = (vertices[(it + 2) % 4] - vertices[(it + 1) % 4]).normalized()
        abs(dot(a, b)) < .15
    }

    fun update(nib: Pt, timeMs: Long, allowCapture: Boolean = true): RecognizedShape {
        val elapsed = timeMs - previousTime
        val speed = if (elapsed > 0) nib.distanceTo(previous) * scale * 1000 / elapsed
            else if (nib == previous) 0.0 else Double.POSITIVE_INFINITY
        previous = nib
        previousTime = timeMs
        return when {
            initial.kind == ShapeKind.LINE -> line(nib, timeMs, speed, allowCapture)
            initial.kind == ShapeKind.ELLIPSE -> ellipse(nib)
            rectangle -> rectangle(nib, timeMs, speed, allowCapture)
            vertices.size == 3 -> triangle(nib, timeMs, speed, allowCapture)
            else -> translated(nib - closure)
        }
    }

    private fun magnet(raw: Pt, targets: List<Target>, time: Long, speed: Double, capture: Boolean): Pt {
        fun distance(t: Target) = raw.distanceTo(t.point) * scale
        fun entry(t: Target) = min(12.0, t.size * scale * .10)
        fun exit(t: Target) = min(28.0, t.size * scale * .24)
        val held = targets.firstOrNull { it.key == locked }
        if (held != null && speed <= 650 && distance(held) <= exit(held)) {
            // An isosceles constraint may refine into the more specific equilateral constraint.
            val better = targets.filter { it.priority > held.priority && distance(it) <= entry(it) }
                .minByOrNull { distance(it) }
            if (capture && speed < 220 && better != null) { locked = better.key; return better.point }
            return held.point
        }
        if (locked != null) { locked = null; releasedAt = time }
        if (!capture || speed >= 220 || time - releasedAt < 120) return raw
        val target = targets.filter { distance(it) <= entry(it) }
            .sortedWith(compareByDescending<Target> { it.priority }.thenBy { distance(it) }).firstOrNull()
        locked = target?.key
        return target?.point ?: raw
    }

    private fun line(p: Pt, time: Long, speed: Double, capture: Boolean): RecognizedShape {
        val fixed = if (initial.start.distanceTo(closure) > initial.end.distanceTo(closure)) initial.start else initial.end
        val d = p - fixed
        val r = d.length()
        val targets = (0..7).map { i ->
            val a = i * PI / 4
            Target(i, fixed + Pt(cos(a), sin(a)) * r, r)
        }
        return RecognizedShape(ShapeKind.LINE, fixed, magnet(p, targets, time, speed, capture))
    }

    private fun ellipse(p: Pt): RecognizedShape {
        val a0 = abs(initial.end.x - initial.start.x) / 2
        val b0 = abs(initial.end.y - initial.start.y) / 2
        val d = rotate(p - center, -initial.rotation)
        val origin = rotate(closure - center, -initial.rotation)
        val floor = .01 / scale
        val a: Double
        val b: Double
        if (abs(a0 - b0) <= max(a0, b0) * .001) {
            a = max(floor, d.length()); b = a
        } else {
            val angle = atan2(origin.y / max(b0, floor), origin.x / max(a0, floor))
            val c = abs(cos(angle)); val s = abs(sin(angle))
            var x = if (c > .15 && s > .15) abs(d.x) / c else abs(d.x) + max(0.0, a0 - abs(origin.x))
            var y = if (c > .15 && s > .15) abs(d.y) / s else abs(d.y) + max(0.0, b0 - abs(origin.y))
            x = max(x, floor); y = max(y, floor)
            val norm = hypot(d.x / x, d.y / y)
            a = max(floor, x * norm); b = max(floor, y * norm)
        }
        return initial.copy(start = center - Pt(a, b), end = center + Pt(a, b))
    }

    private fun rectangle(p: Pt, time: Long, speed: Double, capture: Boolean): RecognizedShape {
        val u = (vertices[1] - vertices[0]).normalized()
        val v = u.perp()
        val out: List<Pt>
        if (cornerHandle) {
            val fixed = vertices[(corner + 2) % 4]
            val d = p - fixed
            val x = dot(d, u); val y = dot(d, v)
            val side = (abs(x) + abs(y)) / 2
            val square = fixed + u * (side * sign(x)) + v * (side * sign(y))
            val moving = magnet(p, listOf(Target(0, square, side)), time, speed, capture)
            val delta = moving - fixed
            out = listOf(fixed, fixed + u * dot(delta, u), moving, fixed + v * dot(delta, v))
        } else {
            val a = vertices[(edge + 3) % 4]
            val b = vertices[(edge + 2) % 4]
            val axis = (b - a).normalized()
            val normal = axis.perp()
            val h = dot(p - a, normal)
            val height = a.distanceTo(b)
            val square = p + normal * (sign(h) * height - h)
            val moving = magnet(p, listOf(Target(0, square, height)), time, speed, capture)
            val offset = normal * dot(moving - a, normal)
            out = listOf(a, b, b + offset, a + offset)
        }
        return polygon(out)
    }

    private fun triangle(p: Pt, time: Long, speed: Double, capture: Boolean): RecognizedShape {
        if (cornerHandle) {
            val a = vertices[(corner + 1) % 3]; val b = vertices[(corner + 2) % 3]
            val mid = (a + b) / 2.0; val length = a.distanceTo(b)
            val normal = (b - a).normalized().perp()
            val h = dot(p - mid, normal)
            val targets = if (abs(h) > length * .05) listOf(
                Target(0, mid + normal * h, length),
                Target(1, a + (p - a).normalized() * length, length),
                Target(2, b + (p - b).normalized() * length, length),
                Target(3, mid + normal * (sign(h) * length * sqrt(3.0) / 2), length, 1),
            ) else emptyList()
            return polygon(listOf(a, b, magnet(p, targets, time, speed, capture)))
        }
        val a = vertices[edge]; val b = vertices[(edge + 1) % 3]; val apex = vertices[(edge + 2) % 3]
        val span = b - a; val length = span.length(); val axis = span.normalized(); val normal = axis.perp()
        val fraction = (dot(closure - a, span) / max(1e-9, dot(span, span))).coerceIn(0.0, 1.0)
        val mid = p + span * (.5 - fraction)
        val h = dot(mid - apex, normal)
        val iso = p - axis * dot(mid - apex, axis)
        val equilateral = iso + normal * (sign(h) * length * sqrt(3.0) / 2 - h)
        val targets = if (abs(h) > length * .05) listOf(
            Target(0, iso, length), Target(3, equilateral, length, 1),
            Target(1, apex + (p - span * fraction - apex).normalized() * length + span * fraction, length),
            Target(2, apex + (p + span * (1 - fraction) - apex).normalized() * length - span * (1 - fraction), length),
        ) else emptyList()
        val moving = magnet(p, targets, time, speed, capture)
        return polygon(listOf(moving - span * fraction, moving + span * (1 - fraction), apex))
    }

    private fun polygon(points: List<Pt>) = RecognizedShape(
        ShapeKind.POLYGON, Pt(points.minOf { it.x }, points.minOf { it.y }),
        Pt(points.maxOf { it.x }, points.maxOf { it.y }), vertices = points,
    )

    // Other recognized paths retain their fit and can still follow the held nib without handles.
    private fun translated(delta: Pt) = initial.copy(
        start = initial.start + delta, end = initial.end + delta,
        vertices = initial.vertices?.map { it + delta }, controls = initial.controls?.map { it + delta },
    )

    companion object {
        private fun dot(a: Pt, b: Pt) = a.x * b.x + a.y * b.y
        private fun rotate(p: Pt, a: Double) = Pt(p.x * cos(a) - p.y * sin(a), p.x * sin(a) + p.y * cos(a))
        private fun onSegment(p: Pt, a: Pt, b: Pt): Pt {
            val d = b - a
            return a + d * (dot(p - a, d) / max(1e-9, dot(d, d))).coerceIn(0.0, 1.0)
        }
    }
}
