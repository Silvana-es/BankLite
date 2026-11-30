package com.example.banklite.data.model

/*
  Modelo del usuario registrado.
  Nunca se guarda la contraseña en texto plano: solo la sal y el hash (ambos en Base64).
 */
data class User(
    val username: String,
    val saltBase64: String,
    val hashBase64: String
)
