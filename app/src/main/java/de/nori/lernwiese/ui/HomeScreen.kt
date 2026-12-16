package de.nori.lernwiese.ui

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.nori.lernwiese.R
import de.nori.lernwiese.data.AttemptEntity
import de.nori.lernwiese.data.AudioController
import de.nori.lernwiese.data.AudioLibrary
import de.nori.lernwiese.data.firstActivityForSkill
import de.nori.lernwiese.data.learningAreas
import de.nori.lernwiese.data.skills
import de.nori.lernwiese.model.AreaId
import de.nori.lernwiese.model.LearningActivity
import de.nori.lernwiese.model.areaProgress
import de.nori.lernwiese.model.nextSkillToPractice
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    attempts: List<AttemptEntity>,
    onOpenArea: (AreaId) -> Unit,
    onOpenActivity: (LearningActivity) -> Unit,
    onOpenParent: () -> Unit,
    audio: AudioController,
    autoPlayAudioKey: String,
    onAutoPlayed: () -> Unit
) {
    val next = nextSkillToPractice(skills, attempts)
    val nextActivity = next?.let { firstActivityForSkill(it.skill.id) }

    LaunchedEffect(Unit) {
        delay(400)
        audio.play(AudioLibrary.idFor(autoPlayAudioKey))
        onAutoPlayed()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.world_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            NoriColors.Cream.copy(alpha = 0.90f),
                            NoriColors.Cream.copy(alpha = 0.54f),
                            NoriColors.Cream.copy(alpha = 0.88f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Noris Lernwiese",
                    style = MaterialTheme.typography.titleLarge,
                    color = NoriColors.Ink
                )
                ParentAreaButton(onClick = onOpenParent)
            }
            Spacer(Modifier.height(14.dp))
            HeroCard(
                onPlayGreeting = { audio.play(AudioLibrary.idFor("greeting")) }
            )
            if (next != null && nextActivity != null) {
                Spacer(Modifier.height(16.dp))
                RecommendationCard(
                    title = next.skill.title,
                    subtitle = next.skill.description,
                    onClick = { onOpenActivity(nextActivity) }
                )
            }
            Spacer(Modifier.height(18.dp))
            AreaGrid(
                attempts = attempts,
                onOpenArea = onOpenArea
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = "Alles bleibt auf diesem Tablet. Pikachu passt auf.",
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                style = MaterialTheme.typography.labelMedium,
                color = NoriColors.InkSoft,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HeroCard(onPlayGreeting: () -> Unit) {
    SoftCard(
        modifier = Modifier.fillMaxWidth(),
        color = NoriColors.Paper.copy(alpha = 0.95f)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val narrow = maxWidth < 520.dp
            if (narrow) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Hallo Nori!",
                        style = MaterialTheme.typography.displayMedium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Pikachu wartet schon. Was möchtest du heute entdecken?",
                        modifier = Modifier.padding(top = 6.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = NoriColors.InkSoft,
                        textAlign = TextAlign.Center
                    )
                    PikachuArt(modifier = Modifier.size(140.dp).padding(top = 6.dp))
                    AudioButton(
                        onClick = onPlayGreeting,
                        background = NoriColors.Yellow
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hallo Nori!",
                            style = MaterialTheme.typography.displayMedium
                        )
                        Text(
                            text = "Pikachu wartet schon. Was möchtest du heute entdecken?",
                            modifier = Modifier.padding(top = 6.dp, end = 12.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = NoriColors.InkSoft
                        )
                        Spacer(Modifier.height(12.dp))
                        AudioButton(
                            onClick = onPlayGreeting,
                            background = NoriColors.Yellow
                        )
                    }
                    PikachuArt(modifier = Modifier.size(176.dp))
                }
            }
        }
    }
}

@Composable
private fun RecommendationCard(title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = NoriColors.YellowSoft,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = NoriColors.Yellow
            ) {
                Text(
                    text = "★",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    fontSize = 26.sp,
                    color = NoriColors.Ink
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "HEUTE PASST",
                    style = MaterialTheme.typography.labelMedium,
                    color = NoriColors.InkSoft,
                    letterSpacing = 1.sp
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Öffnen",
                tint = NoriColors.Ink,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}

@Composable
private fun AreaGrid(attempts: List<AttemptEntity>, onOpenArea: (AreaId) -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val wide = maxWidth >= 720.dp
        if (wide) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                learningAreas.chunked(2).forEach { rowAreas ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        rowAreas.forEach { area ->
                            val progress = areaProgress(area.id, skills, attempts)
                            AreaCard(
                                area = area.id,
                                mastered = progress.first,
                                total = progress.second,
                                onClick = { onOpenArea(area.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                learningAreas.forEach { area ->
                    val progress = areaProgress(area.id, skills, attempts)
                    AreaCard(
                        area = area.id,
                        mastered = progress.first,
                        total = progress.second,
                        onClick = { onOpenArea(area.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun AreaCard(
    area: AreaId,
    mastered: Int,
    total: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val info = learningAreas.first { it.id == area }
    val on = areaOnColor(area)
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 150.dp).testTag("area_${area.name}"),
        shape = RoundedCornerShape(32.dp),
        color = areaColor(area),
        contentColor = on,
        shadowElevation = 3.dp
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(20.dp)) {
            Icon(
                imageVector = areaIcon(area),
                contentDescription = null,
                tint = on,
                modifier = Modifier.size(94.dp).align(Alignment.TopEnd).alpha(0.18f)
            )
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.padding(end = 56.dp)) {
                    Text(
                        text = info.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = on
                    )
                    Text(
                        text = info.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = on.copy(alpha = 0.86f)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = on.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (mastered == 0) "Neu entdecken" else "$mastered von $total sicher",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = on,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
