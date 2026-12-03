package com.xnotes.core.geometry

/**
 * A closed loop through [points], drawn as a smooth curve rather than as the polygon their
 * segments make.
 *
 * A lasso is whatever the hand traced, and joining its ends with a straight run leaves a visible
 * corner where the pen lifted — the one place the eye is sure to look. Sampling a closed
 * Catmull-Rom spline through the same points rounds that corner off and passes through every one
 * of them, so the loop still hugs what the hand went around.
 *
 * [samplesPerSegment] is how many points each span between two traced points contributes; eight
 * reads as a curve at any zoom the note is likely to use.
 */
fun smoothClosedLoop(points: List<Pt>, samplesPerSegment: Int = 8): List<Pt> {
    val n = points.size
    if (n < 3 || samplesPerSegment < 1) return points
    val out = ArrayList<Pt>(n * samplesPerSegment + 1)
    for (i in 0 until n) {
        val p0 = points[(i - 1 + n) % n]
        val p1 = points[i]
        val p2 = points[(i + 1) % n]
        val p3 = points[(i + 2) % n]
        for (s in 0 until samplesPerSegment) {
            out.add(catmullRom(p0, p1, p2, p3, s.toDouble() / samplesPerSegment))
        }
    }
    // Close it: the last sample meets the first point, so the stroke has no gap at the join.
    out.add(points[0])
    return out
}

private fun catmullRom(p0: Pt, p1: Pt, p2: Pt, p3: Pt, t: Double): Pt {
    val t2 = t * t
    val t3 = t2 * t
    fun axis(a: Double, b: Double, c: Double, d: Double): Double =
        0.5 * (2 * b + (-a + c) * t + (2 * a - 5 * b + 4 * c - d) * t2 + (-a + 3 * b - 3 * c + d) * t3)
    return Pt(axis(p0.x, p1.x, p2.x, p3.x), axis(p0.y, p1.y, p2.y, p3.y))
}
