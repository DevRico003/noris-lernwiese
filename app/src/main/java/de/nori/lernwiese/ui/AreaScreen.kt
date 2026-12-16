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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.nori.lernwiese.data.AudioController
import de.nori.lernwiese.data.AudioLibrary
import de.nori.lernwiese.data.AttemptEntity
import de.nori.lernwiese.data.activitiesForArea
import de.nori.lernwiese.data.areaById
import de.nori.lernwiese.data.skills
import de.nori.lernwiese.model.AreaId
import de.nori.lernwiese.model.LearningActivity
import de.nori.lernwiese.model.QuizActivity
import de.nori.lernwiese.model.SkillState
import de.nori.lernwiese.model.TracePack
import de.nori.lernwiese.model.areaProgress
import de.nori.lernwiese.model.summarizeAll
import kotlinx.coroutines.delay

@Composable
fun AreaScreen(
    areaId: AreaId,
    attempts: List<AttemptEntity>,
    onBack: () -> Unit,
    onOpenActivity: (LearningActivity) -> Unit,
    audio: AudioController
) {
    val area = areaById(areaId)
    val activities = activitiesForArea(areaId)
    val summaries = summarizeAll(skills, attempts).associateBy { it.skill.id }
    val progress = areaProgress(areaId, skills, attempts)
    val areaAudioKey = "area_${areaId.name.lowercase()}"

    LaunchedEffect(areaId) {
        delay(300)
        audio.play(AudioLibrary.idFor(areaAudioKey))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NoriColors.Cream)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        TopBar(
            title = area.title,
            subtitle = area.subtitle,
            onBack = onBack,
            onAudio = { audio.play(AudioLibrary.idFor(areaAudioKey)) }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(top = 14.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AreaBanner(
                    area = areaId,
                    title = area.title,
                    prompt = area.prompt,
                    mastered = progress.first,
                    total = progress.second
                )
            }
            item {
                Spacer(Modifier.height(2.dp))
                SectionLabel(text = "Entdecken")
            }
            items(activities, key = { it.id }) { activity ->
                ActivityCard(
                    activity = activity,
                    state = summaries[activity.skillId]?.state ?: SkillState.NEW,
                    area = areaId,
                    onClick = { onOpenActivity(activity) },
                    onPlayAudio = { audio.play(AudioLibrary.idFor("card_${activity.id}")) }
                )
            }
        }
    }
}

@Composable
private fun AreaBanner(
    area: AreaId,
    title: String,
    prompt: String,
    mastered: Int,
    total: Int
) {
    val on = areaOnColor(area)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = areaColor(area),
        contentColor = on
    ) {
        Row(
            modifier = Modifier.padding(22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = on.copy(alpha = 0.16f)
            ) {
                AreaIcon(
                    area = area,
                    modifier = Modifier.padding(14.dp).size(42.dp),
                    tint = on
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = prompt, style = MaterialTheme.typography.bodyLarge, color = on)
                Text(
                    text = if (mastered == 0) "Noch alles neu für Nori" else "$mastered von $total Kompetenzen sicher",
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = on.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun ActivityCard(
    activity: LearningActivity,
    state: SkillState,
    area: AreaId,
    onClick: () -> Unit,
    onPlayAudio: () -> Unit
) {
    val info = when (activity) {
        is QuizActivity -> "${activity.rounds.size} Aufgaben"
        is TracePack -> "${activity.items.size} Spuren"
    }
    val skillTitle = de.nori.lernwiese.data.skillById(activity.skillId).title
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = NoriColors.Paper,
        border = BorderStroke(1.5.dp, areaColor(area).copy(alpha = 0.35f)),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = areaSoftColor(area)
            ) {
                AreaIcon(
                    area = area,
                    modifier = Modifier.padding(14.dp).size(28.dp),
                    tint = if (area == AreaId.NUMBERS) NoriColors.Ink else areaColor(area)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = activity.title, style = MaterialTheme.typography.titleLarge)
                Text(text = activity.subtitle, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "$skillTitle · $info",
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = NoriColors.InkSoft
                )
            }
            SkillStateChip(state)
            RoundIconButton(
                icon = Icons.Rounded.VolumeUp,
                contentDescription = "Beschreibung anhören",
                onClick = onPlayAudio,
                background = areaSoftColor(area),
                tint = NoriColors.Ink,
                size = 48.dp
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Öffnen",
                tint = NoriColors.InkSoft,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
