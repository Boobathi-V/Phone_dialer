package com.scalablesis.dialer.telecom

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import com.scalablesis.dialer.InCallActivity
import com.scalablesis.dialer.MainActivity
import com.scalablesis.dialer.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CallNotificationManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val roleAndSimHelper: TelecomRoleAndSimHelper,
) {
    companion object {
        const val CHANNEL_INCOMING = "sis_incoming_calls"
        const val CHANNEL_ONGOING = "sis_ongoing_calls"
        const val CHANNEL_MISSED = "sis_missed_calls"

        const val NOTIFICATION_ID_CALL = 1001
        const val NOTIFICATION_ID_MISSED = 1002

        const val ACTION_ANSWER = "com.scalablesis.dialer.ACTION_ANSWER"
        const val ACTION_DECLINE = "com.scalablesis.dialer.ACTION_DECLINE"
        const val ACTION_HANGUP = "com.scalablesis.dialer.ACTION_HANGUP"
        const val ACTION_TOGGLE_MUTE = "com.scalablesis.dialer.ACTION_TOGGLE_MUTE"
        const val EXTRA_CALL_ID = "extra_call_id"
    }

    private val manager: NotificationManager?
        get() = context.getSystemService(NotificationManager::class.java)

    fun createChannels() {
        val mgr = manager ?: return
        // Sound is null because Telecom owns the ringtone in default dialer mode (avoids double ringing).
        val incoming = NotificationChannel(
            CHANNEL_INCOMING,
            context.getString(R.string.channel_incoming_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.channel_incoming_desc)
            setSound(null, null)
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        val ongoing = NotificationChannel(
            CHANNEL_ONGOING,
            context.getString(R.string.channel_ongoing_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = context.getString(R.string.channel_ongoing_desc)
            setSound(null, null)
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        val missed = NotificationChannel(
            CHANNEL_MISSED,
            context.getString(R.string.channel_missed_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.channel_missed_desc)
        }

        mgr.createNotificationChannels(listOf(incoming, ongoing, missed))
    }

    fun showCallNotification(uiState: InCallUiState) {
        val call = uiState.primaryCall ?: run {
            cancelCallNotification()
            return
        }
        val mgr = manager ?: return
        val isIncoming = call.state == CallLifecycleState.RINGING
        val channelId = if (isIncoming) CHANNEL_INCOMING else CHANNEL_ONGOING

        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, InCallActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val callerPerson = Person.Builder()
            .setName(call.displayName)
            .setImportant(true)
            .build()

        val declineIntent = buildActionPendingIntent(
            ACTION_DECLINE,
            call.id,
            requestCode = 11,
        )
        val answerIntent = buildActionPendingIntent(
            ACTION_ANSWER,
            call.id,
            requestCode = 12,
        )
        val hangupIntent = buildActionPendingIntent(
            ACTION_HANGUP,
            call.id,
            requestCode = 13,
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_phone)
            .setContentTitle(call.displayName)
            .setContentText(call.state.label)
            .setContentIntent(contentIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(
                if (isIncoming) NotificationCompat.PRIORITY_MAX else NotificationCompat.PRIORITY_LOW,
            )

        if (call.state == CallLifecycleState.ACTIVE && call.connectTimeMillis > 0L) {
            builder.setWhen(call.connectTimeMillis)
            builder.setUsesChronometer(true)
        }

        if (isIncoming) {
            val canFullScreen = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                mgr.canUseFullScreenIntent()
            } else {
                true
            }
            if (canFullScreen) {
                builder.setFullScreenIntent(contentIntent, true)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val callStyle = if (isIncoming) {
                NotificationCompat.CallStyle.forIncomingCall(callerPerson, declineIntent, answerIntent)
            } else {
                NotificationCompat.CallStyle.forOngoingCall(callerPerson, hangupIntent)
            }
            builder.setStyle(callStyle)
        } else {
            // Compatible fallback on API 29-30
            if (isIncoming) {
                builder.addAction(0, context.getString(R.string.action_decline), declineIntent)
                builder.addAction(0, context.getString(R.string.action_answer), answerIntent)
            } else {
                builder.addAction(0, context.getString(R.string.action_end_call), hangupIntent)
            }
        }

        if (roleAndSimHelper.readPermissionsSnapshot().hasPostNotifications) {
            runCatching { mgr.notify(NOTIFICATION_ID_CALL, builder.build()) }
        }
    }

    fun cancelCallNotification() {
        manager?.cancel(NOTIFICATION_ID_CALL)
    }

    fun showMissedCallNotification(count: Int, number: String?) {
        val mgr = manager ?: return
        if (!roleAndSimHelper.readPermissionsSnapshot().hasPostNotifications) return

        val openIntent = PendingIntent.getActivity(
            context,
            20,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("open_filter", "MISSED")
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val title = if (count > 1) {
            context.resources.getQuantityString(R.plurals.missed_calls_plural, count, count)
        } else {
            context.getString(R.string.missed_call_title)
        }
        val text = number?.takeIf { it.isNotBlank() } ?: context.getString(R.string.unknown_caller)

        val notification = NotificationCompat.Builder(context, CHANNEL_MISSED)
            .setSmallIcon(R.drawable.ic_stat_phone)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_MISSED_CALL)
            .build()

        runCatching { mgr.notify(NOTIFICATION_ID_MISSED, notification) }
    }

    private fun buildActionPendingIntent(
        action: String,
        callId: String,
        requestCode: Int,
    ): PendingIntent {
        val intent = Intent(context, CallNotificationActionReceiver::class.java).apply {
            this.action = action
            putExtra(EXTRA_CALL_ID, callId)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
