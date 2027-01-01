package com.scalablesis.dialer.data

import android.content.ContentValues
import android.content.Context
import android.provider.BlockedNumberContract
import com.scalablesis.dialer.domain.model.BlockedNumberItem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BlockedNumbersRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun canBlockNumbers(): Boolean = runCatching {
        BlockedNumberContract.canCurrentUserBlockNumbers(context)
    }.getOrDefault(false)

    suspend fun loadBlockedNumbers(isDefaultDialer: Boolean): List<BlockedNumberItem> =
        withContext(Dispatchers.IO) {
            if (!isDefaultDialer || !canBlockNumbers()) return@withContext emptyList()
            val list = mutableListOf<BlockedNumberItem>()
            runCatching {
                val projection = arrayOf(
                    BlockedNumberContract.BlockedNumbers.COLUMN_ID,
                    BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER,
                    BlockedNumberContract.BlockedNumbers.COLUMN_E164_NUMBER,
                )
                context.contentResolver.query(
                    BlockedNumberContract.BlockedNumbers.CONTENT_URI,
                    projection,
                    null,
                    null,
                    "${BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER} ASC",
                )?.use { c ->
                    while (c.moveToNext()) {
                        list.add(
                            BlockedNumberItem(
                                id = c.getLong(0),
                                originalNumber = c.getString(1) ?: "",
                                e164Number = c.getString(2),
                            ),
                        )
                    }
                }
            }
            list
        }

    suspend fun blockNumber(number: String, isDefaultDialer: Boolean): Boolean =
        withContext(Dispatchers.IO) {
            if (!isDefaultDialer || !canBlockNumbers() || number.isBlank()) return@withContext false
            runCatching {
                val values = ContentValues().apply {
                    put(BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER, number.trim())
                }
                context.contentResolver.insert(BlockedNumberContract.BlockedNumbers.CONTENT_URI, values) != null
            }.getOrDefault(false)
        }

    suspend fun unblockNumber(number: String, isDefaultDialer: Boolean): Boolean =
        withContext(Dispatchers.IO) {
            if (!isDefaultDialer || !canBlockNumbers() || number.isBlank()) return@withContext false
            runCatching {
                BlockedNumberContract.unblock(context, number.trim()) > 0
            }.getOrDefault(false)
        }

    suspend fun isBlocked(number: String, isDefaultDialer: Boolean): Boolean =
        withContext(Dispatchers.IO) {
            if (!isDefaultDialer || !canBlockNumbers() || number.isBlank()) return@withContext false
            runCatching {
                BlockedNumberContract.isBlocked(context, number.trim())
            }.getOrDefault(false)
        }
}
