package de.nori.lernwiese.data

import android.content.Context
import android.media.MediaPlayer
import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

class AudioController(private val context: Context) {
    private var player: MediaPlayer? = null

    fun play(@RawRes resId: Int) {
        stop()
        player = MediaPlayer.create(context, resId)?.apply {
            setOnCompletionListener { finished ->
                finished.release()
                if (player === finished) player = null
            }
            start()
        }
    }

    fun stop() {
        player?.release()
        player = null
    }

    fun release() = stop()
}

@Composable
fun rememberAudioController(): AudioController {
    val context = LocalContext.current
    val controller = remember(context) { AudioController(context) }
    DisposableEffect(controller) {
        onDispose { controller.release() }
    }
    return controller
}
