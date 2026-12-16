package de.nori.lernwiese

import de.nori.lernwiese.data.TracingEvaluator
import de.nori.lernwiese.data.tracePacks
import de.nori.lernwiese.model.NormPoint
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TracingEvaluatorTest {
    private val letterA = tracePacks
        .first { it.id == "writing_letters" }
        .items
        .first { it.label == "A" }

    @Test
    fun perfectTraceIsAccepted() {
        val user = letterA.strokes.map { it.points }
        val result = TracingEvaluator.evaluate(user, letterA.strokes)
        assertTrue(result.success)
        assertTrue(result.idealCoverage > 0.99f)
    }

    @Test
    fun emptyTraceFails() {
        val result = TracingEvaluator.evaluate(emptyList(), letterA.strokes)
        assertFalse(result.success)
    }

    @Test
    fun partialLetterFails() {
        val user = listOf(letterA.strokes.first().points)
        val result = TracingEvaluator.evaluate(user, letterA.strokes)
        assertFalse(result.success)
    }

    @Test
    fun aSingleGuidedStrokeIsAcceptedOnItsOwn() {
        val first = letterA.strokes.first()
        val result = TracingEvaluator.evaluate(listOf(first.points), listOf(first))
        assertTrue(result.success)
    }

    @Test
    fun smallFingerJitterIsAccepted() {
        val user = letterA.strokes.map { stroke ->
            stroke.points.map { point ->
                NormPoint(
                    (point.x + 0.018f).coerceIn(0f, 1f),
                    (point.y - 0.014f).coerceIn(0f, 1f)
                )
            }
        }
        val result = TracingEvaluator.evaluate(user, letterA.strokes)
        assertTrue(result.success)
    }

    @Test
    fun distantScribbleFails() {
        val scribble = List(80) { index ->
            NormPoint(
                0.04f + (index % 8) * 0.035f,
                0.04f + (index / 8) * 0.06f
            )
        }
        val result = TracingEvaluator.evaluate(listOf(scribble), letterA.strokes)
        assertFalse(result.success)
    }
}
