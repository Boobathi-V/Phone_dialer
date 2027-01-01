package com.scalablesis.dialer

import android.app.Application
import com.scalablesis.dialer.telecom.CallNotificationManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class DialerApplication : Application() {

    @Inject
    lateinit var callNotificationManager: CallNotificationManager

    override fun onCreate() {
        super.onCreate()
        callNotificationManager.createChannels()
    }
}
