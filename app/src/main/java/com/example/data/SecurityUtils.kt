package com.example.data

import java.security.MessageDigest

object SecurityUtils {

    private const val PIN_HASH_NAMESPACE = "sisekar_rsud_aeramo_pin_v1:"
    private val FORMULA_PREFIXES = setOf('=', '+', '-', '@', '\t')

    fun sha256Pin(cleanPin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest((PIN_HASH_NAMESPACE + cleanPin).toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun maskPin(rawPin: String): String {
        val digits = rawPin.filter { it.isDigit() }
        if (digits.length <= 2) return "••••"
        return "•".repeat(digits.length - 2) + digits.takeLast(2)
    }

    /**
     * Sanitizes free-text inputs before sending them to the backend / Google Sheets:
     * - Removes null bytes and control characters
     * - Collapses unsafe newlines into spaces
     * - Neutralizes spreadsheet formula prefixes (=, +, -, @, tab)
     * - Enforces max length
     */
    fun sanitizeForSheet(input: String, maxLength: Int, fallback: String): String {
        val cleaned = input
            .replace("\u0000", "")
            .replace(Regex("[\\p{Cntrl}&&[^\n\t]]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(maxLength)

        if (cleaned.isEmpty()) return fallback

        val safeText = if (cleaned.first() in FORMULA_PREFIXES) {
            "'$cleaned"
        } else {
            cleaned
        }
        return safeText.take(maxLength)
    }
}
