package com.scalablesis.dialer.telecom

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.telecom.Call
import android.util.Log
import com.scalablesis.dialer.R
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class RingbackCallSnapshot(
    val id: String,
    val state: Int,
    val isOutgoing: Boolean,
    val isEmergency: Boolean,
)

object OutgoingRingbackPolicy {
    fun eligibleCallId(snapshots: List<RingbackCallSnapshot>): String? {
        val only = snapshots.singleOrNull { it.state != Call.STATE_DISCONNECTED } ?: return null
        return only.id.takeIf {
            only.isOutgoing && !only.isEmergency && only.state == Call.STATE_DIALING
        }
    }
}

enum class ClipState { IDLE, PREPARING, PLAYING, SILENCED, FAILED }

/** A single decision per episode. Repeated Telecom details updates must not restart a silenced clip. */
internal class ClipSession {
    var target: String? = null
        private set
    var enabled = false
        private set
    var paused = false
        private set

    fun update(id: String?, allow: Boolean): Boolean {
        if (id == target && enabled == allow) return false
        target = id
        enabled = allow
        paused = false
        return true
    }

    fun toggle() {
        if (target != null && enabled) paused = !paused
    }

    fun wantsPlayback() = enabled && !paused && target != null
}

/** Configure the stream before preparation. Both preview and in-call playback use this exact resource. */
internal fun MediaPlayer.loadClip(context: Context, attributes: AudioAttributes) {
    val fd = requireNotNull(context.resources.openRawResourceFd(R.raw.outgoing_ringback))
    fd.use { setDataSource(it.fileDescriptor, it.startOffset, it.length) }
    setAudioAttributes(attributes)
    prepareAsync()
}

/**
 * Called on the main looper by Telecom and the UI. Telecom owns audio focus for
 * this call. Render the local ringback as call signalling on the current route,
 * without trying to acquire a second music session over the phone call.
 */
@Singleton
class OutgoingRingbackController @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val session = ClipSession()
    private val _status = MutableStateFlow(ClipState.IDLE)
    val status = _status.asStateFlow()
    private var player: MediaPlayer? = null
    private val signal = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION_SIGNALLING)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    fun setEnabled(enabled: Boolean) {
        if (session.update(session.target, enabled)) sync()
    }

    fun updateCalls(snapshots: List<RingbackCallSnapshot>) {
        if (session.update(OutgoingRingbackPolicy.eligibleCallId(snapshots), session.enabled)) sync()
    }

    fun toggleForCall(callId: String) {
        if (callId != session.target || !session.enabled) return
        if (_status.value != ClipState.FAILED) session.toggle()
        sync()
    }

    fun silenceOnHangup(id: String?) {
        if (id == session.target && session.wantsPlayback()) {
            session.toggle()
            sync()
        }
    }

    fun releaseAll() {
        session.update(null, false)
        release()
    }

    private fun sync() {
        release()
        val id = session.target ?: return
        if (!session.enabled) return
        if (!session.wantsPlayback()) {
            _status.value = ClipState.SILENCED
            return
        }
        _status.value = ClipState.PREPARING
        try {
            val next = MediaPlayer()
            player = next
            next.setOnErrorListener { failed, what, extra ->
                if (player === failed) fail("Playback error $what / $extra")
                true
            }
            next.setOnPreparedListener { ready ->
                // A removed, answered or cancelled call may still have an old callback queued.
                if (player !== ready || id != session.target || !session.wantsPlayback()) {
                    return@setOnPreparedListener
                }
                try {
                    ready.isLooping = true
                    ready.start()
                    _status.value = ClipState.PLAYING
                    Log.d(TAG, "Local ringing clip started")
                } catch (e: Exception) {
                    fail("Start failed: ${e.javaClass.simpleName}")
                }
            }
            next.loadClip(context, signal)
        } catch (e: Exception) {
            fail("Preparation failed: ${e.javaClass.simpleName}")
        }
    }

    private fun fail(reason: String) {
        Log.w(TAG, reason)
        release()
        _status.value = ClipState.FAILED
    }

    private fun release() {
        val old = player
        player = null
        _status.value = ClipState.IDLE
        if (old != null) {
            runCatching { old.release() }
            Log.d(TAG, "Local ringing clip released")
        }
    }

    private companion object {
        const val TAG = "SisRingback"
    }
}
