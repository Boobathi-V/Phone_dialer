package com.scalablesis.dialer

import android.app.KeyguardManager
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.scalablesis.dialer.data.DialerPreferences
import com.scalablesis.dialer.data.PreferencesRepository
import com.scalablesis.dialer.telecom.CallRepository
import com.scalablesis.dialer.ui.screens.InCallScreen
import com.scalablesis.dialer.ui.theme.SisDialerTheme
import com.scalablesis.dialer.ui.theme.SisTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import javax.inject.Inject

/**
 * Dedicated lock-screen-aware Activity for incoming, outgoing, and active calls.
 * Always restores directly from live Telecom state held in CallRepository.
 */
@AndroidEntryPoint
class InCallActivity : ComponentActivity() {

    @Inject
    lateinit var callRepository: CallRepository

    @Inject
    lateinit var preferencesRepository: PreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val keyguardManager = getSystemService(KeyguardManager::class.java)

        setContent {
            val prefs by preferencesRepository.preferences
                .collectAsStateWithLifecycle(initialValue = DialerPreferences())
            val clipState by callRepository.clipStatus.collectAsStateWithLifecycle()
            val uiState by callRepository.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.primaryCall, uiState.isInCallUiActive) {
                if (uiState.primaryCall == null || !uiState.isInCallUiActive) {
                    delay(900L)
                    if (!callRepository.uiState.value.isInCallUiActive) {
                        finish()
                    }
                }
            }

            SisDialerTheme(themeMode = prefs.themeMode) {
                val isDark = SisTheme.palette.isDark
                LaunchedEffect(isDark) {
                    enableEdgeToEdge(
                        statusBarStyle = if (isDark) {
                            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(
                                android.graphics.Color.TRANSPARENT,
                                android.graphics.Color.TRANSPARENT,
                            )
                        },
                        navigationBarStyle = if (isDark) {
                            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(
                                android.graphics.Color.TRANSPARENT,
                                android.graphics.Color.TRANSPARENT,
                            )
                        },
                    )
                }

                InCallScreen(
                    uiState = uiState,
                    clipState = clipState,
                    onClipClick = callRepository::toggleClip,
                    isKeyguardLocked = keyguardManager?.isKeyguardLocked == true,
                    onAnswer = { callRepository.answer() },
                    onDecline = { callRepository.reject() },
                    onDeclineWithMessage = { msg -> callRepository.reject(textMessage = msg) },
                    onEndCall = { callRepository.disconnect() },
                    onToggleMute = { callRepository.toggleMute() },
                    onToggleHold = { callRepository.toggleHold() },
                    onSelectAudioRoute = { route -> callRepository.selectAudioRoute(route) },
                    onPlayDtmf = { ch -> callRepository.playDtmf(ch) },
                    onStopDtmf = { callRepository.stopDtmf() },
                    onAddCall = {
                        startActivity(
                            Intent(this@InCallActivity, MainActivity::class.java).apply {
                                action = Intent.ACTION_DIAL
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            },
                        )
                    },
                    onSwapCalls = { callRepository.swapCalls() },
                    onMergeCalls = { callRepository.mergeCalls() },
                )
            }
        }
    }
}
