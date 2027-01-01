package com.scalablesis.dialer.domain

import com.scalablesis.dialer.domain.model.ContactItem
import com.scalablesis.dialer.domain.model.T9MatchResult

/**
 * Pure T9 keypad contact matcher.
 * Maps ITU E.161 letters to digits (e.g., "Amma" -> "2662").
 * Ranks name prefix > word start > initials > phone digits match.
 */
object T9Matcher {
    private val charToDigit = CharArray(128) { '\u0000' }.apply {
        fun map(letters: String, digit: Char) {
            for (c in letters) {
                this[c.code] = digit
                this[c.uppercaseChar().code] = digit
            }
        }
        map("abc", '2')
        map("def", '3')
        map("ghi", '4')
        map("jkl", '5')
        map("mno", '6')
        map("pqrs", '7')
        map("tuv", '8')
        map("wxyz", '9')
        for (d in '0'..'9') this[d.code] = d
    }

    fun toT9Digits(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            val mapped = if (ch.code in 0..127) charToDigit[ch.code] else '\u0000'
            sb.append(if (mapped != '\u0000') mapped else ' ')
        }
        return sb.toString()
    }

    fun search(contacts: List<ContactItem>, rawQuery: String, limit: Int = 20): List<T9MatchResult> {
        val query = rawQuery.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
        if (query.isEmpty()) return emptyList()
        val digitQuery = rawQuery.filter { it.isDigit() }

        val numberMatchQuery = rawQuery.filter { it.isDigit() || it == '+' }
        val results = mutableListOf<T9MatchResult>()
        for (contact in contacts) {
            val primaryNum = contact.primaryNumber ?: contact.numbers.firstOrNull()?.number ?: continue
            var best: T9MatchResult? = null

            // 1. Name T9 matching (only if query is purely digits 2..9 or digits)
            if (digitQuery.isNotEmpty() && !query.startsWith("+")) {
                val nameRangeAndScore = matchName(contact.displayName, digitQuery)
                if (nameRangeAndScore != null) {
                    val (range, baseScore) = nameRangeAndScore
                    val starBonus = if (contact.starred) 5 else 0
                    best = T9MatchResult(
                        contact = contact,
                        matchedNumber = primaryNum,
                        nameHighlightRange = range,
                        numberHighlightRange = null,
                        score = baseScore + starBonus,
                    )
                }
            }

            // 2. Phone number matching across all numbers for this contact
            if (numberMatchQuery.isNotEmpty()) {
                for (numItem in contact.numbers) {
                    val numDigits = numItem.number.filter { it.isDigit() || it == '+' }
                    val idx = numDigits.indexOf(numberMatchQuery)
                    if (idx >= 0) {
                        val score = (if (idx == 0) 65 else 45) + (if (contact.starred) 5 else 0)
                        if (best == null || score > best.score) {
                            best = T9MatchResult(
                                contact = contact,
                                matchedNumber = numItem.number,
                                nameHighlightRange = best?.nameHighlightRange,
                                numberHighlightRange = idx until (idx + numberMatchQuery.length),
                                score = maxOf(score, best?.score ?: 0),
                            )
                        }
                    } else if (digitQuery.isNotEmpty()) {
                        val pureNum = numItem.number.filter { it.isDigit() }
                        val pureIdx = pureNum.indexOf(digitQuery)
                        if (pureIdx >= 0) {
                            val score = (if (pureIdx == 0) 58 else 38) + (if (contact.starred) 5 else 0)
                            if (best == null || score > best.score) {
                                best = T9MatchResult(
                                    contact = contact,
                                    matchedNumber = numItem.number,
                                    nameHighlightRange = best?.nameHighlightRange,
                                    numberHighlightRange = null,
                                    score = maxOf(score, best?.score ?: 0),
                                )
                            }
                        }
                    }
                }
            }

            if (best != null) {
                results.add(best)
            }
        }

        return results
            .sortedWith(compareByDescending<T9MatchResult> { it.score }.thenBy { it.contact.displayName.lowercase() })
            .take(limit)
    }

    private fun matchName(name: String, query: String): Pair<IntRange, Int>? {
        if (name.isBlank() || query.isBlank()) return null
        val t9 = toT9Digits(name)

        // Exact start prefix match (e.g., 2662 -> Amma)
        val exactFull = t9.replace(" ", "")
        if (exactFull.startsWith(query)) {
            val endIdx = mapCompactIndexToOriginalEnd(t9, query.length)
            val score = if (t9.startsWith(query)) 100 else 92
            return (0..endIdx) to score
        }

        // Word-start match (e.g., 62 -> "Amma Nair")
        var pos = 0
        while (pos < t9.length) {
            val isWordStart = pos == 0 || t9[pos - 1] == ' '
            if (isWordStart && t9[pos] != ' ') {
                if (t9.startsWith(query, startIndex = pos)) {
                    return (pos until (pos + query.length)) to 85
                }
            }
            pos++
        }

        // Initials acronym match (e.g., 26 -> "Arun Nair")
        val words = mutableListOf<Int>()
        for (i in t9.indices) {
            if ((i == 0 || t9[i - 1] == ' ') && t9[i] != ' ') {
                words.add(i)
            }
        }
        val initials = buildString {
            for (wi in words) append(t9[wi])
        }
        val initIdx = initials.indexOf(query)
        if (initIdx >= 0 && query.length >= 2) {
            val startOrig = words[initIdx]
            val endOrig = words[initIdx + query.length - 1]
            return (startOrig..endOrig) to 75
        }

        // Contiguous T9 substring inside name
        val subIdx = t9.indexOf(query)
        if (subIdx >= 0) {
            return (subIdx until (subIdx + query.length)) to 55
        }

        return null
    }

    private fun mapCompactIndexToOriginalEnd(t9WithSpaces: String, compactLen: Int): Int {
        var seen = 0
        for (i in t9WithSpaces.indices) {
            if (t9WithSpaces[i] != ' ') {
                seen++
                if (seen == compactLen) return i
            }
        }
        return (t9WithSpaces.length - 1).coerceAtLeast(0)
    }
}
