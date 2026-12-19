package com.mrala.tabyou

import java.nio.ByteBuffer
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

data class PasswordAuditSummary(
    val totalCount: Int,
    val weakCount: Int,
    val reusedCount: Int,
    val twoFaCount: Int
)

/**
 * RFC 6238 TOTP (2FA) generator & 100% local password health auditor.
 */
object TotpGenerator {
    private const val BASE32_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"

    fun extractSecret(rawInput: String): String {
        val trimmed = rawInput.trim()
        if (trimmed.startsWith("otpauth://", ignoreCase = true)) {
            val match = Regex("""[?&]secret=([A-Za-z2-7=]+)""", RegexOption.IGNORE_CASE).find(trimmed)
            if (match != null) {
                return match.groupValues[1].uppercase().replace("=", "")
            }
        }
        return trimmed.uppercase().replace(" ", "").replace("-", "").replace("=", "")
    }

    fun generateCode(rawSecret: String, timeMillis: Long = System.currentTimeMillis()): String? {
        val clean = extractSecret(rawSecret)
        if (clean.isBlank()) return null
        val keyBytes = decodeBase32(clean) ?: return null
        val counter = (timeMillis / 1000L) / 30L
        val msg = ByteBuffer.allocate(8).putLong(counter).array()
        val mac = Mac.getInstance("HmacSHA1")
        mac.init(SecretKeySpec(keyBytes, "HmacSHA1"))
        val hash = mac.doFinal(msg)
        val offset = hash[hash.size - 1].toInt() and 0x0F
        val binary =
            ((hash[offset].toInt() and 0x7F) shl 24) or
                ((hash[offset + 1].toInt() and 0xFF) shl 16) or
                ((hash[offset + 2].toInt() and 0xFF) shl 8) or
                (hash[offset + 3].toInt() and 0xFF)
        val otp = binary % 1_000_000
        return otp.toString().padStart(6, '0')
    }

    fun secondsRemaining(timeMillis: Long = System.currentTimeMillis()): Int {
        val sec = (timeMillis / 1000L) % 30L
        return (30 - sec).toInt()
    }

    private fun decodeBase32(input: String): ByteArray? {
        if (input.isEmpty()) return null
        val out = ArrayList<Byte>()
        var buffer = 0
        var bitsLeft = 0
        for (ch in input) {
            val valIdx = BASE32_ALPHABET.indexOf(ch)
            if (valIdx < 0) return null
            buffer = (buffer shl 5) or valIdx
            bitsLeft += 5
            if (bitsLeft >= 8) {
                out.add(((buffer shr (bitsLeft - 8)) and 0xFF).toByte())
                bitsLeft -= 8
            }
        }
        return out.toByteArray()
    }
}

object PasswordHealthAuditor {
    fun isWeak(password: String): Boolean {
        if (password.length < 8) return true
        val hasDigit = password.any { it.isDigit() }
        val hasLetter = password.any { it.isLetter() }
        return !(hasDigit && hasLetter)
    }

    fun audit(entries: List<SavedLoginEntry>): PasswordAuditSummary {
        val pwCounts = entries.groupingBy { it.password }.eachCount()
        val weak = entries.count { isWeak(it.password) }
        val reused = entries.count { (pwCounts[it.password] ?: 0) > 1 }
        val twoFa = entries.count { it.totpSecret.isNotBlank() }
        return PasswordAuditSummary(
            totalCount = entries.size,
            weakCount = weak,
            reusedCount = reused,
            twoFaCount = twoFa
        )
    }
}
