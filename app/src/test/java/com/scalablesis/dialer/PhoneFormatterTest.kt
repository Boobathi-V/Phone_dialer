package com.scalablesis.dialer

import com.scalablesis.dialer.domain.PhoneFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneFormatterTest {

    @Test
    fun `formats plus 91 Indian mobile number cleanly`() {
        assertEquals("+91 98765 43210", PhoneFormatter.formatForDisplay("+919876543210", "IN"))
    }

    @Test
    fun `formats partial plus 91 input incrementally`() {
        assertEquals("+91 987", PhoneFormatter.formatForDisplay("+91987", "IN"))
        assertEquals("+91 98765 43", PhoneFormatter.formatForDisplay("+919876543", "IN"))
    }

    @Test
    fun `preserves USSD and MMI codes verbatim`() {
        assertEquals("*123#", PhoneFormatter.formatForDisplay("*123#", "IN"))
        assertEquals("*#06#", PhoneFormatter.formatForDisplay("*#06#", "IN"))
    }

    @Test
    fun `formats international US E164 number`() {
        val formatted = PhoneFormatter.formatForDisplay("+14155552671", "IN")
        assertTrue(formatted.startsWith("+1"))
        assertTrue(formatted.contains("415"))
    }

    @Test
    fun `isSameNumber equates local and plus 91 Indian representations`() {
        assertTrue(PhoneFormatter.isSameNumber("+91 98765 43210", "09876543210"))
        assertTrue(PhoneFormatter.isSameNumber("98765-43210", "+919876543210"))
        assertFalse(PhoneFormatter.isSameNumber("9876543210", "9876543211"))
    }

    @Test
    fun `formats durations for JetBrains Mono timer and verbose details`() {
        assertEquals("00:00", PhoneFormatter.formatDuration(0))
        assertEquals("00:42", PhoneFormatter.formatDuration(42))
        assertEquals("12:05", PhoneFormatter.formatDuration(12 * 60 + 5))
        assertEquals("1:04:09", PhoneFormatter.formatDuration(3600 + 4 * 60 + 9))

        assertEquals("Not answered", PhoneFormatter.formatDurationVerbose(0))
        assertEquals("45s", PhoneFormatter.formatDurationVerbose(45))
        assertEquals("2m 14s", PhoneFormatter.formatDurationVerbose(134))
        assertEquals("1h 5m", PhoneFormatter.formatDurationVerbose(3900))
    }

    @Test
    fun `stripNonDialChars keeps only valid dial characters and leading plus`() {
        assertEquals("+919876543210", PhoneFormatter.stripNonDialChars(" +91 (98765) 432-10 "))
        assertEquals("*123#", PhoneFormatter.stripNonDialChars("*123#"))
    }
}
