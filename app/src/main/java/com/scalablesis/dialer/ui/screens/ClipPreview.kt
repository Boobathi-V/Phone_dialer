package com.scalablesis.dialer.ui.screens

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.scalablesis.dialer.telecom.loadClip

/** One-shot Settings preview. It owns normal media focus only while the screen is resumed. */
internal class ClipPreview(private val context: Context) {
    private val manager = context.getSystemService(AudioManager::class.java)
    private var request: AudioFocusRequest? = null
    private var player: MediaPlayer? = null
    var playing by mutableStateOf(false)
        private set
    var message by mutableStateOf("Listen to the 8.7-second clip without placing a call")
        private set

    fun toggle() {
        if (playing) {
            stop()
            return
        }
        val audio = manager ?: return
        val attr = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(attr)
            .setOnAudioFocusChangeListener { change -> if (change < 0) stop() }
            .build()
        try {
            if (audio.requestAudioFocus(focus) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
                message = "Audio is busy. Try again after the call."
                return
            }
            request = focus
            val next = MediaPlayer()
            player = next
            playing = true
            message = "Uses your media volume"
            next.setOnErrorListener { mp, _, _ ->
                if (player === mp) {
                    stop()
                    message = "Preview failed. Tap to retry."
                }
                true
            }
            next.setOnCompletionListener { if (player === it) stop() }
            next.setOnPreparedListener { ready ->
                if (player === ready) {
                    runCatching { ready.start() }.onFailure {
                        stop()
                        message = "Could not start audio. Tap to retry."
                    }
                }
            }
            next.loadClip(context, attr)
        } catch (_: Exception) {
            stop()
            message = "Could not prepare the clip. Tap to retry."
        }
    }

    fun stop() {
        val old = player
        player = null
        playing = false
        runCatching { old?.release() }
        request?.let { focus -> runCatching { manager?.abandonAudioFocusRequest(focus) } }
        request = null
    }
}
