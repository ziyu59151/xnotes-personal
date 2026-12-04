package com.xnotes.core.stroke

import com.xnotes.core.geometry.Pt
import com.xnotes.core.shapes.ShapeKind
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.*

class HeldShapeDragTest {
    private fun same(a: Pt, b: Pt) { assertEquals(a.x, b.x, 1e-7); assertEquals(a.y, b.y, 1e-7) }
    private fun polygon(vararg p: Pt) = RecognizedShape(ShapeKind.POLYGON, Pt.ZERO, Pt(100.0, 100.0), vertices = p.toList())
    private fun line() = RecognizedShape(ShapeKind.LINE, Pt.ZERO, Pt(100.0, 20.0))
    private fun rect() = RecognizedShape(ShapeKind.RECTANGLE, Pt.ZERO, Pt(100.0, 80.0))
    private fun ellipse(a: Double, b: Double, turn: Double = 0.0) = RecognizedShape(ShapeKind.ELLIPSE, Pt(-a, -b), Pt(a, b), rotation = turn)

    @Test fun lineKeepsFarEndpointAndFollowsNib() {
        val d = HeldShapeDrag(line(), line().end, 1.0, 0)
        val s = d.update(Pt(170.0, 90.0), 100)
        same(Pt.ZERO, s.start); same(Pt(170.0, 90.0), s.end)
    }
    @Test fun reversedLineKeepsOppositeEndpoint() {
        val d = HeldShapeDrag(line(), Pt.ZERO, 1.0, 0)
        same(line().end, d.update(Pt(-70.0, 55.0), 100).start)
    }
    @Test fun eightDirectionsCaptureOnSlowApproach() {
        for (i in 0..7) {
            val a = i * PI / 4
            val p = Pt(cos(a + .02), sin(a + .02)) * 100.0
            val d = HeldShapeDrag(RecognizedShape(ShapeKind.LINE, Pt.ZERO, p), p, 1.0, 0)
            val q = d.update(p, 1000).end
            assertEquals(0.0, q.x * sin(a) - q.y * cos(a), 1e-7)
        }
    }
    @Test fun lineMagnetHasHysteresisAndFastEscape() {
        val p = Pt(100.0, 2.0)
        val d = HeldShapeDrag(RecognizedShape(ShapeKind.LINE, Pt.ZERO, p), p, 1.0, 0)
        assertEquals(0.0, d.update(p, 1000).end.y, 1e-7)
        assertEquals(0.0, d.update(Pt(100.0, 16.0), 1200).end.y, 1e-7)
        same(Pt(110.0, 17.0), d.update(Pt(110.0, 17.0), 1201).end)
    }
    @Test fun slowMovementCanLeaveMagnetAndLiftDoesNotRecapture() {
        val p = Pt(100.0, 2.0)
        val d = HeldShapeDrag(RecognizedShape(ShapeKind.LINE, Pt.ZERO, p), p, 1.0, 0)
        d.update(p, 1000)
        val raw = Pt(100.0, 30.0)
        same(raw, d.update(raw, 2000).end)
        same(Pt(100.0, 2.0), d.update(Pt(100.0, 2.0), 4000, false).end)
    }
    @Test fun magnetDistancesScaleWithZoomAndDensity() {
        val p = Pt(100.0, 2.0)
        val a = HeldShapeDrag(RecognizedShape(ShapeKind.LINE, Pt.ZERO, p), p, 1.0, 0).update(p, 1000)
        val b = HeldShapeDrag(RecognizedShape(ShapeKind.LINE, Pt.ZERO, p * 4.0), p * 4.0, .25, 0).update(p * 4.0, 1000)
        same(a.end * 4.0, b.end)
    }
    @Test fun circleKeepsCenterAndNibOnCircumference() {
        val d = HeldShapeDrag(ellipse(50.0, 50.0), Pt(50.0, 0.0), 1.0, 0)
        val s = d.update(Pt(60.0, 80.0), 100)
        same(Pt(-100.0, -100.0), s.start); same(Pt(100.0, 100.0), s.end)
    }
    @Test fun ellipseMovesBothAxesThroughNib() {
        val d = HeldShapeDrag(ellipse(100.0, 50.0), Pt(100 / sqrt(2.0), 50 / sqrt(2.0)), 1.0, 0)
        val s = d.update(Pt(110.0, 90.0), 100)
        same(Pt.ZERO, (s.start + s.end) / 2.0)
        assertEquals(1.0, (110.0 / s.end.x).pow(2) + (90.0 / s.end.y).pow(2), 1e-7)
        assertTrue(s.end.x > 100); assertTrue(s.end.y > 50)
    }
    @Test fun ellipseAxisClosureDoesNotExplodeAndKeepsRotation() {
        val turn = PI / 3
        val initial = Pt(100 * cos(turn), 100 * sin(turn))
        val local = Pt(120.0, 20.0)
        val nib = Pt(local.x * cos(turn) - local.y * sin(turn), local.x * sin(turn) + local.y * cos(turn))
        val s = HeldShapeDrag(ellipse(100.0, 50.0, turn), initial, 1.0, 0).update(nib, 100)
        assertEquals(turn, s.rotation, 0.0)
        assertTrue(s.end.x < 200); assertTrue(s.end.y < 100)
        assertEquals(1.0, (local.x / s.end.x).pow(2) + (local.y / s.end.y).pow(2), 1e-7)
    }
    @Test fun rectangleCornerFixesOppositeCorner() {
        val s = HeldShapeDrag(rect(), Pt.ZERO, 1.0, 0).update(Pt(-50.0, -20.0), 100)
        assertTrue(s.vertices!!.contains(Pt(100.0, 80.0)))
        assertTrue(s.vertices.contains(Pt(-50.0, -20.0)))
    }
    @Test fun rectangleSideKeepsOppositeSideAndNibOnMovingSide() {
        val s = HeldShapeDrag(rect(), Pt(50.0, 0.0), 1.0, 0).update(Pt(60.0, -50.0), 100).vertices!!
        assertTrue(s.contains(Pt(0.0, 80.0))); assertTrue(s.contains(Pt(100.0, 80.0)))
        assertEquals(2, s.count { abs(it.y + 50) < 1e-7 })
    }
    @Test fun rectangleSlowlyCapturesSquare() {
        val d = HeldShapeDrag(rect(), Pt.ZERO, 1.0, 0)
        val s = d.update(Pt(-1.0, -20.0), 1000).vertices!!
        assertEquals(s.maxOf { it.x } - s.minOf { it.x }, s.maxOf { it.y } - s.minOf { it.y }, 1e-7)
    }
    @Test fun rotatedRectangleRetainsRightAnglesAndOppositeCorner() {
        val r = polygon(Pt.ZERO, Pt(80.0, 60.0), Pt(20.0, 140.0), Pt(-60.0, 80.0))
        val s = HeldShapeDrag(r, Pt.ZERO, 1.0, 0).update(Pt(-30.0, -70.0), 100).vertices!!
        assertTrue(s.contains(Pt(20.0, 140.0))); assertTrue(s.contains(Pt(-30.0, -70.0)))
        val a = s[1] - s[0]; val b = s[2] - s[1]
        assertEquals(0.0, a.x * b.x + a.y * b.y, 1e-7)
    }
    private val tri get() = polygon(Pt.ZERO, Pt(100.0, 0.0), Pt(40.0, 75.0))
    @Test fun triangleFreeCornerFixesBase() {
        val s = HeldShapeDrag(tri, Pt(40.0, 75.0), 1.0, 0).update(Pt(80.0, 120.0), 100).vertices!!
        assertTrue(s.contains(Pt.ZERO)); assertTrue(s.contains(Pt(100.0, 0.0))); assertTrue(s.contains(Pt(80.0, 120.0)))
    }
    @Test fun triangleCapturesIsoscelesThenEquilateral() {
        val d = HeldShapeDrag(tri, Pt(40.0, 75.0), 1.0, 0)
        val iso = d.update(Pt(51.0, 120.0), 1000).vertices!!.last()
        assertEquals(50.0, iso.x, 1e-7)
        val equi = d.update(Pt(51.0, 88.0), 2000).vertices!!.last()
        same(Pt(50.0, sqrt(3.0) * 50), equi)
    }
    @Test fun triangleSidePreservesApexAndBaseLength() {
        val s = HeldShapeDrag(tri, Pt(50.0, 0.0), 1.0, 0).update(Pt(80.0, -40.0), 100).vertices!!
        same(Pt(40.0, 75.0), s.last()); assertEquals(100.0, s[0].distanceTo(s[1]), 1e-7)
        same(Pt(80.0, -40.0), (s[0] + s[1]) / 2.0)
    }
    @Test fun degenerateRadiusRemainsFinite() {
        val s = HeldShapeDrag(ellipse(100.0, 50.0), Pt(100.0, 0.0), 1.0, 0).update(Pt.ZERO, 100)
        assertTrue(s.start.x.isFinite()); assertTrue(s.end.y.isFinite()); assertTrue(s.end.x > s.start.x)
    }
    @Test fun triangleSideCanCaptureEquilateral() {
        val d = HeldShapeDrag(tri, Pt(50.0, 0.0), 1.0, 0)
        val s = d.update(Pt(41.0, -12.0), 1000).vertices!!
        same(Pt(40.0, 75.0), s.last())
        assertEquals(s[0].distanceTo(s[1]), s[0].distanceTo(s[2]), 1e-7)
        assertEquals(s[0].distanceTo(s[1]), s[1].distanceTo(s[2]), 1e-7)
    }

