package de.nori.lernwiese.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import de.nori.lernwiese.model.AreaId
import de.nori.lernwiese.model.NormPoint
import de.nori.lernwiese.model.TraceItem
import de.nori.lernwiese.model.TraceStroke
import kotlin.math.hypot
import kotlin.math.min

@Composable
fun TraceBoard(
    item: TraceItem,
    userStrokes: List<List<NormPoint>>,
    activeStrokeIndex: Int,
    demoProgress: Float,
    demoAlpha: Float,
    area: AreaId,
    enabled: Boolean,
    onStrokeFinished: (List<NormPoint>) -> Unit,
    modifier: Modifier = Modifier
) {
    val latestCallback by rememberUpdatedState(onStrokeFinished)
    val latestEnabled by rememberUpdatedState(enabled)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(36.dp))
            .background(NoriColors.Paper)
            .border(2.dp, areaColor(area).copy(alpha = 0.35f), RoundedCornerShape(36.dp))
            .pointerInput(item.id, enabled) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val points = mutableListOf(down.position)
                    val pointerId = down.id
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if (!change.pressed) break
                        change.historical.forEach { points += it.position }
                        points += change.position
                        change.consume()
                    }
                    if (latestEnabled && points.size > 1 && size.width > 0 && size.height > 0) {
                        val normalized = points.map {
                            NormPoint(
                                (it.x / size.width).coerceIn(0f, 1f),
                                (it.y / size.height).coerceIn(0f, 1f)
                            )
                        }
                        latestCallback(normalized)
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val inset = min(size.width, size.height) * 0.055f
            val extent = min(size.width, size.height) - inset * 2f
            fun toPx(point: NormPoint) = Offset(
                inset + point.x * extent,
                inset + point.y * extent
            )

            fun buildPath(points: List<NormPoint>): Path {
                val path = Path()
                points.forEachIndexed { index, point ->
                    val px = toPx(point)
                    if (index == 0) path.moveTo(px.x, px.y) else path.lineTo(px.x, px.y)
                }
                return path
            }

            val guideWidth = extent * 0.085f
            item.strokes.forEachIndexed { index, stroke ->
                val path = buildPath(stroke.points)
                val active = index == activeStrokeIndex
                val completed = index < activeStrokeIndex
                val guideAlpha = when {
                    active -> 0.45f
                    completed -> 0.25f
                    else -> 0.18f
                }
                drawPath(
                    path = path,
                    color = areaColor(area).copy(alpha = guideAlpha),
                    style = Stroke(width = guideWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                if (active) {
                    drawPath(
                        path = path,
                        color = NoriColors.Paper.copy(alpha = 0.86f),
                        style = Stroke(
                            width = guideWidth * 0.36f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }

            userStrokes.forEach { stroke ->
                val path = buildPath(stroke)
                drawPath(
                    path = path,
                    color = NoriColors.Ink.copy(alpha = 0.90f),
                    style = Stroke(
                        width = extent * 0.055f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            val activePoints = item.strokes.getOrNull(activeStrokeIndex)?.points
            if (activePoints != null && demoAlpha > 0f && demoProgress > 0f) {
                val demoPoints = partialStroke(activePoints, demoProgress)
                if (demoPoints.size >= 2) {
                    val demoPath = buildPath(demoPoints)
                    drawPath(
                        path = demoPath,
                        color = NoriColors.Sky.copy(alpha = 0.90f * demoAlpha),
                        style = Stroke(
                            width = guideWidth * 0.55f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                    val tip = toPx(demoPoints.last())
                    drawCircle(
                        color = NoriColors.Sky.copy(alpha = 0.18f * demoAlpha),
                        radius = extent * 0.055f,
                        center = tip
                    )
                    drawCircle(
                        color = NoriColors.Sky.copy(alpha = 0.95f * demoAlpha),
                        radius = extent * 0.022f,
                        center = tip
                    )
                }
            }

            val activeStart = item.strokes.getOrNull(activeStrokeIndex)?.points?.firstOrNull()
            if (activeStart != null) {
                val center = toPx(activeStart)
                drawCircle(
                    color = areaColor(area).copy(alpha = 0.20f),
                    radius = extent * 0.060f,
                    center = center
                )
                drawCircle(
                    color = areaColor(area),
                    radius = extent * 0.032f,
                    center = center
                )
                drawCircle(
                    color = NoriColors.Paper,
                    radius = extent * 0.010f,
                    center = center
                )
            }
        }
    }
}

private fun partialStroke(points: List<NormPoint>, fraction: Float): List<NormPoint> {
    if (points.isEmpty()) return emptyList()
    if (fraction <= 0f) return listOf(points.first())
    if (fraction >= 1f) return points
    val total = points.zipWithNext().sumOf { (a, b) ->
        hypot((a.x - b.x).toDouble(), (a.y - b.y).toDouble())
    }.toFloat()
    if (total <= 0f) return points
    val target = total * fraction
    val out = mutableListOf(points.first())
    var travelled = 0f
    for (index in 1 until points.size) {
        val a = points[index - 1]
        val b = points[index]
        val segment = hypot((a.x - b.x).toDouble(), (a.y - b.y).toDouble()).toFloat()
        if (segment <= 0f) continue
        if (travelled + segment >= target) {
            val t = ((target - travelled) / segment).coerceIn(0f, 1f)
            out += NormPoint(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
            return out
        }
        travelled += segment
        out += b
    }
    return out
}
