package com.example.banklite.data.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.text.Normalizer
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/*
  Encargada de proteger la contraseña con PBKDF2-HMAC-SHA256.
  Cada usuario tiene una sal aleatoria y se usan muchas iteraciones para frenar ataques de fuerza bruta.
  La contraseña se trata como datos (CharArray), nunca como una expresión regular.
 */
class PasswordHasher {

    private val random = SecureRandom()

    fun generateSalt(): ByteArray {
        val salt = ByteArray(SALT_BYTES)
        random.nextBytes(salt)
        return salt
    }

    fun hash(password: String, salt: ByteArray): ByteArray {
        /* Se normaliza para que los caracteres especiales siempre generen el mismo resultado. */
        val normalized = Normalizer.normalize(password, Normalizer.Form.NFKC).toCharArray()
        val spec = PBEKeySpec(normalized, salt, ITERATIONS, KEY_BITS)
        return try {
            SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            /* Se limpia la memoria para no dejar la contraseña guardada. */
            spec.clearPassword()
            normalized.fill('\u0000')
        }
    }

    /* Comparación en tiempo constante para evitar ataques de temporización. */
    fun verify(password: String, salt: ByteArray, expectedHash: ByteArray): Boolean {
        return MessageDigest.isEqual(hash(password, salt), expectedHash)
    }

    private companion object {
        const val ALGORITHM = "PBKDF2WithHmacSHA256"
        const val ITERATIONS = 120_000
        const val KEY_BITS = 256
        const val SALT_BYTES = 16
    }
}
