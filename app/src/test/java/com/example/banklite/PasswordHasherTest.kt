package com.example.banklite

import com.example.banklite.data.security.PasswordHasher
import com.example.banklite.util.InputValidator
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/*
 * Pruebas unitarias de seguridad y de los caracteres especiales que causaban el cierre inesperado.
 */
class PasswordHasherTest {

    private val hasher = PasswordHasher()

    private val specialPasswords = listOf(
        "Ban\$k#2026!(*)",
        "[abc]{2}+?",
        "\\d+(.*",
        "ñandú-ÁÉÍ",
        "a|b^c\$d"
    )

    @Test
    fun hash_conCaracteresEspeciales_noLanzaExcepcion() {
        val salt = hasher.generateSalt()
        for (password in specialPasswords) {
            assertTrue(hasher.hash(password, salt).isNotEmpty())
        }
    }

    @Test
    fun verify_contrasenaCorrecta_regresaTrue() {
        val salt = hasher.generateSalt()
        for (password in specialPasswords) {
            val hash = hasher.hash(password, salt)
            assertTrue(hasher.verify(password, salt, hash))
        }
    }

    @Test
    fun verify_contrasenaIncorrecta_regresaFalse() {
        val salt = hasher.generateSalt()
        val hash = hasher.hash("Ban\$k#2026!(*)", salt)
        assertFalse(hasher.verify("otraClave(", salt, hash))
    }

    @Test
    fun salesDiferentes_generanHashesDiferentes() {
        val hashA = hasher.hash("MiClave#1", hasher.generateSalt())
        val hashB = hasher.hash("MiClave#1", hasher.generateSalt())
        assertFalse(hashA.contentEquals(hashB))
    }

    @Test
    fun hash_conLaMismaSal_esConsistente() {
        val salt = hasher.generateSalt()
        assertArrayEquals(hasher.hash("Clave*(", salt), hasher.hash("Clave*(", salt))
    }

    @Test
    fun validator_aceptaCaracteresEspeciales() {
        assertNull(InputValidator.validate("cliente", "Ban\$k#2026!(*)"))
    }

    @Test
    fun validator_rechazaCamposVacios() {
        assertNotNull(InputValidator.validate("", "abc"))
        assertNotNull(InputValidator.validate("cliente", ""))
    }
}