    @Test fun finalPolygonStyleAndGeometrySurviveSaveAndUndoRedo() {
        val fitted = HeldShapeDrag(rect(), Pt.ZERO, 1.0, 0).update(Pt(-50.0, -20.0), 100)
        val color = com.xnotes.core.model.Rgba(80, 40, 120)
        val item = fitted.toShape(color, 4.5, color.withAlpha(60), true, .7, true, 12.0, 5.0)
        val page = com.xnotes.core.model.Page(500.0, 700.0)
        val doc = com.xnotes.core.model.Document(pages = mutableListOf(page))
        page.items.add(item)
        val history = com.xnotes.core.history.History()
        history.push(com.xnotes.core.history.AddItem(page, item))
        history.undo(); assertTrue(page.items.isEmpty())
        history.redo(); assertSame(item, page.items.single())
        val codec = com.xnotes.format.DocumentCodec(com.xnotes.core.FakeImageCodec(), com.xnotes.core.FakeTextMeasurer())
        val out = java.io.ByteArrayOutputStream()
        codec.write(doc, out)
        val dir = java.nio.file.Files.createTempDirectory("held-shape").toFile()
        try {
            val restored = codec.read(java.io.ByteArrayInputStream(out.toByteArray()), dir).pages[0].items.single() as com.xnotes.core.model.ShapeItem
            same(item.start, restored.start); same(item.end, restored.end)
            // Reading deliberately unbakes axis-aligned polygon rectangles back to a box kind.
            val corners = restored.vertices() ?: restored.localGeometry().corners.map(restored::toPage)
            assertEquals(4, corners.size)
            for (p in item.vertices()!!) assertTrue(corners.any { it.distanceTo(p) < 1e-7 })
            assertEquals(color, restored.strokeRgba); assertEquals(4.5, restored.strokeWidth, 0.0)
            assertEquals(item.fillRgba, restored.fillRgba)
            assertTrue(restored.neon); assertTrue(restored.dashed)
            assertEquals(.7, restored.neonStrength, 0.0)
            assertEquals(12.0, restored.dashLength, 0.0); assertEquals(5.0, restored.dashGap, 0.0)
        } finally { dir.deleteRecursively() }
    }

}
