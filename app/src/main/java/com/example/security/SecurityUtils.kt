package com.example.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object SecurityUtils {
    private const val PBKDF2_ITERATIONS = 12_000
    private const val KEY_LENGTH_BITS = 256
    private val secureRandom = SecureRandom()

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        secureRandom.nextBytes(bytes)
        return bytesToHex(bytes)
    }

    fun generateSessionToken(): String {
        val bytes = ByteArray(32)
        secureRandom.nextBytes(bytes)
        return bytesToHex(bytes)
    }

    fun hashSessionToken(token: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return bytesToHex(digest.digest(token.toByteArray(Charsets.UTF_8)))
    }

    fun verifySessionToken(rawToken: String?, expectedHash: String): Boolean {
        if (rawToken.isNullOrBlank() || expectedHash.isBlank()) return false
        val computed = hashSessionToken(rawToken)
        return MessageDigest.isEqual(
            computed.toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8)
        )
    }

    fun generateSixDigitOtp(): String {
        val code = 100_000 + secureRandom.nextInt(900_000)
        return code.toString()
    }

    fun generateStudentIdCandidate(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val year = cal.get(Calendar.YEAR)
        val suffix = 100_000 + secureRandom.nextInt(900_000)
        return "BSC-$year-$suffix"
    }

    fun hashSecret(secret: String, saltHex: String): String {
        val salt = hexToBytes(saltHex)
        return try {
            val spec = PBEKeySpec(secret.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val hash = factory.generateSecret(spec).encoded
            bytesToHex(hash)
        } catch (_: Exception) {
            val digest = MessageDigest.getInstance("SHA-256")
            digest.update(salt)
            val hash = digest.digest(secret.toByteArray(Charsets.UTF_8))
            bytesToHex(hash)
        }
    }

    fun verifySecret(secret: String, saltHex: String, expectedHash: String): Boolean {
        if (expectedHash.isBlank() || saltHex.isBlank()) return false
        val computed = hashSecret(secret, saltHex)
        return MessageDigest.isEqual(
            computed.toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8)
        )
    }

    private fun bytesToHex(bytes: ByteArray): String =
        bytes.joinToString("") { "%02x".format(it) }

    private fun hexToBytes(hex: String): ByteArray {
        val clean = hex.trim()
        if (clean.length % 2 != 0) return clean.toByteArray(Charsets.UTF_8)
        return ByteArray(clean.length / 2) { i ->
            clean.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
    }

    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        return trimmed.contains("@") && trimmed.contains(".") && trimmed.length >= 5
    }

    fun normalizePhone(rawPhone: String): String {
        val digits = rawPhone.filter { it.isDigit() }
        return when {
            digits.length == 12 && digits.startsWith("91") -> digits.drop(2)
            digits.length == 11 && digits.startsWith("0") -> digits.drop(1)
            else -> digits
        }
    }

    fun isValidPhone(phone: String): Boolean {
        val digits = normalizePhone(phone)
        return digits.length in 10..15 && digits.toSet().size >= 2
    }

    fun maskPhone(phone: String?): String {
        val digits = phone?.filter { it.isDigit() }.orEmpty()
        if (digits.length < 4) return "••••••"
        return "•".repeat((digits.length - 4).coerceAtLeast(4)) + digits.takeLast(4)
    }

    fun maskDob(dob: String?): String {
        return if (dob.isNullOrBlank()) "Not set" else "•• / •• / ••••"
    }

    /**
     * Validates DOB strictly against calendar dates and ensures realistic age (12 to 100 years).
     * Accepts dd/MM/yyyy, d/M/yyyy, dd-MM-yyyy, or yyyy-MM-dd and normalizes to dd/MM/yyyy.
     */
    fun parseAndValidateDob(rawDob: String, nowMillis: Long = System.currentTimeMillis()): String? {
        val cleaned = rawDob.trim()
        if (cleaned.isBlank()) return null

        val patterns = listOf("dd/MM/yyyy", "d/M/yyyy", "dd-MM-yyyy", "yyyy-MM-dd")
        var parsedDate: Date? = null
        for (pattern in patterns) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }
                parsedDate = sdf.parse(cleaned)
                if (parsedDate != null) break
            } catch (_: Exception) {
                // try next pattern
            }
        }
        val dobDate = parsedDate ?: return null
        if (dobDate.time >= nowMillis) return null

        val dobCal = Calendar.getInstance().apply { time = dobDate }
        val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        var age = nowCal.get(Calendar.YEAR) - dobCal.get(Calendar.YEAR)
        val nowMonth = nowCal.get(Calendar.MONTH)
        val dobMonth = dobCal.get(Calendar.MONTH)
        if (nowMonth < dobMonth || (nowMonth == dobMonth && nowCal.get(Calendar.DAY_OF_MONTH) < dobCal.get(Calendar.DAY_OF_MONTH))) {
            age--
        }
        if (age !in 12..100) return null

        val outFmt = SimpleDateFormat("dd/MM/yyyy", Locale.US)
        return outFmt.format(dobDate)
    }

    fun sanitizeFileName(rawName: String): String {
        val base = rawName.substringAfterLast('/').substringAfterLast('\\')
        val cleaned = base.replace(Regex("[^A-Za-z0-9._-]"), "_")
        return cleaned.ifBlank { "study_document.pdf" }
    }
}
