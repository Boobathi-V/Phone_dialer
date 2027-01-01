package com.scalablesis.dialer

import com.scalablesis.dialer.domain.ContrastUtils
import com.scalablesis.dialer.domain.model.PermissionSnapshot
import com.scalablesis.dialer.ui.theme.SisDarkPalette
import com.scalablesis.dialer.ui.theme.SisLightPalette
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContrastAndPermissionsTest {

    @Test
    fun `call log access requires BOTH default dialer role and READ_CALL_LOG`() {
        val permOnly = PermissionSnapshot(
            isDefaultDialer = false,
            hasReadContacts = true,
            hasWriteContacts = true,
            hasReadCallLog = true,
            hasWriteCallLog = true,
            hasCallPhone = true,
            hasReadPhoneState = true,
            hasPostNotifications = true,
            hasBluetoothConnect = true,
            canUseFullScreenIntent = true,
        )
        assertFalse(permOnly.canReadCallLogNow)

        val roleOnly = permOnly.copy(isDefaultDialer = true, hasReadCallLog = false)
        assertFalse(roleOnly.canReadCallLogNow)

        val both = permOnly.copy(isDefaultDialer = true, hasReadCallLog = true)
        assertTrue(both.canReadCallLogNow)
    }

    @Test
    fun `SIS light palette text and status chips meet WCAG AA contrast`() {
        val glassBg = ContrastUtils.compositeOverCanvas(SisLightPalette.glassSurface, SisLightPalette.canvas)
        assertTrue(ContrastUtils.contrastRatio(SisLightPalette.textPrimary, glassBg) >= 4.5)
        assertTrue(ContrastUtils.contrastRatio(SisLightPalette.textSecondary, glassBg) >= 4.5)
        assertTrue(ContrastUtils.contrastRatio(SisLightPalette.textMuted, glassBg) >= 4.2)

        assertTrue(ContrastUtils.contrastRatio(SisLightPalette.connectedText, SisLightPalette.connectedBg) >= 4.5)
        assertTrue(ContrastUtils.contrastRatio(SisLightPalette.missedText, SisLightPalette.missedBg) >= 4.5)
        assertTrue(ContrastUtils.contrastRatio(SisLightPalette.onHoldText, SisLightPalette.onHoldBg) >= 4.5)
        assertTrue(ContrastUtils.contrastRatio(SisLightPalette.infoText, SisLightPalette.infoBg) >= 4.5)
    }

    @Test
    fun `SIS dark palette text and status chips meet WCAG AA contrast`() {
        val glassBg = ContrastUtils.compositeOverCanvas(SisDarkPalette.glassSurface, SisDarkPalette.canvas)
        assertTrue(ContrastUtils.contrastRatio(SisDarkPalette.textPrimary, glassBg) >= 4.5)
        assertTrue(ContrastUtils.contrastRatio(SisDarkPalette.textSecondary, glassBg) >= 4.5)
        assertTrue(ContrastUtils.contrastRatio(SisDarkPalette.textMuted, glassBg) >= 4.5)

        val successBg = ContrastUtils.compositeOverCanvas(SisDarkPalette.connectedBg, SisDarkPalette.solidSurface)
        val missedBg = ContrastUtils.compositeOverCanvas(SisDarkPalette.missedBg, SisDarkPalette.solidSurface)
        val holdBg = ContrastUtils.compositeOverCanvas(SisDarkPalette.onHoldBg, SisDarkPalette.solidSurface)
        assertTrue(ContrastUtils.contrastRatio(SisDarkPalette.connectedText, successBg) >= 4.5)
        assertTrue(ContrastUtils.contrastRatio(SisDarkPalette.missedText, missedBg) >= 4.5)
        assertTrue(ContrastUtils.contrastRatio(SisDarkPalette.onHoldText, holdBg) >= 4.5)
    }
}
