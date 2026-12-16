package de.nori.lernwiese.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.nori.lernwiese.data.AudioController
import de.nori.lernwiese.data.AudioLibrary
import de.nori.lernwiese.data.TracingEvaluator
import de.nori.lernwiese.data.skillById
import de.nori.lernwiese.model.NormPoint
import de.nori.lernwiese.model.TracePack
import de.nori.lernwiese.model.TraceResult
import kotlinx.coroutines.delay
import kotlin.math.min

@Composable
fun TraceScreen(
    pack: TracePack,
    onBack: () -> Unit,
    onRecordAttempt: (skillId: String, activityId: String, roundId: String, correctFirstTry: Boolean, usedHint: Boolean) -> Unit,
    audio: AudioController
) {
    val area = skillById(pack.skillId).area

    var selectedIndex by remember(pack.id) { mutableIntStateOf(0) }
    var activeStrokeIndex by remember(pack.id, selectedIndex) { mutableIntStateOf(0) }
    var completedUserStrokes by remember(pack.id, selectedIndex) { mutableStateOf<List<List<NormPoint>>>(emptyList()) }
    var currentStrokes by remember(pack.id, selectedIndex) { mutableStateOf<List<List<NormPoint>>>(emptyList()) }
    var result by remember(pack.id, selectedIndex) { mutableStateOf<TraceResult?>(null) }
    var usedHelp by remember(pack.id, selectedIndex) { mutableStateOf(false) }
    var solved by remember(pack.id, selectedIndex) { mutableStateOf(false) }
    var recorded by remember(pack.id, selectedIndex) { mutableStateOf(false) }
    var completed by remember(pack.id) { mutableStateOf(false) }
    var demoRun by remember(pack.id, selectedIndex, activeStrokeIndex) { mutableIntStateOf(0) }
    var demoProgress by remember(pack.id, selectedIndex, activeStrokeIndex) { mutableFloatStateOf(0f) }
    var demoAlpha by remember(pack.id, selectedIndex, activeStrokeIndex) { mutableFloatStateOf(1f) }
    var demoPlaying by remember(pack.id, selectedIndex, activeStrokeIndex) { mutableStateOf(true) }

    val item = pack.items[selectedIndex]
    val isLastItem = selectedIndex == pack.items.lastIndex
    val itemAudioKey = AudioLibrary.traceKey(pack.id, item.id)

    LaunchedEffect(pack.id, selectedIndex, completed) {
        if (!completed) {
            delay(250)
            audio.play(AudioLibrary.idFor(itemAudioKey))
        }
    }
    LaunchedEffect(completed) {
        if (completed) audio.play(AudioLibrary.idFor(if (pack.isName) "name_done" else "activity_done"))
    }
    LaunchedEffect(pack.id, selectedIndex, activeStrokeIndex, demoRun, completed) {
        if (completed) {
            demoPlaying = false
            return@LaunchedEffect
        }
        demoPlaying = true
        demoProgress = 0f
        demoAlpha = 1f
        val started = System.nanoTime()
        while (true) {
            val elapsedMs = (System.nanoTime() - started) / 1_000_000f
            demoProgress = (elapsedMs / 1700f).coerceIn(0f, 1f)
            if (demoProgress >= 1f) break
            withFrameNanos { }
        }
        val fadeStarted = System.nanoTime()
        while (true) {
            val elapsedMs = (System.nanoTime() - fadeStarted) / 1_000_000f
            demoAlpha = (1f - elapsedMs / 350f).coerceIn(0f, 1f)
            if (demoAlpha <= 0f) break
            withFrameNanos { }
        }
        demoAlpha = 0f
        demoProgress = 0f
        demoPlaying = false
    }

    fun resetItem(clearHelp: Boolean = true) {
        activeStrokeIndex = 0
        completedUserStrokes = emptyList()
        currentStrokes = emptyList()
        result = null
        solved = false
        recorded = false
        if (clearHelp) usedHelp = false
    }

    fun retryCurrentStroke() {
        if (currentStrokes.isEmpty()) return
        if (result != null && result?.success == false) {
            usedHelp = true
            audio.play(AudioLibrary.idFor("trace_continue"))
        }
        currentStrokes = emptyList()
        result = null
    }

    fun replayDemo() {
        if (!solved && !completed) demoRun += 1
    }

    fun handleStroke(stroke: List<NormPoint>) {
        if (solved) return
        val newStrokes: List<List<NormPoint>> = currentStrokes + listOf(stroke)
        currentStrokes = newStrokes
        val activeStroke = item.strokes.getOrNull(activeStrokeIndex) ?: item.strokes.last()
        val evaluation = TracingEvaluator.evaluate(newStrokes, listOf(activeStroke))
        result = evaluation
        if (evaluation.success) {
            completedUserStrokes = completedUserStrokes + newStrokes
            currentStrokes = emptyList()
            result = null
            if (activeStrokeIndex >= item.strokes.lastIndex) {
                solved = true
                if (!recorded) {
                    recorded = true
                    onRecordAttempt(
                        pack.skillId,
                        pack.id,
                        item.id,
                        !usedHelp,
                        usedHelp
                    )
                }
                audio.play(
                    AudioLibrary.idFor(
                        if (isLastItem) "trace_ok_last" else "trace_ok_more"
                    )
                )
            } else {
                activeStrokeIndex += 1
                audio.play(AudioLibrary.idFor("trace_next"))
            }
        }
    }

    fun next() {
        if (!isLastItem) {
            selectedIndex += 1
        } else {
            completed = true
        }
    }

    fun restart() {
        selectedIndex = 0
        completed = false
        resetItem(clearHelp = true)
    }

    Box(modifier = Modifier.fillMaxSize().background(NoriColors.Cream)) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            val wide = maxWidth >= 900.dp
            if (wide) {
                val boardSize = min(
                    maxWidth.value * 0.56f,
                    maxHeight.value - 150f
                ).coerceIn(320f, 560f).dp
                Column(modifier = Modifier.fillMaxSize()) {
                    TopBar(
                        title = pack.title,
                        subtitle = "${selectedIndex + 1} von ${pack.items.size}",
                        onBack = onBack,
                        onAudio = { audio.play(AudioLibrary.idFor(itemAudioKey)) }
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Box(
                            modifier = Modifier.weight(1f).fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            TraceBoard(
                                item = item,
                                userStrokes = completedUserStrokes + currentStrokes,
                                activeStrokeIndex = activeStrokeIndex,
                                demoProgress = demoProgress,
                                demoAlpha = demoAlpha,
                                area = area,
                                enabled = !solved && !completed && !demoPlaying,
                                onStrokeFinished = ::handleStroke,
                                modifier = Modifier.size(boardSize)
                            )
                        }
                        Column(
                            modifier = Modifier
                                .width(310.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(bottom = 16.dp)
                        ) {
                            ItemPicker(pack = pack, selectedIndex = selectedIndex, area = area) {
                                if (it != selectedIndex) selectedIndex = it
                            }
                            Spacer(Modifier.height(14.dp))
                            TraceSidePanel(
                                pack = pack,
                                itemLabel = item.label,
                                activeStrokeIndex = activeStrokeIndex,
                                strokeCount = item.strokes.size,
                                currentStrokes = currentStrokes,
                                result = result,
                                solved = solved,
                                demoPlaying = demoPlaying,
                                area = area,
                                onRetry = ::retryCurrentStroke,
                                onDemo = ::replayDemo
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 20.dp)
                ) {
                    TopBar(
                        title = pack.title,
                        subtitle = "${selectedIndex + 1} von ${pack.items.size}",
                        onBack = onBack,
                        onAudio = { audio.play(AudioLibrary.idFor(itemAudioKey)) }
                    )
                    Spacer(Modifier.height(10.dp))
                    ItemPicker(pack = pack, selectedIndex = selectedIndex, area = area) {
                        if (it != selectedIndex) selectedIndex = it
                    }
                    Spacer(Modifier.height(12.dp))
                    TraceBoard(
                        item = item,
                        userStrokes = completedUserStrokes + currentStrokes,
                        activeStrokeIndex = activeStrokeIndex,
                        demoProgress = demoProgress,
                        demoAlpha = demoAlpha,
                        area = area,
                        enabled = !solved && !completed && !demoPlaying,
                        onStrokeFinished = ::handleStroke,
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                    )
                    Spacer(Modifier.height(12.dp))
                    TraceSidePanel(
                        pack = pack,
                        itemLabel = item.label,
                        activeStrokeIndex = activeStrokeIndex,
                        strokeCount = item.strokes.size,
                        currentStrokes = currentStrokes,
                        result = result,
                        solved = solved,
                        demoPlaying = demoPlaying,
                        area = area,
                        onRetry = ::retryCurrentStroke,
                        onDemo = ::replayDemo
                    )
                }
            }
        }

        if (solved && !completed) {
            TraceSuccessOverlay(
                isName = pack.isName,
                isLast = isLastItem,
                onNext = ::next
            )
        }

        if (completed) {
            TraceCompletionOverlay(
                pack = pack,
                area = area,
                onRestart = ::restart,
                onBack = onBack
            )
        }
    }
}

@Composable
private fun ItemPicker(
    pack: TracePack,
    selectedIndex: Int,
    area: de.nori.lernwiese.model.AreaId,
    onSelect: (Int) -> Unit
) {
    val columns = when {
        pack.items.size <= 4 -> pack.items.size.coerceAtLeast(1)
        pack.id == "writing_letters" -> 6
        pack.id == "writing_numbers" -> 5
        else -> 2
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Zeichen wählen",
            style = MaterialTheme.typography.labelMedium,
            color = NoriColors.InkSoft
        )
        pack.items.chunked(columns).forEachIndexed { rowIndex, rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEachIndexed { columnIndex, item ->
                    val index = rowIndex * columns + columnIndex
                    val selected = index == selectedIndex
                    Surface(
                        onClick = { onSelect(index) },
                        modifier = Modifier.weight(1f).heightIn(min = 50.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) areaColor(area) else NoriColors.Paper,
                        contentColor = if (selected) areaOnColor(area) else NoriColors.Ink,
                        border = androidx.compose.foundation.BorderStroke(
                            1.5.dp,
                            if (selected) areaColor(area) else NoriColors.CreamDark
                        )
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
                repeat(columns - rowItems.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun TraceSidePanel(
    pack: TracePack,
    itemLabel: String,
    activeStrokeIndex: Int,
    strokeCount: Int,
    currentStrokes: List<List<NormPoint>>,
    result: TraceResult?,
    solved: Boolean,
    demoPlaying: Boolean,
    area: de.nori.lernwiese.model.AreaId,
    onRetry: () -> Unit,
    onDemo: () -> Unit
) {
    val status = when {
        solved -> "Super gespurt!"
        demoPlaying -> "Schau zu, wie es geht."
        result?.success == false -> "Spure weiter. Nimm dir Zeit."
        else -> "Spure den hervorgehobenen Strich nach."
    }
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = NoriColors.Paper,
        border = androidx.compose.foundation.BorderStroke(1.5.dp, areaColor(area).copy(alpha = 0.28f))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            Text(
                text = if (pack.isName) "Dein Name" else itemLabel,
                style = MaterialTheme.typography.labelMedium,
                color = NoriColors.InkSoft
            )
            Text(
                text = itemLabel,
                style = MaterialTheme.typography.displayMedium,
                color = NoriColors.Ink
            )
            Text(
                text = "Strich ${minOf(activeStrokeIndex + 1, strokeCount)} von $strokeCount",
                style = MaterialTheme.typography.labelMedium,
                color = NoriColors.InkSoft
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = status,
                style = MaterialTheme.typography.bodyLarge,
                color = if (solved) NoriColors.Success else NoriColors.InkSoft
            )
            Spacer(Modifier.height(14.dp))
            PrimaryButton(
                text = "Zeig mir",
                onClick = onDemo,
                enabled = !solved && !demoPlaying,
                containerColor = NoriColors.SkySoft,
                contentColor = NoriColors.Ink
            )
            Spacer(Modifier.height(8.dp))
            PrimaryButton(
                text = "Nochmal",
                onClick = onRetry,
                enabled = currentStrokes.isNotEmpty() && !solved,
                containerColor = areaSoftColor(area),
                contentColor = NoriColors.Ink
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Tipp: Setze den Finger auf den Punkt und fahre langsam die Linie nach.",
                style = MaterialTheme.typography.bodyMedium,
                color = NoriColors.InkSoft
            )
        }
    }
}

@Composable
private fun TraceSuccessOverlay(
    isName: Boolean,
    isLast: Boolean,
    onNext: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoriColors.Cream.copy(alpha = 0.92f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        SoftCard(
            modifier = Modifier.widthIn(max = 520.dp),
            color = NoriColors.Paper,
            borderColor = NoriColors.Yellow
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PikachuArt(modifier = Modifier.size(150.dp))
                Text(
                    text = if (isName && isLast) "Dein Name ist fertig!" else "Super gespurt!",
                    style = MaterialTheme.typography.displayMedium,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isName && isLast) "Nori – Strich für Strich." else "Du hast den Finger ruhig geführt.",
                    modifier = Modifier.padding(top = 6.dp, bottom = 16.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = NoriColors.InkSoft,
                    textAlign = TextAlign.Center
                )
                PrimaryButton(
                    text = if (isLast) "Fertig" else "Weiter",
                    onClick = onNext
                )
            }
        }
    }
}

@Composable
private fun TraceCompletionOverlay(
    pack: TracePack,
    area: de.nori.lernwiese.model.AreaId,
    onRestart: () -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoriColors.Cream)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        SoftCard(
            modifier = Modifier.widthIn(max = 560.dp),
            color = NoriColors.Paper,
            borderColor = areaColor(area).copy(alpha = 0.4f)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PikachuArt(modifier = Modifier.size(190.dp))
                Text(
                    text = if (pack.isName) "Dein Name ist fertig!" else "Geschafft!",
                    style = MaterialTheme.typography.displayMedium,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Du hast „${pack.title}“ geübt.",
                    modifier = Modifier.padding(top = 6.dp, bottom = 18.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = NoriColors.InkSoft,
                    textAlign = TextAlign.Center
                )
                PrimaryButton(
                    text = "Nochmal",
                    onClick = onRestart,
                    containerColor = areaColor(area),
                    contentColor = areaOnColor(area)
                )
                Spacer(Modifier.height(10.dp))
                PrimaryButton(
                    text = "Zurück zur Wiese",
                    onClick = onBack,
                    containerColor = NoriColors.CreamDark,
                    contentColor = NoriColors.Ink
                )
            }
        }
    }
}
