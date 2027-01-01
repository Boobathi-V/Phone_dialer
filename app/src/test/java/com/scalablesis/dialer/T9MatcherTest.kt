package com.scalablesis.dialer

import com.scalablesis.dialer.domain.T9Matcher
import com.scalablesis.dialer.domain.model.ContactItem
import com.scalablesis.dialer.domain.model.PhoneNumberItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class T9MatcherTest {
    private val sampleContacts = listOf(
        contact(1, "Amma", "+919876543210", starred = true),
        contact(2, "Arun Nair", "+919840012345", starred = false),
        contact(3, "Karthik Raja", "+919444098765", starred = false),
        contact(4, "Office Desk", "+14155552671", starred = false),
    )

    private fun contact(id: Long, name: String, num: String, starred: Boolean) = ContactItem(
        id = id,
        lookupKey = "k$id",
        displayName = name,
        photoUri = null,
        starred = starred,
        primaryNumber = num,
        numbers = listOf(PhoneNumberItem(num, "Mobile", num.filter { it.isDigit() }.takeLast(10), true)),
    )

    @Test
    fun `2662 matches Amma as top suggestion with full highlight`() {
        val matches = T9Matcher.search(sampleContacts, "2662")
        assertTrue("Expected at least one match", matches.isNotEmpty())
        assertEquals("Amma", matches.first().contact.displayName)
        assertEquals(0..3, matches.first().nameHighlightRange)
    }

    @Test
    fun `word start matches second word in contact name`() {
        val matches = T9Matcher.search(sampleContacts, "6247") // NAIR
        assertTrue(matches.any { it.contact.displayName == "Arun Nair" })
        val arun = matches.first { it.contact.displayName == "Arun Nair" }
        assertNotNull(arun.nameHighlightRange)
        assertEquals(5..8, arun.nameHighlightRange)
    }

    @Test
    fun `initials acronym matches Arun Nair for 26`() {
        val matches = T9Matcher.search(sampleContacts, "26")
        assertTrue(matches.any { it.contact.displayName == "Arun Nair" })
    }

    @Test
    fun `phone digits match across international number`() {
        val matches = T9Matcher.search(sampleContacts, "5552671")
        assertEquals(1, matches.size)
        assertEquals("Office Desk", matches.first().contact.displayName)
    }

    @Test
    fun `plus prefix skips name matching and matches phone number`() {
        val matches = T9Matcher.search(sampleContacts, "+1415")
        assertEquals(1, matches.size)
        assertEquals("Office Desk", matches.first().contact.displayName)
    }

    @Test
    fun `empty query returns empty list`() {
        assertTrue(T9Matcher.search(sampleContacts, "").isEmpty())
    }
}
