package com.example.banklite.data.model

/*
  Modelo de la sesión activa.
  Este objeto se convierte a JSON y se guarda cifrado con AES-256-GCM.
 */
data class Session(
    val username: String,
    val startedAt: Long
)
