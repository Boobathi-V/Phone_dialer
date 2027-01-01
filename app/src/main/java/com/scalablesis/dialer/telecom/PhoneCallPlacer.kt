package com.scalablesis.dialer.telecom

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.telecom.TelecomManager
import com.scalablesis.dialer.domain.PhoneFormatter
import com.scalablesis.dialer.domain.model.SimAccountInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

sealed class PlaceCallResult {
    data object Placed : PlaceCallResult()
    data object RoutedEmergencyToSystem : PlaceCallResult()
    data object MissingPermission : PlaceCallResult()
    data object EmptyNumber : PlaceCallResult()
    data object Failed : PlaceCallResult()
}

@Singleton
class PhoneCallPlacer @Inject constructor(
    @ApplicationContext private val context: Context,
    private val roleAndSimHelper: TelecomRoleAndSimHelper,
) {
    /**
     * Places a real call via TelecomManager.placeCall.
     * Routes emergency numbers through the system dialer intent without bypassing Android's emergency path.
     * Never logs phone numbers.
     */
    @SuppressLint("MissingPermission")
    fun placeCall(rawNumber: String, simAccount: SimAccountInfo? = null): PlaceCallResult {
        val cleaned = PhoneFormatter.stripNonDialChars(rawNumber)
        if (cleaned.isEmpty()) return PlaceCallResult.EmptyNumber

        val uri = Uri.fromParts("tel", cleaned, null)

        if (roleAndSimHelper.isEmergencyNumber(cleaned)) {
            val emergencyIntent = Intent(Intent.ACTION_DIAL, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            return runCatching {
                context.startActivity(emergencyIntent)
                PlaceCallResult.RoutedEmergencyToSystem
            }.getOrDefault(PlaceCallResult.Failed)
        }

        if (!roleAndSimHelper.hasPermission(Manifest.permission.CALL_PHONE)) {
            return PlaceCallResult.MissingPermission
        }

        val telecomManager = context.getSystemService(TelecomManager::class.java)
            ?: return PlaceCallResult.Failed

        val extras = Bundle().apply {
            if (simAccount != null) {
                roleAndSimHelper.resolvePhoneAccountHandle(simAccount)?.let { handle ->
                    putParcelable(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, handle)
                }
            }
        }

        return runCatching {
            telecomManager.placeCall(uri, extras)
            PlaceCallResult.Placed
        }.getOrDefault(PlaceCallResult.Failed)
    }
}
