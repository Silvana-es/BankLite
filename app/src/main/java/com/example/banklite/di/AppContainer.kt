package com.example.banklite.di

import android.content.Context
import com.example.banklite.data.local.SecureSessionStorage
import com.example.banklite.data.repository.AuthRepository
import com.example.banklite.data.security.CryptoManager
import com.example.banklite.data.security.PasswordHasher

/*
  Contenedor sencillo de dependencias.
  Crea una sola vez las clases que necesita la app y las entrega al ViewModel.
 */
class AppContainer(context: Context) {

    val authRepository: AuthRepository by lazy {
        AuthRepository(
            storage = SecureSessionStorage(context),
            hasher = PasswordHasher(),
            crypto = CryptoManager()
        )
    }
}
