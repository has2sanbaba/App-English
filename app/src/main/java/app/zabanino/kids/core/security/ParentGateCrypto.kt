package app.zabanino.kids.core.security

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Cryptographic helpers for Zabanino's Parent Gate (zero multiplication questions!):
 * - Salted SHA-256 4-digit Parent PIN hashing with constant-time comparison
 * - Salted SHA-256 hashing for recovery answers, with normalized, constant-time verification
 * - Quiet-hours window check (handles overnight windows such as 21:00 -> 07:00)
 */
object ParentGateCrypto {

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hashPin(pin: String, salt: String): String {
        val clean = normalizeDigits(pin.trim())
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$salt:zabanino_parent_pin:$clean".toByteArray(Charsets.UTF_8)
        return digest.digest(input).joinToString("") { "%02x".format(it) }
    }

    fun normalizeRecoveryAnswer(answer: String): String = answer.trim().lowercase().replace(Regex("\\s+"), " ")

    fun hashRecoveryAnswer(answer: String, salt: String): String {
        val normalized = normalizeRecoveryAnswer(answer)
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest("$salt:zabanino_parent_recovery:$normalized".toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }

    fun verifyRecoveryAnswer(answer: String, salt: String, expectedHash: String): Boolean {
        val normalized = normalizeRecoveryAnswer(answer)
        if (normalized.length < 2 || salt.isBlank() || expectedHash.isBlank()) return false
        val candidate = hashRecoveryAnswer(normalized, salt)
        return MessageDigest.isEqual(candidate.toByteArray(Charsets.UTF_8), expectedHash.toByteArray(Charsets.UTF_8))
    }

    fun verifyPin(pin: String, salt: String, expectedHash: String): Boolean {
        val clean = normalizeDigits(pin.trim())
        if (clean.length != 4 || !clean.all { it in '0'..'9' } || salt.isBlank() || expectedHash.isBlank()) {
            return false
        }
        val candidate = hashPin(clean, salt)
        return MessageDigest.isEqual(candidate.toByteArray(Charsets.UTF_8), expectedHash.toByteArray(Charsets.UTF_8))
    }

    fun normalizeDigits(input: String): String = buildString(input.length) {
        for (ch in input) {
            when (ch) {
                in '۰'..'۹' -> append(('0'.code + (ch.code - '۰'.code)).toChar())
                in '٠'..'٩' -> append(('0'.code + (ch.code - '٠'.code)).toChar())
                else -> append(ch)
            }
        }
    }

    /**
     * Returns true when [currentHour] (0..23) falls within [startHour, endHour).
     * Properly handles overnight ranges like 21 -> 7.
     */
    fun isWithinQuietHours(currentHour: Int, startHour: Int, endHour: Int): Boolean {
        val h = currentHour.coerceIn(0, 23)
        val s = startHour.coerceIn(0, 23)
        val e = endHour.coerceIn(0, 23)
        return if (s == e) {
            false
        } else if (s < e) {
            h in s until e
        } else {
            h >= s || h < e
        }
    }
}
