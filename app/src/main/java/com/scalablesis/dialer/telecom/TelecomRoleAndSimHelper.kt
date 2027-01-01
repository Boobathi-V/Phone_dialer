package com.scalablesis.dialer.telecom

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationManager
import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import com.scalablesis.dialer.domain.PhoneFormatter
import com.scalablesis.dialer.domain.model.PermissionSnapshot
import com.scalablesis.dialer.domain.model.SimAccountInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TelecomRoleAndSimHelper @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val roleManager: RoleManager?
        get() = context.getSystemService(RoleManager::class.java)

    private val telecomManager: TelecomManager?
        get() = context.getSystemService(TelecomManager::class.java)

    private val telephonyManager: TelephonyManager?
        get() = context.getSystemService(TelephonyManager::class.java)

    private val notificationManager: NotificationManager?
        get() = context.getSystemService(NotificationManager::class.java)

    private val subscriptionManager: SubscriptionManager?
        get() = context.getSystemService(SubscriptionManager::class.java)

    fun isDefaultDialer(): Boolean {
        val rm = roleManager
        if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_DIALER)) {
            return rm.isRoleHeld(RoleManager.ROLE_DIALER)
        }
        return telecomManager?.defaultDialerPackage == context.packageName
    }

    fun createRequestDefaultDialerIntent(): Intent? {
        val rm = roleManager ?: return null
        return if (rm.isRoleAvailable(RoleManager.ROLE_DIALER) && !rm.isRoleHeld(RoleManager.ROLE_DIALER)) {
            rm.createRequestRoleIntent(RoleManager.ROLE_DIALER)
        } else {
            null
        }
    }

    fun hasPermission(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    fun readPermissionsSnapshot(): PermissionSnapshot {
        val defaultDialer = isDefaultDialer()
        val hasPostNotif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            hasPermission(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            true
        }
        val hasBt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            hasPermission(Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            true
        }
        val canFullScreen = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            notificationManager?.canUseFullScreenIntent() ?: false
        } else {
            true
        }

        return PermissionSnapshot(
            isDefaultDialer = defaultDialer,
            hasReadContacts = hasPermission(Manifest.permission.READ_CONTACTS),
            hasWriteContacts = hasPermission(Manifest.permission.WRITE_CONTACTS),
            hasReadCallLog = hasPermission(Manifest.permission.READ_CALL_LOG),
            hasWriteCallLog = hasPermission(Manifest.permission.WRITE_CALL_LOG),
            hasCallPhone = hasPermission(Manifest.permission.CALL_PHONE),
            hasReadPhoneState = hasPermission(Manifest.permission.READ_PHONE_STATE),
            hasPostNotifications = hasPostNotif,
            hasBluetoothConnect = hasBt,
            canUseFullScreenIntent = canFullScreen,
        )
    }

    @SuppressLint("MissingPermission")
    fun getSimAccounts(): List<SimAccountInfo> {
        val tm = telecomManager ?: return emptyList()
        if (!hasPermission(Manifest.permission.READ_PHONE_STATE)) return emptyList()

        return runCatching {
            val handles = tm.callCapablePhoneAccounts.orEmpty()
            val defaultHandle = tm.getDefaultOutgoingPhoneAccount("tel")
            val activeSubs = runCatching { subscriptionManager?.activeSubscriptionInfoList.orEmpty() }
                .getOrDefault(emptyList())

            handles.mapIndexed { idx, handle ->
                val account = runCatching { tm.getPhoneAccount(handle) }.getOrNull()
                val matchingSub = activeSubs.firstOrNull { sub ->
                    handle.id.contains(sub.subscriptionId.toString()) ||
                        (sub.iccId != null && handle.id.contains(sub.iccId))
                }
                val slot = matchingSub?.simSlotIndex ?: idx
                val rawLabel = account?.label?.toString()?.takeIf { it.isNotBlank() }
                    ?: matchingSub?.displayName?.toString()?.takeIf { it.isNotBlank() }
                    ?: "SIM ${slot + 1}"
                SimAccountInfo(
                    id = handle.id,
                    componentName = handle.componentName.flattenToString(),
                    label = rawLabel,
                    slotIndex = slot,
                    isSystemDefault = defaultHandle == handle,
                )
            }
        }.getOrDefault(emptyList())
    }

    fun resolvePhoneAccountHandle(account: SimAccountInfo): PhoneAccountHandle? {
        val component = ComponentName.unflattenFromString(account.componentName) ?: return null
        return PhoneAccountHandle(component, account.id)
    }

    @SuppressLint("MissingPermission")
    fun getSimLabelForHandle(handle: PhoneAccountHandle?): String? {
        if (handle == null) return null
        val match = getSimAccounts().firstOrNull {
            it.id == handle.id && it.componentName == handle.componentName.flattenToString()
        }
        return match?.label ?: runCatching {
            telecomManager?.getPhoneAccount(handle)?.label?.toString()
        }.getOrNull()
    }

    @SuppressLint("MissingPermission")
    fun getVoicemailNumber(): String? {
        if (!hasPermission(Manifest.permission.READ_PHONE_STATE)) return null
        return runCatching {
            telephonyManager?.voiceMailNumber?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    fun buildVoicemailSettingsIntent(): Intent =
        Intent(TelephonyManager.ACTION_CONFIGURE_VOICEMAIL)

    fun isEmergencyNumber(number: String): Boolean {
        val cleaned = PhoneFormatter.stripNonDialChars(number)
        if (cleaned.isEmpty()) return false
        return runCatching {
            telephonyManager?.isEmergencyNumber(cleaned) ?: PhoneFormatter.isEmergencyFallback(cleaned)
        }.getOrDefault(PhoneFormatter.isEmergencyFallback(cleaned))
    }

    fun hasTelephonyFeature(): Boolean =
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY)

    fun isVoiceSearchAvailable(): Boolean {
        val intent = Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        return intent.resolveActivity(context.packageManager) != null
    }
}
