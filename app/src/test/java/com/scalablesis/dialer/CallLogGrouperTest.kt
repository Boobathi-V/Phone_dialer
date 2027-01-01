package com.scalablesis.dialer

import android.provider.CallLog
import com.scalablesis.dialer.domain.CallLogGrouper
import com.scalablesis.dialer.domain.model.CallHistoryFilter
import com.scalablesis.dialer.domain.model.CallLogBucket
import com.scalablesis.dialer.domain.model.CallLogEntry
import com.scalablesis.dialer.ui.components.CallDirectionKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class CallLogGrouperTest {
    private val zone = ZoneId.of("Asia/Kolkata")
    private val now = ZonedDateTime.of(2027, 1, 1, 14, 0, 0, 0, zone).toInstant().toEpochMilli()

    private fun entry(
        id: Long,
        number: String,
        dir: CallDirectionKind,
        millisAgo: Long,
        presentation: Int = CallLog.Calls.PRESENTATION_ALLOWED,
        sim: String = "1",
    ) = CallLogEntry(
        id = id,
        number = number,
        presentation = presentation,
        displayName = null,
        photoUri = null,
        contactId = null,
        direction = dir,
        timestampMillis = now - millisAgo,
        durationSeconds = 30,
        phoneAccountId = sim,
        simLabel = "SIM $sim",
    )

    @Test
    fun `groups entries into Today Yesterday and Earlier and collapses repeats`() {
        val list = listOf(
            entry(1, "+919876543210", CallDirectionKind.MISSED, 5 * 60_000L),
            entry(2, "9876543210", CallDirectionKind.MISSED, 15 * 60_000L),
            entry(3, "+919444012345", CallDirectionKind.OUTGOING, 25 * 3600_000L),
            entry(4, "", CallDirectionKind.INCOMING, 4 * 86400_000L, presentation = CallLog.Calls.PRESENTATION_RESTRICTED),
        )

        val grouped = CallLogGrouper.group(list, nowMillis = now, zoneId = zone, region = "IN")
        assertEquals(1, grouped[CallLogBucket.TODAY]?.size)
        assertEquals(2, grouped[CallLogBucket.TODAY]?.first()?.repeatCount)
        assertEquals(1, grouped[CallLogBucket.YESTERDAY]?.size)
        assertEquals("Private number", grouped[CallLogBucket.EARLIER]?.first()?.displayName)
    }

    @Test
    fun `filters by Missed Incoming and Outgoing accurately`() {
        val list = listOf(
            entry(1, "111", CallDirectionKind.MISSED, 1000),
            entry(2, "222", CallDirectionKind.REJECTED, 2000),
            entry(3, "333", CallDirectionKind.INCOMING, 3000),
            entry(4, "444", CallDirectionKind.OUTGOING, 4000),
        )
        assertEquals(4, CallLogGrouper.filter(list, CallHistoryFilter.ALL).size)
        assertEquals(2, CallLogGrouper.filter(list, CallHistoryFilter.MISSED).size)
        assertEquals(1, CallLogGrouper.filter(list, CallHistoryFilter.INCOMING).size)
        assertEquals(1, CallLogGrouper.filter(list, CallHistoryFilter.OUTGOING).size)
        assertTrue(CallLogGrouper.filter(emptyList(), CallHistoryFilter.ALL).isEmpty())
    }
}
