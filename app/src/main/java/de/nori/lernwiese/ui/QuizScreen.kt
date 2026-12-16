package de.nori.lernwiese.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.nori.lernwiese.data.AudioController
import de.nori.lernwiese.data.AudioLibrary
import de.nori.lernwiese.data.skillById
import de.nori.lernwiese.model.QuizActivity
import de.nori.lernwiese.model.QuizOption
import de.nori.lernwiese.model.QuizRound
import kotlinx.coroutines.delay

@Composable
fun QuizScreen(
    activity: QuizActivity,
    onBack: () -> Unit,
    onRecordAttempt: (skillId: String, activityId: String, roundId: String, correctFirstTry: Boolean, usedHint: Boolean) -> Unit,
    audio: AudioController
) {
    val area = skillById(activity.skillId).area
    val totalRounds = activity.rounds.size

    var roundIndex by remember(activity.id) { mutableIntStateOf(0) }
    var selected by remember(activity.id, roundIndex) { mutableStateOf<Int?>(null) }
    var wrongCount by remember(activity.id, roundIndex) { mutableIntStateOf(0) }
    var solved by remember(activity.id, roundIndex) { mutableStateOf(false) }
    var showSolution by remember(activity.id, roundIndex) { mutableStateOf(false) }
    var recorded by remember(activity.id, roundIndex) { mutableStateOf(false) }
    var completed by remember(activity.id) { mutableStateOf(false) }

    val round: QuizRound = activity.rounds[roundIndex]
    val reveal = solved || showSolution

    LaunchedEffect(roundIndex, completed) {
        if (!completed) {
            delay(300)
            audio.play(AudioLibrary.idFor(AudioLibrary.roundKey(round.id)))
        }
    }
    LaunchedEffect(completed) {
        if (completed) audio.play(AudioLibrary.idFor("activity_done"))
    }

    fun record(correctFirstTry: Boolean, usedHint: Boolean) {
        if (!recorded) {
            recorded = true
            onRecordAttempt(activity.skillId, activity.id, round.id, correctFirstTry, usedHint)
        }
    }

    fun selectOption(index: Int) {
        if (solved || showSolution) return
        selected = index
        if (index == round.correctIndex) {
            solved = true
            record(wrongCount == 0, wrongCount > 0)
            audio.play(
                AudioLibrary.idFor(
                    if (roundIndex == totalRounds - 1) "correct_last" else "correct_more"
                )
            )
        } else {
            wrongCount += 1
            if (wrongCount >= 3) {
                showSolution = true
                record(false, true)
                audio.play(
                    AudioLibrary.idFor(
                        if (roundIndex == totalRounds - 1) "solution_last" else "solution_more"
                    )
                )
            } else {
                audio.play(AudioLibrary.idFor("try_again"))
            }
        }
    }

    fun next() {
        if (roundIndex < totalRounds - 1) {
            roundIndex += 1
            selected = null
            wrongCount = 0
            solved = false
            showSolution = false
            recorded = false
        } else {
            completed = true
        }
    }

    fun restart() {
        roundIndex = 0
        selected = null
        wrongCount = 0
        solved = false
        showSolution = false
        recorded = false
        completed = false
    }

    Box(modifier = Modifier.fillMaxSize().background(NoriColors.Cream)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            TopBar(
                title = activity.title,
                subtitle = "Runde ${roundIndex + 1} von $totalRounds",
                onBack = onBack,
                onAudio = { audio.play(AudioLibrary.idFor(AudioLibrary.roundKey(round.id))) }
            )
            Spacer(Modifier.height(8.dp))
            ProgressDots(total = totalRounds, current = roundIndex, solved = reveal, area = area)
            Spacer(Modifier.height(8.dp))
            Text(
                text = round.prompt,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            SoftCard(
                modifier = Modifier.fillMaxWidth(),
                color = NoriColors.Paper,
                borderColor = areaColor(area).copy(alpha = 0.28f)
            ) {
                VisualRenderer(visual = round.visual, area = area)
            }
            Spacer(Modifier.height(10.dp))
            if (!reveal) {
                Text(
                    text = if (wrongCount == 0) "Tippe auf die richtige Antwort." else "Schau noch einmal genau hin. Du schaffst das.",
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NoriColors.InkSoft,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(12.dp))
            OptionGrid(
                options = round.options,
                selected = selected,
                correctIndex = round.correctIndex,
                reveal = reveal,
                area = area,
                onSelect = ::selectOption
            )
            Spacer(Modifier.height(28.dp))
        }

        if (reveal && !completed) {
            FeedbackOverlay(
                solved = solved,
                correctOption = round.options[round.correctIndex],
                isLastRound = roundIndex == totalRounds - 1,
                onNext = ::next
            )
        }

        if (completed) {
            CompletionOverlay(
                activityTitle = activity.title,
                area = area,
                onRestart = ::restart,
                onBack = onBack
            )
        }
    }
}

@Composable
private fun ProgressDots(total: Int, current: Int, solved: Boolean, area: de.nori.lernwiese.model.AreaId) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(total) { index ->
            val done = index < current || (index == current && solved)
            val active = index == current
            val color = when {
                done -> areaColor(area)
                active -> areaColor(area).copy(alpha = 0.55f)
                else -> NoriColors.CreamDark
            }
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(if (active) 18.dp else 12.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
private fun OptionGrid(
    options: List<QuizOption>,
    selected: Int?,
    correctIndex: Int,
    reveal: Boolean,
    area: de.nori.lernwiese.model.AreaId,
    onSelect: (Int) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val singleRow = maxWidth >= 760.dp && options.size <= 3
        if (singleRow) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                options.forEachIndexed { index, option ->
                    OptionCard(
                        option = option,
                        index = index,
                        selected = selected,
                        correctIndex = correctIndex,
                        reveal = reveal,
                        area = area,
                        onSelect = onSelect,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                options.chunked(2).forEachIndexed { rowIndex, rowOptions ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowOptions.forEachIndexed { columnIndex, option ->
                            OptionCard(
                                option = option,
                                index = rowIndex * 2 + columnIndex,
                                selected = selected,
                                correctIndex = correctIndex,
                                reveal = reveal,
                                area = area,
                                onSelect = onSelect,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowOptions.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionCard(
    option: QuizOption,
    index: Int,
    selected: Int?,
    correctIndex: Int,
    reveal: Boolean,
    area: de.nori.lernwiese.model.AreaId,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isCorrect = index == correctIndex
    val isWrong = selected == index && !isCorrect && !reveal
    val isRevealedCorrect = reveal && isCorrect
    val background = when {
        isRevealedCorrect -> NoriColors.SuccessSoft
        isWrong -> NoriColors.CoralSoft
        else -> NoriColors.Paper
    }
    val border = when {
        isRevealedCorrect -> NoriColors.Success
        isWrong -> NoriColors.Coral
        else -> areaColor(area).copy(alpha = 0.35f)
    }
    Surface(
        onClick = { onSelect(index) },
        enabled = !reveal,
        modifier = modifier,
        shape = RoundedCornerShape(26.dp),
        color = background,
        border = BorderStroke(2.dp, border),
        shadowElevation = if (reveal) 0.dp else 2.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (option.emoji != null) {
                EmojiText(option.emoji, size = 46)
            }
            Text(
                text = option.label,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                fontSize = when {
                    option.emoji != null -> 18.sp
                    option.label.length <= 2 -> 38.sp
                    option.label.length <= 6 -> 28.sp
                    else -> 22.sp
                }
            )
            if (isRevealedCorrect) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Richtig",
                    tint = NoriColors.Success,
                    modifier = Modifier.padding(top = 4.dp).size(26.dp)
                )
            }
        }
    }
}

@Composable
private fun FeedbackOverlay(
    solved: Boolean,
    correctOption: QuizOption,
    isLastRound: Boolean,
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
            modifier = Modifier.widthIn(max = 540.dp),
            color = NoriColors.Paper,
            borderColor = NoriColors.Yellow
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PikachuArt(modifier = Modifier.size(150.dp))
                Text(
                    text = if (solved) "Super!" else "Schau mal!",
                    style = MaterialTheme.typography.displayMedium,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (solved) "Das stimmt." else "Hier ist die Lösung.",
                    modifier = Modifier.padding(top = 4.dp, bottom = if (solved) 16.dp else 8.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = NoriColors.InkSoft,
                    textAlign = TextAlign.Center
                )
                if (!solved) {
                    Surface(
                        modifier = Modifier.padding(bottom = 14.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = NoriColors.YellowSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (correctOption.emoji != null) {
                                EmojiText(correctOption.emoji, size = 42)
                            }
                            Text(
                                text = correctOption.label,
                                style = MaterialTheme.typography.headlineMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                PrimaryButton(
                    text = if (isLastRound) "Fertig" else "Weiter",
                    onClick = onNext
                )
            }
        }
    }
}

@Composable
private fun CompletionOverlay(
    activityTitle: String,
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
                    text = "Geschafft!",
                    style = MaterialTheme.typography.displayMedium,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Du hast „$activityTitle“ geübt.",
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
