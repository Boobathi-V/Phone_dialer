package com.scalablesis.dialer.domain

import com.scalablesis.dialer.domain.model.SimAccountInfo
import com.scalablesis.dialer.domain.model.SimPreferenceMode

sealed class SimDecision {
    data class UseAccount(val account: SimAccountInfo) : SimDecision()
    data object UseSystemDefault : SimDecision()
    data class AskUser(val accounts: List<SimAccountInfo>) : SimDecision()
    data object NoSimAvailable : SimDecision()
}

/**
 * Pure policy deciding which SIM/PhoneAccountHandle to use for an outgoing call.
 */
object SimSelectionPolicy {
    fun decide(
        accounts: List<SimAccountInfo>,
        preferenceMode: SimPreferenceMode,
        preferredAccountId: String?,
        explicitAccount: SimAccountInfo? = null,
    ): SimDecision {
        if (explicitAccount != null) {
            return SimDecision.UseAccount(explicitAccount)
        }
        if (accounts.isEmpty()) {
            return SimDecision.NoSimAvailable
        }
        if (accounts.size == 1) {
            return SimDecision.UseAccount(accounts.first())
        }

        return when (preferenceMode) {
            SimPreferenceMode.ASK_EVERY_TIME -> SimDecision.AskUser(accounts)
            SimPreferenceMode.SPECIFIC -> {
                val match = accounts.firstOrNull { it.id == preferredAccountId }
                if (match != null) {
                    SimDecision.UseAccount(match)
                } else {
                    SimDecision.AskUser(accounts)
                }
            }
            SimPreferenceMode.SYSTEM_DEFAULT -> {
                val sysDefault = accounts.firstOrNull { it.isSystemDefault }
                if (sysDefault != null) {
                    SimDecision.UseAccount(sysDefault)
                } else {
                    SimDecision.UseSystemDefault
                }
            }
        }
    }
}
