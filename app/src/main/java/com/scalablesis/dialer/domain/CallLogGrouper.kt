package com.scalablesis.dialer.domain

import android.provider.CallLog
import com.scalablesis.dialer.domain.model.CallHistoryFilter
import com.scalablesis.dialer.domain.model.CallLogBucket
import com.scalablesis.dialer.domain.model.CallLogEntry
import com.scalablesis.dialer.domain.model.GroupedCallEntry
import com.scalablesis.dialer.ui.components.CallDirectionKind
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Pure call-log filtering, day-bucket grouping, and repeat-call collapsing logic.
 */
object CallLogGrouper {
    private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a")
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("d MMM, h:mm a")

    fun filter(entries: List<CallLogEntry>, filter: CallHistoryFilter): List<CallLogEntry> = when (filter) {
        CallHistoryFilter.ALL -> entries
        CallHistoryFilter.MISSED -> entries.filter {
            it.direction == CallDirectionKind.MISSED || it.direction == CallDirectionKind.REJECTED
        }
        CallHistoryFilter.INCOMING -> entries.filter { it.direction == CallDirectionKind.INCOMING }
        CallHistoryFilter.OUTGOING -> entries.filter { it.direction == CallDirectionKind.OUTGOING }
    }

    fun group(
        entries: List<CallLogEntry>,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault(),
        region: String = "IN",
    ): Map<CallLogBucket, List<GroupedCallEntry>> {
        if (entries.isEmpty()) return emptyMap()
        val today = Instant.ofEpochMilli(nowMillis).atZone(zoneId).toLocalDate()
        val yesterday = today.minusDays(1)

        val sorted = entries.sortedByDescending { it.timestampMillis }
        val result = linkedMapOf<CallLogBucket, MutableList<GroupedCallEntry>>()

        for (entry in sorted) {
            val entryDate = Instant.ofEpochMilli(entry.timestampMillis).atZone(zoneId).toLocalDate()
            val bucket = when {
                entryDate == today -> CallLogBucket.TODAY
                entryDate == yesterday -> CallLogBucket.YESTERDAY
                else -> CallLogBucket.EARLIER
            }

            val list = result.getOrPut(bucket) { mutableListOf() }
            val numKey = if (isSpecialPresentation(entry.presentation)) {
                "pres_${entry.presentation}"
            } else {
                PhoneFormatter.comparisonKey(entry.number).ifEmpty { entry.number }
            }
            val last = list.lastOrNull()
            if (last != null &&
                last.direction == entry.direction &&
                last.phoneAccountId == entry.phoneAccountId &&
                last.key.endsWith(":$numKey")
            ) {
                val updated = last.copy(
                    ids = last.ids + entry.id,
                    repeatCount = last.repeatCount + 1,
                    entries = last.entries + entry,
                )
                list[list.lastIndex] = updated
            } else {
                val special = isSpecialPresentation(entry.presentation) || entry.number.isBlank()
                val formatted = if (special) null else PhoneFormatter.formatForDisplay(entry.number, region)
                val displayName = when {
                    entry.presentation == CallLog.Calls.PRESENTATION_RESTRICTED -> "Private number"
                    entry.presentation == CallLog.Calls.PRESENTATION_PAYPHONE -> "Payphone"
                    entry.presentation == CallLog.Calls.PRESENTATION_UNKNOWN || entry.number.isBlank() -> "Unknown"
                    !entry.displayName.isNullOrBlank() -> entry.displayName
                    else -> formatted ?: entry.number
                }
                list.add(
                    GroupedCallEntry(
                        key = "${bucket.name}_${entry.id}:$numKey",
                        ids = listOf(entry.id),
                        bucket = bucket,
                        number = entry.number,
                        displayName = displayName,
                        isSpecialPresentation = special,
                        formattedNumber = formatted,
                        photoUri = entry.photoUri,
                        contactId = entry.contactId,
                        direction = entry.direction,
                        latestTimestampMillis = entry.timestampMillis,
                        durationSeconds = entry.durationSeconds,
                        repeatCount = 1,
                        phoneAccountId = entry.phoneAccountId,
                        simLabel = entry.simLabel,
                        entries = listOf(entry),
                    ),
                )
            }
        }
        return result
    }

    fun formatCallTime(
        timestampMillis: Long,
        bucket: CallLogBucket,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): String {
        val dt = Instant.ofEpochMilli(timestampMillis).atZone(zoneId)
        return when (bucket) {
            CallLogBucket.TODAY, CallLogBucket.YESTERDAY -> timeFormatter.format(dt)
            CallLogBucket.EARLIER -> dateTimeFormatter.format(dt)
        }
    }

    fun formatExactDateTime(
        timestampMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): String {
        val dt = Instant.ofEpochMilli(timestampMillis).atZone(zoneId)
        return DateTimeFormatter.ofPattern("EEE, d MMM yyyy · h:mm:ss a").format(dt)
    }

    fun isSpecialPresentation(presentation: Int): Boolean =
        presentation == CallLog.Calls.PRESENTATION_RESTRICTED ||
            presentation == CallLog.Calls.PRESENTATION_UNKNOWN ||
            presentation == CallLog.Calls.PRESENTATION_PAYPHONE
}
