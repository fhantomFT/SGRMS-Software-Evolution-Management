package com.example.grademanager.utils

import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class HashedPassword(
    val hash: String,
    val salt: String,
    val iterations: Int,
    val algorithm: String
)

/**
 * Salted PBKDF2 password hashing.
 *
 * Android only offers PBKDF2WithHmacSHA256 from API 26, and this app supports
 * API 24, so older phones fall back to HmacSHA1 with a higher iteration count.
 * The algorithm and iteration count are saved with every hash, so either can be
 * changed later without locking out existing users.
 */
object PasswordHasher {

    private const val SHA256 = "PBKDF2WithHmacSHA256"
    private const val SHA1 = "PBKDF2WithHmacSHA1"

    // Work factors recommended by the OWASP Password Storage Cheat Sheet.
    private const val SHA256_ITERATIONS = 600_000
    private const val SHA1_ITERATIONS = 1_400_000

    private const val SALT_BYTES = 16
    private const val KEY_BITS = 256

    fun hash(password: String): HashedPassword {

        val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }

        val (algorithm, iterations) =
            if (isAvailable(SHA256)) SHA256 to SHA256_ITERATIONS
            else SHA1 to SHA1_ITERATIONS

        return HashedPassword(
            hash = derive(password, salt, iterations, algorithm).toHex(),
            salt = salt.toHex(),
            iterations = iterations,
            algorithm = algorithm
        )
    }

    fun verify(password: String, stored: HashedPassword): Boolean {

        val actual = derive(
            password,
            stored.salt.hexToBytes(),
            stored.iterations,
            stored.algorithm
        )

        // Constant-time comparison.
        return MessageDigest.isEqual(actual, stored.hash.hexToBytes())
    }

    private fun derive(
        password: String,
        salt: ByteArray,
        iterations: Int,
        algorithm: String
    ): ByteArray {

        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, KEY_BITS)

        try {
            return SecretKeyFactory.getInstance(algorithm)
                .generateSecret(spec)
                .encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun isAvailable(algorithm: String): Boolean =
        try {
            SecretKeyFactory.getInstance(algorithm)
            true
        } catch (e: NoSuchAlgorithmException) {
            false
        }

    // java.util.Base64 needs API 26, so hashes are stored as hex.
    private fun ByteArray.toHex(): String =
        joinToString("") { "%02x".format(java.util.Locale.ROOT, it) }

    private fun String.hexToBytes(): ByteArray =
        chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
