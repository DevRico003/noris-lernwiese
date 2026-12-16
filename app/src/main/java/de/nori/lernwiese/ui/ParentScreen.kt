package de.nori.lernwiese.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.nori.lernwiese.data.AttemptEntity
import de.nori.lernwiese.data.ReportExporter
import de.nori.lernwiese.data.learningAreas
import de.nori.lernwiese.data.skills
import de.nori.lernwiese.model.LearningArea
import de.nori.lernwiese.model.SkillState
import de.nori.lernwiese.model.SkillSummary
import de.nori.lernwiese.model.summarizeAll
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ParentScreen(
    attempts: List<AttemptEntity>,
    viewModel: AppViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val summaries = remember(attempts) { summarizeAll(skills, attempts) }
    val mastered = summaries.count { it.state == SkillState.MASTERED }
    val practicing = summaries.count { it.state == SkillState.PRACTICING }
    val fresh = summaries.count { it.state == SkillState.NEW }
    val next = summaries.firstOrNull { it.state != SkillState.MASTERED }

    var showDelete by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NoriColors.Cream)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        TopBar(
            title = "Für Erwachsene",
            subtitle = "Noris Lernstand · alles bleibt auf diesem Tablet",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(top = 14.dp),
            contentPadding = PaddingValues(bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryTile("Sicher", mastered, NoriColors.SuccessSoft, NoriColors.Success, Modifier.weight(1f))
                    SummaryTile("In Übung", practicing, NoriColors.YellowSoft, NoriColors.Ink, Modifier.weight(1f))
                    SummaryTile("Neu", fresh, NoriColors.CreamDark, NoriColors.InkSoft, Modifier.weight(1f))
                }
            }
            item {
                NextStepsCard(next)
            }
            item {
                SectionLabel(text = "Bereiche")
            }
            items(learningAreas, key = { it.id.name }) { area ->
                ParentAreaCard(
                    area = area,
                    summaries = summaries.filter { it.skill.area == area.id }
                )
            }
            item {
                SectionLabel(text = "Nutzung & Einstellungen")
            }
            item {
                UsageSettingsCard(
                    attempts = attempts,
                    viewModel = viewModel
                )
            }
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = NoriColors.Paper,
                    border = BorderStroke(1.5.dp, NoriColors.CreamDark)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PrimaryButton(
                            text = "Bericht als PDF teilen",
                            onClick = {
                                val file = ReportExporter.writePdf(context, attempts)
                                ReportExporter.share(context, file, "application/pdf")
                            }
                        )
                        PrimaryButton(
                            text = "Bericht als JSON teilen",
                            onClick = {
                                val file = ReportExporter.writeJson(context, attempts)
                                ReportExporter.share(context, file, "application/json")
                            },
                            containerColor = NoriColors.CreamDark,
                            contentColor = NoriColors.Ink
                        )
                        PrimaryButton(
                            text = "Eltern-PIN ändern",
                            onClick = { showPinDialog = true },
                            containerColor = NoriColors.SkySoft,
                            contentColor = NoriColors.Ink
                        )
                        PrimaryButton(
                            text = "Alles löschen",
                            onClick = { showDelete = true },
                            containerColor = NoriColors.CoralSoft,
                            contentColor = NoriColors.Ink
                        )
                    }
                }
            }
            item {
                Text(
                    text = "Die App beobachtet nur, was im Spiel passiert. Sie erkennt keine Hör-, Sprach-, Seh- oder Entwicklungsstörung und ersetzt keine Beratung. Für Entwicklung, Sprache, Motorik oder Schulreife sind Kita, Schule und Kinderarzt zuständig.",
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NoriColors.InkSoft,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Lernstand löschen?") },
            text = { Text("Alle bisherigen Übungen und Beobachtungen werden vom Tablet gelöscht. Die Einstellungen und die PIN bleiben erhalten. Das lässt sich nicht rückgängig machen.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearLearningData()
                    showDelete = false
                }) { Text("Löschen") }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) { Text("Abbrechen") }
            }
        )
    }

    if (showPinDialog) {
        PinChangeDialog(
            onDismiss = { showPinDialog = false },
            onSave = { newPin ->
                viewModel.changeParentPin(newPin)
                showPinDialog = false
            }
        )
    }
}

