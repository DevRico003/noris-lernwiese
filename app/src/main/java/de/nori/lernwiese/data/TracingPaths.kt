package de.nori.lernwiese.data

import de.nori.lernwiese.model.NormPoint
import de.nori.lernwiese.model.TraceItem
import de.nori.lernwiese.model.TracePack
import de.nori.lernwiese.model.TraceStroke
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private fun p(x: Float, y: Float) = NormPoint(x, y)

private fun line(x1: Float, y1: Float, x2: Float, y2: Float, n: Int = 22): List<NormPoint> =
    List(n + 1) { i ->
        val t = i.toFloat() / n
        p(x1 + (x2 - x1) * t, y1 + (y2 - y1) * t)
    }

private fun arc(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    startDeg: Float,
    sweepDeg: Float,
    n: Int = 56
): List<NormPoint> = List(n + 1) { i ->
    val a = Math.toRadians((startDeg + sweepDeg * i / n).toDouble())
    p(cx + rx * cos(a).toFloat(), cy + ry * sin(a).toFloat())
}

private fun catmullRom(points: List<NormPoint>, perSegment: Int = 12): List<NormPoint> {
    if (points.size < 2) return points
    val out = mutableListOf<NormPoint>()
    for (i in 0 until points.size - 1) {
        val p0 = points[max(0, i - 1)]
        val p1 = points[i]
        val p2 = points[i + 1]
        val p3 = points[min(points.size - 1, i + 2)]
        for (j in 0 until perSegment) {
            val t = j.toFloat() / perSegment
            val t2 = t * t
            val t3 = t2 * t
            val x = 0.5f * ((2f * p1.x) + (-p0.x + p2.x) * t +
                (2f * p0.x - 5f * p1.x + 4f * p2.x - p3.x) * t2 +
                (-p0.x + 3f * p1.x - 3f * p2.x + p3.x) * t3)
            val y = 0.5f * ((2f * p1.y) + (-p0.y + p2.y) * t +
                (2f * p0.y - 5f * p1.y + 4f * p2.y - p3.y) * t2 +
                (-p0.y + 3f * p1.y - 3f * p2.y + p3.y) * t3)
            out += p(x, y)
        }
    }
    out += points.last()
    return out
}

private fun strokePoints(points: List<NormPoint>): TraceStroke = TraceStroke(points)

private fun straight(x1: Float, y1: Float, x2: Float, y2: Float): TraceStroke =
    strokePoints(line(x1, y1, x2, y2))

private fun curved(vararg coordinates: Float): TraceStroke {
    require(coordinates.size % 2 == 0) { "curved() needs x/y pairs" }
    val points = coordinates.toList().chunked(2).map { p(it[0], it[1]) }
    return strokePoints(catmullRom(points))
}

private fun ellipse(cx: Float, cy: Float, rx: Float, ry: Float): TraceStroke =
    strokePoints(arc(cx, cy, rx, ry, -90f, 360f, 64))

private fun item(id: String, label: String, vararg strokes: TraceStroke) =
    TraceItem(id = id, label = label, strokes = strokes.toList())

