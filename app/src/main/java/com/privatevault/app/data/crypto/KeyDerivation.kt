package com.privatevault.app.data.crypto

import org.bouncycastle.crypto.generators.Argon2BytesGenerator
import org.bouncycastle.crypto.params.Argon2Parameters
import java.security.NoSuchAlgorithmException
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Key derivation functions for PrivateVault.
 * Uses Argon2id as the primary vetted algorithm, with PBKDF2-HMAC-SHA256 as compatible fallback.
 */
object KeyDerivation {

    const val KDF_ARGON2ID = "ARGON2ID"
    const val KDF_PBKDF2 = "PBKDF2_HMAC_SHA256"

    const val SALT_LENGTH_BYTES = 16
    const val KEY_LENGTH_BYTES = 32 // 256-bit

    // Argon2id parameters
    private const val ARGON2_ITERATIONS = 3
    private const val ARGON2_MEMORY_KB = 64 * 1024 // 64 MB
    private const val ARGON2_PARALLELISM = 2

    // PBKDF2 parameters
    private const val PBKDF2_ITERATIONS = 120_000

    private val secureRandom = SecureRandom()

    fun generateSalt(): ByteArray {
        val salt = ByteArray(SALT_LENGTH_BYTES)
        secureRandom.nextBytes(salt)
        return salt
    }

    /**
     * Derives a 256-bit Key Encryption Key (KEK) using Argon2id.
     */
    fun deriveKeyArgon2id(
        passwordChars: CharArray,
        salt: ByteArray,
        iterations: Int = ARGON2_ITERATIONS,
        memoryKb: Int = ARGON2_MEMORY_KB,
        parallelism: Int = ARGON2_PARALLELISM
    ): ByteArray {
        val builder = Argon2Parameters.Builder(Argon2Parameters.ARGON2_id)
            .withVersion(Argon2Parameters.ARGON2_VERSION_13)
            .withIterations(iterations)
            .withMemoryAsKB(memoryKb)
            .withParallelism(parallelism)
            .withSalt(salt)

        val generator = Argon2BytesGenerator()
        generator.init(builder.build())

        val passwordBytes = charsToUtf8Bytes(passwordChars)
        val resultKey = ByteArray(KEY_LENGTH_BYTES)
        try {
            generator.generateBytes(passwordBytes, resultKey, 0, resultKey.size)
            return resultKey
        } finally {
            // Securely wipe intermediate password bytes
            passwordBytes.fill(0)
        }
    }

    /**
     * Fallback derivation using PBKDF2-HMAC-SHA256.
     */
    fun deriveKeyPbkdf2(
        passwordChars: CharArray,
        salt: ByteArray,
        iterations: Int = PBKDF2_ITERATIONS
    ): ByteArray {
        val spec = PBEKeySpec(passwordChars, salt, iterations, KEY_LENGTH_BYTES * 8)
        val factory = try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        } catch (e: NoSuchAlgorithmException) {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
        }
        val encoded = factory.generateSecret(spec).encoded
        spec.clearPassword()
        return encoded
    }

    /**
     * Converts CharArray to UTF-8 ByteArray without creating immutable String objects in heap.
     */
    private fun charsToUtf8Bytes(chars: CharArray): ByteArray {
        val charBuffer = java.nio.CharBuffer.wrap(chars)
        val byteBuffer = java.nio.charset.StandardCharsets.UTF_8.encode(charBuffer)
        val bytes = ByteArray(byteBuffer.remaining())
        byteBuffer.get(bytes)
        return bytes
    }
}
