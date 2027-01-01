package com.scalablesis.dialer.telecom

import android.os.Build
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.CallEndpoint
import android.telecom.DisconnectCause
import android.telecom.InCallService
import android.telecom.VideoProfile
import com.scalablesis.dialer.data.ContactsRepository
import com.scalablesis.dialer.domain.PhoneFormatter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single bridge between SisInCallService and Compose InCall UI.
 * Keeps Telecom callbacks separate from UI, restores state on Activity recreation,
 * and cleans up every callback on removal/unbind. Never logs phone numbers.
 */
@Singleton
class CallRepository @Inject constructor(
    private val contactsRepository: ContactsRepository,
    private val roleAndSimHelper: TelecomRoleAndSimHelper,
    private val outgoingRingbackController: OutgoingRingbackController,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var serviceRef: WeakReference<InCallService>? = null
    private val callsById = ConcurrentHashMap<String, Call>()
    private val callbacksById = ConcurrentHashMap<String, Call.Callback>()
    private val resolvedNamesById = ConcurrentHashMap<String, Pair<String, String?>>() // displayName to photoUri
    private val idByCall = ConcurrentHashMap<Call, String>()
    private var nextSeq = 1

    private val _uiState = MutableStateFlow(InCallUiState())
    val uiState: StateFlow<InCallUiState> = _uiState.asStateFlow()

    val clipStatus = outgoingRingbackController.status
    fun setClipEnabled(enabled: Boolean) = outgoingRingbackController.setEnabled(enabled)
    fun toggleClip(id: String) = outgoingRingbackController.toggleForCall(id)

    fun attachService(service: InCallService) {
        serviceRef = WeakReference(service)
        // Re-sync existing live calls after service reconnect or configuration change.
        service.calls.orEmpty().forEach { call ->
            if (!idByCall.containsKey(call)) {
                onCallAdded(call)
            }
        }
        rebuildState()
    }

    fun detachService() {
        outgoingRingbackController.releaseAll()
        callbacksById.forEach { (id, cb) ->
            callsById[id]?.unregisterCallback(cb)
        }
        callbacksById.clear()
        callsById.clear()
        idByCall.clear()
        resolvedNamesById.clear()
        serviceRef = null
        _uiState.value = InCallUiState()
    }

    fun onCallAdded(call: Call): String {
        val existingId = idByCall[call]
        if (existingId != null) return existingId

        val id = "call_${nextSeq++}"
        callsById[id] = call
        idByCall[call] = id

        val callback = object : Call.Callback() {
            override fun onStateChanged(call: Call, state: Int) {
                rebuildState()
            }

            override fun onDetailsChanged(call: Call, details: Call.Details) {
                resolveCallerIdentity(id, call)
                rebuildState()
            }

            override fun onCannedTextResponsesLoaded(call: Call, cannedTextResponses: MutableList<String>?) {
                rebuildState()
            }

            override fun onChildrenChanged(call: Call, children: MutableList<Call>?) {
                rebuildState()
            }

            override fun onParentChanged(call: Call, parent: Call?) {
                rebuildState()
            }

            override fun onCallDestroyed(call: Call) {
                onCallRemoved(call)
            }
        }
        callbacksById[id] = callback
        call.registerCallback(callback)
        resolveCallerIdentity(id, call)
        rebuildState()
        return id
    }

    fun onCallRemoved(call: Call) {
        val id = idByCall.remove(call) ?: return
        callbacksById.remove(id)?.let { cb ->
            runCatching { call.unregisterCallback(cb) }
        }
        callsById.remove(id)
        resolvedNamesById.remove(id)
        rebuildState()
    }

    fun onLegacyAudioStateChanged(audioState: CallAudioState) {
        val routes = CallStateMapper.mapLegacyRoutes(audioState.supportedRouteMask)
        val active = CallStateMapper.mapLegacyActiveRoute(audioState.route)
        _uiState.update { state ->
            state.copy(
                isMuted = audioState.isMuted,
                activeAudioRoute = active,
                availableAudioRoutes = routes,
            )
        }
    }

    fun onCallEndpointChanged(endpoint: CallEndpoint) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return
        val type = CallStateMapper.mapEndpointType(endpoint.endpointType)
        val label = endpoint.endpointName?.toString()?.takeIf { it.isNotBlank() } ?: type.label
        val active = AudioRouteOption(
            id = endpoint.identifier.toString(),
            type = type,
            label = label,
            endpoint = endpoint,
        )
        _uiState.update { it.copy(activeAudioRoute = active) }
    }

    fun onAvailableCallEndpointsChanged(endpoints: List<CallEndpoint>) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return
        val options = endpoints.map { ep ->
            val type = CallStateMapper.mapEndpointType(ep.endpointType)
            val label = ep.endpointName?.toString()?.takeIf { it.isNotBlank() } ?: type.label
            AudioRouteOption(
                id = ep.identifier.toString(),
                type = type,
                label = label,
                endpoint = ep,
            )
        }
        _uiState.update { it.copy(availableAudioRoutes = options) }
    }

    fun onMuteStateChanged(isMuted: Boolean) {
        _uiState.update { it.copy(isMuted = isMuted) }
    }

    private fun resolveCallerIdentity(id: String, call: Call) {
        val number = call.details?.handle?.schemeSpecificPart.orEmpty()
        if (number.isBlank() || resolvedNamesById.containsKey(id)) return
        scope.launch {
            val contact = contactsRepository.lookupContactByNumber(number)
            if (contact != null) {
                resolvedNamesById[id] = contact.displayName to contact.photoUri
                rebuildState()
            }
        }
    }

    private fun rebuildState() {
        val ringbackSnapshots = callsById.entries.map { (id, call) ->
            val details = call.details ?: return@map RingbackCallSnapshot(id, Call.STATE_NEW, false, true)
            val stateInt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                details.state
            } else {
                @Suppress("DEPRECATION")
                call.state
            }
            val rawNumber = details.handle?.schemeSpecificPart.orEmpty()
            // STATE_DIALING is outgoing. Some providers initially omit direction.
            val isOutgoing = details.callDirection != Call.Details.DIRECTION_INCOMING &&
                stateInt == Call.STATE_DIALING && details.handle?.scheme == "tel" &&
                rawNumber.isNotBlank() && !details.hasProperty(Call.Details.PROPERTY_CONFERENCE)
            val isEmergency = isOutgoing && (
                details.hasProperty(Call.Details.PROPERTY_EMERGENCY_CALLBACK_MODE) ||
                (Build.VERSION.SDK_INT >= 30 &&
                    details.hasProperty(Call.Details.PROPERTY_NETWORK_IDENTIFIED_EMERGENCY_CALL)) ||
                roleAndSimHelper.isEmergencyNumber(rawNumber)
            )
            RingbackCallSnapshot(
                id = id,
                state = stateInt,
                isOutgoing = isOutgoing,
                isEmergency = isEmergency,
            )
        }
        outgoingRingbackController.updateCalls(ringbackSnapshots)

        val models = callsById.entries.mapNotNull { (id, call) ->
            mapCallToModel(id, call)
        }
        val primary = CallStateMapper.pickPrimaryCall(models)
        val secondary = CallStateMapper.pickSecondaryCall(models, primary)
        val activeNonEnded = models.any { it.state != CallLifecycleState.DISCONNECTED }

        _uiState.update { current ->
            current.copy(
                primaryCall = primary,
                secondaryCall = secondary,
                allCalls = models,
                canSwap = CallStateMapper.canSwapCalls(models),
                canMerge = CallStateMapper.canMergeCalls(models),
                isInCallUiActive = activeNonEnded,
            )
        }
    }

    private fun mapCallToModel(id: String, call: Call): ActiveCallUiModel? {
        val details = call.details ?: return null
        val stateInt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            details.state
        } else {
            @Suppress("DEPRECATION")
            call.state
        }
        val state = CallStateMapper.mapState(stateInt)
        val rawNumber = details.handle?.schemeSpecificPart.orEmpty()
        val presentation = details.handlePresentation
        val isRestricted = presentation == android.telecom.TelecomManager.PRESENTATION_RESTRICTED
        val isPayphone = presentation == android.telecom.TelecomManager.PRESENTATION_PAYPHONE
        val isUnknown = presentation == android.telecom.TelecomManager.PRESENTATION_UNKNOWN || rawNumber.isBlank()
        val isSpecial = isRestricted || isPayphone || isUnknown

        val resolved = resolvedNamesById[id]
        val callerDisplayName = details.callerDisplayName?.takeIf { it.isNotBlank() }
        val isConference = details.hasProperty(Call.Details.PROPERTY_CONFERENCE)
        val formatted = if (isSpecial || isConference) "" else PhoneFormatter.formatForDisplay(rawNumber)
        val displayName = when {
            isConference -> "Conference call"
            isRestricted -> "Private number"
            isPayphone -> "Payphone"
            isUnknown -> "Unknown"
            resolved != null -> resolved.first
            callerDisplayName != null -> callerDisplayName
            else -> formatted.ifBlank { rawNumber }
        }

        val caps = details.callCapabilities
        val canHold = (caps and Call.Details.CAPABILITY_HOLD) != 0
        val canSupportHold = (caps and Call.Details.CAPABILITY_SUPPORT_HOLD) != 0
        val canMute = (caps and Call.Details.CAPABILITY_MUTE) != 0
        val canRespondText = (caps and Call.Details.CAPABILITY_RESPOND_VIA_TEXT) != 0
        val canMerge = (caps and Call.Details.CAPABILITY_MERGE_CONFERENCE) != 0 ||
            callsById.values.any { it !== call && it.conferenceableCalls.contains(call) }
        val simLabel = roleAndSimHelper.getSimLabelForHandle(details.accountHandle)
        val reason = if (state == CallLifecycleState.DISCONNECTED) {
            disconnectReasonText(details.disconnectCause)
        } else {
            null
        }

        return ActiveCallUiModel(
            id = id,
            number = if (isSpecial) "" else rawNumber,
            formattedNumber = formatted,
            displayName = displayName,
            isSpecialPresentation = isSpecial,
            photoUri = resolved?.second,
            simLabel = simLabel,
            state = state,
            connectTimeMillis = details.connectTimeMillis,
            canHold = canHold,
            canSupportHold = canSupportHold,
            canMute = canMute,
            canRespondViaText = canRespondText,
            canMerge = canMerge,
            isConference = isConference,
            cannedResponses = call.cannedTextResponses.orEmpty(),
            disconnectReason = reason,
        )
    }

    private fun disconnectReasonText(cause: DisconnectCause?): String = when (cause?.code) {
        DisconnectCause.BUSY -> "Busy"
        DisconnectCause.REJECTED -> "Declined"
        DisconnectCause.MISSED -> "Missed"
        DisconnectCause.CANCELED -> "Canceled"
        DisconnectCause.ERROR -> "Call failed"
        DisconnectCause.RESTRICTED -> "Restricted"
        DisconnectCause.LOCAL, DisconnectCause.REMOTE -> "Call ended"
        else -> "Call ended"
    }

    fun answer(callId: String? = null) {
        val call = resolveCall(callId) ?: return
        call.answer(VideoProfile.STATE_AUDIO_ONLY)
    }

    fun reject(callId: String? = null, textMessage: String? = null) {
        val call = resolveCall(callId) ?: return
        if (!textMessage.isNullOrBlank()) {
            call.reject(true, textMessage)
        } else {
            call.reject(false, null)
        }
    }

    fun disconnect(callId: String? = null) {
        val call = resolveCall(callId) ?: return
        outgoingRingbackController.silenceOnHangup(idByCall[call])
        call.disconnect()
    }

    fun toggleHold(callId: String? = null) {
        val call = resolveCall(callId) ?: return
        val currentState = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            call.details?.state
        } else {
            @Suppress("DEPRECATION")
            call.state
        }
        if (currentState == Call.STATE_HOLDING) {
            call.unhold()
        } else {
            call.hold()
        }
    }

    fun toggleMute() {
        val service = serviceRef?.get() ?: return
        service.setMuted(!_uiState.value.isMuted)
    }

    fun selectAudioRoute(route: AudioRouteOption) {
        val service = serviceRef?.get() ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && route.endpoint != null) {
            service.requestCallEndpointChange(route.endpoint, service.mainExecutor) {}
        } else if (route.legacyMask != 0) {
            @Suppress("DEPRECATION")
            service.setAudioRoute(route.legacyMask)
        }
    }

    fun playDtmf(digit: Char, callId: String? = null) {
        resolveCall(callId)?.playDtmfTone(digit)
    }

    fun stopDtmf(callId: String? = null) {
        resolveCall(callId)?.stopDtmfTone()
    }

    fun swapCalls() {
        val holding = callsById.values.firstOrNull {
            val st = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) it.details?.state else @Suppress("DEPRECATION") it.state
            st == Call.STATE_HOLDING
        }
        holding?.unhold()
    }

    fun mergeCalls() {
        val calls = callsById.values.toList()
        if (calls.size < 2) return
        val primary = calls.firstOrNull {
            val st = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) it.details?.state else @Suppress("DEPRECATION") it.state
            st == Call.STATE_ACTIVE
        } ?: calls.first()
        val target = primary.conferenceableCalls.firstOrNull() ?: calls.firstOrNull { it !== primary }
        if (target != null) {
            primary.conference(target)
        } else {
            primary.mergeConference()
        }
    }

    private fun resolveCall(callId: String?): Call? {
        if (callId != null) return callsById[callId]
        val primaryId = _uiState.value.primaryCall?.id
        return primaryId?.let { callsById[it] } ?: callsById.values.firstOrNull()
    }
}
