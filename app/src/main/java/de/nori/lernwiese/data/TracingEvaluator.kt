package de.nori.lernwiese.data

import de.nori.lernwiese.model.NormPoint
import de.nori.lernwiese.model.TraceResult
import de.nori.lernwiese.model.TraceStroke
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * A forgiving, deterministic comparison for finger tracing.
 * It is not handwriting recognition. It only asks: did the finger roughly cover the guided path,
 * without rewarding random scribbles? The child never sees a score.
 */
object TracingEvaluator {
    private const val SAMPLE_COUNT = 64

    fun evaluate(
        userStrokes: List<List<NormPoint>>,
        idealStrokes: List<TraceStroke>,
        tolerance: Float = 0.14f
    ): TraceResult {
        val cleanedUser = userStrokes
            .map { simplify(it) }
            .filter { it.size >= 2 && pathLength(it) > 0.025f }
        if (cleanedUser.isEmpty() || idealStrokes.isEmpty()) {
            return TraceResult(0f, 0f, 0f, false)
        }

        val ideal = idealStrokes.map { resample(it.points, SAMPLE_COUNT) }
        val user = cleanedUser.map { resample(it, SAMPLE_COUNT) }
        val allUser = user.flatten()
        val allIdeal = ideal.flatten()

        val idealCoverage = ideal.map { stroke ->
            stroke.count { point -> allUser.any { distance(point, it) <= tolerance } }.toFloat() / stroke.size
        }.average().toFloat()

        val userCoverage = allUser.count { point ->
            allIdeal.any { distance(point, it) <= tolerance }
        }.toFloat() / allUser.size

        val idealLength = ideal.sumOf { pathLength(it).toDouble() }.toFloat().coerceAtLeast(0.001f)
        val userLength = user.sumOf { pathLength(it).toDouble() }.toFloat()
        val lengthRatio = (userLength / idealLength).coerceIn(0f, 1.5f)

        val score = 0.65f * idealCoverage + 0.35f * userCoverage
        val enoughTrail = lengthRatio >= 0.30f
        val success = score >= 0.68f && idealCoverage >= 0.60f && enoughTrail

        return TraceResult(
            score = score,
            idealCoverage = idealCoverage,
            userCoverage = userCoverage,
            success = success
        )
    }

    private fun simplify(points: List<NormPoint>): List<NormPoint> {
        if (points.size <= 2) return points
        val out = mutableListOf(points.first())
        for (point in points.drop(1)) {
            if (distance(point, out.last()) >= 0.008f) out += point
        }
        if (out.last() != points.last()) out += points.last()
        return out
    }

    private fun resample(points: List<NormPoint>, count: Int): List<NormPoint> {
        if (points.size < 2) return List(count) { points.firstOrNull() ?: NormPoint(0f, 0f) }
        val total = pathLength(points).coerceAtLeast(0.0001f)
        val cumulative = FloatArray(points.size)
        for (i in 1 until points.size) {
            cumulative[i] = cumulative[i - 1] + distance(points[i - 1], points[i])
        }
        val out = ArrayList<NormPoint>(count)
        var segment = 1
        for (i in 0 until count) {
            val target = total * i / (count - 1)
            while (segment < points.size - 1 && cumulative[segment] < target) segment++
            val a = points[segment - 1]
            val b = points[segment]
            val span = (cumulative[segment] - cumulative[segment - 1]).coerceAtLeast(0.0001f)
            val t = ((target - cumulative[segment - 1]) / span).coerceIn(0f, 1f)
            out += NormPoint(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
        }
        return out
    }

    private fun pathLength(points: List<NormPoint>): Float {
        var length = 0f
        for (i in 1 until points.size) length += distance(points[i - 1], points[i])
        return length
    }

    private fun distance(a: NormPoint, b: NormPoint): Float =
        hypot((a.x - b.x).toDouble(), (a.y - b.y).toDouble()).toFloat()
}
