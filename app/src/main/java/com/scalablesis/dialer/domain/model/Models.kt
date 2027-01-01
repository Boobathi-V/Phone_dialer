package com.scalablesis.dialer.domain.model

import com.scalablesis.dialer.ui.components.CallDirectionKind

data class PhoneNumberItem(
    val number: String,
    val label: String,
    val normalized: String,
    val isPrimary: Boolean = false,
)

data class ContactItem(
    val id: Long,
    val lookupKey: String,
    val displayName: String,
    val photoUri: String?,
    val starred: Boolean,
    val primaryNumber: String?,
    val numbers: List<PhoneNumberItem>,
    val primaryDisplay: String? = null,
)

data class CallLogEntry(
    val id: Long,
    val number: String,
    val presentation: Int,
    val displayName: String?,
    val photoUri: String?,
    val contactId: Long?,
    val direction: CallDirectionKind,
    val timestampMillis: Long,
    val durationSeconds: Long,
    val phoneAccountId: String?,
    val simLabel: String?,
)

enum class CallLogBucket(val title: String) {
    TODAY("Today"),
    YESTERDAY("Yesterday"),
    EARLIER("Earlier"),
}

enum class CallHistoryFilter(val label: String) {
    ALL("All"),
    MISSED("Missed"),
    INCOMING("Incoming"),
    OUTGOING("Outgoing"),
}

data class GroupedCallEntry(
    val key: String,
    val ids: List<Long>,
    val bucket: CallLogBucket,
    val number: String,
    val displayName: String,
    val isSpecialPresentation: Boolean,
    val formattedNumber: String?,
    val photoUri: String?,
    val contactId: Long?,
    val direction: CallDirectionKind,
    val latestTimestampMillis: Long,
    val durationSeconds: Long,
    val repeatCount: Int,
    val phoneAccountId: String?,
    val simLabel: String?,
    val entries: List<CallLogEntry>,
)

data class SimAccountInfo(
    val id: String,
    val componentName: String,
    val label: String,
    val slotIndex: Int,
    val isSystemDefault: Boolean,
)

enum class SimPreferenceMode {
    ASK_EVERY_TIME,
    SYSTEM_DEFAULT,
    SPECIFIC,
}

data class T9MatchResult(
    val contact: ContactItem,
    val matchedNumber: String,
    val nameHighlightRange: IntRange?,
    val numberHighlightRange: IntRange?,
    val score: Int,
)

data class BlockedNumberItem(
    val id: Long,
    val originalNumber: String,
    val e164Number: String?,
)

data class PermissionSnapshot(
    val isDefaultDialer: Boolean,
    val hasReadContacts: Boolean,
    val hasWriteContacts: Boolean,
    val hasReadCallLog: Boolean,
    val hasWriteCallLog: Boolean,
    val hasCallPhone: Boolean,
    val hasReadPhoneState: Boolean,
    val hasPostNotifications: Boolean,
    val hasBluetoothConnect: Boolean,
    val canUseFullScreenIntent: Boolean,
) {
    val canReadCallLogNow: Boolean
        get() = isDefaultDialer && hasReadCallLog
}