// Uppercase print letters with a deliberately simple, school-friendly stroke order.
private val letters: List<TraceItem> = listOf(
    item(
        "A", "A",
        straight(0.50f, 0.12f, 0.22f, 0.88f),
        straight(0.50f, 0.12f, 0.78f, 0.88f),
        straight(0.32f, 0.63f, 0.68f, 0.63f)
    ),
    item(
        "E", "E",
        straight(0.30f, 0.12f, 0.30f, 0.88f),
        straight(0.30f, 0.12f, 0.75f, 0.12f),
        straight(0.30f, 0.50f, 0.66f, 0.50f),
        straight(0.30f, 0.88f, 0.75f, 0.88f)
    ),
    item(
        "H", "H",
        straight(0.30f, 0.12f, 0.30f, 0.88f),
        straight(0.70f, 0.12f, 0.70f, 0.88f),
        straight(0.30f, 0.50f, 0.70f, 0.50f)
    ),
    item(
        "I", "I",
        straight(0.32f, 0.12f, 0.68f, 0.12f),
        straight(0.50f, 0.12f, 0.50f, 0.88f),
        straight(0.32f, 0.88f, 0.68f, 0.88f)
    ),
    item(
        "L", "L",
        straight(0.32f, 0.12f, 0.32f, 0.88f),
        straight(0.32f, 0.88f, 0.75f, 0.88f)
    ),
    item(
        "M", "M",
        straight(0.25f, 0.88f, 0.25f, 0.12f),
        straight(0.25f, 0.12f, 0.50f, 0.55f),
        straight(0.50f, 0.55f, 0.75f, 0.12f),
        straight(0.75f, 0.12f, 0.75f, 0.88f)
    ),
    item(
        "N", "N",
        straight(0.28f, 0.12f, 0.28f, 0.88f),
        straight(0.28f, 0.12f, 0.72f, 0.88f),
        straight(0.72f, 0.88f, 0.72f, 0.12f)
    ),
    item("O", "O", ellipse(0.50f, 0.50f, 0.27f, 0.38f)),
    item(
        "R", "R",
        straight(0.30f, 0.12f, 0.30f, 0.88f),
        curved(0.30f, 0.12f, 0.55f, 0.12f, 0.68f, 0.22f, 0.68f, 0.38f, 0.55f, 0.48f, 0.30f, 0.48f),
        straight(0.45f, 0.48f, 0.75f, 0.88f)
    ),
    item(
        "S", "S",
        curved(0.68f, 0.18f, 0.45f, 0.12f, 0.28f, 0.25f, 0.38f, 0.43f, 0.62f, 0.55f, 0.68f, 0.72f, 0.50f, 0.88f, 0.28f, 0.82f)
    ),
    item(
        "T", "T",
        straight(0.25f, 0.12f, 0.75f, 0.12f),
        straight(0.50f, 0.12f, 0.50f, 0.88f)
    ),
    item(
        "U", "U",
        curved(0.30f, 0.12f, 0.30f, 0.52f, 0.38f, 0.78f, 0.50f, 0.88f, 0.62f, 0.78f, 0.70f, 0.52f, 0.70f, 0.12f)
    ),
    item(
        "B", "B",
        straight(0.30f, 0.12f, 0.30f, 0.88f),
        curved(0.30f, 0.12f, 0.55f, 0.12f, 0.70f, 0.22f, 0.68f, 0.38f, 0.55f, 0.48f, 0.30f, 0.48f),
        curved(0.30f, 0.48f, 0.60f, 0.48f, 0.75f, 0.60f, 0.70f, 0.78f, 0.55f, 0.88f, 0.30f, 0.88f)
    ),
    item(
        "C", "C",
        curved(0.72f, 0.22f, 0.55f, 0.12f, 0.35f, 0.18f, 0.25f, 0.35f, 0.28f, 0.60f, 0.42f, 0.82f, 0.62f, 0.88f, 0.72f, 0.78f)
    ),
    item(
        "D", "D",
        straight(0.30f, 0.12f, 0.30f, 0.88f),
        curved(0.30f, 0.12f, 0.55f, 0.14f, 0.75f, 0.35f, 0.75f, 0.65f, 0.55f, 0.86f, 0.30f, 0.88f)
    ),
    item(
        "F", "F",
        straight(0.30f, 0.12f, 0.30f, 0.88f),
        straight(0.30f, 0.12f, 0.75f, 0.12f),
        straight(0.30f, 0.50f, 0.65f, 0.50f)
    ),
    item(
        "G", "G",
        curved(0.72f, 0.22f, 0.55f, 0.12f, 0.33f, 0.20f, 0.26f, 0.45f, 0.35f, 0.75f, 0.55f, 0.88f, 0.74f, 0.78f, 0.74f, 0.56f, 0.54f, 0.56f)
    ),
    item(
        "J", "J",
        curved(0.65f, 0.12f, 0.65f, 0.50f, 0.65f, 0.72f, 0.55f, 0.86f, 0.35f, 0.84f, 0.25f, 0.72f)
    ),
    item(
        "K", "K",
        straight(0.30f, 0.12f, 0.30f, 0.88f),
        straight(0.72f, 0.12f, 0.30f, 0.52f),
        straight(0.45f, 0.48f, 0.75f, 0.88f)
    ),
    item(
        "P", "P",
        straight(0.30f, 0.12f, 0.30f, 0.88f),
        curved(0.30f, 0.12f, 0.60f, 0.12f, 0.74f, 0.24f, 0.72f, 0.42f, 0.55f, 0.52f, 0.30f, 0.52f)
    ),
    item(
        "Q", "Q",
        ellipse(0.50f, 0.50f, 0.27f, 0.38f),
        straight(0.58f, 0.68f, 0.82f, 0.92f)
    ),
    item(
        "V", "V",
        straight(0.25f, 0.12f, 0.50f, 0.88f),
        straight(0.50f, 0.88f, 0.75f, 0.12f)
    ),
    item(
        "W", "W",
        straight(0.18f, 0.12f, 0.35f, 0.88f),
        straight(0.35f, 0.88f, 0.50f, 0.35f),
        straight(0.50f, 0.35f, 0.65f, 0.88f),
        straight(0.65f, 0.88f, 0.82f, 0.12f)
    ),
    item(
        "X", "X",
        straight(0.25f, 0.12f, 0.75f, 0.88f),
        straight(0.75f, 0.12f, 0.25f, 0.88f)
    ),
    item(
        "Y", "Y",
        straight(0.25f, 0.12f, 0.50f, 0.50f),
        straight(0.75f, 0.12f, 0.50f, 0.50f),
        straight(0.50f, 0.50f, 0.50f, 0.88f)
    ),
    item(
        "Z", "Z",
        straight(0.25f, 0.12f, 0.75f, 0.12f),
        straight(0.75f, 0.12f, 0.25f, 0.88f),
        straight(0.25f, 0.88f, 0.75f, 0.88f)
    )
)

