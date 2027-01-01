package com.scalablesis.dialer.telecom

import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.CallEndpoint
import android.telecom.InCallService
import com.scalablesis.dialer.InCallActivity
import com.scalablesis.dialer.data.PreferencesRepository
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Bound by Android Telecom when this app holds RoleManager.ROLE_DIALER.
 * Coordinates CallRepository, CallStyle notifications, InCallActivity launch,
 * and proximity screen-off wake lock during earpiece calls.
 */
@AndroidEntryPoint
class SisInCallService : InCallService() {

    @Inject
    lateinit var callRepository: CallRepository

    @Inject
    lateinit var notificationManager: CallNotificationManager

    @Inject lateinit var preferences: PreferencesRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var stateJob: Job? = null
    private var proximityLock: PowerManager.WakeLock? = null

    override fun onCreate() {
        super.onCreate()
        notificationManager.createChannels()
        val pm = getSystemService(PowerManager::class.java)
        if (pm != null && pm.isWakeLockLevelSupported(PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK)) {
            proximityLock = pm.newWakeLock(
                PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK,
                "scalablesis.dialer:proximity",
            )
        }
        callRepository.attachService(this)
        serviceScope.launch {
            preferences.preferences.map { it.outgoingClipEnabled }.distinctUntilChanged()
                .collectLatest { callRepository.setClipEnabled(it) }
        }
        stateJob = serviceScope.launch {
            callRepository.uiState.collectLatest { state ->
                if (state.isInCallUiActive) {
                    notificationManager.showCallNotification(state)
                } else {
                    notificationManager.cancelCallNotification()
                }
                updateProximityLock(state)
            }
        }
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        callRepository.onCallAdded(call)
        launchInCallUi()
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        callRepository.onCallRemoved(call)
        if (!callRepository.uiState.value.isInCallUiActive) {
            releaseProximityLock()
            notificationManager.cancelCallNotification()
        }
    }

    @Deprecated("Deprecated on API 34+, retained for API 29-33")
    override fun onCallAudioStateChanged(audioState: CallAudioState?) {
        super.onCallAudioStateChanged(audioState)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE && audioState != null) {
            callRepository.onLegacyAudioStateChanged(audioState)
        }
    }

    override fun onCallEndpointChanged(callEndpoint: CallEndpoint) {
        super.onCallEndpointChanged(callEndpoint)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            callRepository.onCallEndpointChanged(callEndpoint)
        }
    }

    override fun onAvailableCallEndpointsChanged(availableEndpoints: MutableList<CallEndpoint>) {
        super.onAvailableCallEndpointsChanged(availableEndpoints)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            callRepository.onAvailableCallEndpointsChanged(availableEndpoints)
        }
    }

    override fun onMuteStateChanged(isMuted: Boolean) {
        super.onMuteStateChanged(isMuted)
        callRepository.onMuteStateChanged(isMuted)
    }

    override fun onBringToForeground(showDialpad: Boolean) {
        super.onBringToForeground(showDialpad)
        launchInCallUi()
    }

    override fun onDestroy() {
        releaseProximityLock()
        notificationManager.cancelCallNotification()
        stateJob?.cancel()
        serviceScope.cancel()
        callRepository.detachService()
        super.onDestroy()
    }

    private fun launchInCallUi() {
        val intent = Intent(this, InCallActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        runCatching { startActivity(intent) }
    }

    private fun updateProximityLock(state: InCallUiState) {
        val activeForProximity = state.primaryCall?.state in setOf(
            CallLifecycleState.ACTIVE,
            CallLifecycleState.DIALING,
            CallLifecycleState.CONNECTING,
        )
        val usingEarpiece = state.activeAudioRoute.type == AudioRouteType.EARPIECE
        if (activeForProximity && usingEarpiece) {
            acquireProximityLock()
        } else {
            releaseProximityLock()
        }
    }

    private fun acquireProximityLock() {
        val lock = proximityLock ?: return
        if (!lock.isHeld) {
            runCatching { lock.acquire(4 * 60 * 60 * 1000L) }
        }
    }

    private fun releaseProximityLock() {
        val lock = proximityLock ?: return
        if (lock.isHeld) {
            runCatching { lock.release(PowerManager.RELEASE_FLAG_WAIT_FOR_NO_PROXIMITY) }
        }
    }
}
