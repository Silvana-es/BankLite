package com.example.banklite.data.local

import android.content.Context
import com.example.banklite.data.model.User

/*
  Almacenamiento local privado (MODE_PRIVATE).
  Aquí solo se guardan valores ya protegidos: el hash de la contraseña y la sesión cifrada.
 */
class SecureSessionStorage(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveUser(user: User) {
        prefs.edit()
            .putString(KEY_USERNAME, user.username)
            .putString(KEY_SALT, user.saltBase64)
            .putString(KEY_HASH, user.hashBase64)
            .apply()
    }

    fun getUser(): User? {
        val username = prefs.getString(KEY_USERNAME, null) ?: return null
        val salt = prefs.getString(KEY_SALT, null) ?: return null
        val hash = prefs.getString(KEY_HASH, null) ?: return null
        return User(username, salt, hash)
    }

    fun saveEncryptedSession(payload: String) {
        prefs.edit().putString(KEY_SESSION, payload).apply()
    }

    fun getEncryptedSession(): String? = prefs.getString(KEY_SESSION, null)

    fun clearSession() {
        prefs.edit().remove(KEY_SESSION).apply()
    }

    private companion object {
        const val PREFS_NAME = "banklite_secure_prefs"
        const val KEY_USERNAME = "user_name"
        const val KEY_SALT = "user_salt"
        const val KEY_HASH = "user_hash"
        const val KEY_SESSION = "session_encrypted"
    }
}