private val numbers: List<TraceItem> = listOf(
    item("0", "0", ellipse(0.50f, 0.50f, 0.27f, 0.38f)),
    item(
        "1", "1",
        straight(0.32f, 0.28f, 0.50f, 0.12f),
        straight(0.50f, 0.12f, 0.50f, 0.88f)
    ),
    item(
        "2", "2",
        curved(0.30f, 0.28f, 0.42f, 0.12f, 0.65f, 0.15f, 0.72f, 0.34f, 0.55f, 0.55f, 0.30f, 0.88f, 0.72f, 0.88f)
    ),
    item(
        "3", "3",
        curved(0.30f, 0.20f, 0.50f, 0.12f, 0.70f, 0.22f, 0.62f, 0.40f, 0.45f, 0.48f, 0.65f, 0.55f, 0.72f, 0.72f, 0.52f, 0.88f, 0.28f, 0.82f)
    ),
    item(
        "4", "4",
        straight(0.62f, 0.12f, 0.25f, 0.60f),
        straight(0.25f, 0.60f, 0.78f, 0.60f),
        straight(0.62f, 0.12f, 0.62f, 0.88f)
    ),
    item(
        "5", "5",
        straight(0.35f, 0.12f, 0.70f, 0.12f),
        straight(0.35f, 0.12f, 0.35f, 0.45f),
        curved(0.35f, 0.45f, 0.55f, 0.42f, 0.70f, 0.55f, 0.65f, 0.75f, 0.45f, 0.88f, 0.28f, 0.80f)
    ),
    item(
        "6", "6",
        curved(0.68f, 0.15f, 0.40f, 0.25f, 0.28f, 0.55f, 0.40f, 0.82f, 0.62f, 0.85f, 0.72f, 0.68f, 0.60f, 0.52f, 0.38f, 0.55f)
    ),
    item(
        "7", "7",
        straight(0.28f, 0.15f, 0.72f, 0.15f),
        straight(0.72f, 0.15f, 0.42f, 0.88f)
    ),
    item(
        "8", "8",
        ellipse(0.50f, 0.30f, 0.18f, 0.18f),
        ellipse(0.50f, 0.66f, 0.23f, 0.22f)
    ),
    item(
        "9", "9",
        ellipse(0.50f, 0.32f, 0.18f, 0.18f),
        straight(0.68f, 0.32f, 0.62f, 0.88f)
    )
)

private val prewriting: List<TraceItem> = listOf(
    item("vertical", "Senkrecht", straight(0.50f, 0.12f, 0.50f, 0.88f)),
    item("horizontal", "Waagerecht", straight(0.15f, 0.50f, 0.85f, 0.50f)),
    item("bow", "Bogen", strokePoints(arc(0.50f, 0.68f, 0.28f, 0.28f, -180f, 180f, 56))),
    item("circle", "Kreis", ellipse(0.50f, 0.50f, 0.28f, 0.28f)),
    item(
        "wave", "Welle",
        curved(0.12f, 0.55f, 0.25f, 0.30f, 0.40f, 0.55f, 0.55f, 0.78f, 0.70f, 0.55f, 0.88f, 0.30f)
    ),
    item(
        "zigzag", "Zickzack",
        strokePoints(listOf(p(0.15f, 0.75f), p(0.35f, 0.25f), p(0.55f, 0.75f), p(0.75f, 0.25f), p(0.85f, 0.55f)))
    )
)

private fun findLetter(id: String): TraceItem = letters.first { it.id == id }

private val name: List<TraceItem> = listOf("N", "O", "R", "I").map { id ->
    val base = findLetter(id)
    TraceItem(id = "name_$id", label = id, strokes = base.strokes)
}

val tracePacks: List<TracePack> = listOf(
    TracePack(
        id = "writing_strokes",
        skillId = "writing.strokes",
        title = "Grundstriche",
        subtitle = "Linien, Bögen und Schwünge",
        audioKey = "trace_question",
        itemNoun = "Strich",
        items = prewriting
    ),
    TracePack(
        id = "writing_letters",
        skillId = "writing.letters",
        title = "Buchstaben",
        subtitle = "Große Druckbuchstaben nachspuren",
        audioKey = "trace_question",
        itemNoun = "Buchstabe",
        items = letters.sortedBy { it.label }
    ),
    TracePack(
        id = "writing_numbers",
        skillId = "writing.numbers",
        title = "Zahlen",
        subtitle = "Zahlen von 0 bis 9 nachspuren",
        audioKey = "trace_question",
        itemNoun = "Zahl",
        items = numbers
    ),
    TracePack(
        id = "writing_name",
        skillId = "writing.name",
        title = "Mein Name",
        subtitle = "Nori – Strich für Strich",
        audioKey = "trace_name",
        itemNoun = "Buchstabe",
        items = name,
        isName = true
    )
)
