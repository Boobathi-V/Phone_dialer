package com.scalablesis.dialer

import android.telecom.Call
import com.scalablesis.dialer.telecom.ClipSession
import com.scalablesis.dialer.telecom.OutgoingRingbackPolicy
import com.scalablesis.dialer.telecom.RingbackCallSnapshot
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipSessionTest {
    private val session = ClipSession()

    @Test fun enabledPreferenceCanArriveAfterDialingStarts() {
        session.update("first", false)
        assertFalse(session.wantsPlayback())
        assertTrue(session.update(session.target, true))
        assertTrue(session.wantsPlayback())
        assertFalse(session.update("first", true))
    }

    @Test fun delayedPreferenceCannotRestartAnEndedCall() {
        session.update("first", false)
        session.update(null, false)
        session.update(session.target, true)
        assertFalse(session.wantsPlayback())
    }

    @Test fun detailsUpdatesDoNotUndoSilenceAndReplayIsExplicit() {
        session.update("first", true)
        session.toggle()
        repeat(10) { assertFalse(session.update("first", true)) }
        assertFalse(session.wantsPlayback())
        session.toggle()
        assertTrue(session.wantsPlayback())
    }

    @Test fun silenceLastsForOneCall() {
        session.update("first", true)
        session.toggle()
        session.update("second", true)
        assertTrue(session.wantsPlayback())
    }

    @Test fun disablingDuringDialingPreventsReplay() {
        session.update("first", true)
        session.update("first", false)
        session.toggle()
        assertFalse(session.wantsPlayback())
    }

    @Test fun answerOrCancellationRevokesPendingPlayback() {
        fun change(state: Int) {
            val calls = listOf(RingbackCallSnapshot("first", state, isOutgoing = true, isEmergency = false))
            session.update(OutgoingRingbackPolicy.eligibleCallId(calls), true)
        }
        for (end in listOf(Call.STATE_ACTIVE, Call.STATE_DISCONNECTING, Call.STATE_DISCONNECTED)) {
            change(Call.STATE_DIALING)
            assertTrue(session.wantsPlayback())
            change(end)
            assertFalse(session.wantsPlayback())
        }
    }
}
