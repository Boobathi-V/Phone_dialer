package com.scalablesis.dialer.domain

import com.google.i18n.phonenumbers.AsYouTypeFormatter
import com.google.i18n.phonenumbers.PhoneNumberUtil

/**
 * Pure formatting and normalization helper for Indian (+91) and international numbers.
 * Preserves dial-string symbols (*, #, +, ,, ;) so MMI/USSD/extension codes are untouched.
 */
object PhoneFormatter {
    private val phoneUtil: PhoneNumberUtil by lazy { PhoneNumberUtil.getInstance() }
    private val fallbackEmergencyNumbers = setOf("112", "911", "100", "101", "102", "108", "999")

    fun defaultRegion(localeCountry: String? = null): String {
        val candidate = localeCountry?.uppercase()?.takeIf { it.length == 2 }
        return if (candidate != null && phoneUtil.supportedRegions.contains(candidate)) {
            candidate
        } else {
            "IN"
        }
    }

    /**
     * Formats numbers for display. Handles +91 and international numbers via libphonenumber,
     * falling back gracefully for short codes, partial input, and USSD strings.
     */
    fun formatForDisplay(raw: String, region: String = "IN"): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        if (trimmed.contains('*') || trimmed.contains('#') || trimmed.contains(';') || trimmed.contains(',')) {
            return trimmed
        }

        val compact = stripNonDialChars(trimmed)
        if (compact.isEmpty()) return trimmed

        // Explicit +91 spacing matching common Indian presentation: +91 98765 43210
        if (compact.startsWith("+91")) {
            val rest = compact.removePrefix("+91")
            if (rest.length in 1..10 && rest.all { it.isDigit() }) {
                return formatIndianNationalWithPrefix(rest)
            }
        }

        // Try full libphonenumber parse when complete enough
        if (compact.count { it.isDigit() } >= 7) {
            runCatching {
                val parsed = phoneUtil.parse(compact, region)
                val fmt = if (compact.startsWith("+")) {
                    PhoneNumberUtil.PhoneNumberFormat.INTERNATIONAL
                } else {
                    PhoneNumberUtil.PhoneNumberFormat.NATIONAL
                }
                if (phoneUtil.isPossibleNumber(parsed)) {
                    return phoneUtil.format(parsed, fmt)
                }
            }
        }

        // As-you-type formatting for partial input
        return runCatching {
            val formatter: AsYouTypeFormatter = phoneUtil.getAsYouTypeFormatter(region)
            var result = ""
            for (ch in compact) {
                result = formatter.inputDigit(ch)
            }
            if (result.isNotBlank()) result else compact
        }.getOrDefault(compact)
    }

    private fun formatIndianNationalWithPrefix(digits: String): String = when {
        digits.isEmpty() -> "+91"
        digits.length <= 5 -> "+91 $digits"
        else -> "+91 ${digits.substring(0, 5)} ${digits.substring(5)}"
    }

    fun stripNonDialChars(raw: String): String {
        val sb = StringBuilder(raw.length)
        raw.forEachIndexed { idx, ch ->
            when {
                ch.isDigit() -> sb.append(ch)
                ch == '*' || ch == '#' || ch == ',' || ch == ';' -> sb.append(ch)
                ch == '+' && (idx == 0 || sb.isEmpty()) -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun digitsOnly(raw: String): String = raw.filter { it.isDigit() }

    /**
     * Produces a comparison key so "+91 98765 43210", "09876543210", and "98765-43210"
     * group together in call history and match contacts.
     */
    fun comparisonKey(raw: String): String {
        val digits = digitsOnly(raw)
        return when {
            digits.length > 10 -> digits.takeLast(10)
            else -> digits
        }
    }

    fun isSameNumber(a: String?, b: String?): Boolean {
        if (a.isNullOrBlank() || b.isNullOrBlank()) return false
        val rawA = stripNonDialChars(a)
        val rawB = stripNonDialChars(b)
        if (rawA == rawB) return true
        val da = digitsOnly(rawA)
        val db = digitsOnly(rawB)
        if (da.length < 7 || db.length < 7) return da == db
        return comparisonKey(da) == comparisonKey(db)
    }

    fun isEmergencyFallback(raw: String): Boolean {
        val clean = digitsOnly(raw)
        return fallbackEmergencyNumbers.contains(clean)
    }

    /**
     * Formats call durations for JetBrains Mono display (e.g., "00:42", "12:05", "1:04:09").
     */
    fun formatDuration(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        return if (hours > 0) {
            "%d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            "%02d:%02d".format(minutes, seconds)
        }
    }

    /**
     * Human-readable duration summary for history details (e.g., "2m 14s", "45s", "1h 5m").
     */
    fun formatDurationVerbose(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        if (safe == 0L) return "Not answered"
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        return buildString {
            if (hours > 0) append("${hours}h ")
            if (minutes > 0) append("${minutes}m ")
            if (seconds > 0 && hours == 0L) append("${seconds}s")
        }.trim()
    }
}
