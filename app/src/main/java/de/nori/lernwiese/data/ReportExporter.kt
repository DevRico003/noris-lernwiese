package de.nori.lernwiese.data

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import de.nori.lernwiese.model.SkillState
import de.nori.lernwiese.model.summarizeAll
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {
    private fun exportDir(context: Context): File = File(context.cacheDir, "exports").apply { mkdirs() }

    fun writeJson(context: Context, attempts: List<AttemptEntity>): File {
        val summaries = summarizeAll(skills, attempts)
        val root = JSONObject()
        root.put("app", "Noris Lernwiese")
        root.put("child", "Nori")
        root.put("generatedAt", SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.GERMANY).format(Date()))
        root.put("note", "Beobachtungen aus dem Spiel, keine Diagnose und keine Schulreife-Aussage.")
        val skillArray = JSONArray()
        summaries.forEach { summary ->
            skillArray.put(JSONObject().apply {
                put("id", summary.skill.id)
                put("title", summary.skill.title)
                put("area", summary.skill.area.name)
                put("state", summary.state.name)
                put("attempts", summary.attempts)
                put("firstTryCorrect", summary.correct)
                put("days", summary.distinctDays)
                put("offlineIdea", summary.skill.offlineIdea)
            })
        }
        root.put("skills", skillArray)
        val attemptArray = JSONArray()
        attempts.takeLast(500).forEach { attempt ->
            attemptArray.put(JSONObject().apply {
                put("skillId", attempt.skillId)
                put("activityId", attempt.activityId)
                put("roundId", attempt.roundId)
                put("timestamp", attempt.timestamp)
                put("correctFirstTry", attempt.correctFirstTry)
                put("usedHint", attempt.usedHint)
            })
        }
        root.put("recentAttempts", attemptArray)
        val file = File(exportDir(context), "noris-lernstand.json")
        file.writeText(root.toString(2), Charsets.UTF_8)
        return file
    }

    fun writePdf(context: Context, attempts: List<AttemptEntity>): File {
        val summaries = summarizeAll(skills, attempts)
        val file = File(exportDir(context), "noris-lernstand.pdf")
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        val ink = Paint().apply { color = android.graphics.Color.rgb(36, 52, 61); isAntiAlias = true }
        val muted = Paint().apply { color = android.graphics.Color.rgb(86, 100, 107); textSize = 11f; isAntiAlias = true }
        val title = Paint().apply {
            color = android.graphics.Color.rgb(36, 52, 61)
            textSize = 24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val section = Paint().apply {
            color = android.graphics.Color.rgb(36, 52, 61)
            textSize = 14f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val body = Paint().apply { color = android.graphics.Color.rgb(36, 52, 61); textSize = 12f; isAntiAlias = true }
        var y = 56f
        canvas.drawText("Noris Lernwiese", 40f, y, title)
        y += 22f
        canvas.drawText("Lernbeobachtung · " + SimpleDateFormat("dd.MM.yyyy", Locale.GERMANY).format(Date()), 40f, y, muted)
        y += 28f
        canvas.drawText("Beobachtungen aus dem Spiel – keine Diagnose, keine Schulreife-Aussage.", 40f, y, muted)
        y += 26f
        val areas = listOf("Zahlen & Mengen", "Laute & Buchstaben", "Schreiben & Spuren", "Denken & Merken")
        areas.forEach { areaLabel ->
            canvas.drawText(areaLabel, 40f, y, section)
            y += 18f
            val areaSummaries = summaries.filter { areaName(it.skill.area.name) == areaLabel }
            areaSummaries.forEach { s ->
                val state = when (s.state) {
                    SkillState.MASTERED -> "Sicher"
                    SkillState.PRACTICING -> "In Übung"
                    SkillState.NEW -> "Neu"
                }
                val attemptsWord = if (s.attempts == 1) "Versuch" else "Versuche"
                canvas.drawText("• ${s.skill.title}: $state (${s.attempts} $attemptsWord, ${s.correct} ohne Hilfe)", 52f, y, body)
                y += 16f
            }
            y += 10f
        }
        y += 4f
        canvas.drawText("Nächste Alltagsidee", 40f, y, section)
        y += 18f
        val next = summaries.firstOrNull { it.state != SkillState.MASTERED } ?: summaries.firstOrNull()
        if (next != null) {
            canvas.drawText(next.skill.offlineIdea, 40f, y, body)
        }
        y += 26f
        canvas.drawText("Die App sieht nur, was im Spiel passiert. Für Entwicklung, Hören, Sprache,", 40f, y, muted)
        y += 14f
        canvas.drawText("Motorik oder Schulreife sind Kita, Schule und Kinderarzt zuständig.", 40f, y, muted)
        document.finishPage(page)
        file.outputStream().use { document.writeTo(it) }
        document.close()
        return file
    }

    private fun areaName(name: String): String = when (name) {
        "NUMBERS" -> "Zahlen & Mengen"
        "LETTERS" -> "Laute & Buchstaben"
        "WRITING" -> "Schreiben & Spuren"
        else -> "Denken & Merken"
    }

    fun share(context: Context, file: File, mime: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newUri(context.contentResolver, file.name, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Noris Lernstand teilen"))
    }
}
