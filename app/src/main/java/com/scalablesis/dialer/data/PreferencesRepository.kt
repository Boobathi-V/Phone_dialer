package com.scalablesis.dialer.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.scalablesis.dialer.domain.model.SimPreferenceMode
import com.scalablesis.dialer.ui.theme.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dialerDataStore: DataStore<Preferences> by preferencesDataStore(name = "sis_dialer_prefs")

data class DialerPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val outgoingClipEnabled: Boolean = true,
    val keypadSoundEnabled: Boolean = true,
    val keypadVibrationEnabled: Boolean = true,
    val simPreferenceMode: SimPreferenceMode = SimPreferenceMode.ASK_EVERY_TIME,
    val preferredSimId: String? = null,
    val lastDialedNumber: String = "",
    val onboardingDismissed: Boolean = false,
)

@Singleton
class PreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val OUTGOING_CLIP = booleanPreferencesKey("outgoing_clip")
        val KEYPAD_SOUND = booleanPreferencesKey("keypad_sound")
        val KEYPAD_VIBRATION = booleanPreferencesKey("keypad_vibration")
        val SIM_PREF_MODE = stringPreferencesKey("sim_pref_mode")
        val PREFERRED_SIM_ID = stringPreferencesKey("preferred_sim_id")
        val LAST_DIALED_NUMBER = stringPreferencesKey("last_dialed_number")
        val ONBOARDING_DISMISSED = booleanPreferencesKey("onboarding_dismissed")
    }

    val preferences: Flow<DialerPreferences> = context.dialerDataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.SYSTEM
        val simMode = prefs[Keys.SIM_PREF_MODE]?.let { runCatching { SimPreferenceMode.valueOf(it) }.getOrNull() }
            ?: SimPreferenceMode.ASK_EVERY_TIME
        DialerPreferences(
            themeMode = theme,
            outgoingClipEnabled = prefs[Keys.OUTGOING_CLIP] ?: true,
            keypadSoundEnabled = prefs[Keys.KEYPAD_SOUND] ?: true,
            keypadVibrationEnabled = prefs[Keys.KEYPAD_VIBRATION] ?: true,
            simPreferenceMode = simMode,
            preferredSimId = prefs[Keys.PREFERRED_SIM_ID],
            lastDialedNumber = prefs[Keys.LAST_DIALED_NUMBER] ?: "",
            onboardingDismissed = prefs[Keys.ONBOARDING_DISMISSED] ?: false,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dialerDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setOutgoingClipEnabled(enabled: Boolean) {
        context.dialerDataStore.edit { it[Keys.OUTGOING_CLIP] = enabled }
    }

    suspend fun setKeypadSoundEnabled(enabled: Boolean) {
        context.dialerDataStore.edit { it[Keys.KEYPAD_SOUND] = enabled }
    }

    suspend fun setKeypadVibrationEnabled(enabled: Boolean) {
        context.dialerDataStore.edit { it[Keys.KEYPAD_VIBRATION] = enabled }
    }

    suspend fun setSimPreference(mode: SimPreferenceMode, accountId: String?) {
        context.dialerDataStore.edit {
            it[Keys.SIM_PREF_MODE] = mode.name
            if (accountId != null) {
                it[Keys.PREFERRED_SIM_ID] = accountId
            } else {
                it.remove(Keys.PREFERRED_SIM_ID)
            }
        }
    }

    suspend fun setLastDialedNumber(number: String) {
        if (number.isNotBlank()) {
            context.dialerDataStore.edit { it[Keys.LAST_DIALED_NUMBER] = number }
        }
    }

    suspend fun setOnboardingDismissed(dismissed: Boolean) {
        context.dialerDataStore.edit { it[Keys.ONBOARDING_DISMISSED] = dismissed }
    }
}
