package com.scalablesis.dialer.data

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.core.net.toUri
import com.scalablesis.dialer.domain.PhoneFormatter
import com.scalablesis.dialer.domain.model.ContactItem
import com.scalablesis.dialer.domain.model.PhoneNumberItem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContactsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun loadContacts(): List<ContactItem> = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val numbersByContact = linkedMapOf<Long, MutableList<PhoneNumberItem>>()
        val contactMeta = linkedMapOf<Long, Triple<String, String, Triple<String?, Boolean, String?>>>()

        // Query phone numbers table so we only show callable contacts with all labelled numbers.
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
            ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI,
            ContactsContract.CommonDataKinds.Phone.STARRED,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.TYPE,
            ContactsContract.CommonDataKinds.Phone.LABEL,
            ContactsContract.CommonDataKinds.Phone.IS_PRIMARY,
        )

        runCatching {
            resolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY} COLLATE NOCASE ASC",
            )?.use { cursor ->
                val idxId = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                val idxLookup = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY)
                val idxName = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY)
                val idxPhoto = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI)
                val idxStarred = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.STARRED)
                val idxNumber = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val idxType = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.TYPE)
                val idxLabel = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.LABEL)
                val idxPrimary = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.IS_PRIMARY)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idxId)
                    val lookup = cursor.getString(idxLookup) ?: ""
                    val name = cursor.getString(idxName)?.takeIf { it.isNotBlank() } ?: "Unnamed"
                    val photo = cursor.getString(idxPhoto)
                    val starred = cursor.getInt(idxStarred) == 1
                    val rawNumber = cursor.getString(idxNumber)?.trim().orEmpty()
                    if (rawNumber.isEmpty()) continue

                    val type = cursor.getInt(idxType)
                    val customLabel = cursor.getString(idxLabel)
                    val label = ContactsContract.CommonDataKinds.Phone
                        .getTypeLabel(context.resources, type, customLabel)
                        .toString()
                    val isPrimary = cursor.getInt(idxPrimary) == 1
                    val normalized = PhoneFormatter.comparisonKey(rawNumber)

                    contactMeta.putIfAbsent(id, Triple(lookup, name, Triple(photo, starred, null)))
                    val nums = numbersByContact.getOrPut(id) { mutableListOf() }
                    if (nums.none { it.normalized == normalized && it.normalized.isNotEmpty() || it.number == rawNumber }) {
                        nums.add(
                            PhoneNumberItem(
                                number = rawNumber,
                                label = label,
                                normalized = normalized,
                                isPrimary = isPrimary,
                            ),
                        )
                    }
                }
            }
        }

        val region = PhoneFormatter.defaultRegion(java.util.Locale.getDefault().country)
        contactMeta.map { (id, meta) ->
            val nums = numbersByContact[id].orEmpty()
            val primary = nums.firstOrNull { it.isPrimary }?.number ?: nums.firstOrNull()?.number
            ContactItem(
                id = id,
                lookupKey = meta.first,
                displayName = meta.second,
                photoUri = meta.third.first,
                starred = meta.third.second,
                primaryNumber = primary,
                primaryDisplay = primary?.let { PhoneFormatter.formatForDisplay(it, region) },
                numbers = nums,
            )
        }
    }

    suspend fun setStarred(contactId: Long, starred: Boolean): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val uri = ContentUris.withAppendedId(ContactsContract.Contacts.CONTENT_URI, contactId)
            val values = ContentValues().apply {
                put(ContactsContract.Contacts.STARRED, if (starred) 1 else 0)
            }
            context.contentResolver.update(uri, values, null, null) > 0
        }.getOrDefault(false)
    }

    suspend fun deleteContact(contactId: Long): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val uri = ContentUris.withAppendedId(ContactsContract.Contacts.CONTENT_URI, contactId)
            context.contentResolver.delete(uri, null, null) > 0
        }.getOrDefault(false)
    }

    suspend fun lookupContactByNumber(number: String): ContactItem? = withContext(Dispatchers.IO) {
        if (number.isBlank()) return@withContext null
        runCatching {
            val uri = Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                Uri.encode(number),
            )
            val projection = arrayOf(
                ContactsContract.PhoneLookup._ID,
                ContactsContract.PhoneLookup.LOOKUP_KEY,
                ContactsContract.PhoneLookup.DISPLAY_NAME,
                ContactsContract.PhoneLookup.PHOTO_THUMBNAIL_URI,
                ContactsContract.PhoneLookup.STARRED,
            )
            context.contentResolver.query(uri, projection, null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    ContactItem(
                        id = c.getLong(0),
                        lookupKey = c.getString(1) ?: "",
                        displayName = c.getString(2) ?: number,
                        photoUri = c.getString(3),
                        starred = c.getInt(4) == 1,
                        primaryNumber = number,
                        numbers = listOf(
                            PhoneNumberItem(
                                number = number,
                                label = "Phone",
                                normalized = PhoneFormatter.comparisonKey(number),
                                isPrimary = true,
                            ),
                        ),
                    )
                } else {
                    null
                }
            }
        }.getOrNull()
    }

    fun buildInsertContactIntent(phoneNumber: String? = null): Intent =
        Intent(Intent.ACTION_INSERT, ContactsContract.Contacts.CONTENT_URI).apply {
            if (!phoneNumber.isNullOrBlank()) {
                putExtra(ContactsContract.Intents.Insert.PHONE, phoneNumber)
            }
        }

    fun buildEditContactIntent(contactId: Long, lookupKey: String): Intent {
        val uri = ContactsContract.Contacts.getLookupUri(contactId, lookupKey)
        return Intent(Intent.ACTION_EDIT).apply {
            setDataAndType(uri, ContactsContract.Contacts.CONTENT_ITEM_TYPE)
            putExtra("finishActivityOnSaveCompleted", true)
        }
    }

    fun buildShareContactIntent(contact: ContactItem): Intent {
        val text = buildString {
            append(contact.displayName)
            contact.numbers.forEach { append("\n${it.label}: ${it.number}") }
        }
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
    }

    fun buildSmsIntent(number: String): Intent =
        Intent(Intent.ACTION_SENDTO, "smsto:${Uri.encode(number)}".toUri())
}
