package com.scalablesis.dialer

import android.telecom.Call
import com.scalablesis.dialer.telecom.OutgoingRingbackPolicy
import com.scalablesis.dialer.telecom.RingbackCallSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OutgoingRingbackPolicyTest {

    @Test
    fun `single outgoing dialing non-emergency call is eligible`() {
        val id = OutgoingRingbackPolicy.eligibleCallId(
            listOf(
                RingbackCallSnapshot("c1", Call.STATE_DIALING, isOutgoing = true, isEmergency = false),
            ),
        )
        assertEquals("c1", id)
    }

    @Test
    fun `emergency outgoing call is skipped`() {
        val id = OutgoingRingbackPolicy.eligibleCallId(
            listOf(
                RingbackCallSnapshot("c1", Call.STATE_DIALING, isOutgoing = true, isEmergency = true),
            ),
        )
        assertNull(id)
    }

    @Test
    fun `incoming call and SIM selection state are skipped`() {
        assertNull(
            OutgoingRingbackPolicy.eligibleCallId(
                listOf(RingbackCallSnapshot("c1", Call.STATE_RINGING, isOutgoing = false, isEmergency = false)),
            ),
        )
        assertNull(
            OutgoingRingbackPolicy.eligibleCallId(
                listOf(RingbackCallSnapshot("c1", Call.STATE_SELECT_PHONE_ACCOUNT, isOutgoing = true, isEmergency = false)),
            ),
        )
    }

    @Test
    fun `active holding and disconnected states stop playback`() {
        for (st in listOf(Call.STATE_ACTIVE, Call.STATE_HOLDING, Call.STATE_DISCONNECTING, Call.STATE_DISCONNECTED)) {
            assertNull(
                OutgoingRingbackPolicy.eligibleCallId(
                    listOf(RingbackCallSnapshot("c1", st, isOutgoing = true, isEmergency = false)),
                ),
            )
        }
    }

    @Test
    fun `second active or held call suppresses playback`() {
        val id = OutgoingRingbackPolicy.eligibleCallId(
            listOf(
                RingbackCallSnapshot("c1", Call.STATE_HOLDING, isOutgoing = false, isEmergency = false),
                RingbackCallSnapshot("c2", Call.STATE_DIALING, isOutgoing = true, isEmergency = false),
            ),
        )
        assertNull(id)
    }

    @Test
    fun `empty call list returns null`() {
        assertNull(OutgoingRingbackPolicy.eligibleCallId(emptyList()))
    }
}
