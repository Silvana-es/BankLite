package com.example.banklite

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.banklite.di.AppContainer
import com.example.banklite.ui.BankLiteApp
import com.example.banklite.ui.login.LoginViewModel
import com.example.banklite.ui.login.LoginViewModelFactory
import com.example.banklite.ui.theme.BankLiteTheme

class MainActivity : ComponentActivity() {

    private val container by lazy { AppContainer(applicationContext) }

    private val loginViewModel: LoginViewModel by viewModels {
        LoginViewModelFactory(container.authRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        /* Evita capturas de pantalla y la vista previa en apps recientes (datos bancarios). */
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        enableEdgeToEdge()
        setContent {
            BankLiteTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BankLiteApp(
                        viewModel = loginViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
