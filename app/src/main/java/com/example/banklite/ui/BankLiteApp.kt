package com.example.banklite.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.banklite.ui.home.HomeScreen
import com.example.banklite.ui.login.LoginScreen
import com.example.banklite.ui.login.LoginViewModel

/*
  Raíz de la interfaz.
  Decide qué pantalla mostrar según el estado que entrega el ViewModel.
 */
@Composable
fun BankLiteApp(
    viewModel: LoginViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val user = state.loggedUser

    if (user != null) {
        HomeScreen(
            username = user,
            onLogoutClick = viewModel::logout,
            modifier = modifier
        )
    } else {
        LoginScreen(
            state = state,
            onUsernameChange = viewModel::onUsernameChange,
            onPasswordChange = viewModel::onPasswordChange,
            onLoginClick = viewModel::login,
            modifier = modifier
        )
    }
}
