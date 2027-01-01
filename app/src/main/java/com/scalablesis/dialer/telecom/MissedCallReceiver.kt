package com.scalablesis.dialer.telecom

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telecom.TelecomManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Handles TelecomManager.ACTION_SHOW_MISSED_CALLS_NOTIFICATION so Android Telecom stays the
 * single source of truth for missed-call notifications (prevents duplicate alerts).
 */
@AndroidEntryPoint
class MissedCallReceiver : BroadcastReceiver() {

    @Inject
    lateinit var notificationManager: CallNotificationManager

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TelecomManager.ACTION_SHOW_MISSED_CALLS_NOTIFICATION) return
        val count = intent.getIntExtra(TelecomManager.EXTRA_NOTIFICATION_COUNT, 0)
        if (count <= 0) return
        val number = intent.getStringExtra(TelecomManager.EXTRA_NOTIFICATION_PHONE_NUMBER)
        notificationManager.showMissedCallNotification(count = count, number = number)
    }
}
