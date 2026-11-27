package com.example.data

object InputValidator {

    private val INDIAN_MOBILE_REGEX = Regex("^[6-9]\\d{9}$")
    private val DOB_DD_MM_REGEX = Regex("^(\\d{2})/(\\d{2})$")

    /**
     * Normalizes an Indian mobile number (10 digits, optional leading 0 or +91/91)
     * and returns the 10-digit number if valid, or null if invalid.
     */
    fun normalizeIndianPhone(raw: String): String? {
        val digits = raw.filter { it.isDigit() }
        val tenDigits = when {
            digits.length == 10 -> digits
            digits.length == 11 && digits.startsWith("0") -> digits.substring(1)
            digits.length == 12 && digits.startsWith("91") -> digits.substring(2)
            else -> return null
        }
        return if (INDIAN_MOBILE_REGEX.matches(tenDigits)) tenDigits else null
    }

    /**
     * Validates optional birthday in dd/MM format (empty string is treated as valid/skipped).
     */
    fun isValidOptionalDob(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return true
        val match = DOB_DD_MM_REGEX.matchEntire(trimmed) ?: return false
        val day = match.groupValues[1].toIntOrNull() ?: return false
        val month = match.groupValues[2].toIntOrNull() ?: return false
        if (month !in 1..12) return false
        val maxDay = when (month) {
            2 -> 29
            4, 6, 9, 11 -> 30
            else -> 31
        }
        return day in 1..maxDay
    }
}
