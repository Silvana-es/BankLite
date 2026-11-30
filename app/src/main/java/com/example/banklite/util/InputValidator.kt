package com.example.banklite.util

/*
 Validación de los datos que escribe el usuario.
 Acepta cualquier carácter especial en la contraseña, solo revisa que no esté vacía
 y que no sea excesivamente larga.
 */
object InputValidator {

    const val MAX_PASSWORD_LENGTH = 128
    const val MAX_USERNAME_LENGTH = 50

    /* Regresa un mensaje de error o null si los datos son válidos. */
    fun validate(username: String, password: String): String? {
        if (username.isBlank()) return "Ingresa tu usuario"
        if (username.length > MAX_USERNAME_LENGTH) return "El usuario es demasiado largo"
        if (password.isEmpty()) return "Ingresa tu contraseña"
        if (password.length > MAX_PASSWORD_LENGTH) return "La contraseña es demasiado larga"
        return null
    }
}
