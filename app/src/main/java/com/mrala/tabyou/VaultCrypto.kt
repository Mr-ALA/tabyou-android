package com.mrala.tabyou

import org.bouncycastle.crypto.generators.Argon2BytesGenerator
import org.bouncycastle.crypto.params.Argon2Parameters
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Zero-knowledge client-side encryption using Argon2id key derivation + AES-256-GCM.
 * Binary layout: [7B magic "TABYOU1"][16B salt][12B nonce][ciphertext + 16B GCM tag]
 */
object VaultCrypto {
    private val MAGIC = "TABYOU1".toByteArray(StandardCharsets.US_ASCII)
    private const val SALT_LEN = 16
    private const val NONCE_LEN = 12
    private const val KEY_LEN = 32
    private const val GCM_TAG_BITS = 128

    private val random = SecureRandom()

    fun encrypt(plaintext: ByteArray, passphrase: String): ByteArray {
        require(passphrase.isNotEmpty()) { "Passphrase must not be empty" }
        val salt = ByteArray(SALT_LEN).also { random.nextBytes(it) }
        val nonce = ByteArray(NONCE_LEN).also { random.nextBytes(it) }
        val key = deriveKey(passphrase, salt)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(GCM_TAG_BITS, nonce))
        cipher.updateAAD(MAGIC)
        val ciphertext = cipher.doFinal(plaintext)
        key.fill(0)

        return ByteArray(MAGIC.size + SALT_LEN + NONCE_LEN + ciphertext.size).apply {
            var pos = 0
            MAGIC.copyInto(this, pos); pos += MAGIC.size
            salt.copyInto(this, pos); pos += SALT_LEN
            nonce.copyInto(this, pos); pos += NONCE_LEN
            ciphertext.copyInto(this, pos)
        }
    }

    fun decrypt(blob: ByteArray, passphrase: String): ByteArray {
        require(passphrase.isNotEmpty()) { "Passphrase must not be empty" }
        val minSize = MAGIC.size + SALT_LEN + NONCE_LEN + 16
        require(blob.size >= minSize) { "Invalid or truncated vault file" }
        require(blob.copyOfRange(0, MAGIC.size).contentEquals(MAGIC)) { "Unsupported vault format" }

        var pos = MAGIC.size
        val salt = blob.copyOfRange(pos, pos + SALT_LEN); pos += SALT_LEN
        val nonce = blob.copyOfRange(pos, pos + NONCE_LEN); pos += NONCE_LEN
        val ciphertext = blob.copyOfRange(pos, blob.size)
        val key = deriveKey(passphrase, salt)

        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(GCM_TAG_BITS, nonce))
            cipher.updateAAD(MAGIC)
            cipher.doFinal(ciphertext)
        } finally {
            key.fill(0)
        }
    }

    private fun deriveKey(passphrase: String, salt: ByteArray): ByteArray {
        val params = Argon2Parameters.Builder(Argon2Parameters.ARGON2_id)
            .withVersion(Argon2Parameters.ARGON2_VERSION_13)
            .withIterations(3)
            .withMemoryAsKB(65536)
            .withParallelism(1)
            .withSalt(salt)
            .build()
        val generator = Argon2BytesGenerator()
        generator.init(params)
        return ByteArray(KEY_LEN).also { out ->
            generator.generateBytes(passphrase.toCharArray(), out)
        }
    }
}
