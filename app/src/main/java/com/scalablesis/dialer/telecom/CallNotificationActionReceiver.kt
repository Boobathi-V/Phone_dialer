package com.scalablesis.dialer.telecom

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class CallNotificationActionReceiver : BroadcastReceiver() {

    @Inject
    lateinit var callRepository: CallRepository

    override fun onReceive(context: Context, intent: Intent) {
        val callId = intent.getStringExtra(CallNotificationManager.EXTRA_CALL_ID)
        when (intent.action) {
            CallNotificationManager.ACTION_ANSWER -> callRepository.answer(callId)
            CallNotificationManager.ACTION_DECLINE -> callRepository.reject(callId)
            CallNotificationManager.ACTION_HANGUP -> callRepository.disconnect(callId)
            CallNotificationManager.ACTION_TOGGLE_MUTE -> callRepository.toggleMute()
        }
    }
}
