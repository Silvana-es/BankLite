package com.example.banklite.ui.login

/*
  Estado completo de la pantalla de inicio de sesión.
  La vista solo dibuja lo que contiene este objeto.
 */
data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isBlocked: Boolean = false,
    val loggedUser: String? = null
)
