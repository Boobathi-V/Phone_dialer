package com.scalablesis.dialer

import android.telecom.Call
import android.telecom.CallAudioState
import com.scalablesis.dialer.telecom.ActiveCallUiModel
import com.scalablesis.dialer.telecom.AudioRouteType
import com.scalablesis.dialer.telecom.CallLifecycleState
import com.scalablesis.dialer.telecom.CallStateMapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CallStateMapperTest {

    private fun fakeCall(id: String, state: CallLifecycleState, canMerge: Boolean = false) = ActiveCallUiModel(
        id = id,
        number = "9876543210",
        formattedNumber = "98765 43210",
        displayName = "Caller $id",
        isSpecialPresentation = false,
        photoUri = null,
        simLabel = "SIM 1",
        state = state,
        connectTimeMillis = 0L,
        canHold = true,
        canSupportHold = true,
        canMute = true,
        canRespondViaText = false,
        canMerge = canMerge,
        isConference = false,
        cannedResponses = emptyList(),
        disconnectReason = null,
    )

    @Test
    fun `maps Android Telecom state constants correctly`() {
        assertEquals(CallLifecycleState.RINGING, CallStateMapper.mapState(Call.STATE_RINGING))
        assertEquals(CallLifecycleState.DIALING, CallStateMapper.mapState(Call.STATE_DIALING))
        assertEquals(CallLifecycleState.ACTIVE, CallStateMapper.mapState(Call.STATE_ACTIVE))
        assertEquals(CallLifecycleState.HOLDING, CallStateMapper.mapState(Call.STATE_HOLDING))
        assertEquals(CallLifecycleState.DISCONNECTED, CallStateMapper.mapState(Call.STATE_DISCONNECTED))
    }

    @Test
    fun `pickPrimaryCall prioritizes ringing over active over holding`() {
        val held = fakeCall("1", CallLifecycleState.HOLDING)
        val active = fakeCall("2", CallLifecycleState.ACTIVE)
        val ringing = fakeCall("3", CallLifecycleState.RINGING)

        assertEquals(ringing, CallStateMapper.pickPrimaryCall(listOf(held, active, ringing)))
        assertEquals(active, CallStateMapper.pickPrimaryCall(listOf(held, active)))
        assertEquals(held, CallStateMapper.pickPrimaryCall(listOf(held)))
    }

    @Test
    fun `canSwap and canMerge detect multi-call transitions accurately`() {
        val active = fakeCall("1", CallLifecycleState.ACTIVE, canMerge = true)
        val holding = fakeCall("2", CallLifecycleState.HOLDING, canMerge = true)

        assertTrue(CallStateMapper.canSwapCalls(listOf(active, holding)))
        assertTrue(CallStateMapper.canMergeCalls(listOf(active, holding)))
        assertFalse(CallStateMapper.canSwapCalls(listOf(active)))
        assertFalse(CallStateMapper.canMergeCalls(listOf(active)))
    }

    @Test
    fun `mapLegacyRoutes extracts earpiece bluetooth and speaker`() {
        val mask = CallAudioState.ROUTE_EARPIECE or CallAudioState.ROUTE_BLUETOOTH or CallAudioState.ROUTE_SPEAKER
        val routes = CallStateMapper.mapLegacyRoutes(mask)
        assertEquals(3, routes.size)
        assertTrue(routes.any { it.type == AudioRouteType.BLUETOOTH })
        assertTrue(routes.any { it.type == AudioRouteType.SPEAKER })
        assertTrue(routes.any { it.type == AudioRouteType.EARPIECE })
    }
}
