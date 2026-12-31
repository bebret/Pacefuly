package com.example.pacefuly.feature.auth.data

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Hash password lokal memakai PBKDF2 + salt acak. Password asli tidak pernah
 * disimpan; hanya hash dan salt-nya.
 */
object PasswordHasher {

    private const val ALGORITHM = "PBKDF2WithHmacSHA1"
    private const val ITERATIONS = 100_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16
    private const val HEX_CHARS = "0123456789abcdef"

    private val random = SecureRandom()

    fun newSalt(): String {
        val bytes = ByteArray(SALT_BYTES)
        random.nextBytes(bytes)
        return bytes.toHex()
    }

    fun hash(password: String, saltHex: String): String {
        val spec = PBEKeySpec(
            password.toCharArray(),
            saltHex.fromHex(),
            ITERATIONS,
            KEY_LENGTH_BITS,
        )
        return try {
            SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded.toHex()
        } finally {
            spec.clearPassword()
        }
    }

    fun verify(password: String, saltHex: String, expectedHashHex: String): Boolean =
        MessageDigest.isEqual(
            hash(password, saltHex).toByteArray(),
            expectedHashHex.toByteArray(),
        )

    private fun ByteArray.toHex(): String = buildString(size * 2) {
        for (byte in this@toHex) {
            val value = byte.toInt() and 0xFF
            append(HEX_CHARS[value ushr 4])
            append(HEX_CHARS[value and 0x0F])
        }
    }

    private fun String.fromHex(): ByteArray {
        require(length % 2 == 0) { "Salt tidak valid." }
        return ByteArray(length / 2) { index ->
            val high = Character.digit(this[index * 2], 16)
            val low = Character.digit(this[index * 2 + 1], 16)
            ((high shl 4) or low).toByte()
        }
    }
}
