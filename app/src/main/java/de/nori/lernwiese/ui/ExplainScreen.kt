package de.nori.lernwiese.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import de.nori.lernwiese.data.AudioController
import de.nori.lernwiese.data.AudioLibrary
import de.nori.lernwiese.data.explanationFor
import de.nori.lernwiese.data.skillById
import de.nori.lernwiese.model.LearningActivity
import kotlinx.coroutines.delay

@Composable
fun ExplainScreen(
    activity: LearningActivity,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    audio: AudioController
) {
    val explanation = explanationFor(activity.id)
    val area = skillById(activity.skillId).area

    LaunchedEffect(activity.id) {
        delay(250)
        audio.play(AudioLibrary.idFor(explanation.audioKey))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NoriColors.Cream)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        TopBar(
            title = "So geht's",
            subtitle = activity.title,
            onBack = onBack,
            onAudio = { audio.play(AudioLibrary.idFor(explanation.audioKey)) }
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = 12.dp, bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PikachuArt(modifier = Modifier.size(128.dp))
            Text(
                text = explanation.title,
                style = MaterialTheme.typography.displayMedium,
                textAlign = TextAlign.Center
            )
            SoftCard(
                modifier = Modifier.widthIn(max = 860.dp).fillMaxWidth(),
                color = NoriColors.Paper,
                borderColor = areaColor(area).copy(alpha = 0.3f)
            ) {
                VisualRenderer(visual = explanation.visual, area = area)
            }
            Text(
                text = explanation.text,
                modifier = Modifier.widthIn(max = 820.dp).fillMaxWidth(),
                style = MaterialTheme.typography.bodyLarge,
                color = NoriColors.Ink,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(2.dp))
            PrimaryButton(
                text = "Jetzt probieren",
                onClick = onContinue,
                modifier = Modifier.widthIn(max = 520.dp),
                containerColor = areaColor(area),
                contentColor = areaOnColor(area)
            )
        }
    }
}
