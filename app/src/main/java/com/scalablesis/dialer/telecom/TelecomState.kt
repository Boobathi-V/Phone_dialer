package com.scalablesis.dialer.telecom

import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.CallEndpoint
import android.os.Build

enum class CallLifecycleState(val label: String) {
    RINGING("Incoming call"),
    DIALING("Dialing…"),
    CONNECTING("Connecting…"),
    ACTIVE("Connected"),
    HOLDING("On hold"),
    DISCONNECTING("Ending…"),
    DISCONNECTED("Ended"),
}

enum class AudioRouteType(val label: String) {
    EARPIECE("Phone"),
    SPEAKER("Speaker"),
    WIRED_HEADSET("Headset"),
    BLUETOOTH("Bluetooth"),
    STREAMING("Streaming"),
}

data class AudioRouteOption(
    val id: String,
    val type: AudioRouteType,
    val label: String,
    val legacyMask: Int = 0,
    val endpoint: CallEndpoint? = null,
)

data class ActiveCallUiModel(
    val id: String,
    val number: String,
    val formattedNumber: String,
    val displayName: String,
    val isSpecialPresentation: Boolean,
    val photoUri: String?,
    val simLabel: String?,
    val state: CallLifecycleState,
    val connectTimeMillis: Long,
    val canHold: Boolean,
    val canSupportHold: Boolean,
    val canMute: Boolean,
    val canRespondViaText: Boolean,
    val canMerge: Boolean,
    val isConference: Boolean,
    val cannedResponses: List<String>,
    val disconnectReason: String?,
)

data class InCallUiState(
    val primaryCall: ActiveCallUiModel? = null,
    val secondaryCall: ActiveCallUiModel? = null,
    val allCalls: List<ActiveCallUiModel> = emptyList(),
    val isMuted: Boolean = false,
    val activeAudioRoute: AudioRouteOption = AudioRouteOption(
        id = "earpiece",
        type = AudioRouteType.EARPIECE,
        label = "Phone",
        legacyMask = CallAudioState.ROUTE_EARPIECE,
    ),
    val availableAudioRoutes: List<AudioRouteOption> = emptyList(),
    val canSwap: Boolean = false,
    val canMerge: Boolean = false,
    val isInCallUiActive: Boolean = false,
)

/**
 * Pure mapper converting Android Telecom call states & capabilities into immutable UI state.
 * Kept free of Context so transitions are directly unit-testable.
 */
object CallStateMapper {
    fun mapState(telecomState: Int): CallLifecycleState = when (telecomState) {
        Call.STATE_RINGING -> CallLifecycleState.RINGING
        Call.STATE_DIALING -> CallLifecycleState.DIALING
        Call.STATE_CONNECTING, Call.STATE_SELECT_PHONE_ACCOUNT -> CallLifecycleState.CONNECTING
        Call.STATE_ACTIVE -> CallLifecycleState.ACTIVE
        Call.STATE_HOLDING -> CallLifecycleState.HOLDING
        Call.STATE_DISCONNECTING -> CallLifecycleState.DISCONNECTING
        Call.STATE_DISCONNECTED -> CallLifecycleState.DISCONNECTED
        else -> CallLifecycleState.CONNECTING
    }

    fun pickPrimaryCall(calls: List<ActiveCallUiModel>): ActiveCallUiModel? {
        if (calls.isEmpty()) return null
        // Priority: Incoming ringing > Active > Dialing/Connecting > Holding > Disconnecting > Disconnected
        return calls.firstOrNull { it.state == CallLifecycleState.RINGING }
            ?: calls.firstOrNull { it.state == CallLifecycleState.ACTIVE }
            ?: calls.firstOrNull { it.state == CallLifecycleState.DIALING || it.state == CallLifecycleState.CONNECTING }
            ?: calls.firstOrNull { it.state == CallLifecycleState.HOLDING }
            ?: calls.firstOrNull { it.state == CallLifecycleState.DISCONNECTING }
            ?: calls.first()
    }

    fun pickSecondaryCall(
        calls: List<ActiveCallUiModel>,
        primary: ActiveCallUiModel?,
    ): ActiveCallUiModel? {
        if (primary == null) return null
        return calls.firstOrNull { it.id != primary.id && it.state != CallLifecycleState.DISCONNECTED }
    }

    fun canSwapCalls(calls: List<ActiveCallUiModel>): Boolean {
        val active = calls.count { it.state == CallLifecycleState.ACTIVE }
        val holding = calls.count { it.state == CallLifecycleState.HOLDING }
        return active >= 1 && holding >= 1
    }

    fun canMergeCalls(calls: List<ActiveCallUiModel>): Boolean =
        calls.size >= 2 && calls.any { it.canMerge }

    fun mapEndpointType(type: Int): AudioRouteType = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> when (type) {
            CallEndpoint.TYPE_EARPIECE -> AudioRouteType.EARPIECE
            CallEndpoint.TYPE_BLUETOOTH -> AudioRouteType.BLUETOOTH
            CallEndpoint.TYPE_WIRED_HEADSET -> AudioRouteType.WIRED_HEADSET
            CallEndpoint.TYPE_SPEAKER -> AudioRouteType.SPEAKER
            CallEndpoint.TYPE_STREAMING -> AudioRouteType.STREAMING
            else -> AudioRouteType.EARPIECE
        }
        else -> AudioRouteType.EARPIECE
    }

    fun mapLegacyRoutes(routeMask: Int): List<AudioRouteOption> {
        val list = mutableListOf<AudioRouteOption>()
        if ((routeMask and CallAudioState.ROUTE_EARPIECE) != 0) {
            list.add(AudioRouteOption("earpiece", AudioRouteType.EARPIECE, "Phone", CallAudioState.ROUTE_EARPIECE))
        }
        if ((routeMask and CallAudioState.ROUTE_WIRED_HEADSET) != 0) {
            list.add(AudioRouteOption("wired", AudioRouteType.WIRED_HEADSET, "Headset", CallAudioState.ROUTE_WIRED_HEADSET))
        }
        if ((routeMask and CallAudioState.ROUTE_BLUETOOTH) != 0) {
            list.add(AudioRouteOption("bluetooth", AudioRouteType.BLUETOOTH, "Bluetooth", CallAudioState.ROUTE_BLUETOOTH))
        }
        if ((routeMask and CallAudioState.ROUTE_SPEAKER) != 0) {
            list.add(AudioRouteOption("speaker", AudioRouteType.SPEAKER, "Speaker", CallAudioState.ROUTE_SPEAKER))
        }
        return list
    }

    fun mapLegacyActiveRoute(route: Int): AudioRouteOption = when (route) {
        CallAudioState.ROUTE_SPEAKER -> AudioRouteOption("speaker", AudioRouteType.SPEAKER, "Speaker", route)
        CallAudioState.ROUTE_BLUETOOTH -> AudioRouteOption("bluetooth", AudioRouteType.BLUETOOTH, "Bluetooth", route)
        CallAudioState.ROUTE_WIRED_HEADSET -> AudioRouteOption("wired", AudioRouteType.WIRED_HEADSET, "Headset", route)
        else -> AudioRouteOption("earpiece", AudioRouteType.EARPIECE, "Phone", CallAudioState.ROUTE_EARPIECE)
    }
}
