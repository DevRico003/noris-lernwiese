package de.nori.lernwiese.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun ParentGateScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onUnlocked: () -> Unit
) {
    var stage by remember { mutableIntStateOf(0) }
    var pressed by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(pressed) {
        if (!pressed) {
            progress = 0f
        } else {
            val started = System.currentTimeMillis()
            while (pressed && System.currentTimeMillis() - started < 3000) {
                progress = ((System.currentTimeMillis() - started) / 3000f).coerceIn(0f, 1f)
                delay(16)
            }
            if (pressed) {
                progress = 0f
                stage = 1
            } else {
                progress = 0f
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NoriColors.Cream)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopBar(
            title = "Für Erwachsene",
            subtitle = if (stage == 0) "Kurze Hürde für kleine Finger" else "Vierstellige PIN",
            onBack = onBack,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(28.dp))

        if (stage == 0) {
            Text(
                text = "Halte den Kreis\ndrei Sekunden gedrückt.",
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(26.dp))
            Box(
                modifier = Modifier
                    .size(236.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                pressed = true
                                try {
                                    tryAwaitRelease()
                                } finally {
                                    pressed = false
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 16.dp.toPx()
                    drawCircle(
                        color = NoriColors.CreamDark,
                        style = Stroke(width = stroke)
                    )
                    if (progress > 0f) {
                        drawArc(
                            color = NoriColors.Yellow,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = if (pressed) NoriColors.Yellow else NoriColors.Paper,
                    modifier = Modifier.size(178.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (pressed) "halten …" else "3 Sek.",
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = "Der Kreis füllt sich, solange du den Finger hältst. Danach brauchst du die Eltern-PIN.",
                modifier = Modifier.widthIn(max = 480.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = NoriColors.InkSoft,
                textAlign = TextAlign.Center
            )
        } else {
            Text(
                text = "Gib die vierstellige PIN ein.",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            PinDots(length = pin.length, error = error != null)
            Spacer(Modifier.height(14.dp))
            if (error != null) {
                Text(
                    text = error ?: "",
                    style = MaterialTheme.typography.bodyLarge,
                    color = NoriColors.Coral,
                    textAlign = TextAlign.Center
                )
            }
            if (!viewModel.pinChanged) {
                Text(
                    text = "Erster Start: PIN 2468",
                    modifier = Modifier.padding(top = 6.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NoriColors.InkSoft,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(18.dp))
            PinPad(
                onDigit = { digit ->
                    if (pin.length < 4) {
                        pin += digit
                        error = null
                    }
                },
                onBackspace = {
                    if (pin.isNotEmpty()) pin = pin.dropLast(1)
                    error = null
                },
                onConfirm = {
                    if (pin.length != 4) {
                        error = "Bitte vier Ziffern eingeben."
                    } else if (viewModel.checkParentPin(pin)) {
                        onUnlocked()
                    } else {
                        error = "Die PIN stimmt nicht. Versuch es nochmal."
                        pin = ""
                    }
                }
            )
        }
    }
}

@Composable
private fun PinDots(length: Int, error: Boolean) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(4) { index ->
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            index < length -> NoriColors.Ink
                            error -> NoriColors.CoralSoft
                            else -> NoriColors.CreamDark
                        }
                    )
                    .border(1.5.dp, NoriColors.InkFaint, CircleShape)
            )
        }
    }
}

@Composable
private fun PinPad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onConfirm: () -> Unit
) {
    Column(
        modifier = Modifier.widthIn(max = 360.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("back", "0", "ok")
        )
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { key ->
                    PinKey(
                        label = key,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            when (key) {
                                "back" -> onBackspace()
                                "ok" -> onConfirm()
                                else -> onDigit(key)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PinKey(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val isAction = label == "back" || label == "ok"
    Surface(
        onClick = onClick,
        modifier = modifier.height(74.dp),
        shape = CircleShape,
        color = if (isAction) NoriColors.CreamDark else NoriColors.Paper,
        border = androidx.compose.foundation.BorderStroke(1.5.dp, NoriColors.CreamDark),
        shadowElevation = 1.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            when (label) {
                "back" -> Icon(
                    imageVector = Icons.Rounded.Backspace,
                    contentDescription = "Ziffer löschen",
                    tint = NoriColors.Ink
                )

                "ok" -> Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "PIN bestätigen",
                    tint = NoriColors.Ink
                )

                else -> Text(
                    text = label,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp
                )
            }
        }
    }
}
