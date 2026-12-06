package com.example.escolhacerta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.escolhacerta.data.AppContainer
import com.example.escolhacerta.navigation.AppNavigation
import com.example.escolhacerta.ui.theme.EscolhaCertaTheme

class MainActivity : ComponentActivity() {

    private val appContainer by lazy {
        AppContainer(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            // Tema escuro vem da tela de Ajustes (DataStore)
            val temaEscuro by appContainer.settingsRepository.temaEscuro
                .collectAsState(initial = false)

            EscolhaCertaTheme(darkTheme = temaEscuro) {
                AppNavigation(appContainer)
            }
        }
    }
}
