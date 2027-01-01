package com.scalablesis.dialer

import com.scalablesis.dialer.domain.SimDecision
import com.scalablesis.dialer.domain.SimSelectionPolicy
import com.scalablesis.dialer.domain.model.SimAccountInfo
import com.scalablesis.dialer.domain.model.SimPreferenceMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SimSelectionPolicyTest {
    private val sim1 = SimAccountInfo("1", "c/1", "Jio 5G", 0, isSystemDefault = true)
    private val sim2 = SimAccountInfo("2", "c/2", "Airtel", 1, isSystemDefault = false)

    @Test
    fun `single SIM always used without chooser`() {
        val d = SimSelectionPolicy.decide(listOf(sim1), SimPreferenceMode.ASK_EVERY_TIME, null)
        assertEquals(SimDecision.UseAccount(sim1), d)
    }

    @Test
    fun `no SIM returns NoSimAvailable`() {
        val d = SimSelectionPolicy.decide(emptyList(), SimPreferenceMode.ASK_EVERY_TIME, null)
        assertEquals(SimDecision.NoSimAvailable, d)
    }

    @Test
    fun `dual SIM with ask preference prompts chooser`() {
        val d = SimSelectionPolicy.decide(listOf(sim1, sim2), SimPreferenceMode.ASK_EVERY_TIME, null)
        assertTrue(d is SimDecision.AskUser)
    }

    @Test
    fun `dual SIM with valid specific preference selects saved account`() {
        val d = SimSelectionPolicy.decide(listOf(sim1, sim2), SimPreferenceMode.SPECIFIC, "2")
        assertEquals(SimDecision.UseAccount(sim2), d)
    }

    @Test
    fun `dual SIM with removed preferred SIM falls back to chooser`() {
        val d = SimSelectionPolicy.decide(listOf(sim1, sim2), SimPreferenceMode.SPECIFIC, "99")
        assertTrue(d is SimDecision.AskUser)
    }

    @Test
    fun `system default preference picks flagged default account`() {
        val d = SimSelectionPolicy.decide(listOf(sim1, sim2), SimPreferenceMode.SYSTEM_DEFAULT, null)
        assertEquals(SimDecision.UseAccount(sim1), d)
    }

    @Test
    fun `explicit account overrides saved preference`() {
        val d = SimSelectionPolicy.decide(listOf(sim1, sim2), SimPreferenceMode.SPECIFIC, "1", explicitAccount = sim2)
        assertEquals(SimDecision.UseAccount(sim2), d)
    }
}
