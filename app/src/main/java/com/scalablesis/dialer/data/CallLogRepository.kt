package com.scalablesis.dialer.data

import android.content.Context
import android.provider.CallLog
import com.scalablesis.dialer.domain.PhoneFormatter
import com.scalablesis.dialer.domain.model.CallLogEntry
import com.scalablesis.dialer.domain.model.ContactItem
import com.scalablesis.dialer.domain.model.SimAccountInfo
import com.scalablesis.dialer.ui.components.CallDirectionKind
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CallLogRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    /**
     * Reads call log entries ONLY when the caller has verified that the app currently holds
     * RoleManager.ROLE_DIALER AND has READ_CALL_LOG permission.
     */
    suspend fun loadRecentCalls(
        isDefaultDialer: Boolean,
        hasReadCallLogPermission: Boolean,
        contacts: List<ContactItem>,
        simAccounts: List<SimAccountInfo>,
        limit: Int = 250,
    ): List<CallLogEntry> = withContext(Dispatchers.IO) {
        if (!isDefaultDialer || !hasReadCallLogPermission) {
            return@withContext emptyList()
        }

        val contactByNorm = buildMap<String, ContactItem> {
            for (c in contacts) {
                for (n in c.numbers) {
                    if (n.normalized.isNotEmpty()) {
                        putIfAbsent(n.normalized, c)
                    }
                }
            }
        }
        val simById = simAccounts.associateBy { it.id }

        val projection = arrayOf(
            CallLog.Calls._ID,
            CallLog.Calls.NUMBER,
            CallLog.Calls.NUMBER_PRESENTATION,
            CallLog.Calls.CACHED_NAME,
            CallLog.Calls.CACHED_PHOTO_URI,
            CallLog.Calls.TYPE,
            CallLog.Calls.DATE,
            CallLog.Calls.DURATION,
            CallLog.Calls.PHONE_ACCOUNT_ID,
        )

        val entries = mutableListOf<CallLogEntry>()
        runCatching {
            context.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                projection,
                null,
                null,
                "${CallLog.Calls.DATE} DESC",
            )?.use { cursor ->
                val idxId = cursor.getColumnIndexOrThrow(CallLog.Calls._ID)
                val idxNum = cursor.getColumnIndexOrThrow(CallLog.Calls.NUMBER)
                val idxPres = cursor.getColumnIndexOrThrow(CallLog.Calls.NUMBER_PRESENTATION)
                val idxName = cursor.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME)
                val idxPhoto = cursor.getColumnIndexOrThrow(CallLog.Calls.CACHED_PHOTO_URI)
                val idxType = cursor.getColumnIndexOrThrow(CallLog.Calls.TYPE)
                val idxDate = cursor.getColumnIndexOrThrow(CallLog.Calls.DATE)
                val idxDur = cursor.getColumnIndexOrThrow(CallLog.Calls.DURATION)
                val idxAcc = cursor.getColumnIndexOrThrow(CallLog.Calls.PHONE_ACCOUNT_ID)

                var count = 0
                while (cursor.moveToNext() && count < limit) {
                    count++
                    val id = cursor.getLong(idxId)
                    val number = cursor.getString(idxNum) ?: ""
                    val presentation = cursor.getInt(idxPres)
                    val cachedName = cursor.getString(idxName)?.takeIf { it.isNotBlank() }
                    val cachedPhoto = cursor.getString(idxPhoto)
                    val rawType = cursor.getInt(idxType)
                    val date = cursor.getLong(idxDate)
                    val duration = cursor.getLong(idxDur)
                    val accountId = cursor.getString(idxAcc)

                    val matchedContact = if (number.isNotBlank()) {
                        contactByNorm[PhoneFormatter.comparisonKey(number)]
                    } else {
                        null
                    }
                    val direction = mapCallType(rawType)
                    val simLabel = accountId?.let { simById[it]?.label }

                    entries.add(
                        CallLogEntry(
                            id = id,
                            number = number,
                            presentation = presentation,
                            displayName = matchedContact?.displayName ?: cachedName,
                            photoUri = matchedContact?.photoUri ?: cachedPhoto,
                            contactId = matchedContact?.id,
                            direction = direction,
                            timestampMillis = date,
                            durationSeconds = duration,
                            phoneAccountId = accountId,
                            simLabel = simLabel,
                        ),
                    )
                }
            }
        }
        entries
    }

    suspend fun deleteCallLogIds(
        ids: List<Long>,
        isDefaultDialer: Boolean,
        hasWriteCallLogPermission: Boolean,
    ): Boolean = withContext(Dispatchers.IO) {
        if (!isDefaultDialer || !hasWriteCallLogPermission || ids.isEmpty()) return@withContext false
        runCatching {
            val placeholders = ids.joinToString(",") { "?" }
            val args = ids.map { it.toString() }.toTypedArray()
            context.contentResolver.delete(
                CallLog.Calls.CONTENT_URI,
                "${CallLog.Calls._ID} IN ($placeholders)",
                args,
            ) > 0
        }.getOrDefault(false)
    }

    private fun mapCallType(type: Int): CallDirectionKind = when (type) {
        CallLog.Calls.INCOMING_TYPE -> CallDirectionKind.INCOMING
        CallLog.Calls.OUTGOING_TYPE -> CallDirectionKind.OUTGOING
        CallLog.Calls.MISSED_TYPE -> CallDirectionKind.MISSED
        CallLog.Calls.REJECTED_TYPE -> CallDirectionKind.REJECTED
        CallLog.Calls.BLOCKED_TYPE -> CallDirectionKind.BLOCKED
        else -> CallDirectionKind.INCOMING
    }
}
