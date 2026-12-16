package de.nori.lernwiese.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.nori.lernwiese.data.AudioController
import de.nori.lernwiese.data.AudioLibrary
import de.nori.lernwiese.data.activityById
import de.nori.lernwiese.data.rememberAudioController
import de.nori.lernwiese.data.quizActivityById
import de.nori.lernwiese.data.skillById
import de.nori.lernwiese.data.tracePackById
import de.nori.lernwiese.model.AreaId
import de.nori.lernwiese.model.LearningActivity
import de.nori.lernwiese.model.QuizActivity
import de.nori.lernwiese.model.TracePack
import kotlinx.coroutines.delay

sealed interface AppScreen {
    data object Home : AppScreen
    data class Area(val area: AreaId) : AppScreen
    data class Explain(val activityId: String) : AppScreen
    data class Quiz(val activityId: String) : AppScreen
    data class Trace(val packId: String) : AppScreen
    data object ParentGate : AppScreen
    data object Parent : AppScreen
}

@Composable
fun NoriApp(viewModel: AppViewModel = viewModel()) {
    val attempts by viewModel.attempts.collectAsStateWithLifecycle()
    val audio = rememberAudioController()
    var screen by remember { mutableStateOf<AppScreen>(AppScreen.Home) }
    var sessionStart by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var paused by remember { mutableStateOf(false) }
    var homeIntroSeen by remember { mutableStateOf(false) }

    val isChildScreen = screen is AppScreen.Home || screen is AppScreen.Area ||
        screen is AppScreen.Explain || screen is AppScreen.Quiz || screen is AppScreen.Trace

    LaunchedEffect(viewModel.timeLimitEnabled, viewModel.timeLimitMinutes, screen, paused) {
        if (viewModel.timeLimitEnabled && isChildScreen && !paused) {
            while (true) {
                delay(1000)
                val elapsed = System.currentTimeMillis() - sessionStart
                if (elapsed >= viewModel.timeLimitMinutes * 60_000L) {
                    paused = true
                    break
                }
            }
        }
    }

    BackHandler(enabled = !paused && screen !is AppScreen.Home) {
        when (val current = screen) {
            is AppScreen.Area -> screen = AppScreen.Home
            is AppScreen.Explain -> {
                val activity = activityById(current.activityId)
                screen = AppScreen.Area(skillById(activity.skillId).area)
            }
            is AppScreen.Quiz -> {
                val activity = quizActivityById(current.activityId)
                screen = AppScreen.Area(skillById(activity.skillId).area)
            }

            is AppScreen.Trace -> screen = AppScreen.Area(AreaId.WRITING)
            AppScreen.ParentGate -> screen = AppScreen.Home
            AppScreen.Parent -> {
                screen = AppScreen.Home
                sessionStart = System.currentTimeMillis()
            }

            AppScreen.Home -> Unit
        }
        audio.stop()
    }

    fun openActivity(activity: LearningActivity) {
        audio.stop()
        screen = AppScreen.Explain(activity.id)
    }

    Box(modifier = Modifier.fillMaxSize().background(NoriColors.Cream)) {
        if (paused) {
            PauseScreen(
                audio = audio,
                onOpenParent = {
                    audio.stop()
                    screen = AppScreen.ParentGate
                    paused = false
                }
            )
        } else {
            when (val current = screen) {
                AppScreen.Home -> HomeScreen(
                    attempts = attempts,
                    onOpenArea = {
                        audio.stop()
                        screen = AppScreen.Area(it)
                    },
                    onOpenActivity = ::openActivity,
                    onOpenParent = {
                        audio.stop()
                        screen = AppScreen.ParentGate
                    },
                    audio = audio,
                    autoPlayAudioKey = if (homeIntroSeen) "home_again" else "greeting",
                    onAutoPlayed = { homeIntroSeen = true }
                )

                is AppScreen.Area -> AreaScreen(
                    areaId = current.area,
                    attempts = attempts,
                    onBack = {
                        audio.stop()
                        screen = AppScreen.Home
                    },
                    onOpenActivity = ::openActivity,
                    audio = audio
                )

                is AppScreen.Explain -> {
                    val activity = activityById(current.activityId)
                    ExplainScreen(
                        activity = activity,
                        onBack = {
                            audio.stop()
                            screen = AppScreen.Area(skillById(activity.skillId).area)
                        },
                        onContinue = {
                            audio.stop()
                            screen = when (activity) {
                                is QuizActivity -> AppScreen.Quiz(activity.id)
                                is TracePack -> AppScreen.Trace(activity.id)
                            }
                        },
                        audio = audio
                    )
                }

                is AppScreen.Quiz -> {
                    val activity = quizActivityById(current.activityId)
                    QuizScreen(
                        activity = activity,
                        onBack = {
                            audio.stop()
                            screen = AppScreen.Area(skillById(activity.skillId).area)
                        },
                        onRecordAttempt = { skillId, activityId, roundId, correctFirstTry, usedHint ->
                            viewModel.recordAttempt(skillId, activityId, roundId, correctFirstTry, usedHint)
                        },
                        audio = audio
                    )
                }

                is AppScreen.Trace -> {
                    val pack = tracePackById(current.packId)
                    TraceScreen(
                        pack = pack,
                        onBack = {
                            audio.stop()
                            screen = AppScreen.Area(AreaId.WRITING)
                        },
                        onRecordAttempt = { skillId, activityId, roundId, correctFirstTry, usedHint ->
                            viewModel.recordAttempt(skillId, activityId, roundId, correctFirstTry, usedHint)
                        },
                        audio = audio
                    )
                }

                AppScreen.ParentGate -> ParentGateScreen(
                    viewModel = viewModel,
                    onBack = {
                        audio.stop()
                        screen = AppScreen.Home
                    },
                    onUnlocked = {
                        audio.stop()
                        screen = AppScreen.Parent
                        sessionStart = System.currentTimeMillis()
                        paused = false
                    }
                )

                AppScreen.Parent -> ParentScreen(
                    attempts = attempts,
                    viewModel = viewModel,
                    onBack = {
                        audio.stop()
                        screen = AppScreen.Home
                        sessionStart = System.currentTimeMillis()
                    }
                )
            }
        }
    }
}

@Composable
private fun PauseScreen(audio: AudioController, onOpenParent: () -> Unit) {
    LaunchedEffect(Unit) {
        audio.play(AudioLibrary.idFor("pause"))
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoriColors.Cream)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            PikachuArt(modifier = Modifier.size(210.dp))
            Text(
                text = "Pause.",
                style = MaterialTheme.typography.displayLarge,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Der Sandkasten macht eine Pause. Bis später, Nori.",
                modifier = Modifier.padding(horizontal = 24.dp),
                style = MaterialTheme.typography.headlineMedium,
                color = NoriColors.InkSoft,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            ParentAreaButton(onClick = onOpenParent)
        }
    }
}
