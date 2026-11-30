package com.example.banklite.data.repository

import com.example.banklite.data.local.SecureSessionStorage
import com.example.banklite.data.model.AuthResult
import com.example.banklite.data.model.Session
import com.example.banklite.data.model.User
import com.example.banklite.data.security.CryptoManager
import com.example.banklite.data.security.PasswordHasher
import com.example.banklite.util.InputValidator
import java.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/*
  Repositorio de autenticación.
  Une la validación, el hash de la contraseña, el cifrado de la sesión y el almacenamiento.
  El trabajo pesado (PBKDF2) se ejecuta fuera del hilo principal para no congelar la pantalla.
 */
class AuthRepository(
    private val storage: SecureSessionStorage,
    private val hasher: PasswordHasher,
    private val crypto: CryptoManager
) {

    /* Crea un usuario de prueba la primera vez que se abre la app (solo para la práctica). */
    suspend fun ensureDemoUser() = withContext(Dispatchers.Default) {
        if (storage.getUser() == null) {
            val salt = hasher.generateSalt()
            val hash = hasher.hash(DEMO_PASSWORD, salt)
            storage.saveUser(
                User(
                    username = DEMO_USERNAME,
                    saltBase64 = Base64.getEncoder().encodeToString(salt),
                    hashBase64 = Base64.getEncoder().encodeToString(hash)
                )
            )
        }
    }

    suspend fun login(username: String, password: String): AuthResult =
        withContext(Dispatchers.Default) {
            val cleanUsername = username.trim()

            val error = InputValidator.validate(cleanUsername, password)
            if (error != null) return@withContext AuthResult.InvalidInput(error)

            val user = storage.getUser() ?: return@withContext AuthResult.InvalidCredentials
            val salt = Base64.getDecoder().decode(user.saltBase64)
            val expectedHash = Base64.getDecoder().decode(user.hashBase64)

            /* Se compara siempre el hash para no revelar si el usuario existe o no. */
            val passwordOk = hasher.verify(password, salt, expectedHash)
            if (cleanUsername == user.username && passwordOk) {
                saveSession(Session(cleanUsername, System.currentTimeMillis()))
                AuthResult.Success(cleanUsername)
            } else {
                AuthResult.InvalidCredentials
            }
        }

    /* Regresa el usuario de la sesión vigente o null si no existe, expiró o fue alterada. */
    suspend fun getActiveSession(): String? = withContext(Dispatchers.Default) {
        val payload = storage.getEncryptedSession() ?: return@withContext null
        val json = crypto.decrypt(payload)
        if (json == null) {
            storage.clearSession()
            return@withContext null
        }
        try {
            val data = JSONObject(json)
            val session = Session(data.getString("username"), data.getLong("startedAt"))
            val expired = System.currentTimeMillis() - session.startedAt > SESSION_TIMEOUT_MS
            if (expired) {
                storage.clearSession()
                null
            } else {
                session.username
            }
        } catch (e: Exception) {
            storage.clearSession()
            null
        }
    }

    fun logout() {
        storage.clearSession()
    }

    private fun saveSession(session: Session) {
        val json = JSONObject()
            .put("username", session.username)
            .put("startedAt", session.startedAt)
            .toString()
        storage.saveEncryptedSession(crypto.encrypt(json))
    }

    private companion object {
        /* SOLO PRÁCTICA: en una app real la cuenta vendría de un servidor, nunca escrita en el código. */
        const val DEMO_USERNAME = "cliente"
        const val DEMO_PASSWORD = "Ban\$k#2026!(*)"
        const val SESSION_TIMEOUT_MS = 15 * 60 * 1000L
    }
}
