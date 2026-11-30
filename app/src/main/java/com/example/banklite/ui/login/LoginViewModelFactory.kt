package com.example.banklite.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.banklite.data.repository.AuthRepository

/*
  Fábrica necesaria porque el ViewModel recibe el repositorio por constructor.
 */
class LoginViewModelFactory(
    private val repository: AuthRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            "ViewModel desconocido"
        }
        return LoginViewModel(repository) as T
    }
}
