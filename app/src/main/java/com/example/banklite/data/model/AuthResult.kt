package com.example.banklite.data.model

/*
  Resultados posibles del inicio de sesión.
  Usar una clase sellada obliga a manejar todos los casos y evita excepciones sin control.
 */
sealed class AuthResult {
    data class Success(val username: String) : AuthResult()
    data class InvalidInput(val message: String) : AuthResult()
    object InvalidCredentials : AuthResult()
}
