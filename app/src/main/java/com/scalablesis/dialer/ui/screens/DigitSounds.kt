package com.scalablesis.dialer.ui.screens

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.SystemClock
import com.scalablesis.dialer.R

/** One local stream for the pre-call keypad. Never send these sounds as DTMF. */
internal class DigitSounds(context: Context) {
    private val pool = SoundPool.Builder().setMaxStreams(1).setAudioAttributes(
        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
    ).build()
    private val samples = intArrayOf(
        R.raw.digit_0, R.raw.digit_1, R.raw.digit_2, R.raw.digit_3, R.raw.digit_4,
        R.raw.digit_5, R.raw.digit_6, R.raw.digit_7, R.raw.digit_8, R.raw.digit_9,
    )
    private val loaded = mutableSetOf<Int>()
    private var pending = 0
    private var deadline = 0L
    private var stream = 0

    init {
        pool.setOnLoadCompleteListener { _, id, status ->
            if (status == 0) {
                loaded.add(id)
                if (pending == id && SystemClock.uptimeMillis() <= deadline) play(id)
            }
        }
        for (i in samples.indices) samples[i] = pool.load(context, samples[i], 1)
    }

    fun tap(key: Char) {
        stop()
        val id = samples.getOrNull(key - '0') ?: return
        if (id in loaded) play(id) else {
            pending = id
            deadline = SystemClock.uptimeMillis() + 160
        }
    }

    private fun play(id: Int) {
        pending = 0
        stream = pool.play(id, 1f, 1f, 1, 0, 1f)
    }

    fun stop() {
        pending = 0
        if (stream != 0) pool.stop(stream)
        stream = 0
    }

    fun release() {
        stop()
        pool.setOnLoadCompleteListener(null)
        pool.release()
    }
}