@Composable
private fun SummaryTile(
    label: String,
    value: Int,
    background: Color,
    foreground: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = background
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.headlineLarge,
                color = foreground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = foreground,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun NextStepsCard(next: SkillSummary?) {
    SoftCard(
        modifier = Modifier.fillMaxWidth(),
        color = NoriColors.YellowSoft,
        borderColor = NoriColors.Yellow.copy(alpha = 0.5f)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "NÄCHSTE SCHRITTE",
                style = MaterialTheme.typography.labelMedium,
                color = NoriColors.InkSoft,
                letterSpacing = 1.sp
            )
            if (next != null) {
                Text(
                    text = "In der App: ${next.skill.title}",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Im Alltag: ${next.skill.offlineIdea}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = NoriColors.InkSoft
                )
            } else {
                Text(
                    text = "Alles sicher – schau, was Nori draußen ausprobiert.",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
    }
}

@Composable
private fun ParentAreaCard(area: LearningArea, summaries: List<SkillSummary>) {
    SoftCard(
        modifier = Modifier.fillMaxWidth(),
        color = NoriColors.Paper,
        borderColor = areaColor(area.id).copy(alpha = 0.28f)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = areaSoftColor(area.id)
                ) {
                    AreaIcon(
                        area = area.id,
                        modifier = Modifier.padding(10.dp).size(26.dp),
                        tint = if (area.id == de.nori.lernwiese.model.AreaId.NUMBERS) NoriColors.Ink else areaColor(area.id)
                    )
                }
                Text(text = area.title, style = MaterialTheme.typography.headlineMedium)
            }
            summaries.forEach { summary ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = summary.skill.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = when {
                                summary.attempts == 0 -> "Noch nicht geübt"
                                else -> "${summary.attempts} ${if (summary.attempts == 1) "Versuch" else "Versuche"} · ${summary.correct} ohne Hilfe"
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    SkillStateChip(summary.state)
                }
            }
        }
    }
}

@Composable
private fun UsageSettingsCard(attempts: List<AttemptEntity>, viewModel: AppViewModel) {
    val last = attempts.maxOfOrNull { it.timestamp }
    val lastText = last?.let {
        SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.GERMANY).format(Date(it))
    } ?: "noch keine"
    SoftCard(
        modifier = Modifier.fillMaxWidth(),
        color = NoriColors.Paper,
        borderColor = NoriColors.CreamDark
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Übungen insgesamt", style = MaterialTheme.typography.bodyLarge)
                Text(text = attempts.size.toString(), style = MaterialTheme.typography.titleLarge)
            }
            Text(
                text = "Zuletzt: $lastText",
                style = MaterialTheme.typography.bodyMedium,
                color = NoriColors.InkSoft
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Optionales Zeitlimit", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (viewModel.timeLimitEnabled) "Nach Ablauf erscheint ein Pausenbildschirm. Nur Erwachsene können weiter." else "Standard: aus. Nori kann selbst aufhören.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Switch(
                    checked = viewModel.timeLimitEnabled,
                    onCheckedChange = { viewModel.updateTimeLimitEnabled(it) }
                )
            }
            if (viewModel.timeLimitEnabled) {
                Text(
                    text = "Zeitlimit: ${viewModel.timeLimitMinutes} Minuten",
                    style = MaterialTheme.typography.titleMedium
                )
                Slider(
                    value = viewModel.timeLimitMinutes.toFloat(),
                    onValueChange = { viewModel.updateTimeLimitMinutes(it.roundToInt()) },
                    valueRange = 5f..30f,
                    steps = 4
                )
            }
        }
    }
}

@Composable
private fun PinChangeDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Neue Eltern-PIN") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Vier Ziffern. Nori sollte sie nicht kennen.")
                OutlinedTextField(
                    value = pin,
                    onValueChange = { value ->
                        if (value.length <= 4 && value.all { it.isDigit() }) pin = value
                    },
                    label = { Text("Neue PIN") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(pin) },
                enabled = pin.length == 4
            ) { Text("Speichern") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Abbrechen") }
        }
    )
}
